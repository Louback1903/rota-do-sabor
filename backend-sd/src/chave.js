// CHAVE DE API — segredo compartilhado entre o app e o servidor
// Ordem: variável de ambiente API_KEY → arquivo backend-sd/.chave → cria uma chave aleatória nova.
// O arquivo .chave NÃO vai para o Git (.gitignore). O Gradle lê esse mesmo arquivo ao compilar o app
// (app/build.gradle.kts), então a chave nunca é escrita no código-fonte.
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');

const ARQUIVO = path.join(__dirname, '..', '.chave');

function lerOuCriarChave(arquivo = ARQUIVO) {
  if (process.env.API_KEY) return process.env.API_KEY;
  if (fs.existsSync(arquivo)) {
    const existente = fs.readFileSync(arquivo, 'utf8').trim();
    if (existente) return existente;
  }
  const nova = crypto.randomBytes(24).toString('hex');
  fs.writeFileSync(arquivo, nova + '\n');
  return nova;
}

module.exports = { lerOuCriarChave, ARQUIVO };
