# Passo a passo — Chaves e Segurança do Firebase

← [Relatório principal](README.md) · [Roteiro](ROTEIRO.md) · [Conceitos](CONCEITOS_SD.md) · [Implementação](RELATORIO_IMPLEMENTACAO.md) · **Firebase** · [Página inicial](../../README.md)

Objetivo: configurar e conferir, no console do Firebase e no serviço de reservas, a segurança usada na cadeira de sexta.

Em linguagem simples:

- O Firebase faz o login Google do app. Cada conta recebe um "crachá" digital (token JWT) assinado pelo Google.
- Aqui estão as 5 travas de segurança: qual APK pode fazer login, quem pode gravar na nuvem, onde a chave do Firebase vale, como o servidor confere o crachá e onde ficam os segredos.
- Nada aqui cria conta nova; tudo é feito pelo aluno no próprio navegador ou já está no código.

| Resumo | Valor |
|---|---|
| Projeto Firebase | O mesmo da quinta (`rota-do-sabor-f38e4`) |
| Pacote Android | `br.edu.novaroma.rotadosabor` |
| Quem executa | O aluno, no próprio navegador |
| Partes | 1. SHA-1/SHA-256 · 2. Regras do Firestore · 3. Restrição da chave de API · 4. JWT no servidor · 5. Segredos no Render |

| Parte | O que protege | Situação |
|---|---|---|
| 1. Impressões SHA-1 e SHA-256 | Login Google só no APK assinado com o certificado cadastrado | SHA-1 do certificado **debug** cadastrada (é a única listada no `app/google-services.json`); certificado de **release** ainda precisa ser confirmado no console |
| 2. Regras do Firestore | Cada conta lê e grava só os próprios dados, com campos válidos | Publicado em 28/11/2026 |
| 3. Restrição da chave de API | Chave do `google-services.json` válida só no app | Opcional (recomendado) |
| 4. Validação do JWT no servidor | Ninguém reserva no nome de outra conta | No código; 13 testes em [firebase.test.js](../../backend-sd/test/firebase.test.js) |
| 5. `API_KEY` e projeto no Render | Chave do app fora do Git; projeto certo na nuvem | Feito em 30/11/2026 |

O APK usado nos testes e na demonstração é o de **debug** 2.3.1, assinado pelo certificado debug cadastrado.

## Parte 1 — Impressões SHA-1 e SHA-256

A impressão digital (hash do certificado que assina o APK) autoriza o login Google para aquele APK.

| Passo | Ação |
|---|---|
| 1 | Gerar as impressões: `.\gradlew.bat signingReport` (seções "Variant: debug" e "Variant: release") |
| 2 | Console do Firebase → Configurações do projeto → Seus apps → `br.edu.novaroma.rotadosabor` |
| 3 | "Impressões digitais do certificado" → conferir se a SHA-1 e a SHA-256 de debug estão na lista |
| 4 | Para o APK de release, adicionar também as impressões da chave de release e baixar o `google-services.json` de novo |

| Certificado | Situação |
|---|---|
| Debug (este PC) | SHA-1 cadastrada (aparece no `app/google-services.json`) |
| Release | A confirmar no console (passo 4) |

| Sintoma | Causa provável |
|---|---|
| Login Google falha só num APK | Impressão do certificado daquele APK não cadastrada (ex.: release, ou debug gerado em outro PC, já que a chave de debug é de cada máquina) |

## Parte 2 — Regras do Firestore

As regras validam o dono (`request.auth.uid`) e o conteúdo de cada documento.

| Passo | Ação |
|---|---|
| 1 | Console → Firestore Database → aba Regras |
| 2 | Copiar as regras atuais para backup |
| 3 | Colar [firestore.rules](../../firebase/firestore.rules) → Publicar |
| 4 | Rodar os casos abaixo no simulador de regras |
| 5 | Salvar print dos resultados |

| Regra | Caminho | Condição (funções do `firestore.rules`) |
|---|---|---|
| Perfil | `usuarios/{uid}` | `dono(uid)` + `perfilValido` |
| Reserva | `usuarios/{uid}/reservas/{reservaId}` | `dono(uid)` + `reservaValida` (horário da lista, 1 a 12 pessoas, id = id do documento) |
| Qualquer outro caminho | — | Negado (o Firestore nega o que não foi liberado) |

Casos do simulador (operação `create`, caminho `usuarios/abc/reservas/1`):

| Caso | Autenticação | Dados | Esperado |
|---|---|---|---|
| Reserva válida | uid `abc` | `pessoas: 4`, demais campos válidos | Permitido |
| Dado inválido | uid `abc` | `pessoas: 50` | Negado |
| Outra conta | uid `xyz` | dados válidos | Negado |
| Sem login | nenhuma | dados válidos | Negado |

```text
{"id": 1, "restauranteId": "bargaco", "restauranteNome": "Bargaço", "dia": "Qui. 10/12",
 "horario": "20:00", "mesa": "Mesa para 4 pessoas", "pessoas": 4}
```

