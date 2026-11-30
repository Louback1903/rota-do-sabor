// Testes da área do restaurante (2.2.0): login do dono, planta do salão, reserva por mesa e tempo de espera
const test = require('node:test');
const assert = require('node:assert/strict');
const { criarApp } = require('../src/app');

const DONO = { email: 'dono.bargaco@rotadosabor.teste', senha: 'Bargaco@2026' };

async function comServidor(fn) {
  const servidor = criarApp().listen(0);
  const base = `http://127.0.0.1:${servidor.address().port}`;
  try {
    await fn(base);
  } finally {
    servidor.close();
  }
}

const json = (base, caminho, { metodo = 'GET', corpo, token } = {}) =>
  fetch(base + caminho, {
    method: metodo,
    headers: { 'Content-Type': 'application/json', ...(token ? { 'X-Dono-Token': token } : {}) },
    body: corpo === undefined ? undefined : JSON.stringify(corpo),
  });

async function entrar(base) {
  const res = await json(base, '/dono/login', { metodo: 'POST', corpo: DONO });
  assert.equal(res.status, 200);
  return (await res.json()).token;
}

const reservaNaMesa = (mesaId, extra = {}) => ({
  restauranteId: 'bargaco', usuario: 'ana@exemplo.com', nome: 'Ana', data: '2030-01-10', dia: 'Qui. 10/01',
  horario: '20:00', mesa: 'Mesa', pessoas: 2, mesaId, ...extra,
});

test('cada restaurante já começa com a planta padrão de 8 mesas', () =>
  comServidor(async (base) => {
    const { mesas } = await (await json(base, '/restaurantes/leite/mesas')).json();
    assert.equal(mesas.length, 8);
    assert.ok(mesas.every((m) => m.x >= 0 && m.x <= 1 && m.y >= 0 && m.y <= 1 && !m.reservada));
  }));

test('login do dono: senha certa → token; senha errada → 401', () =>
  comServidor(async (base) => {
    const ok = await (await json(base, '/dono/login', { metodo: 'POST', corpo: DONO })).json();
    assert.equal(ok.restauranteId, 'bargaco');
    assert.equal(ok.restauranteNome, 'Bargaço');
    assert.ok(ok.token.length > 30);
    const errada = await json(base, '/dono/login', { metodo: 'POST', corpo: { ...DONO, senha: 'errada' } });
    assert.equal(errada.status, 401);
    const semConta = await json(base, '/dono/login', { metodo: 'POST', corpo: { email: 'x@y.z', senha: 'a' } });
    assert.equal(semConta.status, 401);
  }));

test('painel do dono sem token ou com token falso → 401', () =>
  comServidor(async (base) => {
    assert.equal((await json(base, '/dono/painel')).status, 401);
    assert.equal((await json(base, '/dono/painel', { token: 'falso' })).status, 401);
  }));

test('reserva por mesa da planta: 201, mesma mesa → 409, mesa vizinha → 201', () =>
  comServidor(async (base) => {
    const { mesas } = await (await json(base, '/restaurantes/bargaco/mesas')).json();
    const [m1, m2] = mesas;
    const r1 = await json(base, '/reservas', { metodo: 'POST', corpo: reservaNaMesa(m1.id) });
    assert.equal(r1.status, 201);
    assert.equal((await r1.json()).mesa, 'Mesa 1 (2 lugares)');
    const r2 = await json(base, '/reservas', { metodo: 'POST', corpo: reservaNaMesa(m1.id, { usuario: 'bia@x.com' }) });
    assert.equal(r2.status, 409);
    assert.match((await r2.json()).erro, /mesa já está reservada/);
    const r3 = await json(base, '/reservas', { metodo: 'POST', corpo: reservaNaMesa(m2.id, { usuario: 'bia@x.com' }) });
    assert.equal(r3.status, 201);
    // A planta do cliente mostra as 2 mesas reservadas nesse horário (e livres em outro)
    const naHora = await (await json(base, '/restaurantes/bargaco/mesas?data=2030-01-10&horario=20:00')).json();
    assert.equal(naHora.mesas.filter((m) => m.reservada).length, 2);
    const outra = await (await json(base, '/restaurantes/bargaco/mesas?data=2030-01-10&horario=21:00')).json();
    assert.equal(outra.mesas.filter((m) => m.reservada).length, 0);
  }));

