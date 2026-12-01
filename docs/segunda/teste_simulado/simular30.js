// Teste simulado: 30 perfis de cliente + 3 restaurantes contra o cluster real (balanceador :3000)
const fs = require('fs');
const os = require('os');
const path = require('path');
const BASE = 'http://127.0.0.1:3000';
// chave do app: backend-sd/.chave na raiz do repositório (fora do Git)
const CHAVE = fs.readFileSync(path.join(__dirname, '..', '..', '..', 'backend-sd', '.chave'), 'utf8').trim();
// arquivo lido pelo terminal do cluster para os comandos "derrubar N" / "subir N" (variável CMDS ou pasta temporária)
const CMDS = process.env.CMDS || path.join(os.tmpdir(), 'n2', 'cmds.txt');
const esperar = (ms) => new Promise((r) => setTimeout(r, ms));

const nomes = ['Ana Souza', 'Bruno Lima', 'Carla Melo', 'Diego Rocha', 'Elisa Costa', 'Fábio Nunes', 'Gabriela Reis',
  'Heitor Alves', 'Isabela Dias', 'João Pedro Silva', 'Karina Torres', 'Lucas Barros', 'Marina Freitas', 'Nicolas Pinto',
  'Olívia Ramos', 'Paulo Cardoso', 'Quésia Monteiro', 'Rafael Gomes', 'Sabrina Lopes', 'Tiago Moura', 'Úrsula Prado',
  'Vinícius Araújo', 'Wanessa Farias', 'Xavier Brito', 'Yasmin Cunha', 'Zeca Batista', 'Amanda Vieira', 'Bianca Leal',
  'Caio Teixeira', 'Daniela Ribeiro'];
const perfis = nomes.map((nome, i) => ({
  nome, email: `perfil${String(i + 1).padStart(2, '0')}@teste.rotadosabor`,
}));

const reg = { req: 0, status: {}, instancias: {}, achados: [], ok: [], falhas: [] };
async function chamar(metodo, caminho, corpo, extra = {}) {
  reg.req++;
  const r = await fetch(BASE + caminho, {
    method: metodo,
    headers: { 'X-API-Key': CHAVE, 'Content-Type': 'application/json', ...extra },
    body: corpo ? JSON.stringify(corpo) : undefined,
  });
  const inst = r.headers.get('x-instancia') || '?';
  reg.status[r.status] = (reg.status[r.status] || 0) + 1;
  reg.instancias[inst] = (reg.instancias[inst] || 0) + 1;
  let json = null;
  try { json = await r.json(); } catch { /* 204 */ }
  return { s: r.status, j: json, inst };
}
function conferir(cond, texto) { (cond ? reg.ok : reg.falhas).push(texto); }

const RESTS = ['bargaco', 'leite', 'kojima'];
const DATAS = [['2026-12-02', 'Qua. 02/12'], ['2026-12-03', 'Qui. 03/12']];
const criadas = []; // {id, usuario, rest}

