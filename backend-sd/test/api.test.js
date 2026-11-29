const test = require('node:test');
const assert = require('node:assert/strict');
const { criarApp } = require('../src/app');

// Sobe a API numa porta livre, roda o teste e desliga
async function comServidor(fn, opcoes) {
  const servidor = criarApp(opcoes).listen(0);
  const base = `http://127.0.0.1:${servidor.address().port}`;
  try {
    await fn(base);
  } finally {
    servidor.close();
  }
}

const reserva = (extra = {}) => ({
  restauranteId: 'bargaco',
  usuario: 'ana@exemplo.com',
  data: '2030-01-10',
  dia: 'Hoje 10/01',
  horario: '20:00',
  mesa: 'Mesa para 4 pessoas',
  pessoas: 4,
  ...extra,
});

const post = (base, corpo, cabecalhos = {}) =>
  fetch(`${base}/reservas`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...cabecalhos },
    body: JSON.stringify(corpo),
  });

test('GET /restaurantes devolve os 14 restaurantes', () =>
  comServidor(async (base) => {
    const res = await fetch(`${base}/restaurantes`);
    assert.equal(res.status, 200);
    assert.equal((await res.json()).length, 14);
  }));

test('GET /restaurantes/:id inexistente devolve 404', () =>
  comServidor(async (base) => {
    assert.equal((await fetch(`${base}/restaurantes/nao-existe`)).status, 404);
  }));

test('POST /reservas cria a reserva com 201', () =>
  comServidor(async (base) => {
    const res = await post(base, reserva());
    assert.equal(res.status, 201);
    const corpo = await res.json();
    assert.equal(corpo.id, 1);
    assert.equal(corpo.restauranteNome, 'Bargaço');
  }));

test('mesma mesa, dia e horário por outra pessoa devolve 409', () =>
  comServidor(async (base) => {
    assert.equal((await post(base, reserva())).status, 201);
    const res = await post(base, reserva({ usuario: 'bia@exemplo.com' }));
    assert.equal(res.status, 409);
    assert.match((await res.json()).erro, /já está reservada/);
  }));

test('horário ou mesa diferente não conflita', () =>
  comServidor(async (base) => {
    assert.equal((await post(base, reserva())).status, 201);
    assert.equal((await post(base, reserva({ horario: '21:00' }))).status, 201);
    assert.equal((await post(base, reserva({ mesa: 'Mesa para 2 pessoas', pessoas: 2 }))).status, 201);
    assert.equal((await post(base, reserva({ restauranteId: 'leite' }))).status, 201);
  }));

test('CONCORRÊNCIA: 20 pedidos simultâneos para a mesma mesa → só 1 é criado', () =>
  comServidor(async (base) => {
    const respostas = await Promise.all(
      Array.from({ length: 20 }, (_, i) => post(base, reserva({ usuario: `pessoa${i}@exemplo.com` })))
    );
    const status = respostas.map((r) => r.status);
    assert.equal(status.filter((s) => s === 201).length, 1);
    assert.equal(status.filter((s) => s === 409).length, 19);
  }));

test('mesasPorTipo=2 aceita duas reservas e recusa a terceira', () =>
  comServidor(
    async (base) => {
      assert.equal((await post(base, reserva({ usuario: 'a@x.com' }))).status, 201);
      assert.equal((await post(base, reserva({ usuario: 'b@x.com' }))).status, 201);
      assert.equal((await post(base, reserva({ usuario: 'c@x.com' }))).status, 409);
    },
    { mesasPorTipo: 2 }
  ));

test('IDEMPOTÊNCIA: repetir o POST com a mesma chave não duplica nem dá 409', () =>
  comServidor(async (base) => {
    const cab = { 'Idempotency-Key': 'abc-123' };
    const primeira = await post(base, reserva(), cab);
    const repetida = await post(base, reserva(), cab);
    assert.equal(primeira.status, 201);
    assert.equal(repetida.status, 200);
    assert.equal((await repetida.json()).id, (await primeira.json()).id);
    const lista = await (await fetch(`${base}/reservas?usuario=ana@exemplo.com`)).json();
    assert.equal(lista.length, 1);
  }));

