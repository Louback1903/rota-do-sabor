// API REST do Rota do Sabor (Sistemas Distribuídos - Aulas 2 e 4: cliente-servidor com REST)
//
// CONCEITOS DE SD NESTE ARQUIVO
// - Cliente-servidor / REST ........ rotas GET/POST/DELETE com JSON e status HTTP (200, 201, 400, 401, 404, 409)
// - Área do restaurante ........... login do dono, planta do salão e tempo de espera ficam em salao.js
// - Controle de concorrência ....... POST /reservas roda dentro de uma TRANSAÇÃO do banco (BEGIN IMMEDIATE):
//                                    verificar e gravar são atômicos mesmo com várias cópias do servidor (Aula 3)
// - Idempotência ................... o cabeçalho Idempotency-Key deixa o app repetir (retry) o POST
//                                    sem criar reserva duplicada (Aula 4)
// - Segurança ...................... chave de API no cabeçalho X-API-Key (comparação em tempo constante)
// - Segurança do Firebase .......... o token do login Google (Authorization: Bearer) é conferido aqui
//                                    (firebaseToken.js); a reserva fica no nome do uid verdadeiro
// - Transparência de replicação .... várias cópias deste servidor compartilham o mesmo banco; o cabeçalho
//                                    X-Instancia só existe para a demonstração mostrar quem respondeu
const express = require('express');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { DatabaseSync } = require('node:sqlite');
const restaurantes = require('./restaurantes.json');
const { verificarTokenFirebase, TokenInvalido, ChavesIndisponiveis } = require('./firebaseToken');
const { criarTabelasDoSalao, semearSalao, registrarRotasDoSalao } = require('./salao');

const HORARIOS = ['12:00', '13:00', '19:00', '20:00', '21:00'];
const DATA_ISO = /^\d{4}-\d{2}-\d{2}$/;