Resultado em 28/11/2026: regras publicadas; no celular, favorito e reserva gravados no Firestore sem erro de permissão.

## Parte 3 — Restringir a chave de API (opcional)

A chave do `google-services.json` identifica o projeto e não é segredo; a proteção real vem das regras (Parte 2) e do JWT (Parte 4).

| Passo | Ação |
|---|---|
| 1 | [Google Cloud Console → Credenciais](https://console.cloud.google.com/apis/credentials), projeto Rota do Sabor |
| 2 | Abrir "Android key (auto created by Firebase)" |
| 3 | Restrições de aplicativo → Apps Android → pacote + SHA-1 do `signingReport` |
| 4 | Salvar (a propagação pode levar alguns minutos) |
| 5 | Testar o login Google no app |
| 6 | Se falhar, desfazer: Restrições de aplicativo → Nenhuma → Salvar |

## Parte 4 — Validação do JWT no servidor

O app envia o ID token (JWT RS256) e cada réplica o valida antes de gravar.

| Etapa | Onde |
|---|---|
| App obtém o token (`getIdToken`, timeout 10 s) | [Firebase.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/Firebase.kt) `tokenDoFirebase` |
| App envia `Authorization: Bearer <JWT>` | [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt) `HttpReservasApi.chamar` |
| Servidor baixa os certificados públicos do Google e valida assinatura, `aud`, `iss`, `exp`, `iat`, `sub` | [firebaseToken.js](../../backend-sd/src/firebaseToken.js) `verificarTokenFirebase`, `criarBuscadorDeChaves` |
| Reserva gravada como `google:<uid>` | [app.js](../../backend-sd/src/app.js) `donoDoPedido` |
| Modo restrito (só contas Google reservam) | `EXIGIR_LOGIN_GOOGLE=1` em [server.js](../../backend-sd/src/server.js) |

| Entrada | Resposta | Teste em [firebase.test.js](../../backend-sd/test/firebase.test.js) |
|---|---|---|
| JWT válido | 201, `usuario: google:<uid>` | "FIREBASE: token verdadeiro → reserva criada no nome do uid do token" |
| JWT assinado por outra chave | 401 | "FIREBASE: token assinado por outra chave (falsificado) → 401" |
| Dados alterados depois de assinar | 401 | "FIREBASE: dados do token alterados depois de assinado → 401" |
| Vencido, outro projeto, `alg: none`, mal formado | 401 | "FIREBASE: token vencido, de outro projeto, sem assinatura ou mal formado → 401" |
| `google:<uid>` sem token | 403 | "FIREBASE: conta local (sem token) não consegue se passar por conta Google" |
| Certificados do Google indisponíveis | 503 | "FIREBASE: sem acesso às chaves do Google → 503" |

No app, [SistemasDistribuidosTest.kt](../../app/src/test/java/br/edu/novaroma/rotadosabor/SistemasDistribuidosTest.kt) confere que o token vai no cabeçalho (`http_comLoginGoogleEnviaOTokenDoFirebaseEAChaveDoApp`) e que conta local não envia `Authorization` (`http_contaLocalNaoEnviaAuthorization`).

```text
POST /reservas
X-API-Key: <chave>
Authorization: Bearer abc.def.ghi

HTTP/1.1 401 Unauthorized
{"erro":"Login do Google inválido ou vencido. Entre de novo."}
```

## Parte 5 — Segredos e projeto no Render

O serviço na nuvem recebe a chave do app e o projeto Firebase por variáveis de ambiente (configuração lida ao iniciar, fora do código).

| Variável | Origem | Observação |
|---|---|---|
| `API_KEY` | Painel do Render (`sync: false` no [render.yaml](../../render.yaml)) | Mesmo valor de `backend-sd/.chave` usado na compilação do app; nunca vai para o Git |
| `FIREBASE_PROJECT_ID` | `render.yaml` | Projeto aceito em `aud` e `iss` |
| `CONFIAR_PROXY` | `render.yaml` (`1`) | Rate limit pelo IP real (`X-Forwarded-For`) |

| Problema | Causa | Correção |
|---|---|---|
| App recebia 401 da nuvem com a chave certa | Valor colado no painel com quebra de linha no fim | [chave.js](../../backend-sd/src/chave.js) aplica `trim` na `API_KEY` (CM-039) |

```text
$ curl -i https://rota-do-sabor-reservas-b0yd.onrender.com/restaurantes      (sem X-API-Key)
HTTP/1.1 401 Unauthorized
x-balanceador: sim
x-instancia: api-1
```

Termos usados aqui (JWT, RS256, claims, uid, SHA-1): [glossário do relatório principal](README.md#9-glossário).

---

← [Relatório principal](README.md) · [Roteiro](ROTEIRO.md) · [Conceitos](CONCEITOS_SD.md) · [Implementação](RELATORIO_IMPLEMENTACAO.md) · **Firebase** · [Página inicial](../../README.md) · [Deploy no Render (segunda)](../segunda/DEPLOY.md)
