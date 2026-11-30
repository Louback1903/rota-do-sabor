// ÁREA DO RESTAURANTE (versão 2.2.0): login do dono, planta do salão, mesas e tempo de espera
//
// CONCEITOS DE SD NESTE ARQUIVO
// - Sessão no banco compartilhado ... o token do dono fica no SQLite único: qualquer cópia (api-1/2/3) confere
//                                     o login, então o balanceador pode mandar cada pedido para uma cópia diferente
// - Segurança ....................... senha guardada só como hash scrypt com sal; o token também é guardado como hash
// - Autorização ..................... o dono só vê e mexe nas reservas e mesas do PRÓPRIO restaurante (403)
// - Transação ....................... salvar a planta troca todas as mesas de uma vez (BEGIN IMMEDIATE)
const crypto = require('node:crypto');
const contasTeste = require('./contasTeste.json');

const HORAS_DE_SESSAO = 12;
const MAX_MESAS = 40;

// Planta padrão (x, y = centro da mesa, de 0 a 1). Topo = cozinha/balcão, baixo = entrada
const PLANTA_PADRAO = [
  ['Mesa 1', 2, 0.18, 0.26], ['Mesa 2', 2, 0.5, 0.26], ['Mesa 3', 2, 0.82, 0.26],
  ['Mesa 4', 4, 0.18, 0.5], ['Mesa 5', 4, 0.5, 0.5], ['Mesa 6', 4, 0.82, 0.5],
  ['Mesa 7', 6, 0.3, 0.75], ['Mesa 8', 8, 0.72, 0.75],
];

// Tabelas novas (chamado por abrirBanco em app.js)
function criarTabelasDoSalao(db) {
  db.exec(`
    CREATE TABLE IF NOT EXISTS contas_restaurante (
      email TEXT PRIMARY KEY,
      restaurante_id TEXT NOT NULL,
      sal TEXT NOT NULL,
      senha_hash TEXT NOT NULL
    );
    CREATE TABLE IF NOT EXISTS sessoes_restaurante (
      token_hash TEXT PRIMARY KEY,
      email TEXT NOT NULL,
      restaurante_id TEXT NOT NULL,
      expira INTEGER NOT NULL
    );
    CREATE TABLE IF NOT EXISTS mesas (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      restaurante_id TEXT NOT NULL,
      nome TEXT NOT NULL,
      lugares INTEGER NOT NULL,
      x REAL NOT NULL,
      y REAL NOT NULL,
      livre_em INTEGER NOT NULL DEFAULT 0
    );
    CREATE INDEX IF NOT EXISTS idx_mesas_restaurante ON mesas (restaurante_id);
    CREATE TABLE IF NOT EXISTS plantas (restaurante_id TEXT PRIMARY KEY);
  `);
}

// Dados iniciais: contas de teste e planta padrão para quem ainda não tem planta
function semearSalao(db, restaurantes) {
  const conta = db.prepare(
    'INSERT OR IGNORE INTO contas_restaurante (email, restaurante_id, sal, senha_hash) VALUES (?, ?, ?, ?)'
  );
  for (const c of contasTeste) conta.run(c.email, c.restauranteId, c.sal, c.senhaHash);

  const temPlanta = db.prepare('SELECT 1 FROM plantas WHERE restaurante_id = ?');
  const marcar = db.prepare('INSERT INTO plantas (restaurante_id) VALUES (?)');
  const mesa = db.prepare('INSERT INTO mesas (restaurante_id, nome, lugares, x, y) VALUES (?, ?, ?, ?, ?)');
  for (const r of restaurantes) {
    if (temPlanta.get(r.id)) continue;
    for (const [nome, lugares, x, y] of PLANTA_PADRAO) mesa.run(r.id, nome, lugares, x, y);
    marcar.run(r.id);
  }
}

// Cadastro de restaurante selecionado (feito pela equipe do Rota do Sabor: npm run conta-restaurante)
function cadastrarConta(db, email, senha, restauranteId) {
  const sal = crypto.randomBytes(16).toString('hex');
  db.prepare(
    `INSERT INTO contas_restaurante (email, restaurante_id, sal, senha_hash) VALUES (?, ?, ?, ?)
     ON CONFLICT(email) DO UPDATE SET restaurante_id = excluded.restaurante_id, sal = excluded.sal,
                                      senha_hash = excluded.senha_hash`
  ).run(email.trim().toLowerCase(), restauranteId, sal, hashSenha(senha, sal));
}

function hashSenha(senha, sal) {
  return crypto.scryptSync(String(senha), sal, 32).toString('hex');
}

const hashToken = (token) => crypto.createHash('sha256').update(token).digest('hex');

