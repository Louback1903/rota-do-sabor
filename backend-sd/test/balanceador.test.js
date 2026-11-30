const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const crypto = require('node:crypto');
const { criarApp } = require('../src/app');
const { criarBalanceador } = require('../src/balanceador');

// Sobe N cópias da API (cada uma com seu nome, todas no MESMO banco) e um balanceador na frente
async function comCluster(fn, { copias = 3, limitePorMinuto = 1000, confiarProxy = false } = {}) {
  const dbPath = path.join(os.tmpdir(), `rota-teste-${crypto.randomUUID()}.db`);
  const servidores = [];
  for (let i = 1; i <= copias; i++) {
    const s = criarApp({ instancia: `api-${i}`, dbPath }).listen(0, '127.0.0.1');
    await new Promise((r) => s.on('listening', r));
    servidores.push(s);
  }
  const alvos = servidores.map((s) => `http://127.0.0.1:${s.address().port}`);
  const bal = criarBalanceador({ alvos, limitePorMinuto, confiarProxy, intervaloSaudeMs: 100_000 });
  await new Promise((r) => bal.servidor.listen(0, '127.0.0.1', r));
  const base = `http://127.0.0.1:${bal.servidor.address().port}`;
  try {
    await fn({ base, servidores, bal });
  } finally {
    bal.servidor.close();
    bal.servidor.closeAllConnections();
    servidores.forEach((s) => { s.close(); s.closeAllConnections(); });
    for (const sufixo of ['', '-wal', '-shm']) {
      try { fs.rmSync(dbPath + sufixo, { force: true }); } catch { /* Windows: arquivo ainda aberto; fica na pasta temporária */ }
    }
  }
}

const quem = async (base) => (await fetch(`${base}/restaurantes`)).headers.get('X-Instancia');

test('ROUND-ROBIN: pedidos são repartidos igualmente entre as 3 cópias', () =>
  comCluster(async ({ base }) => {
    const respostas = [];
    for (let i = 0; i < 9; i++) respostas.push(await quem(base));
    const contagem = {};
    respostas.forEach((n) => (contagem[n] = (contagem[n] || 0) + 1));
    assert.deepEqual(contagem, { 'api-1': 3, 'api-2': 3, 'api-3': 3 });
  }));

test('o balanceador marca a resposta com X-Balanceador', () =>
  comCluster(async ({ base }) => {
    const res = await fetch(`${base}/restaurantes`);
    assert.equal(res.headers.get('X-Balanceador'), 'sim');
    assert.equal((await res.json()).length, 14);
  }));

test('FAILOVER: com uma cópia derrubada, nenhum pedido falha', () =>
  comCluster(async ({ base, servidores }) => {
    servidores[1].close();
    servidores[1].closeAllConnections();
    const respostas = [];
    for (let i = 0; i < 12; i++) {
      const res = await fetch(`${base}/restaurantes`);
      assert.equal(res.status, 200);
      respostas.push(res.headers.get('X-Instancia'));
    }
    assert.ok(!respostas.includes('api-2'));
    assert.ok(respostas.includes('api-1') && respostas.includes('api-3'));
  }));

test('FAILOVER de POST: reserva enviada com a cópia caída na vez é criada numa cópia viva', () =>
  comCluster(async ({ base, servidores }) => {
    servidores[0].close();
    servidores[0].closeAllConnections();
    const corpo = {
      restauranteId: 'bargaco', usuario: 'ana@exemplo.com', data: '2030-01-10',
      horario: '20:00', mesa: 'Mesa para 4 pessoas', pessoas: 4,
    };
    const res = await fetch(`${base}/reservas`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(corpo),
    });
    assert.equal(res.status, 201);
  }));

test('sem nenhuma cópia no ar o balanceador responde 503', () =>
  comCluster(async ({ base, servidores }) => {
    for (const s of servidores) { s.close(); s.closeAllConnections(); }
    const res = await fetch(`${base}/restaurantes`);
    assert.equal(res.status, 503);
    assert.match((await res.json()).erro, /Nenhuma cópia/);
  }));

test('VERIFICAÇÃO DE SAÚDE: cópia que volta ao ar reentra na fila', () =>
  comCluster(async ({ base, servidores, bal }) => {
    const porta = servidores[0].address().port;
    servidores[0].close();
    servidores[0].closeAllConnections();
    await quem(base); await quem(base); // descobre que api-1 caiu
    assert.equal(bal.estado().instancias[0].saudavel, false);
    // volta a ouvir na mesma porta e o balanceador verifica a saúde
    servidores[0] = criarApp({ instancia: 'api-1' }).listen(porta, '127.0.0.1'); // volta (banco novo, só interessa a saúde)
    await new Promise((r) => servidores[0].on('listening', r));
    bal.verificarSaude();
    await new Promise((r) => setTimeout(r, 300));
    assert.equal(bal.estado().instancias[0].saudavel, true);
  }));

test('THROTTLING: acima do limite por minuto responde 429', () =>
  comCluster(
    async ({ base }) => {
      const status = [];
      for (let i = 0; i < 7; i++) status.push((await fetch(`${base}/restaurantes`)).status);
      assert.deepEqual(status, [200, 200, 200, 200, 200, 429, 429]);
    },
    { limitePorMinuto: 5 }
  ));

test('THROTTLING atrás de proxy (nuvem): cada pessoa tem o próprio limite pelo X-Forwarded-For', () =>
  comCluster(
    async ({ base }) => {
      const pedir = (ip) => fetch(`${base}/restaurantes`, { headers: { 'X-Forwarded-For': `${ip}, 10.0.0.1` } });
      const ana = [];
      for (let i = 0; i < 3; i++) ana.push((await pedir('200.1.1.1')).status);
      assert.deepEqual(ana, [200, 200, 429]);
      assert.equal((await pedir('200.2.2.2')).status, 200);
    },
    { limitePorMinuto: 2, confiarProxy: true }
  ));

test('GET /balanceador/status lista as cópias e quantos pedidos cada uma atendeu', () =>
  comCluster(async ({ base }) => {
    for (let i = 0; i < 6; i++) await quem(base);
    const estado = await (await fetch(`${base}/balanceador/status`)).json();
    assert.equal(estado.instancias.length, 3);
    assert.deepEqual(estado.instancias.map((i) => i.atendidos), [2, 2, 2]);
  }));

test('CONSISTÊNCIA com várias cópias: 20 reservas simultâneas pelo balanceador → só 1 é criada', () =>
  comCluster(async ({ base }) => {
    const corpo = (i) => JSON.stringify({
      restauranteId: 'bargaco', usuario: `pessoa${i}@exemplo.com`, data: '2030-01-10',
      horario: '20:00', mesa: 'Mesa para 4 pessoas', pessoas: 4,
    });
    const respostas = await Promise.all(
      Array.from({ length: 20 }, (_, i) =>
        fetch(`${base}/reservas`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: corpo(i) })
      )
    );
    const status = respostas.map((r) => r.status);
    assert.equal(status.filter((s) => s === 201).length, 1);
    assert.equal(status.filter((s) => s === 409).length, 19);
  }));