test('dados inválidos devolvem 400', () =>
  comServidor(async (base) => {
    assert.equal((await post(base, reserva({ restauranteId: 'xxx' }))).status, 400);
    assert.equal((await post(base, reserva({ data: '10/01/2030' }))).status, 400);
    assert.equal((await post(base, reserva({ horario: '03:00' }))).status, 400);
    assert.equal((await post(base, reserva({ usuario: '' }))).status, 400);
    assert.equal((await post(base, reserva({ pessoas: 0 }))).status, 400);
    const ruim = await fetch(`${base}/reservas`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: '{quebrado',
    });
    assert.equal(ruim.status, 400);
  }));

test('GET /reservas lista só as da pessoa; exige o parâmetro usuario', () =>
  comServidor(async (base) => {
    await post(base, reserva());
    await post(base, reserva({ usuario: 'bia@exemplo.com', horario: '21:00' }));
    const ana = await (await fetch(`${base}/reservas?usuario=ANA@exemplo.com`)).json();
    assert.equal(ana.length, 1);
    assert.equal(ana[0].usuario, 'ana@exemplo.com');
    assert.equal((await fetch(`${base}/reservas`)).status, 400);
  }));

test('DELETE cancela, libera a mesa e protege reserva de outra pessoa', () =>
  comServidor(async (base) => {
    const criada = await (await post(base, reserva())).json();
    const alheio = await fetch(`${base}/reservas/${criada.id}?usuario=bia@exemplo.com`, { method: 'DELETE' });
    assert.equal(alheio.status, 403);
    const meu = await fetch(`${base}/reservas/${criada.id}?usuario=ana@exemplo.com`, { method: 'DELETE' });
    assert.equal(meu.status, 204);
    assert.equal((await fetch(`${base}/reservas/${criada.id}?usuario=ana@exemplo.com`, { method: 'DELETE' })).status, 404);
    // a mesa voltou a ficar livre
    assert.equal((await post(base, reserva({ usuario: 'bia@exemplo.com' }))).status, 201);
  }));

// ---- Segurança: chave de API ----

test('SEGURANÇA: sem chave ou com chave errada devolve 401; /saude continua pública', () =>
  comServidor(
    async (base) => {
      assert.equal((await fetch(`${base}/saude`)).status, 200);
      assert.equal((await fetch(`${base}/restaurantes`)).status, 401);
      assert.equal((await fetch(`${base}/restaurantes`, { headers: { 'X-API-Key': 'errada' } })).status, 401);
      assert.equal((await post(base, reserva())).status, 401);
      const ok = await fetch(`${base}/restaurantes`, { headers: { 'X-API-Key': 'segredo-123' } });
      assert.equal(ok.status, 200);
      const criada = await post(base, reserva(), { 'X-API-Key': 'segredo-123' });
      assert.equal(criada.status, 201);
    },
    { apiKey: 'segredo-123' }
  ));

test('toda resposta traz o nome da cópia que atendeu (X-Instancia)', () =>
  comServidor(
    async (base) => {
      const res = await fetch(`${base}/saude`);
      assert.equal(res.headers.get('X-Instancia'), 'api-teste');
      assert.equal((await res.json()).instancia, 'api-teste');
    },
    { instancia: 'api-teste' }
  ));

test('a resposta de uma reserva não vaza a chave de idempotência', () =>
  comServidor(async (base) => {
    const res = await post(base, reserva(), { 'Idempotency-Key': 'segredo-interno' });
    const corpo = await res.json();
    assert.equal(corpo.idempotencyKey, undefined);
    assert.equal(corpo.idempotency_key, undefined);
  }));