async function main() {
  // 1) cada perfil abre a lista e a planta de um restaurante, e reserva uma mesa livre
  for (const [i, p] of perfis.entries()) {
    const rest = RESTS[i % 3];
    const [data, dia] = DATAS[i % 2];
    const horario = ['19:00', '20:00', '21:00', '12:00', '13:00'][Math.floor(i / 6) % 5];
    const lista = await chamar('GET', '/restaurantes');
    conferir(lista.s === 200 && lista.j.length === 14, `${p.nome}: lista com 14 restaurantes`);
    const planta = await chamar('GET', `/restaurantes/${rest}/mesas?data=${data}&horario=${encodeURIComponent(horario)}`);
    const livres = planta.j.mesas.filter((m) => !m.reservada);
    const pessoas = 1 + (i % 4);
    const mesa = livres.find((m) => m.lugares >= pessoas);
    if (!mesa) { reg.achados.push(`${p.nome}: nenhuma mesa livre para ${pessoas} em ${rest} ${data} ${horario}`); continue; }
    if (i === 12) { await fs.promises.appendFile(CMDS, 'derrubar 2\n'); await esperar(2500); }
    const r = await chamar('POST', '/reservas', {
      restauranteId: rest, data, dia, horario, mesa: mesa.nome, mesaId: mesa.id, pessoas, usuario: p.email, nome: p.nome,
    }, { 'Idempotency-Key': `sim-${i}` });
    conferir(r.s === 201, `${p.nome}: reserva ${mesa.nome} em ${rest} (${data} ${horario}, ${pessoas} pessoas) → ${r.s} via ${r.inst}`);
    if (r.s === 201) criadas.push({ id: r.j.id, usuario: p.email, rest, mesaId: mesa.id, data, horario, nome: p.nome });
    if (i === 18) { await fs.promises.appendFile(CMDS, 'subir 2\n'); await esperar(2500); }
    await esperar(120);
  }

  // 2) comportamentos de borda
  const a = criadas[0];
  const repetida = await chamar('POST', '/reservas', {
    restauranteId: a.rest, data: a.data, dia: a.data, horario: a.horario, mesa: 'x', mesaId: a.mesaId, pessoas: 2,
    usuario: perfis[1].email,
  });
  conferir(repetida.s === 409, `Outro perfil tenta a mesma mesa/dia/horário → ${repetida.s} (esperado 409)`);

  const idem = await chamar('POST', '/reservas', {
    restauranteId: a.rest, data: a.data, dia: a.data, horario: a.horario, mesa: 'x', mesaId: a.mesaId, pessoas: 1,
    usuario: a.usuario,
  }, { 'Idempotency-Key': 'sim-0' });
  conferir(idem.s === 200 && idem.j.id === a.id, `Mesmo pedido repetido (idempotência) → ${idem.s}, mesma reserva`);

  const grande = await chamar('GET', `/restaurantes/bargaco/mesas?data=2026-12-04&horario=20%3A00`);
  const pequena = grande.j.mesas.find((m) => m.lugares === 2);
  const lotada = await chamar('POST', '/reservas', {
    restauranteId: 'bargaco', data: '2026-12-04', dia: 'Sex. 04/12', horario: '20:00', mesa: pequena.nome,
    mesaId: pequena.id, pessoas: 6, usuario: perfis[2].email,
  });
  conferir(lotada.s === 400, `6 pessoas numa mesa de 2 lugares → ${lotada.s} (esperado 400)`);

  const outro = await chamar('DELETE', `/reservas/${criadas[3].id}?usuario=${encodeURIComponent(perfis[5].email)}`);
  conferir(outro.s === 403, `Perfil tenta cancelar reserva de outra pessoa → ${outro.s} (esperado 403)`);

  // corrida: 10 perfis tocam "Confirmar" na MESMA mesa ao mesmo tempo
  const alvo = grande.j.mesas.find((m) => m.lugares >= 4);
  const corrida = await Promise.all(perfis.slice(10, 20).map((p) => chamar('POST', '/reservas', {
    restauranteId: 'bargaco', data: '2026-12-04', dia: 'Sex. 04/12', horario: '20:00', mesa: alvo.nome, mesaId: alvo.id,
    pessoas: 2, usuario: p.email, nome: p.nome,
  })));
  const vencedores = corrida.filter((r) => r.s === 201);
  conferir(vencedores.length === 1 && corrida.filter((r) => r.s === 409).length === 9,
    `10 perfis ao mesmo tempo na mesma mesa → ${vencedores.length}×201 e ${corrida.filter((r) => r.s === 409).length}×409, atendidos por ${[...new Set(corrida.map((r) => r.inst))].join(', ')}`);
  if (vencedores[0]) criadas.push({ id: vencedores[0].j.id, usuario: vencedores[0].j.usuario, rest: 'bargaco' });

  const minhas = await chamar('GET', `/reservas?usuario=${encodeURIComponent(perfis[0].email)}`);
  conferir(minhas.s === 200 && minhas.j.every((r) => r.usuario === perfis[0].email),
    `"Minhas reservas" só traz as do próprio perfil (${minhas.j.length})`);

  // 3) restaurantes
  const contas = [['dono.bargaco@rotadosabor.teste', 'Bargaco@2026', 'bargaco'],
    ['dono.leite@rotadosabor.teste', 'Leite@2026', 'leite'], ['dono.kojima@rotadosabor.teste', 'Kojima@2026', 'kojima']];
  const senhaErrada = await chamar('POST', '/dono/login', { email: contas[1][0], senha: 'errada123' });
  conferir(senhaErrada.s === 401, `Restaurante com senha errada → ${senhaErrada.s} (esperado 401)`);
  const tokens = {};
  for (const [email, senha, id] of contas) {
    const l = await chamar('POST', '/dono/login', { email, senha });
    conferir(l.s === 200 && l.j.restauranteId === id, `Login ${l.j && l.j.restauranteNome} → ${l.s} via ${l.inst}`);
    tokens[id] = l.j.token;
    const vistas = new Set();
    let total = 0; let alheias = 0;
    for (const [data] of DATAS) {
      const p = await chamar('GET', `/dono/painel?data=${data}`, null, { 'X-Dono-Token': l.j.token });
      vistas.add(p.inst);
      total += p.j.reservas.length;
      alheias += p.j.reservas.filter((r) => !criadas.some((c) => c.id === r.id && c.rest === id)).length;
    }
    const esperado = criadas.filter((c) => c.rest === id && DATAS.some(([d]) => d === c.data)).length;
    conferir(total === esperado && alheias === 0,
      `Painel ${id}: ${total} reservas nos 2 dias (esperado ${esperado}), nenhuma de outro restaurante; sessão aceita por ${[...vistas].join(', ')}`);
  }
  const alheia = criadas.find((c) => c.rest === 'leite');
  const cruzado = await chamar('DELETE', `/dono/reservas/${alheia.id}`, null, { 'X-Dono-Token': tokens.bargaco });
  conferir(cruzado.s === 403, `Bargaço tenta cancelar reserva do Leite → ${cruzado.s} (esperado 403)`);
  const semToken = await chamar('GET', '/dono/painel?data=2026-12-02');
  conferir(semToken.s === 401, `Painel sem login → ${semToken.s} (esperado 401)`);
  const mesasLeite = (await chamar('GET', '/restaurantes/leite/mesas')).j.mesas;
  const espera = await chamar('PATCH', `/dono/mesas/${mesasLeite[1].id}`, { esperaMin: 30 }, { 'X-Dono-Token': tokens.leite });
  const visto = (await chamar('GET', '/restaurantes/leite/mesas')).j.mesas.find((m) => m.id === mesasLeite[1].id);
  conferir(espera.s === 200 && visto.esperaMin >= 29, `Leite marca ${mesasLeite[1].nome} ocupada 30 min → cliente vê espera de ${visto.esperaMin} min`);
  await chamar('PATCH', `/dono/mesas/${mesasLeite[1].id}`, { esperaMin: 0 }, { 'X-Dono-Token': tokens.leite });
  const cancelada = await chamar('DELETE', `/dono/reservas/${alheia.id}`, null, { 'X-Dono-Token': tokens.leite });
  conferir(cancelada.s === 204, `Leite cancela a própria reserva (cliente não apareceu) → ${cancelada.s}`);
  criadas.splice(criadas.indexOf(alheia), 1);

  // 4) limpeza: cada perfil cancela o que reservou; restaurantes saem
  for (const c of criadas) {
    const d = await chamar('DELETE', `/reservas/${c.id}?usuario=${encodeURIComponent(c.usuario)}`);
    if (d.s !== 204) reg.falhas.push(`limpeza da reserva ${c.id} → ${d.s}`);
  }
  for (const t of Object.values(tokens)) await chamar('POST', '/dono/sair', {}, { 'X-Dono-Token': t });
  const saude = await chamar('GET', '/saude');

  console.log(JSON.stringify({ requisicoes: reg.req, status: reg.status, instancias: reg.instancias,
    aprovados: reg.ok.length, falhas: reg.falhas, achados: reg.achados, reservasNoFim: saude.j.reservas }, null, 1));
  fs.writeFileSync('C:/Users/thg-p/AppData/Local/Temp/n2/simulacao30.txt', reg.ok.join('\n') + '\n\nFALHAS:\n' + reg.falhas.join('\n'));
}
main().catch((e) => { console.error(e); process.exit(1); });
