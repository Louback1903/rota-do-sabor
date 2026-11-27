// SEGURANÇA DO FIREBASE: o servidor confere o token do login Google antes de aceitar a reserva.
// Os tokens daqui são fabricados no próprio teste com um par de chaves RSA de mentira, no mesmo formato
// do Firebase (JWT RS256). A chave pública "de teste" faz o papel das chaves que o Google publica.
const test = require('node:test');
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { criarApp } = require('../src/app');
const { criarBalanceador } = require('../src/balanceador');
const {
  verificarTokenFirebase,
  criarBuscadorDeChaves,
  TokenInvalido,
  ChavesIndisponiveis,
} = require('../src/firebaseToken');

const PROJETO = 'rota-do-sabor-f38e4';
const KID = 'chave-teste';
const google = crypto.generateKeyPairSync('rsa', { modulusLength: 2048 }); // faz o papel do Google
const impostor = crypto.generateKeyPairSync('rsa', { modulusLength: 2048 }); // quem tenta falsificar
const chavesDoGoogle = async () => ({ [KID]: google.publicKey.export({ type: 'spki', format: 'pem' }) });
const firebase = { projetoId: PROJETO, chavesPublicas: chavesDoGoogle };

const b64 = (obj) => Buffer.from(JSON.stringify(obj)).toString('base64url');

// Monta um ID token igual ao do Firebase (o padrão é um token válido da Ana)
function token({ dados = {}, chave = google.privateKey, kid = KID, alg = 'RS256' } = {}) {
  const agora = Math.floor(Date.now() / 1000);
  const cabecalho = b64({ alg, kid, typ: 'JWT' });
  const corpo = b64({
    iss: `https://securetoken.google.com/${PROJETO}`,
    aud: PROJETO,
    auth_time: agora - 10,
    iat: agora - 10,
    exp: agora + 3600,
    sub: 'uid-ana',
    email: 'ana@gmail.com',
    ...dados,
  });
  const assinatura = crypto.sign('RSA-SHA256', Buffer.from(`${cabecalho}.${corpo}`), chave).toString('base64url');
  return `${cabecalho}.${corpo}.${assinatura}`;
}

async function comServidor(fn, opcoes = {}) {
  const servidor = criarApp({ firebase, ...opcoes }).listen(0);
  const base = `http://127.0.0.1:${servidor.address().port}`;
  try {
    await fn(base);
  } finally {
    servidor.close();
  }
}

const reserva = (extra = {}) => ({
  restauranteId: 'bargaco',
  data: '2030-01-10',
  dia: 'Qui. 10/01',
  horario: '20:00',
  mesa: 'Mesa para 4 pessoas',
  pessoas: 4,
  ...extra,
});

const pedir = (base, caminho, { metodo = 'GET', corpo, tk } = {}) =>
  fetch(`${base}${caminho}`, {
    method: metodo,
    headers: {
      'Content-Type': 'application/json',
      ...(tk ? { Authorization: `Bearer ${tk}` } : {}),
    },
    body: corpo ? JSON.stringify(corpo) : undefined,
  });

test('FIREBASE: token verdadeiro → reserva criada no nome do uid do token (não no nome que o app mandou)', () =>
  comServidor(async (base) => {
    const res = await pedir(base, '/reservas', {
      metodo: 'POST',
      tk: token(),
      corpo: reserva({ usuario: 'bia@gmail.com' }), // tentativa de reservar no nome de outra pessoa
    });
    assert.equal(res.status, 201);
    const r = await res.json();
    assert.equal(r.usuario, 'google:uid-ana');
    assert.equal(r.contaGoogle, true);
  }));

test('FIREBASE: token assinado por outra chave (falsificado) → 401', () =>
  comServidor(async (base) => {
    const res = await pedir(base, '/reservas', { metodo: 'POST', tk: token({ chave: impostor.privateKey }), corpo: reserva() });
    assert.equal(res.status, 401);
    assert.match((await res.json()).erro, /Login do Google inválido/);
  }));

