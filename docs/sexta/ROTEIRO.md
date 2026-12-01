# Roteiro — leitura dos documentos e apresentação de 04/12/2026

← [Relatório principal](README.md) · **Roteiro** · [Conceitos](CONCEITOS_SD.md) · [Implementação](RELATORIO_IMPLEMENTACAO.md) · [Firebase](PASSO_A_PASSO_FIREBASE_SEXTA.md) · [Página inicial](../../README.md)

Objetivo: dizer em que ordem ler os documentos da sexta e como fazer a demonstração de 04/12/2026, passo a passo.

Em linguagem simples:

- Parte 1 é um "mapa de leitura": o que abrir primeiro e o que tem em cada documento.
- Parte 2 é a lista do que preparar na véspera.
- Parte 3 é a demonstração ao vivo: cada comando, o que aparece na tela e qual conceito ele prova.
- Parte 4 é o plano B, se a internet, o Render, o cabo ou o celular falharem.

## 1. Ordem de leitura

| Ordem | Documento | O que você vai encontrar | Para quem |
|---|---|---|---|
| 1 | [README.md](README.md) (também em [PDF](RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf)) | Relatório principal: pedido x entrega, arquitetura, os 5 conceitos, contrato HTTP, nuvem, limitações, testes, glossário | Todos (professor começa aqui) |
| 2 | ROTEIRO.md (este) | Ordem de leitura, preparação e demonstração com comandos exatos | Quem vai apresentar |
| 3 | [CONCEITOS_SD.md](CONCEITOS_SD.md) | Mapa rápido conceito → código → teste, com requisições de exemplo e todas as rotas da API | Dev; consulta durante a apresentação |
| 4 | [RELATORIO_IMPLEMENTACAO.md](RELATORIO_IMPLEMENTACAO.md) | Como foi construído: stack, funcionalidades, algoritmo do balanceador, banco, decisões, testes por arquivo, histórico | Dev |
| 5 | [PASSO_A_PASSO_FIREBASE_SEXTA.md](PASSO_A_PASSO_FIREBASE_SEXTA.md) | Chaves e Segurança do Firebase: impressões SHA, regras do Firestore, chave de API, JWT no servidor, segredos no Render | Quem configura o Firebase |
| 6 | [evidencias_demo.txt](evidencias_demo.txt) e [evidencias/](evidencias/) | Execução real com `curl` e logs/prints do teste no Galaxy A25 (26 e 27/11) | Conferência |

Documentos de outras cadeiras que ajudam a entender o contexto:

| Documento | Por que ler |
|---|---|
| [README.md da raiz](../../README.md) | Visão geral do projeto único das 3 cadeiras |
| [docs/quinta/README.md](../quinta/README.md) | O app Android (projeto de Mobile) onde os conceitos foram implementados |
| [docs/segunda/DEPLOY.md](../segunda/DEPLOY.md) | Como o serviço de reservas foi publicado no Render |
| [backend-sd/README.md](../../backend-sd/README.md) | Comandos, rotas e variáveis do serviço de reservas |
| [docs/RESTAURANTE_TESTE.md](../RESTAURANTE_TESTE.md) | Contas de teste da área do restaurante (usadas no passo 11 da demo) |

## 2. Preparação (véspera, 03/12)

| # | Ação | Comando / onde | Resultado esperado |
|---|---|---|---|
| 1 | Código na versão 2.3.1 | `app/build.gradle.kts`: `versionName = "2.3.1"` | Versão certa |
| 2 | Rodar os testes do serviço | `cd backend-sd` e depois `npm test` | `tests 48`, `pass 48`, `fail 0` |
| 3 | Conferir que a chave do app existe | `Test-Path backend-sd\.chave` (PowerShell, na raiz do repositório) | `True` (o servidor cria o arquivo na 1ª execução; nunca mostre o conteúdo) |
| 4 | Se o celular tiver o APK de release, desinstalar | `adb uninstall br.edu.novaroma.rotadosabor` | `Success` (apaga os dados locais do app no celular) |
| 5 | Gerar e instalar o APK de debug apontando para o PC | `$env:JAVA_HOME = "$env:USERPROFILE\.jdks\jbr-21.0.11"` e depois `.\gradlew.bat installDebug "-PservidorUrl=http://127.0.0.1:3000"` | `BUILD SUCCESSFUL` e `Installed on 1 device` |
| 6 | (Opcional) Zerar o banco local | Com o cluster parado: apagar a pasta `backend-sd\data` | Mesas do Bargaço voltam aos ids 1 a 8 e nenhuma reserva antiga |
| 7 | Ensaiar a demo inteira (seção 3) | — | Todos os passos com o resultado esperado |
| 8 | Deixar à mão | Cabo USB, celular carregado com depuração USB ligada, conta Google no celular, [RESTAURANTE_TESTE.md](../RESTAURANTE_TESTE.md) aberto | — |