// Rotas do restaurante (montadas por app.js depois da checagem da chave de API)
function registrarRotasDoSalao(app, { db, restaurantes, agora = () => Date.now() }) {
  const sql = {
    conta: db.prepare('SELECT * FROM contas_restaurante WHERE email = ?'),
    criarSessao: db.prepare(
      'INSERT INTO sessoes_restaurante (token_hash, email, restaurante_id, expira) VALUES (?, ?, ?, ?)'
    ),
    sessao: db.prepare('SELECT * FROM sessoes_restaurante WHERE token_hash = ? AND expira > ?'),
    apagarSessao: db.prepare('DELETE FROM sessoes_restaurante WHERE token_hash = ?'),
    limparVencidas: db.prepare('DELETE FROM sessoes_restaurante WHERE expira <= ?'),
    mesas: db.prepare('SELECT * FROM mesas WHERE restaurante_id = ? ORDER BY id'),
    mesa: db.prepare('SELECT * FROM mesas WHERE id = ? AND restaurante_id = ?'),
    reservadasNoHorario: db.prepare(
      'SELECT mesa_id FROM reservas WHERE restaurante_id = ? AND data = ? AND horario = ? AND mesa_id IS NOT NULL'
    ),
    reservasDoDia: db.prepare(
      'SELECT * FROM reservas WHERE restaurante_id = ? AND data = ? ORDER BY horario, id'
    ),
    reserva: db.prepare('SELECT * FROM reservas WHERE id = ?'),
    apagarReserva: db.prepare('DELETE FROM reservas WHERE id = ?'),
    definirEspera: db.prepare('UPDATE mesas SET livre_em = ? WHERE id = ?'),
    atualizarMesa: db.prepare('UPDATE mesas SET nome = ?, lugares = ?, x = ?, y = ? WHERE id = ? AND restaurante_id = ?'),
    inserirMesa: db.prepare('INSERT INTO mesas (restaurante_id, nome, lugares, x, y) VALUES (?, ?, ?, ?, ?)'),
    apagarMesa: db.prepare('DELETE FROM mesas WHERE id = ?'),
    marcarPlanta: db.prepare('INSERT OR IGNORE INTO plantas (restaurante_id) VALUES (?)'),
  };
  const nomeDo = (id) => restaurantes.find((r) => r.id === id)?.nome || id;

  // Mesa como o app enxerga: esperaMin > 0 = ocupada agora, libera em ~N minutos
  const mesaPublica = (m, reservadas = new Set()) => ({
    id: Number(m.id),
    nome: m.nome,
    lugares: Number(m.lugares),
    x: m.x,
    y: m.y,
    reservada: reservadas.has(Number(m.id)),
    esperaMin: Math.max(0, Math.ceil((Number(m.livre_em) - agora()) / 60000)),
  });

  // GET /restaurantes/:id/mesas?data=AAAA-MM-DD&horario=20:00 — planta para o CLIENTE escolher a mesa
  // (só diz se a mesa está reservada; não mostra quem reservou)
  app.get('/restaurantes/:id/mesas', (req, res) => {
    if (!restaurantes.some((r) => r.id === req.params.id)) {
      return res.status(404).json({ erro: 'Restaurante não encontrado.' });
    }
    const { data, horario } = req.query;
    const reservadas = new Set(
      data && horario ? sql.reservadasNoHorario.all(req.params.id, data, horario).map((l) => Number(l.mesa_id)) : []
    );
    res.json({ mesas: sql.mesas.all(req.params.id).map((m) => mesaPublica(m, reservadas)) });
  });

  // POST /dono/login — e-mail e senha do restaurante → token da sessão (vale 12 h)
  app.post('/dono/login', (req, res) => {
    const email = String(req.body?.email || '').trim().toLowerCase();
    const senha = String(req.body?.senha || '');
    const conta = sql.conta.get(email);
    // Sem conta também calcula um hash: o tempo de resposta não revela quais e-mails existem
    const sal = conta?.sal || '00000000000000000000000000000000';
    const calculado = Buffer.from(hashSenha(senha, sal), 'hex');
    const esperado = Buffer.from(conta?.senha_hash || '0'.repeat(64), 'hex');
    if (!conta || !crypto.timingSafeEqual(calculado, esperado)) {
      return res.status(401).json({ erro: 'E-mail ou senha do restaurante incorretos.' });
    }
    sql.limparVencidas.run(agora());
    const token = crypto.randomBytes(32).toString('base64url');
    sql.criarSessao.run(hashToken(token), conta.email, conta.restaurante_id, agora() + HORAS_DE_SESSAO * 3600_000);
    res.json({ token, restauranteId: conta.restaurante_id, restauranteNome: nomeDo(conta.restaurante_id) });
  });

  // Daqui para baixo (/dono/...) exige o cabeçalho X-Dono-Token
  function exigirDono(req, res, next) {
    const token = req.get('X-Dono-Token');
    const sessao = token && sql.sessao.get(hashToken(token), agora());
    if (!sessao) return res.status(401).json({ erro: 'Sessão do restaurante expirada. Entre de novo.' });
    req.dono = { email: sessao.email, restauranteId: sessao.restaurante_id, tokenHash: sessao.token_hash };
    next();
  }

  // POST /dono/sair — encerra a sessão
  app.post('/dono/sair', exigirDono, (req, res) => {
    sql.apagarSessao.run(req.dono.tokenHash);
    res.status(204).end();
  });

  // GET /dono/painel?data=AAAA-MM-DD — reservas do dia (quem, quantas mesas, horário) + mesas do salão
  app.get('/dono/painel', exigirDono, (req, res) => {
    const id = req.dono.restauranteId;
    const data = String(req.query.data || '');
    res.json({
      restauranteId: id,
      restauranteNome: nomeDo(id),
      reservas: data ? sql.reservasDoDia.all(id, data).map(reservaDoPainel) : [],
      mesas: sql.mesas.all(id).map((m) => mesaPublica(m)),
    });
  });

  // PUT /dono/mesas — salva a planta inteira (mesas novas, movidas, renomeadas e removidas)
  app.put('/dono/mesas', exigirDono, (req, res) => {
    const lista = req.body?.mesas;
    const erro = validarPlanta(lista);
    if (erro) return res.status(400).json({ erro });
    const id = req.dono.restauranteId;
    db.exec('BEGIN IMMEDIATE');
    try {
      const atuais = new Set(sql.mesas.all(id).map((m) => Number(m.id)));
      const mantidas = new Set(lista.filter((m) => atuais.has(m.id)).map((m) => m.id));
      for (const antiga of atuais) if (!mantidas.has(antiga)) sql.apagarMesa.run(antiga);
      for (const m of lista) {
        const nome = m.nome.trim();
        if (mantidas.has(m.id)) sql.atualizarMesa.run(nome, m.lugares, m.x, m.y, m.id, id);
        else sql.inserirMesa.run(id, nome, m.lugares, m.x, m.y);
      }
      sql.marcarPlanta.run(id);
      db.exec('COMMIT');
    } catch (e) {
      try { db.exec('ROLLBACK'); } catch { /* já desfeito */ }
      throw e;
    }
    res.json({ mesas: sql.mesas.all(id).map((m) => mesaPublica(m)) });
  });

  // PATCH /dono/mesas/:id { esperaMin } — 0 = mesa livre; N = ocupada, libera em ~N minutos
  app.patch('/dono/mesas/:id', exigirDono, (req, res) => {
    const mesa = sql.mesa.get(Number(req.params.id), req.dono.restauranteId);
    if (!mesa) return res.status(404).json({ erro: 'Mesa não encontrada neste restaurante.' });
    const espera = req.body?.esperaMin;
    if (!Number.isInteger(espera) || espera < 0 || espera > 240) {
      return res.status(400).json({ erro: 'Tempo de espera inválido (0 a 240 minutos).' });
    }
    sql.definirEspera.run(espera === 0 ? 0 : agora() + espera * 60000, mesa.id);
    res.json(mesaPublica(sql.mesa.get(mesa.id, req.dono.restauranteId)));
  });

  // DELETE /dono/reservas/:id — o restaurante cancela uma reserva (ex.: cliente não apareceu)
  app.delete('/dono/reservas/:id', exigirDono, (req, res) => {
    const reserva = sql.reserva.get(Number(req.params.id));
    if (!reserva) return res.status(404).json({ erro: 'Reserva não encontrada.' });
    if (reserva.restaurante_id !== req.dono.restauranteId) {
      return res.status(403).json({ erro: 'Essa reserva é de outro restaurante.' });
    }
    sql.apagarReserva.run(reserva.id);
    res.status(204).end();
  });
}