test('mesa pequena demais ou de outro restaurante → 400', () =>
  comServidor(async (base) => {
    const { mesas } = await (await json(base, '/restaurantes/bargaco/mesas')).json();
    const grande = await json(base, '/reservas', { metodo: 'POST', corpo: reservaNaMesa(mesas[0].id, { pessoas: 5 }) });
    assert.equal(grande.status, 400);
    const { mesas: doLeite } = await (await json(base, '/restaurantes/leite/mesas')).json();
    const alheia = await json(base, '/reservas', { metodo: 'POST', corpo: reservaNaMesa(doLeite[0].id) });
    assert.equal(alheia.status, 400);
  }));

test('painel mostra quem reservou e quantas mesas; só do próprio restaurante', () =>
  comServidor(async (base) => {
    const { mesas } = await (await json(base, '/restaurantes/bargaco/mesas')).json();
    await json(base, '/reservas', { metodo: 'POST', corpo: reservaNaMesa(mesas[0].id) });
    await json(base, '/reservas', { metodo: 'POST', corpo: reservaNaMesa(mesas[1].id) });
    await json(base, '/reservas', { metodo: 'POST', corpo: reservaNaMesa(null, { restauranteId: 'leite', mesa: 'Mesa para 2' }) });
    const token = await entrar(base);
    const painel = await (await json(base, '/dono/painel?data=2030-01-10', { token })).json();
    assert.equal(painel.reservas.length, 2);
    assert.ok(painel.reservas.every((r) => r.clienteNome === 'Ana' && r.clienteEmail === 'ana@exemplo.com'));
    // Reserva do Leite: o dono do Bargaço não consegue cancelar
    const doLeite = await (await json(base, '/reservas?usuario=ana@exemplo.com')).json();
    const idLeite = doLeite.find((r) => r.restauranteId === 'leite').id;
    assert.equal((await json(base, `/dono/reservas/${idLeite}`, { metodo: 'DELETE', token })).status, 403);
    assert.equal((await json(base, `/dono/reservas/${painel.reservas[0].id}`, { metodo: 'DELETE', token })).status, 204);
  }));

test('dono salva a planta: move, cria e remove mesas', () =>
  comServidor(async (base) => {
    const token = await entrar(base);
    const { mesas } = await (await json(base, '/dono/painel', { token })).json();
    const nova = [
      { ...mesas[0], x: 0.4, y: 0.4, nome: 'Varanda 1' },
      { id: null, nome: 'Mesa 9', lugares: 10, x: 0.5, y: 0.9 },
    ];
    const res = await json(base, '/dono/mesas', { metodo: 'PUT', corpo: { mesas: nova }, token });
    assert.equal(res.status, 200);
    const salvas = (await res.json()).mesas;
    assert.equal(salvas.length, 2);
    assert.equal(salvas[0].nome, 'Varanda 1');
    assert.equal(salvas[0].x, 0.4);
    assert.equal(salvas[1].lugares, 10);
    const invalida = await json(base, '/dono/mesas', { metodo: 'PUT', corpo: { mesas: [{ nome: '', lugares: 0, x: 2, y: 0 }] }, token });
    assert.equal(invalida.status, 400);
  }));

test('tempo de espera: mesa ocupada por 30 min aparece para o cliente; 0 libera', () =>
  comServidor(async (base) => {
    const token = await entrar(base);
    const { mesas } = await (await json(base, '/dono/painel', { token })).json();
    const ocupada = await json(base, `/dono/mesas/${mesas[2].id}`, { metodo: 'PATCH', corpo: { esperaMin: 30 }, token });
    assert.equal((await ocupada.json()).esperaMin, 30);
    const cliente = await (await json(base, '/restaurantes/bargaco/mesas')).json();
    assert.equal(cliente.mesas[2].esperaMin, 30);
    await json(base, `/dono/mesas/${mesas[2].id}`, { metodo: 'PATCH', corpo: { esperaMin: 0 }, token });
    assert.equal((await (await json(base, '/restaurantes/bargaco/mesas')).json()).mesas[2].esperaMin, 0);
    const invalido = await json(base, `/dono/mesas/${mesas[2].id}`, { metodo: 'PATCH', corpo: { esperaMin: -5 }, token });
    assert.equal(invalido.status, 400);
  }));

test('sair encerra a sessão do dono', () =>
  comServidor(async (base) => {
    const token = await entrar(base);
    assert.equal((await json(base, '/dono/sair', { metodo: 'POST', token })).status, 204);
    assert.equal((await json(base, '/dono/painel', { token })).status, 401);
  }));
