// BALANCEADOR DE CARGA / API GATEWAY (Aula 2: balanceamento round-robin; Aula 4: API gateway, middleware)
//
// O app fala só com este processo (porta 3000). Ele reparte os pedidos entre as cópias da API:
// - Round-robin ............ cada pedido vai para a próxima cópia saudável da fila
// - Verificação de saúde ... a cada poucos segundos chama GET /saude de cada cópia; cópia caída sai da fila
// - Failover ............... se a cópia escolhida não responde, tenta outra na mesma hora (o app nem percebe)
// - Throttling ............. limita pedidos por minuto por endereço (429), como um API gateway
// Sem bibliotecas: só o módulo http do Node.
const http = require('node:http');

const ERROS_DE_CONEXAO = new Set(['ECONNREFUSED', 'ECONNRESET', 'EHOSTUNREACH', 'ENOTFOUND', 'EPIPE']);

function criarBalanceador({
  alvos,
  limitePorMinuto = 300,
  intervaloSaudeMs = 2000,
  timeoutMs = 5000,
  confiarProxy = false, // na nuvem (Render) todos chegam pelo proxy: o IP real vem no X-Forwarded-For
  log = false,
}) {
  const nos = alvos.map((alvo, i) => {
    const url = new URL(alvo);
    return { nome: `api-${i + 1}`, url, saudavel: true, atendidos: 0, falhas: 0 };
  });
  let proximo = 0;
  const janelas = new Map(); // endereço -> { inicio, qtd }

  // Próxima cópia saudável (round-robin), ignorando as já tentadas neste pedido
  function escolher(excluidos) {
    for (let i = 0; i < nos.length; i++) {
      const no = nos[(proximo + i) % nos.length];
      if (no.saudavel && !excluidos.has(no)) {
        proximo = (proximo + i + 1) % nos.length;
        return no;
      }
    }
    return null;
  }

  function limitado(ip) {
    const agora = Date.now();
    let j = janelas.get(ip);
    if (!j || agora - j.inicio >= 60_000) {
      j = { inicio: agora, qtd: 0 };
      janelas.set(ip, j);
    }
    j.qtd++;
    return j.qtd > limitePorMinuto;
  }

  function responderJson(res, status, corpo, extra = {}) {
    const texto = JSON.stringify(corpo);
    res.writeHead(status, { 'Content-Type': 'application/json', 'Content-Length': Buffer.byteLength(texto), ...extra });
    res.end(texto);
  }

  function estado() {
    return {
      balanceador: 'ok',
      instancias: nos.map((n) => ({ nome: n.nome, endereco: n.url.host, saudavel: n.saudavel, atendidos: n.atendidos })),
    };
  }

  function encaminhar(req, res, corpo, ip, excluidos = new Set()) {
    const no = escolher(excluidos);
    if (!no) {
      return responderJson(res, 503, { erro: 'Nenhuma cópia do servidor está disponível no momento.' }, { 'Retry-After': '2' });
    }
    const saida = http.request(
      {
        hostname: no.url.hostname,
        port: no.url.port,
        method: req.method,
        path: req.url,
        headers: { ...req.headers, host: no.url.host, 'x-forwarded-for': ip },
        timeout: timeoutMs,
      },
      (resposta) => {
        no.atendidos++;
        if (log) console.log(`[balanceador] ${req.method} ${req.url} -> ${no.nome} (${resposta.statusCode})`);
        res.writeHead(resposta.statusCode, { ...resposta.headers, 'X-Balanceador': 'sim' });
        resposta.pipe(res);
      }
    );
    saida.on('timeout', () => saida.destroy(Object.assign(new Error('timeout'), { code: 'ETIMEDOUT' })));
    saida.on('error', (erro) => {
      if (res.headersSent) return res.destroy();
      no.falhas++;
      // Repetir é seguro quando o pedido nem chegou à cópia (conexão recusada) ou quando é idempotente
      const conexao = ERROS_DE_CONEXAO.has(erro.code);
      const idempotente = req.method !== 'POST' || Boolean(req.headers['idempotency-key']);
      if (conexao) no.saudavel = false; // sai da fila até a próxima verificação de saúde
      if (log) console.log(`[balanceador] ${no.nome} falhou (${erro.code || erro.message}); tentando outra cópia`);
      if (conexao || idempotente) return encaminhar(req, res, corpo, ip, new Set([...excluidos, no]));
      responderJson(res, 504, { erro: 'O servidor demorou para responder.' });
    });
    saida.end(corpo);
  }

  const servidor = http.createServer((req, res) => {
    if (req.url === '/balanceador/status') return responderJson(res, 200, estado());
    const repassado = confiarProxy && String(req.headers['x-forwarded-for'] || '').split(',')[0].trim();
    const ip = repassado || req.socket.remoteAddress || 'desconhecido';
    if (limitado(ip)) {
      return responderJson(res, 429, { erro: 'Muitos pedidos. Tente de novo em instantes.' }, { 'Retry-After': '60' });
    }
    const partes = [];
    req.on('data', (p) => partes.push(p));
    req.on('end', () => encaminhar(req, res, Buffer.concat(partes), ip));
  });

  // Verificação de saúde: chama GET /saude em todas as cópias (inclusive as que estavam fora, para voltarem)
  function verificarSaude() {
    for (const no of nos) {
      const teste = http.get(
        { hostname: no.url.hostname, port: no.url.port, path: '/saude', timeout: 1500 },
        (r) => {
          r.resume();
          const voltou = r.statusCode === 200 && !no.saudavel;
          no.saudavel = r.statusCode === 200;
          if (voltou && log) console.log(`[balanceador] ${no.nome} voltou ao ar`);
        }
      );
      teste.on('timeout', () => teste.destroy(new Error('timeout')));
      teste.on('error', () => {
        if (no.saudavel && log) console.log(`[balanceador] ${no.nome} caiu (saiu da fila)`);
        no.saudavel = false;
      });
    }
  }
  const timer = setInterval(verificarSaude, intervaloSaudeMs);
  timer.unref();
  servidor.on('close', () => clearInterval(timer));

  return { servidor, estado, verificarSaude };
}

module.exports = { criarBalanceador };
