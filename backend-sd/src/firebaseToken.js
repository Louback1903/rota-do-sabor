// SEGURANÇA DO FIREBASE NO SERVIDOR — confere o "crachá" (ID token) que o app recebe ao entrar com o Google
//
// Como funciona (o mesmo que o Firebase Admin SDK faz, escrito à mão para ficar visível na apresentação):
// 1. O token é um JWT: cabeçalho.dados.assinatura (cada parte em base64url).
// 2. O Google assina o token com uma CHAVE PRIVADA que só ele tem (algoritmo RS256).
// 3. O servidor confere a assinatura com a CHAVE PÚBLICA correspondente, publicada pelo Google no endereço abaixo.
//    Quem não tem a chave privada não consegue fabricar um token válido.
// 4. Depois confere os dados: projeto certo (aud/iss = rota-do-sabor-f38e4), validade (exp/iat) e o uid (sub).
// Referência: https://firebase.google.com/docs/auth/admin/verify-id-tokens#verify_id_tokens_using_a_third-party_jwt_library
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');

const URL_CHAVES =
  'https://www.googleapis.com/robot/v1/metadata/x509/securetoken@system.gserviceaccount.com';
const FOLGA_RELOGIO_S = 60; // tolera relógios com até 1 minuto de diferença

// Erro de token: vira 401 (token falso, vencido ou de outro projeto)
class TokenInvalido extends Error {}
// Não deu para baixar as chaves públicas do Google agora: vira 503 (falha temporária, o app tenta de novo)
class ChavesIndisponiveis extends Error {}

// Projeto Firebase: variável FIREBASE_PROJECT_ID ou o app/google-services.json (mesmo projeto da quinta)
function lerProjetoFirebase(arquivo = path.join(__dirname, '..', '..', 'app', 'google-services.json')) {
  if (process.env.FIREBASE_PROJECT_ID) return process.env.FIREBASE_PROJECT_ID;
  try {
    return JSON.parse(fs.readFileSync(arquivo, 'utf8')).project_info.project_id || null;
  } catch {
    return null;
  }
}

// Baixa as chaves públicas do Google e guarda em memória pelo tempo que o Google indica (Cache-Control: max-age)
function criarBuscadorDeChaves({ url = URL_CHAVES, buscar = fetch, agora = Date.now } = {}) {
  let cache = null; // { chaves, validoAte }
  return async function chavesPublicas() {
    if (cache && agora() < cache.validoAte) return cache.chaves;
    let resposta;
    try {
      resposta = await buscar(url, { signal: AbortSignal.timeout(5000) });
    } catch (e) {
      throw new ChavesIndisponiveis(`Não foi possível baixar as chaves do Google: ${e.message}`);
    }
    if (!resposta.ok) throw new ChavesIndisponiveis(`Chaves do Google responderam ${resposta.status}`);
    const chaves = await resposta.json();
    const maxAge = /max-age=(\d+)/.exec(resposta.headers.get('cache-control') || '');
    cache = { chaves, validoAte: agora() + (maxAge ? Number(maxAge[1]) : 3600) * 1000 };
    return chaves;
  };
}

function base64url(parte) {
  return Buffer.from(parte, 'base64url');
}

function lerJson(parte, nome) {
  try {
    return JSON.parse(base64url(parte).toString('utf8'));
  } catch {
    throw new TokenInvalido(`Token com ${nome} ilegível.`);
  }
}

// Aceita certificado X.509 (o que o Google publica) ou chave pública PEM (usada nos testes)
function chavePublica(pem) {
  if (pem.includes('BEGIN CERTIFICATE')) return new crypto.X509Certificate(pem).publicKey;
  return crypto.createPublicKey(pem);
}

// Devolve { uid, email } se o token for verdadeiro; senão lança TokenInvalido (ou ChavesIndisponiveis)
async function verificarTokenFirebase(token, { projetoId, chavesPublicas, agora = Date.now }) {
  if (!projetoId) throw new TokenInvalido('Servidor sem projeto Firebase configurado.');
  if (typeof token !== 'string') throw new TokenInvalido('Token ausente.');
  const partes = token.split('.');
  if (partes.length !== 3) throw new TokenInvalido('Token mal formado.');
  const [h, p, s] = partes;

  const cabecalho = lerJson(h, 'cabeçalho');
  if (cabecalho.alg !== 'RS256') throw new TokenInvalido('Algoritmo do token não aceito.');

  // 1) Assinatura: feita com a chave privada do Google?
  const chaves = await chavesPublicas();
  const pem = chaves[cabecalho.kid];
  if (!pem) throw new TokenInvalido('Token assinado com chave desconhecida.');
  const assinaturaOk = crypto.verify('RSA-SHA256', Buffer.from(`${h}.${p}`), chavePublica(pem), base64url(s));
  if (!assinaturaOk) throw new TokenInvalido('Assinatura do token inválida.');

  // 2) Conteúdo: projeto, validade e dono
  const d = lerJson(p, 'dados');
  const agoraS = Math.floor(agora() / 1000);
  if (d.aud !== projetoId) throw new TokenInvalido('Token de outro projeto Firebase.');
  if (d.iss !== `https://securetoken.google.com/${projetoId}`) throw new TokenInvalido('Emissor do token inválido.');
  if (typeof d.exp !== 'number' || d.exp + FOLGA_RELOGIO_S < agoraS) throw new TokenInvalido('Token vencido.');
  if (typeof d.iat !== 'number' || d.iat - FOLGA_RELOGIO_S > agoraS) throw new TokenInvalido('Token emitido no futuro.');
  if (typeof d.auth_time === 'number' && d.auth_time - FOLGA_RELOGIO_S > agoraS) {
    throw new TokenInvalido('Login com data no futuro.');
  }
  if (typeof d.sub !== 'string' || !d.sub || d.sub.length > 128) throw new TokenInvalido('Token sem usuário.');

  return { uid: d.sub, email: typeof d.email === 'string' ? d.email.toLowerCase() : null };
}

module.exports = {
  verificarTokenFirebase,
  criarBuscadorDeChaves,
  lerProjetoFirebase,
  TokenInvalido,
  ChavesIndisponiveis,
  URL_CHAVES,
};
