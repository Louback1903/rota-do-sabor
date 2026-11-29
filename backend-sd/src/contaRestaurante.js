// Cadastra (ou troca a senha de) um restaurante selecionado:
//   npm run conta-restaurante -- <email> <senha> <id-do-restaurante>
// Ex.: npm run conta-restaurante -- dono@leite.com.br MinhaSenha123 leite
const path = require('node:path');
const { DatabaseSync } = require('node:sqlite');
const { prepararBanco } = require('./app');
const { cadastrarConta } = require('./salao');
const restaurantes = require('./restaurantes.json');

const [email, senha, restauranteId] = process.argv.slice(2);
if (!email || !email.includes('@') || !senha || senha.length < 8 || !restaurantes.some((r) => r.id === restauranteId)) {
  console.log('Uso: npm run conta-restaurante -- <email> <senha com 8+ caracteres> <id-do-restaurante>');
  console.log('Ids:', restaurantes.map((r) => r.id).join(', '));
  process.exit(1);
}
const dbPath = process.env.DB_PATH || path.join(__dirname, '..', 'data', 'rota.db');
prepararBanco(dbPath);
const db = new DatabaseSync(dbPath);
cadastrarConta(db, email, senha, restauranteId);
db.close();
console.log(`Conta do restaurante "${restauranteId}" pronta: ${email.trim().toLowerCase()}`);