test('FIREBASE: dados do token alterados depois de assinado → 401', () =>
  comServidor(async (base) => {
    const [h, , s] = token().split('.');
    const adulterado = `${h}.${b64({ sub: 'uid-bia', aud: PROJETO, iss: `https://securetoken.google.com/${PROJETO}` })}.${s}`;
    assert.equal((await pedir(base, '/reservas', { tk: adulterado })).status, 401);
  }));

test('FIREBASE: token vencido, de outro projeto, sem assinatura ou mal formado → 401', () =>
  comServidor(async (base) => {
    const agora = Math.floor(Date.now() / 1000);
    const ruins = [
      token({ dados: { exp: agora - 3600 } }),
      token({ dados: { aud: 'outro-projeto', iss: 'https://securetoken.google.com/outro-projeto' } }),
      token({ dados: { iat: agora + 3600 } }),
      token({ dados: { sub: '' } }),
      token({ kid: 'chave-que-nao-existe' }),
      `${b64({ alg: 'none', kid: KID })}.${b64({ sub: 'uid-ana' })}.`,
      'isso-nao-e-um-token',
    ];
    for (const tk of ruins) assert.equal((await pedir(base, '/reservas', { tk })).status, 401, tk.slice(0, 30));
  }));

test('FIREBASE: servidor sem projeto Firebase configurado recusa qualquer token (401)', () =>
  comServidor(async (base) => {
    assert.equal((await pedir(base, '/reservas', { tk: token() })).status, 401);
  }, { firebase: null }));

test('FIREBASE: conta local (sem token) não consegue se passar por conta Google', () =>
  comServidor(async (base) => {
    const criada = await (await pedir(base, '/reservas', { metodo: 'POST', tk: token(), corpo: reserva() })).json();
    // ler, cancelar e reservar usando o nome "google:uid-ana" sem o token → 403
    assert.equal((await pedir(base, '/reservas?usuario=google:uid-ana')).status, 403);
    assert.equal((await pedir(base, `/reservas/${criada.id}?usuario=google:uid-ana`, { metodo: 'DELETE' })).status, 403);
    const res = await pedir(base, '/reservas', { metodo: 'POST', corpo: reserva({ usuario: 'google:uid-ana', horario: '21:00' }) });
    assert.equal(res.status, 403);
  }));

test('FIREBASE: cada conta Google só vê e cancela as próprias reservas', () =>
  comServidor(async (base) => {
    const daAna = await (await pedir(base, '/reservas', { metodo: 'POST', tk: token(), corpo: reserva() })).json();
    const tkBia = token({ dados: { sub: 'uid-bia', email: 'bia@gmail.com' } });
    await pedir(base, '/reservas', { metodo: 'POST', tk: tkBia, corpo: reserva({ horario: '21:00' }) });

    const lista = await (await pedir(base, '/reservas', { tk: tkBia })).json();
    assert.deepEqual(lista.map((r) => r.horario), ['21:00']);
    assert.equal((await pedir(base, `/reservas/${daAna.id}`, { metodo: 'DELETE', tk: tkBia })).status, 403);
    assert.equal((await pedir(base, `/reservas/${daAna.id}`, { metodo: 'DELETE', tk: token() })).status, 204);
  }));

test('FIREBASE: a conta Google também disputa a mesa com as outras (409 continua valendo)', () =>
  comServidor(async (base) => {
    assert.equal((await pedir(base, '/reservas', { metodo: 'POST', tk: token(), corpo: reserva() })).status, 201);
    const local = await pedir(base, '/reservas', { metodo: 'POST', corpo: reserva({ usuario: 'carla@exemplo.com' }) });
    assert.equal(local.status, 409);
  }));