Observações:

- No PowerShell, o `-PservidorUrl=...` vai entre aspas; sem aspas o PowerShell pode quebrar o argumento.
- O APK de debug é o único que aceita `http://` sem TLS (liberado só em `app/src/debug/AndroidManifest.xml`) e é o que tem o certificado cadastrado no Firebase (login Google funciona).
- A demo usa a reserva pronta [demo/reserva_ana.json](demo/reserva_ana.json): Bargaço, `2026-12-04`, `20:00`, Mesa 5 (`mesaId` 5), 4 pessoas. Em ensaio em outro dia, troque `data` e `dia` para a data do chip "Hoje" do app.
- Se `adb` não estiver no PATH, use o caminho completo: `& "D:\Android\Sdk\platform-tools\adb.exe"`.

## 3. Demonstração passo a passo (cerca de 15 min)

### 3.1 Antes de começar (15 min antes)

| Ação | Comando | Resultado esperado |
|---|---|---|
| Acordar o serviço na nuvem (plano gratuito dorme após ~15 min sem uso; 1º pedido leva até ~50 s) | Abrir no navegador `https://rota-do-sabor-reservas-b0yd.onrender.com/saude` | `{"status":"ok","instancia":"api-N","reservas":N}` |
| Abrir 2 janelas do PowerShell na raiz do repositório | `cd "D:\Pasta do ClaudeCode\RotaDoSabor"` | T1 = servidor; T2 = comandos |
| Carregar a chave no T2 sem mostrá-la | `$CHAVE = (Get-Content backend-sd\.chave -Raw).Trim()` | Nada aparece na tela |
| Endereço do balanceador no T2 | `$URL = "http://localhost:3000"` | — |

No PowerShell use `curl.exe` (com `.exe`): `curl` sozinho é outro comando no Windows PowerShell 5.1.

### 3.2 Roteiro