// dbPath: arquivo SQLite compartilhado entre as instâncias (':memory:' = só para testes)
// mesasPorTipo: quantas mesas de cada tipo o restaurante tem no mesmo dia/horário
// apiKey: se informada, todas as rotas (menos /saude) exigem o cabeçalho X-API-Key
// instancia: nome desta cópia (aparece no cabeçalho X-Instancia e nos logs)
// firebase: { projetoId, chavesPublicas } para conferir o token do login Google (null = token sempre recusado)
// exigirLoginGoogle: true = reservas só com token do Firebase (contas locais de e-mail/senha recebem 401)
function criarApp({
  dbPath = ':memory:',
  mesasPorTipo = 1,
  apiKey = null,
  instancia = 'api',
  log = false,
  firebase = null,
  exigirLoginGoogle = false,
} = {}) {
  const db = abrirBanco(dbPath);
  const sql = {
    porChaveIdem: db.prepare('SELECT * FROM reservas WHERE idempotency_key = ?'),
    ocupadas: db.prepare(
      'SELECT COUNT(*) AS n FROM reservas WHERE restaurante_id = ? AND data = ? AND horario = ? AND mesa = ?'
    ),
    // Mesa escolhida na planta do salão: cada mesa só pode ter UMA reserva por dia/horário
    mesaOcupada: db.prepare(
      'SELECT COUNT(*) AS n FROM reservas WHERE restaurante_id = ? AND data = ? AND horario = ? AND mesa_id = ?'
    ),
    mesaDoSalao: db.prepare('SELECT * FROM mesas WHERE id = ? AND restaurante_id = ?'),
    inserir: db.prepare(
      `INSERT INTO reservas (restaurante_id, restaurante_nome, usuario, data, dia, horario, mesa, pessoas,
                             idempotency_key, conta_google, mesa_id, cliente_nome, cliente_email)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`
    ),
    porId: db.prepare('SELECT * FROM reservas WHERE id = ?'),
    doUsuario: db.prepare('SELECT * FROM reservas WHERE usuario = ? ORDER BY id'),
    apagar: db.prepare('DELETE FROM reservas WHERE id = ?'),
    total: db.prepare('SELECT COUNT(*) AS n FROM reservas'),
  };

  const app = express();
  app.disable('x-powered-by');
  app.use((_req, res, next) => {
    res.set('X-Instancia', instancia);
    next();
  });
  if (log) {
    app.use((req, res, next) => {
      res.on('finish', () => console.log(`[${instancia}] ${req.method} ${req.originalUrl} -> ${res.statusCode}`));
      next();
    });
  }
  app.use(express.json());

  // GET /saude — o balanceador e o app usam para saber se esta cópia está no ar (pública)
  app.get('/saude', (_req, res) => res.json({ status: 'ok', instancia, reservas: sql.total.get().n }));

  // Daqui para baixo tudo exige a chave de API
  app.use((req, res, next) => {
    if (!apiKey || chaveValida(req.get('X-API-Key'), apiKey)) return next();
    res.status(401).json({ erro: 'Chave de API ausente ou inválida.' });
  });

  // ÁREA DO RESTAURANTE: planta do salão (cliente) e painel do dono (salao.js)
  registrarRotasDoSalao(app, { db, restaurantes });

  // Quem está pedindo? Com "Authorization: Bearer <token>" o token do Firebase é conferido (assinatura do Google,
  // projeto e validade). Token falso/vencido → 401. Sem token = "conta local" (login por e-mail e senha do app).
  app.use((req, res, next) => {
    const cabecalho = req.get('Authorization');
    if (!cabecalho) {
      req.conta = null;
      return next();
    }
    const token = /^Bearer (.+)$/.exec(cabecalho)?.[1];
    verificarTokenFirebase(token, firebase || {})
      .then(({ uid, email }) => {
        req.conta = { usuario: `google:${uid}`, email };
        next();
      })
      .catch((e) => {
        if (e instanceof TokenInvalido) {
          if (log) console.log(`[${instancia}] token recusado: ${e.message}`);
          return res.status(401).json({ erro: 'Login do Google inválido ou vencido. Entre de novo.' });
        }
        if (e instanceof ChavesIndisponiveis) {
          return res.status(503).json({ erro: 'Não foi possível conferir o login agora. Tente de novo.' });
        }
        next(e);
      });
  });

  // Dono do pedido: o uid do token (conta Google) ou o e-mail informado (conta local).
  // Conta local não pode se passar por conta Google (usuário "google:..." sem token).
  function donoDoPedido(req, res, informado) {
    if (req.conta) return req.conta.usuario;
    if (exigirLoginGoogle) {
      res.status(401).json({ erro: 'Entre com o Google para reservar.' });
      return null;
    }
    const usuario = String(informado || '').trim().toLowerCase();
    if (!usuario) {
      res.status(400).json({ erro: 'Informe o usuário.' });
      return null;
    }
    if (usuario.startsWith('google:')) {
      res.status(403).json({ erro: 'Conta Google exige o token de login.' });
      return null;
    }
    return usuario;
  }

  // GET /restaurantes
  app.get('/restaurantes', (_req, res) => res.json(restaurantes));

  // GET /restaurantes/:id
  app.get('/restaurantes/:id', (req, res) => {
    const r = restaurantes.find((x) => x.id === req.params.id);
    if (!r) return res.status(404).json({ erro: 'Restaurante não encontrado.' });
    res.json(r);
  });

  // GET /reservas?usuario=email — reservas de uma pessoa (o app recarrega ao entrar)
  app.get('/reservas', (req, res) => {
    const usuario = donoDoPedido(req, res, req.query.usuario);
    if (!usuario) return;
    res.json(sql.doUsuario.all(usuario).map(publica));
  });

  // POST /reservas — cria a reserva ou responde 409 se a mesa já está ocupada
  app.post('/reservas', (req, res) => {
    const erro = validar(req.body);
    if (erro) return res.status(400).json({ erro });
    const usuario = donoDoPedido(req, res, req.body.usuario);
    if (!usuario) return;

    const dados = {
      ...normalizar(req.body),
      usuario,
      contaGoogle: Boolean(req.conta),
      clienteNome: typeof req.body.nome === 'string' ? req.body.nome.trim().slice(0, 60) : '',
      clienteEmail: req.conta ? req.conta.email || '' : usuario,
    };
    // Mesa da planta: precisa existir neste restaurante e caber as pessoas
    if (req.body.mesaId != null) {
      const mesa = sql.mesaDoSalao.get(req.body.mesaId, dados.restauranteId);
      if (!mesa) return res.status(400).json({ erro: 'Essa mesa não existe mais. Atualize a planta.' });
      if (dados.pessoas > mesa.lugares) {
        return res.status(400).json({ erro: `A ${mesa.nome} tem só ${mesa.lugares} lugares.` });
      }
      dados.mesaId = Number(mesa.id);
      dados.mesa = `${mesa.nome} (${mesa.lugares} lugares)`;
    }
    const resultado = reservarComTransacao(db, sql, dados, req.get('Idempotency-Key'), mesasPorTipo);
    if (resultado.tipo === 'conflito') {
      return res.status(409).json({
        erro: 'Essa mesa já está reservada nesse dia e horário. Escolha outra mesa ou horário.',
      });
    }
    // 201 = criada agora | 200 = pedido repetido (retry): devolve a que já existia, sem duplicar
    res.status(resultado.tipo === 'criada' ? 201 : 200).json(publica(resultado.reserva));
  });

  // DELETE /reservas/:id?usuario=email — cancela (libera a mesa)
  app.delete('/reservas/:id', (req, res) => {
    const usuario = donoDoPedido(req, res, req.query.usuario);
    if (!usuario) return;
    const reserva = sql.porId.get(Number(req.params.id));
    if (!reserva) return res.status(404).json({ erro: 'Reserva não encontrada.' });
    if (usuario !== reserva.usuario) {
      return res.status(403).json({ erro: 'Essa reserva é de outra pessoa.' });
    }
    sql.apagar.run(reserva.id);
    res.status(204).end();
  });

  // JSON inválido no corpo → 400 em vez de página de erro
  app.use((err, _req, res, _next) => {
    if (err.type === 'entity.parse.failed') return res.status(400).json({ erro: 'JSON inválido.' });
    console.error(`[${instancia}]`, err);
    res.status(500).json({ erro: 'Erro interno do servidor.' });
  });

  return app;
}