// O que o dono enxerga de cada reserva: quem reservou (nome/e-mail), mesa, horário e pessoas
function reservaDoPainel(l) {
  return {
    id: Number(l.id),
    data: l.data,
    dia: l.dia,
    horario: l.horario,
    mesa: l.mesa,
    mesaId: l.mesa_id == null ? null : Number(l.mesa_id),
    pessoas: Number(l.pessoas),
    clienteNome: l.cliente_nome || '',
    clienteEmail: l.cliente_email || (String(l.usuario).startsWith('google:') ? '' : l.usuario),
  };
}

function validarPlanta(lista) {
  if (!Array.isArray(lista)) return 'Envie a lista de mesas.';
  if (lista.length > MAX_MESAS) return `No máximo ${MAX_MESAS} mesas.`;
  for (const m of lista) {
    if (!m || typeof m !== 'object') return 'Mesa inválida.';
    if (typeof m.nome !== 'string' || !m.nome.trim() || m.nome.length > 30) return 'Nome da mesa inválido.';
    if (!Number.isInteger(m.lugares) || m.lugares < 1 || m.lugares > 20) return 'Lugares de 1 a 20.';
    if (typeof m.x !== 'number' || typeof m.y !== 'number' || m.x < 0 || m.x > 1 || m.y < 0 || m.y > 1) {
      return 'Posição da mesa inválida.';
    }
  }
  return null;
}

module.exports = { criarTabelasDoSalao, semearSalao, registrarRotasDoSalao, cadastrarConta };
