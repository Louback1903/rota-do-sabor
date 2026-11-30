# Passo a passo — Chaves e Segurança do Firebase

Guia para configurar, no console do Firebase, a parte de segurança usada pela cadeira de sexta.
O projeto Firebase é o mesmo da quinta. Nada aqui cria conta nova: cada passo é feito pelo aluno, no próprio navegador.

## Visão geral

| Parte | O que protege | Situação |
|---|---|---|
| 1. Impressões SHA-1 e SHA-256 | Só o app assinado com a chave certa consegue fazer login com Google | Feito (na quinta) |
| 2. Regras do Firestore | Cada pessoa só lê e grava os próprios dados, e só dados válidos | Feito em 28/11/2026 |
| 3. Restrição da chave de API | A chave do Firebase só funciona dentro do nosso app | Opcional (recomendado) |
| 4. Conferência do token no servidor | Ninguém reserva no nome de outra pessoa | Feito no código |

## Parte 1 — Impressões SHA-1 e SHA-256

Uma **impressão digital** (SHA-1/SHA-256) é um código que identifica a chave usada para assinar o APK. O Google só aceita o login com Google vindo de um app cuja impressão esteja cadastrada.

| Passo | Ação |
|---|---|
| 1 | Gerar as impressões no PC: `gradlew signingReport` |
| 2 | Console do Firebase → Configurações do projeto → Seus apps → app Android `br.edu.novaroma.rotadosabor` |
| 3 | Em "Impressões digitais do certificado", adicionar a SHA-1 e a SHA-256 |
| 4 | Se for instalar o APK de **release** (o assinado da segunda), cadastrar também as impressões dessa chave |

Sem a impressão cadastrada, o login com Google falha naquele APK.

## Parte 2 — Regras do Firestore

As **regras do Firestore** dizem quem pode ler e gravar cada dado na nuvem. As nossas conferem o **dono** (só a própria pessoa) e o **conteúdo** (campos conhecidos, de 1 a 12 pessoas, horários válidos).

| Passo | Ação |
|---|---|
| 1 | Console do Firebase → **Firestore Database** → aba **Regras** |
| 2 | Copiar as regras atuais para um bloco de notas (para poder voltar atrás) |
| 3 | Colar o conteúdo de [firestore.rules](../../firebase/firestore.rules) e clicar em **Publicar** |
| 4 | Testar no simulador de regras do console (casos abaixo) |
| 5 | Tirar print dos resultados como evidência |

Casos para o simulador (tipo **create**, caminho `usuarios/abc/reservas/1`):

| Caso | Autenticação | Dados | Resultado esperado |
|---|---|---|---|
| Reserva válida | uid `abc` | `pessoas: 4`, demais campos válidos | Permitido |
| Dado inválido | uid `abc` | `pessoas: 50` | Negado |
| Dados de outra pessoa | uid `xyz` | mesmos dados válidos | Negado |
| Sem login | nenhuma | mesmos dados válidos | Negado |

Exemplo de dados válidos:

```text
{"id": 1, "restauranteId": "bargaco", "restauranteNome": "Bargaço", "dia": "Qui. 10/12",
 "horario": "20:00", "mesa": "Mesa para 4 pessoas", "pessoas": 4}
```

Resultado em 28/11/2026: regras publicadas; no celular, favorito e reserva foram gravados no Firestore sem erro de permissão.

## Parte 3 — Restringir a chave de API (opcional)

A chave de API do `google-services.json` **não é senha**: ela só identifica o projeto e vai dentro de todo APK. Quem protege os dados são as regras (Parte 2) e o token (Parte 4). Mesmo assim, limitar onde ela funciona é uma boa prática.

| Passo | Ação |
|---|---|
| 1 | Abrir o [Google Cloud Console → Credenciais](https://console.cloud.google.com/apis/credentials) com a conta do Firebase e escolher o projeto Rota do Sabor |
| 2 | Abrir a chave "Android key (auto created by Firebase)" |
| 3 | Em **Restrições de aplicativo**, escolher **Apps Android** e adicionar o pacote `br.edu.novaroma.rotadosabor` com a SHA-1 do `signingReport` |
| 4 | Salvar (pode levar alguns minutos para valer) |
| 5 | Testar o login com Google no app |
| 6 | Se o login falhar, voltar em Restrições de aplicativo → **Nenhuma** e salvar (desfaz) |

## Parte 4 — Como isso aparece no servidor

| O que acontece | Onde |
|---|---|
| O app envia o token do login em cada reserva (`Authorization: Bearer ...`) | [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt) |
| O servidor baixa as chaves públicas do Google e confere assinatura, projeto e validade | [firebaseToken.js](../../backend-sd/src/firebaseToken.js) |
| Token falso, vencido ou de outro projeto recebe **401** | [firebase.test.js](../../backend-sd/test/firebase.test.js) |
| A reserva fica no nome do uid verdadeiro do token | [app.js](../../backend-sd/src/app.js) |
| Modo mais rígido (só contas Google reservam): iniciar com `EXIGIR_LOGIN_GOOGLE=1` | [server.js](../../backend-sd/src/server.js) |
