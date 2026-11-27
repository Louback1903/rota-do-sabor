const test = require('node:test');
const assert = require('node:assert/strict');
const { spawn } = require('node:child_process');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const crypto = require('node:crypto');

// Teste mais próximo da realidade: 2 PROCESSOS do Node de verdade (cópias da API) compartilhando um
// arquivo SQLite. Se a transação não funcionasse entre processos, mais de uma reserva passaria.
const esperar = (ms) => new Promise((r) => setTimeout(r, ms));

async function subirCopia(nome, porta, dbPath) {
  const filho = spawn(
    process.execPath,
    ['--disable-warning=ExperimentalWarning', path.join(__dirname, '..', 'src', 'server.js')],
    { env: { ...process.env, PORT: String(porta), HOST: '127.0.0.1', INSTANCIA: nome, DB_PATH: dbPath, API_KEY: 'chave-do-teste' }, stdio: 'ignore' }
  );
  for (let i = 0; i < 50; i++) {
    try {
      if ((await fetch(`http://127.0.0.1:${porta}/saude`)).ok) return filho;
    } catch { /* ainda subindo */ }
    await esperar(100);
  }
  filho.kill();
  throw new Error(`${nome} não subiu`);
}

test('CONCORRÊNCIA ENTRE PROCESSOS: 30 pedidos simultâneos em 2 cópias → só 1 reserva criada', async () => {
  const dbPath = path.join(os.tmpdir(), `rota-multi-${crypto.randomUUID()}.db`);
  const portaA = 38000 + Math.floor(Math.random() * 400);
  const portaB = portaA + 1;
  const a = await subirCopia('api-A', portaA, dbPath);
  const b = await subirCopia('api-B', portaB, dbPath);
  try {
    const pedido = (i) => ({
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'X-API-Key': 'chave-do-teste' },
      body: JSON.stringify({
        restauranteId: 'bargaco', usuario: `pessoa${i}@exemplo.com`, data: '2030-01-10',
        horario: '20:00', mesa: 'Mesa para 4 pessoas', pessoas: 4,
      }),
    });
    const respostas = await Promise.all(
      Array.from({ length: 30 }, (_, i) => fetch(`http://127.0.0.1:${i % 2 ? portaB : portaA}/reservas`, pedido(i)))
    );
    const status = respostas.map((r) => r.status);
    assert.equal(status.filter((s) => s === 201).length, 1, `status: ${status}`);
    assert.equal(status.filter((s) => s === 409).length, 29, `status: ${status}`);

    // Transparência de replicação: a reserva criada por uma cópia aparece nas duas
    const dono = `pessoa${status.indexOf(201)}@exemplo.com`;
    for (const porta of [portaA, portaB]) {
      const lista = await (
        await fetch(`http://127.0.0.1:${porta}/reservas?usuario=${dono}`, { headers: { 'X-API-Key': 'chave-do-teste' } })
      ).json();
      assert.equal(lista.length, 1);
    }
  } finally {
    a.kill();
    b.kill();
    await esperar(300);
    for (const sufixo of ['', '-wal', '-shm']) {
      try { fs.rmSync(dbPath + sufixo, { force: true }); } catch { /* Windows: arquivo ainda aberto; fica na pasta temporária */ }
    }
  }
});

test('PARTIDA SIMULTÂNEA: 4 cópias iniciando juntas num banco novo sobem sem "database is locked"', async () => {
  const dbPath = path.join(os.tmpdir(), `rota-partida-${crypto.randomUUID()}.db`);
  const base = 38500 + Math.floor(Math.random() * 400);
  const copias = await Promise.all([0, 1, 2, 3].map((i) => subirCopia(`api-${i}`, base + i, dbPath)));
  try {
    assert.equal(copias.length, 4);
  } finally {
    copias.forEach((c) => c.kill());
    await esperar(300);
    for (const sufixo of ['', '-wal', '-shm']) {
      try { fs.rmSync(dbPath + sufixo, { force: true }); } catch { /* Windows: arquivo ainda aberto */ }
    }
  }
});