// --- Seção crítica -----------------------------------------------------------------------------
// BEGIN IMMEDIATE pega o "cadeado" de escrita do banco NA HORA. Se outra cópia do servidor (outro
// processo) estiver no meio da mesma operação, esta espera (busy_timeout). Assim "contar quantas
// reservas existem" e "inserir a nova" nunca se misturam com o pedido de outra pessoa.
function reservarComTransacao(db, sql, dados, chaveIdem, mesasPorTipo) {
  db.exec('BEGIN IMMEDIATE');
  try {
    // Retry do mesmo pedido: devolve a reserva que já foi criada, sem duplicar
    if (chaveIdem) {
      const existente = sql.porChaveIdem.get(chaveIdem);
      if (existente) {
        db.exec('COMMIT');
        return { tipo: 'repetida', reserva: existente };
      }
    }
    const { n } = dados.mesaId
      ? sql.mesaOcupada.get(dados.restauranteId, dados.data, dados.horario, dados.mesaId)
      : sql.ocupadas.get(dados.restauranteId, dados.data, dados.horario, dados.mesa);
    if (n >= (dados.mesaId ? 1 : mesasPorTipo)) {
      db.exec('ROLLBACK');
      return { tipo: 'conflito' };
    }
    const info = sql.inserir.run(
      dados.restauranteId, dados.restauranteNome, dados.usuario, dados.data, dados.dia,
      dados.horario, dados.mesa, dados.pessoas, chaveIdem || null, dados.contaGoogle ? 1 : 0,
      dados.mesaId || null, dados.clienteNome, dados.clienteEmail
    );
    const reserva = sql.porId.get(Number(info.lastInsertRowid));
    db.exec('COMMIT');
    return { tipo: 'criada', reserva };
  } catch (e) {
    try { db.exec('ROLLBACK'); } catch { /* já desfeito */ }
    throw e;
  }
}
// --- fim da seção crítica ----------------------------------------------------------------------

// Várias cópias abrindo o mesmo arquivo AO MESMO TEMPO podem receber "database is locked" (SQLITE_BUSY).
// Em vez de cair, a cópia espera um instante e tenta de novo (mesma ideia do retry do app).
function comNovaTentativa(fn, tentativas = 30) {
  for (let i = 1; ; i++) {
    try {
      return fn();
    } catch (e) {
      const ocupado = e && (e.errcode === 5 || e.errcode === 6);
      if (!ocupado || i >= tentativas) throw e;
      Atomics.wait(new Int32Array(new SharedArrayBuffer(4)), 0, 0, 100); // dorme 100 ms
    }
  }
}

