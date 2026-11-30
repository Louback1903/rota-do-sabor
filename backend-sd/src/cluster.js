// Sobe o CONJUNTO COMPLETO: npm run cluster
//   app (celular/emulador) → balanceador :3000 → api-1 :3001 | api-2 :3002 | api-3 :3003 → banco SQLite único
// As cópias escutam só em 127.0.0.1: de fora do PC só se chega pelo balanceador.
//
// Comandos para a demonstração (digite no terminal e Enter):
//   derrubar 2   desliga a cópia api-2        subir 2   liga de novo
//   status       mostra quem está no ar        sair      encerra tudo
const { fork } = require('node:child_process');
const path = require('node:path');
const readline = require('node:readline');
const { prepararBanco } = require('./app');
const { criarBalanceador } = require('./balanceador');
const { lerOuCriarChave } = require('./chave');

const porta = Number(process.env.PORT) || 3000;
const quantidade = Number(process.env.INSTANCIAS) || 3;
const dbPath = process.env.DB_PATH || path.join(__dirname, '..', 'data', 'rota.db');
const chave = lerOuCriarChave();
const filhos = new Map(); // número -> processo

// Banco criado UMA vez aqui, antes das cópias, para elas não disputarem a criação
prepararBanco(dbPath);

function subir(n) {
  if (filhos.has(n)) return console.log(`api-${n} já está no ar.`);
  const filho = fork(path.join(__dirname, 'server.js'), {
    env: {
      ...process.env,
      PORT: String(porta + n),
      HOST: '127.0.0.1',
      INSTANCIA: `api-${n}`,
      DB_PATH: dbPath,
      API_KEY: chave,
    },
    execArgv: ['--disable-warning=ExperimentalWarning'],
  });
  filhos.set(n, filho);
  filho.on('exit', () => filhos.delete(n));
}

function derrubar(n) {
  const filho = filhos.get(n);
  if (!filho) return console.log(`api-${n} não está no ar.`);
  filho.kill();
  console.log(`api-${n} derrubada.`);
}

for (let n = 1; n <= quantidade; n++) subir(n);

const alvos = Array.from({ length: quantidade }, (_, i) => `http://127.0.0.1:${porta + i + 1}`);
const { servidor, estado, verificarSaude } = criarBalanceador({
  alvos,
  limitePorMinuto: Number(process.env.LIMITE_POR_MINUTO) || 300,
  confiarProxy: process.env.CONFIAR_PROXY === '1',
  log: true,
});
servidor.listen(porta, '0.0.0.0', () => {
  console.log(`Balanceador no ar: http://localhost:${porta}  →  ${quantidade} cópias (portas ${porta + 1}-${porta + quantidade})`);
  console.log('Comandos: derrubar N | subir N | status | sair');
});

readline.createInterface({ input: process.stdin }).on('line', (linha) => {
  const [comando, numero] = linha.trim().split(/\s+/);
  const n = Number(numero);
  if (comando === 'derrubar' && n >= 1 && n <= quantidade) derrubar(n);
  else if (comando === 'subir' && n >= 1 && n <= quantidade) { subir(n); setTimeout(verificarSaude, 1500); }
  else if (comando === 'status') console.log(JSON.stringify(estado(), null, 2));
  else if (comando === 'sair') encerrar();
});

function encerrar() {
  for (const filho of filhos.values()) filho.kill();
  process.exit(0);
}
process.on('SIGINT', encerrar);
process.on('SIGTERM', encerrar);