| Passo | Onde | Comando / ação | O que mostrar (resultado esperado) | Conceito |
|---|---|---|---|---|
| 0 | Fala | Abrir o diagrama do [README](README.md) (seção 2) | "O app fala com 1 balanceador; ele reparte entre 3 réplicas com 1 banco" | Contexto |
| 1 | T1 | `cd backend-sd` e depois `npm run cluster` | `Balanceador no ar: http://localhost:3000 → 3 cópias (portas 3001-3003)` e as 3 linhas `[api-N] no ar` | Balanceamento |
| 2 | T2 | `adb reverse tcp:3000 tcp:3000` | Sem erro (versões novas do adb imprimem `3000`) | — |
| 3 | T2 | `curl.exe -i "$URL/restaurantes"` | `401 Unauthorized`, `{"erro":"Chave de API ausente ou inválida."}` | Segurança (chave do app) |
| 4 | T2 | `1..6 \| ForEach-Object { curl.exe -s -o NUL -D - -H "X-API-Key: $CHAVE" "$URL/restaurantes" \| Select-String "x-instancia" }` | `x-instancia` alterna api-1, api-2, api-3 em rodízio | Balanceamento (round-robin) |
| 5 | Celular | Entrar com Google → Bargaço → Reservar → "Hoje 04/12" → 20:00 | Planta do salão; no T1: `GET /restaurantes/bargaco/mesas?... -> api-N (200)` | Cliente-servidor |
| 6 | Celular | Tocar na Mesa 5 e escolher 4 pessoas. **Não confirmar ainda** | Mesa 5 selecionada | — |
| 7 | T2 | `curl.exe -i -X POST "$URL/reservas" -H "X-API-Key: $CHAVE" -H "Content-Type: application/json" -H "Idempotency-Key: demo-ana-0412" --data-binary "@docs/sexta/demo/reserva_ana.json"` | `201 Created`, `"mesa":"Mesa 5 (4 lugares)"`: a Ana pegou a mesa primeiro | Concorrência |
| 8 | Celular | Tocar em Confirmar | Mensagem "Essa mesa já está reservada nesse dia e horário..." (409) e a planta recarrega com a Mesa 5 "já reservada"; no T1: `POST /reservas -> api-N (409)` | Concorrência (409) |
| 9 | Celular | Escolher a Mesa 6 → Confirmar | "Reserva confirmada"; no T1: `POST /reservas -> api-N (201)` | Segurança Firebase (reserva gravada no uid do token) |
| 10 | T2 | Repetir o comando do passo 7 (mesma `Idempotency-Key`) | `200 OK` com o mesmo `"id"`: repetir não duplica | Tolerância a falhas (idempotência) |
| 11 | T2 | `curl.exe -i -X POST "$URL/reservas" -H "X-API-Key: $CHAVE" -H "Authorization: Bearer abc.def.ghi" -H "Content-Type: application/json" --data-binary "@docs/sexta/demo/reserva_ana.json"` | `401`, `{"erro":"Login do Google inválido ou vencido. Entre de novo."}`; no T1: `token recusado: Token com cabeçalho ilegível.` | Segurança Firebase (JWT forjado) |
| 12 | T2 | `curl.exe -i "$URL/reservas?usuario=google:uid-da-vitima" -H "X-API-Key: $CHAVE"` | `403`, `{"erro":"Conta Google exige o token de login."}` | Segurança Firebase (ninguém se passa por outra conta) |
| 13 | T1 | `derrubar 2` | `api-2 derrubada.` e, em até 2 s, `[balanceador] api-2 caiu (saiu da fila)` | Tolerância a falhas |
| 14 | T2 e celular | Repetir o passo 4; no celular, abrir a reserva de novo e trocar o horário (a planta recarrega do servidor) | Só api-1 e api-3 respondem; o app funciona sem erro; se um pedido cair na api-2 antes do health check, o T1 mostra `api-2 falhou (ECONNREFUSED); tentando outra cópia` e o pedido segue | Failover |
| 15 | T1 | `status` | api-2 com `"saudavel": false` | Health check |
| 16 | T1 | `subir 2` | `[balanceador] api-2 voltou ao ar`; repetir o passo 4 mostra api-2 de novo | Health check (recuperação) |
| 17 | Celular | Perfil → Sair → "Sou restaurante parceiro" → conta do Bargaço ([RESTAURANTE_TESTE.md](../RESTAURANTE_TESTE.md)) | Painel com as reservas do dia (Ana e a conta Google); no T1, `POST /dono/login` e `GET /dono/painel` atendidos por réplicas diferentes | Estado compartilhado |
| 18 | T2 | `cd backend-sd` e depois `npm test` | `tests 48`, `pass 48`; destacar "CONCORRÊNCIA: 20 pedidos...", "THROTTLING", "FIREBASE: token assinado por outra chave" | Prova automática de tudo |
| 19 | T2 | `curl.exe -s https://rota-do-sabor-reservas-b0yd.onrender.com/balanceador/status` | 3 réplicas `saudavel: true` (portas 10001-10003 no Render) | O mesmo cluster na nuvem |
| 20 | T1 | `sair` | Cluster encerrado | — |

Na nuvem (passo 19), o rodízio visto com `x-instancia` pode "pular" nomes: o health check do Render também passa pelo balanceador e ocupa a vez. Os contadores `atendidos` equilibrados (ex.: 91, 90, 90 em 01/12/2026) mostram a divisão igual.

## 4. Plano B

