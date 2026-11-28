// Inicia UMA cópia da API: npm start  (porta 3000; mude com PORT)
// Para o conjunto completo (3 cópias + balanceador) use: npm run cluster
const path = require('node:path');
const { criarApp } = require('./app');
const { lerOuCriarChave } = require('./chave');
const { lerProjetoFirebase, criarBuscadorDeChaves } = require('./firebaseToken');

const porta = Number(process.env.PORT) || 3000;
const host = process.env.HOST || '0.0.0.0'; // 0.0.0.0 = aceita o emulador (10.0.2.2) e celulares na mesma rede
const instancia = process.env.INSTANCIA || 'api-unica';
const dbPath = process.env.DB_PATH || path.join(__dirname, '..', 'data', 'rota.db');
const mesasPorTipo = Number(process.env.MESAS_POR_TIPO) || 1;

// Firebase: projeto lido do app/google-services.json (ou FIREBASE_PROJECT_ID); chaves públicas baixadas do Google
const projetoId = lerProjetoFirebase();
const exigirLoginGoogle = process.env.EXIGIR_LOGIN_GOOGLE === '1';

criarApp({
  dbPath,
  mesasPorTipo,
  apiKey: lerOuCriarChave(),
  instancia,
  log: true,
  firebase: { projetoId, chavesPublicas: criarBuscadorDeChaves() },
  exigirLoginGoogle,
}).listen(porta, host, () => {
  console.log(
    `[${instancia}] no ar em http://${host === '0.0.0.0' ? 'localhost' : host}:${porta} (mesas por tipo: ${mesasPorTipo}, ` +
      `Firebase: ${projetoId || 'NÃO configurado'}${exigirLoginGoogle ? ', só login Google' : ''})`
  );
});