function abrirBanco(dbPath) {
  if (dbPath !== ':memory:') fs.mkdirSync(path.dirname(dbPath), { recursive: true });
  const db = new DatabaseSync(dbPath);
  db.exec('PRAGMA busy_timeout = 5000'); // espera até 5 s pelo cadeado de outra cópia
  if (dbPath !== ':memory:') comNovaTentativa(() => db.exec('PRAGMA journal_mode = WAL'));
  comNovaTentativa(() =>
    db.exec(`
      CREATE TABLE IF NOT EXISTS reservas (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        restaurante_id TEXT NOT NULL,
        restaurante_nome TEXT NOT NULL,
        usuario TEXT NOT NULL,
        data TEXT NOT NULL,
        dia TEXT NOT NULL,
        horario TEXT NOT NULL,
        mesa TEXT NOT NULL,
        pessoas INTEGER NOT NULL,
        idempotency_key TEXT UNIQUE,
        conta_google INTEGER NOT NULL DEFAULT 0,
        mesa_id INTEGER,
        cliente_nome TEXT NOT NULL DEFAULT '',
        cliente_email TEXT NOT NULL DEFAULT ''
      );
      CREATE INDEX IF NOT EXISTS idx_reservas_mesa ON reservas (restaurante_id, data, horario, mesa);
      CREATE INDEX IF NOT EXISTS idx_reservas_usuario ON reservas (usuario);
    `)
  );
  // Numa transação só (as cópias que sobem juntas não se atropelam):
  // 1) banco criado por versão anterior ganha as colunas novas (2.1.0: conta_google; 2.2.0: mesa e cliente)
  // 2) área do restaurante: tabelas + conta de teste + planta padrão
  comNovaTentativa(() => {
    db.exec('BEGIN IMMEDIATE');
    try {
      const colunas = db.prepare('PRAGMA table_info(reservas)').all().map((c) => c.name);
      const novas = {
        conta_google: 'INTEGER NOT NULL DEFAULT 0',
        mesa_id: 'INTEGER',
        cliente_nome: "TEXT NOT NULL DEFAULT ''",
        cliente_email: "TEXT NOT NULL DEFAULT ''",
      };
      for (const [nome, tipo] of Object.entries(novas)) {
        if (!colunas.includes(nome)) db.exec(`ALTER TABLE reservas ADD COLUMN ${nome} ${tipo}`);
      }
      criarTabelasDoSalao(db);
      semearSalao(db, restaurantes);
      db.exec('COMMIT');
    } catch (e) {
      try { db.exec('ROLLBACK'); } catch { /* já desfeito */ }
      throw e;
    }
  });
  return db;
}

// Cria o arquivo e as tabelas uma única vez (o cluster chama isto ANTES de subir as cópias)
function prepararBanco(dbPath) {
  abrirBanco(dbPath).close();
}

// Comparação em tempo constante: não revela, pelo tempo de resposta, quantos caracteres estavam certos
function chaveValida(recebida, esperada) {
  if (typeof recebida !== 'string') return false;
  const a = crypto.createHash('sha256').update(recebida).digest();
  const b = crypto.createHash('sha256').update(esperada).digest();
  return crypto.timingSafeEqual(a, b);
}

function validar(b) {
  if (!b || typeof b !== 'object') return 'Corpo da requisição ausente.';
  if (!restaurantes.some((r) => r.id === b.restauranteId)) return 'Restaurante inexistente.';
  if (typeof b.data !== 'string' || !DATA_ISO.test(b.data)) return 'Data inválida (use AAAA-MM-DD).';
  if (!HORARIOS.includes(b.horario)) return 'Horário inválido.';
  if (typeof b.mesa !== 'string' || !b.mesa.trim()) return 'Informe a mesa.';
  if (!Number.isInteger(b.pessoas) || b.pessoas < 1) return 'Quantidade de pessoas inválida.';
  if (b.mesaId != null && !Number.isInteger(b.mesaId)) return 'Mesa inválida.';
  return null;
}

function normalizar(b) {
  const r = restaurantes.find((x) => x.id === b.restauranteId);
  return {
    restauranteId: r.id,
    restauranteNome: r.nome,
    data: b.data,
    dia: typeof b.dia === 'string' && b.dia.trim() ? b.dia.trim() : b.data,
    horario: b.horario,
    mesa: b.mesa.trim(),
    pessoas: b.pessoas,
  };
}

// O que o cliente enxerga (formato JSON do contrato; sem a chave de idempotência)
function publica(linha) {
  return {
    id: Number(linha.id),
    restauranteId: linha.restaurante_id,
    restauranteNome: linha.restaurante_nome,
    usuario: linha.usuario,
    data: linha.data,
    dia: linha.dia,
    horario: linha.horario,
    mesa: linha.mesa,
    pessoas: Number(linha.pessoas),
    contaGoogle: Boolean(linha.conta_google),
    mesaId: linha.mesa_id == null ? null : Number(linha.mesa_id),
  };
}

module.exports = { criarApp, prepararBanco, HORARIOS };