| Problema | Como perceber | O que fazer |
|---|---|---|
| Sem internet no local | Login Google não abre; reserva com conta Google dá "Sem conexão" (o servidor não baixa os certificados do Google → 503) | Usar conta local (e-mail e senha) no app: o cluster no PC funciona sem internet. Mostrar a segurança do Firebase pelos passos 11 e 12 (respondem 401/403 sem internet) e pelo `npm test` (testes do Firebase usam chaves RSA de teste, sem rede) |
| Render dormindo ou fora do ar | `/saude` demora mais de 1 min ou falha | Só o passo 19 depende da nuvem. Mostrar a captura de 01/12/2026 no [README](README.md) (seção 5) e o [DEPLOY.md](../segunda/DEPLOY.md) |
| Celular ou cabo não reconhecido | `adb devices` vazio | Fazer a demo só pelo T2 (passos 3, 4, 7, 10 a 16 e 18 cobrem todos os conceitos) e mostrar os prints de [evidencias/](evidencias/). Alternativa: emulador do Android Studio com o mesmo `adb reverse` |
| App mostra "Sem conexão com o servidor" | Mensagem na tela de reserva | Conferir se o T1 está rodando; rodar de novo `adb reverse tcp:3000 tcp:3000` (ele se perde quando o cabo é reconectado); conferir com `adb reverse --list` |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` ao instalar | Erro no passo 5 da preparação | APK de release instalado com outra assinatura: `adb uninstall br.edu.novaroma.rotadosabor` e instalar de novo |
| App recebe 401 do servidor local | "Sem conexão" logo na reserva; T1 mostra `-> 401` | APK compilado com outra chave: recompilar (`installDebug`) depois que o servidor criou `backend-sd\.chave` |
| Porta 3000 ocupada | T1 mostra `EADDRINUSE` | `$env:PORT = "3100"` antes de `npm run cluster`; depois `adb reverse tcp:3000 tcp:3100` e `$URL = "http://localhost:3100"` |
| Mesa 5 já reservada antes da demo | Passo 7 responde 409 | Usar outra mesa: trocar `mesaId` e `mesa` no JSON, ou zerar o banco (preparação, item 6) |
| Login Google falha | Erro ao escolher a conta | O APK foi assinado por um certificado não cadastrado (estão cadastrados o debug deste PC e o release; um debug gerado em outro PC não): gerar o APK neste PC ([Firebase, Parte 1](PASSO_A_PASSO_FIREBASE_SEXTA.md#parte-1--impressões-sha-1-e-sha-256)) ou seguir com conta local |

## 5. Perguntas prováveis

| Pergunta | Resposta curta |
|---|---|
| Quais são os 2 conceitos pedidos? | Chaves e Segurança do Firebase e Balanceamento de Carga; mais 3 de reforço (concorrência, tolerância a falhas, estado compartilhado). Tabela no [README](README.md#1-pedido-x-entrega) |
| Onde isso está no projeto de Mobile? | O app Android (`app/`) envia o token do Firebase, a chave e a `Idempotency-Key` e faz retry; o serviço `backend-sd/` é o servidor de reservas do mesmo app, no mesmo repositório |
| Por que validar o JWT à mão e não com o SDK? | Para cada etapa (assinatura, projeto, validade) ficar visível no código e nos testes |
| E se o balanceador cair? | Ele é ponto único de falha; está nas limitações, com a mitigação proposta (balanceador redundante) |
| 3 réplicas no mesmo container é distribuído? | São 3 processos independentes que conversam por HTTP e falham separadamente (`derrubar 2`); protege contra queda de processo, não de máquina (limitação registrada) |
| A chave `X-API-Key` dentro do APK é segura? | Não é um segredo forte (pode ser extraída). A identidade vem do JWT assinado pelo Google; a chave só barra acesso casual |
| Por que recusar a reserva sem servidor? | Só o servidor sabe se a mesa está livre: o projeto prefere consistência a disponibilidade |

---

← [Relatório principal](README.md) · **Roteiro** · [Conceitos](CONCEITOS_SD.md) · [Implementação](RELATORIO_IMPLEMENTACAO.md) · [Firebase](PASSO_A_PASSO_FIREBASE_SEXTA.md) · [Página inicial](../../README.md)