test('EXIGIR_LOGIN_GOOGLE: sem token → 401; com token → 201', () =>
  comServidor(async (base) => {
    const semToken = await pedir(base, '/reservas', { metodo: 'POST', corpo: reserva({ usuario: 'ana@exemplo.com' }) });
    assert.equal(semToken.status, 401);
    assert.match((await semToken.json()).erro, /Entre com o Google/);
    assert.equal((await pedir(base, '/reservas', { metodo: 'POST', tk: token(), corpo: reserva() })).status, 201);
    // restaurantes continuam abertos para quem tem a chave do app
    assert.equal((await pedir(base, '/restaurantes')).status, 200);
  }, { exigirLoginGoogle: true }));

test('FIREBASE: sem acesso às chaves do Google → 503 (falha temporária, o app tenta de novo)', () =>
  comServidor(async (base) => {
    assert.equal((await pedir(base, '/reservas', { tk: token() })).status, 503);
  }, { firebase: { projetoId: PROJETO, chavesPublicas: async () => { throw new ChavesIndisponiveis('sem internet'); } } }));

test('chaves públicas do Google: baixadas uma vez e guardadas pelo tempo do Cache-Control', async () => {
  let chamadas = 0;
  let agora = 0;
  const buscar = async () => {
    chamadas++;
    return new Response(JSON.stringify({ k: 'pem' }), { headers: { 'cache-control': 'public, max-age=100' } });
  };
  const chaves = criarBuscadorDeChaves({ buscar, agora: () => agora });
  assert.deepEqual(await chaves(), { k: 'pem' });
  await chaves();
  assert.equal(chamadas, 1); // veio do cache
  agora = 101_000;
  await chaves();
  assert.equal(chamadas, 2); // cache venceu → baixou de novo

  const semRede = criarBuscadorDeChaves({ buscar: async () => { throw new Error('offline'); } });
  await assert.rejects(semRede(), ChavesIndisponiveis);
});

test('verificarTokenFirebase devolve uid e e-mail do token verdadeiro', async () => {
  assert.deepEqual(await verificarTokenFirebase(token(), firebase), { uid: 'uid-ana', email: 'ana@gmail.com' });
  await assert.rejects(verificarTokenFirebase(token({ alg: 'HS256' }), firebase), TokenInvalido);
});

test('BALANCEADOR + FIREBASE: o token passa pelo balanceador e qualquer cópia confere', async () => {
  const dbPath = path.join(os.tmpdir(), `rota-teste-${crypto.randomUUID()}.db`);
  const copias = [];
  for (let i = 1; i <= 2; i++) {
    const s = criarApp({ instancia: `api-${i}`, dbPath, firebase }).listen(0, '127.0.0.1');
    await new Promise((r) => s.on('listening', r));
    copias.push(s);
  }
  const bal = criarBalanceador({ alvos: copias.map((s) => `http://127.0.0.1:${s.address().port}`), intervaloSaudeMs: 100_000 });
  await new Promise((r) => bal.servidor.listen(0, '127.0.0.1', r));
  const base = `http://127.0.0.1:${bal.servidor.address().port}`;
  try {
    const instancias = new Set();
    for (const horario of ['19:00', '20:00']) {
      const res = await pedir(base, '/reservas', { metodo: 'POST', tk: token(), corpo: reserva({ horario }) });
      assert.equal(res.status, 201);
      instancias.add(res.headers.get('X-Instancia'));
    }
    assert.deepEqual([...instancias].sort(), ['api-1', 'api-2']);
    const falso = await pedir(base, '/reservas', { tk: token({ chave: impostor.privateKey }) });
    assert.equal(falso.status, 401);
  } finally {
    bal.servidor.close();
    bal.servidor.closeAllConnections();
    copias.forEach((s) => { s.close(); s.closeAllConnections(); });
    for (const sufixo of ['', '-wal', '-shm']) {
      try { fs.rmSync(dbPath + sufixo, { force: true }); } catch { /* Windows: arquivo ainda aberto */ }
    }
  }
});
