# Deploy — Rota do Sabor

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)

Objetivo: documentar como cada parte do sistema é publicada (Render e APK Android), com configuração, variáveis de ambiente, verificação e limitações.

## Em poucas palavras

- **Deploy** é colocar o software onde o usuário consegue usar. Aqui são 3 peças: a API do catálogo (lista de restaurantes), o serviço de reservas e o app Android.
- Os dois servidores estão no **Render** (hospedagem na nuvem, plano gratuito) e funcionam pela internet, sem o PC do aluno.
- O app é entregue como **APK** (instalador Android). Os testadores recebem o APK 2.3.1 de debug; o de release (assinado com a chave do aluno) já é gerado, mas só será distribuído depois de uma conferência no Firebase (seção 4.2).
- Play Store e App Store não foram usadas (motivo na seção 4.4).

## Resumo

| Campo | Valor |
|---|---|
| Disciplina | Configuração e Manutenção de Sistemas Cloud — Projeto N2 (Parte 2: Deploy) |
| Servidores no ar | Código da `main` (versão 2.3.0); a 2.3.1 só muda o app |
| API do catálogo | https://rota-do-sabor-api.onrender.com (FastAPI + PostgreSQL, `backend/`) |
| Serviço de reservas | https://rota-do-sabor-reservas-b0yd.onrender.com (Node.js, `backend-sd/`) |
| Plataforma de servidor | Render, plano Free |
| APK distribuído (testadores e demonstração) | 2.3.1 de debug (`RotaDoSabor-2.3.1.apk`, assinatura de debug) |
| APK de release | Gerado e assinado (2.3.1, `versionCode` 9; keystore fora do Git); SHA cadastrada no Firebase; não distribuído porque os testadores já têm o debug |
| Play Store | Não publicado (seção 4.4) |
| App Store | Não se aplica (app nativo Android: Kotlin + Jetpack Compose) |
| Última atualização | 2026-12-01 |

## 1. Arquitetura de deploy

O app fala com dois serviços no Render e com o Firebase; nenhum depende do PC do aluno desde a 2.3.0.

```text
+-------------+            +----------------------------------------------+
| App Android |--lista---->| Render: rota-do-sabor-api (Blueprint)        |
| APK 2.3.1   |            | FastAPI -> PostgreSQL (rota-do-sabor-db)     |
|             |            | health check: /saude                         |
|             |            +----------------------------------------------+
|             |            +----------------------------------------------+
|             |--reservas->| Render: rota-do-sabor-reservas (Web Service) |
|             |  X-API-Key | balanceador ($PORT) -> api-1 | api-2 | api-3 |
|             |            | SQLite em disco efêmero; health: /saude      |
|             |            +----------------------------------------------+
|             |            +----------------------------------------------+
|             |--login---->| Firebase: Auth (login Google) e Firestore    |
+-------------+            +----------------------------------------------+
```

## 2. Alvo 1 — API do catálogo (Render, Blueprint)

**Blueprint** é o arquivo [render.yaml](../../render.yaml), que descreve serviços e banco para o Render criá-los.

| Campo | Valor (de `render.yaml`) |
|---|---|
| Serviço | `rota-do-sabor-api` (web, `runtime: python`, plano Free) |
| Root | `backend` |
| Build | `pip install -r requirements.txt` |
| Start | `uvicorn app.main:app --host 0.0.0.0 --port $PORT` |
| Health check | `/saude` |
| Banco | `rota-do-sabor-db` (PostgreSQL Free), ligado por `DATABASE_URL` (`fromDatabase`) |
| Endereço no app | `URL_PADRAO` em `app/.../data/RestauranteRepository.kt` (builds `debug` e `release`) |
| Deploy contínuo | Cada push na `main` que muda a pasta `backend/` publica de novo automaticamente |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | render.com → conta (login do GitHub) | Painel aberto |
| 2 | **New → Blueprint** → repositório `rota-do-sabor`, branch `main` → **Apply** | Render cria `rota-do-sabor-api` e `rota-do-sabor-db` |
| 3 | Aguardar o build | Endereço no topo da página do serviço |
| 4 | Abrir `/saude` e `/docs` | `{"status":"ok",...}` e a lista de rotas |
| 5 | Se o endereço diferir, trocar `URL_PADRAO` e gerar novo APK | App aponta para a API certa |

```bash
curl -s https://rota-do-sabor-api.onrender.com/saude
curl -s https://rota-do-sabor-api.onrender.com/restaurantes
```

## 3. Alvo 2 — Serviço de reservas (Render, Web Service)

Criado **manualmente** no painel como Web Service, não via Blueprint; o bloco `rota-do-sabor-reservas` do `render.yaml` serve como referência da mesma configuração.

| Campo | Valor |
|---|---|
| Nome | `rota-do-sabor-reservas` |
| URL real | `https://rota-do-sabor-reservas-b0yd.onrender.com` |
| Por que `-b0yd` | `rota-do-sabor-reservas.onrender.com` pertence a outra conta; o Render atribuiu o sufixo (CM-039) |
| Root directory | `backend-sd` |
| Build | `npm ci` |
| Start | `npm run cluster` (balanceador + 3 cópias no mesmo serviço) |
| Health check | `/saude` (público; retorna `status`, `instancia` e total de `reservas`) |
| Plano / região | Free / Virginia |
| Deploy contínuo | Auto-Deploy do Render ligado (conferido no painel em 01/12/2026): cada push na `main` que muda a pasta do serviço (`rootDir`: `backend-sd`) publica de novo. Ex.: o merge do PR #11 republicou com gatilho "Auto-Deploy"; o PR #12 (só app e docs) não precisou |
| Endereço no app | `SERVIDOR_URL` em `app/build.gradle.kts` (padrão = URL real; PC: `-PservidorUrl=http://127.0.0.1:3000`) |

### 3.1 Variáveis de ambiente

**Variável de ambiente** é uma configuração lida pelo processo na inicialização, fora do código-fonte.

| Variável | Valor | Segredo | Onde fica |
|---|---|---|---|
| `API_KEY` | Mesmo conteúdo de `backend-sd/.chave` do PC (o app é compilado com ela) | Sim | Só no painel do Render e no PC; fora do Git (`.gitignore`) |
| `FIREBASE_PROJECT_ID` | `rota-do-sabor-f38e4` | Não | Painel do Render / `render.yaml` |
| `CONFIAR_PROXY` | `1` (limite de pedidos pelo IP real em `X-Forwarded-For`) | Não | Painel do Render / `render.yaml` |

- O servidor aplica trim na `API_KEY`: espaço ou quebra de linha colados no painel causavam 401 ([PR #11](https://github.com/Louback1903/rota-do-sabor/pull/11), CM-039).
- Rotas, exceto `/saude`, exigem o cabeçalho `X-API-Key`.

```bash
curl -s https://rota-do-sabor-reservas-b0yd.onrender.com/saude
# esperado: {"status":"ok","instancia":"...","reservas":N}
```

### 3.2 Limitações do plano Free

| Limitação | Efeito | Tratamento no projeto |
|---|---|---|
| Serviço dorme após ~15 min sem uso | Primeiro pedido leva até ~50 s | O app chama `GET /saude` ao abrir para acordar o serviço (CM-038) |
| Disco efêmero | Reservas somem quando o serviço reinicia | Contas dos restaurantes e mesas são recriadas sozinhas ao ligar |
| Sem terminal interativo | Comandos `derrubar N` / `subir N` indisponíveis na nuvem | Demonstração de failover continua no PC (`npm run cluster`) |
| API do catálogo: banco Free expira após algumas semanas | Dados do PostgreSQL somem | Publicar perto da apresentação e conferir `/saude` |

### 3.3 Incidentes na publicação (30/11/2026)

| Sintoma | Causa | Correção | Evidência |
|---|---|---|---|
| App recebia 401 na nuvem | `API_KEY` no painel com espaço/quebra de linha no fim | `backend-sd/src/chave.js` faz trim | [PR #11](https://github.com/Louback1903/rota-do-sabor/pull/11) ([`ad43994`](https://github.com/Louback1903/rota-do-sabor/commit/ad43994)), CM-039 |
| App não falava com o serviço publicado | App usava o nome sem `-b0yd`, de outra conta | `SERVIDOR_URL` com `-b0yd` | [PR #12](https://github.com/Louback1903/rota-do-sabor/pull/12) ([`3be54b0`](https://github.com/Louback1903/rota-do-sabor/commit/3be54b0)), CM-039 |

### 3.4 Verificação no aparelho

| Item | Resultado (30/11/2026) |
|---|---|
| Aparelho | Galaxy A25, **sem cabo** (`adb reverse` removido) |
| Planta do salão | Carregada da nuvem |
| Reserva | Confirmada; servidor passou de 0 para 1 reserva (`/saude`) |
| Testes do serviço | 48 passando |

## 4. Alvo 3 — App Android (APK)

O Android só instala APK **assinado** (marcado com uma chave digital). Há dois tipos de build:

| Build | Assinatura | Uso neste projeto |
|---|---|---|
| Debug (`assembleDebug`) | Chave de debug, criada pelo Android Studio no PC | APK 2.3.1 distribuído aos testadores e usado na demonstração; também gerado pelo CI |
| Release (`assembleRelease`) | Chave de release do aluno (keystore secreto, fora do Git) | Gerado (2.3.1); distribuição depende da conferência da seção 4.2 |

### 4.1 Keystore (uma vez)

**Keystore** é o arquivo `.jks` que guarda a chave de assinatura de release.

```bash
keytool -genkeypair -v -keystore rotadosabor-release.jks -alias rotadosabor -keyalg RSA -keysize 2048 -validity 10000
```

`keystore.properties` na raiz (fora do Git; valores abaixo são só exemplo):

```text
storeFile=rotadosabor-release.jks
storePassword=SUA_SENHA
keyAlias=rotadosabor
keyPassword=SUA_SENHA
```

- `*.jks`, `*.keystore` e `keystore.properties` estão no [.gitignore](../../.gitignore).
- Guardar cópia da chave e da senha em local seguro: sem elas não há atualização do mesmo app.

### 4.2 Firebase e login Google

| Item fora do Git | Motivo | Sem ele |
|---|---|---|
| `app/google-services.json` | Configuração do projeto Firebase | App compila; botão Google em modo demonstração (caso do CI) |
| SHA-1 / SHA-256 da chave que assinou o APK | Precisa estar cadastrada no Firebase | Login Google falha naquele APK |

| Passo | Ação |
|---|---|
| 1 | `./gradlew signingReport` → copiar SHA-1 e SHA-256 de "Variant: release" |
| 2 | console.firebase.google.com → projeto Rota do Sabor → app `br.edu.novaroma.rotadosabor` → **Adicionar impressão digital** |
| 3 | Baixar o `google-services.json` de novo para `app/` e gerar o APK |
| 4 | Conferir no console: a lista de impressões mostra as SHA-1 e SHA-256 de debug e de release |

Status em 01/12/2026: cadastro feito em 26/11 ([`5059840`](https://github.com/Louback1903/rota-do-sabor/commit/5059840)) e conferido no console do Firebase em 01/12/2026: SHA-1 `B8:2B:41:C3:0D:2A:44:F6:C3:5B:D0:6B:26:60:DF:F8:EE:AD:51:59` e SHA-256 da chave de release, iguais às do APK de release (`apksigner`). O `app/google-services.json` local foi baixado antes e lista só o debug; o login não depende disso (usa o client ID web), mas baixar de novo deixa o arquivo completo. O APK distribuído é o 2.3.1 de debug porque os testadores já têm o debug instalado: trocar para o de release exige desinstalar (assinaturas diferentes).

### 4.3 Build

```powershell
$env:JAVA_HOME = "C:\caminho\para\jdk-21"
.\gradlew.bat assembleDebug      # APK de debug (o distribuído hoje)
.\gradlew.bat assembleRelease    # APK de release assinado
```

```bash
./gradlew assembleRelease                                        # app aponta para a nuvem (padrão)
./gradlew assembleRelease -PservidorUrl=http://127.0.0.1:3000    # demo no PC
```

| Condição | Artefato |
|---|---|
| Debug | `app/build/outputs/apk/debug/app-debug.apk` (renomeado para `RotaDoSabor-2.3.1.apk` ao enviar) |
| Release com `keystore.properties` | `app/build/outputs/apk/release/app-release.apk` (assinado, instalável) |
| Release sem `keystore.properties` | `app-release-unsigned.apk` (só confere o build) |

### 4.4 Distribuição e lojas

| Canal | Status |
|---|---|
| Instalação direta do APK | Usado pelos testadores e nos testes (Galaxy A25); exige permitir "instalar apps desconhecidos" |
| GitHub Release | Opcional: anexar o APK à Release da tag |
| Firebase App Distribution | Evolução futura |
| Google Play Store | Não publicado: exige conta de desenvolvedor paga (taxa única de US$ 25) e, para conta pessoal nova, teste fechado com pelo menos 12 testadores por 14 dias antes de publicar; não cabe no prazo da N2 |
| Apple App Store | Não se aplica: o app é Android nativo; exigiria versão iOS, Mac com Xcode e conta Apple Developer (US$ 99 por ano) |

```bash
gh release create vX.Y.Z app/build/outputs/apk/release/app-release.apk --title "Rota do Sabor X.Y.Z" --notes "Ver CHANGELOG.md"
```

## 5. Checklist antes de publicar

| Item | Comando / evidência |
|---|---|
| Testes do app | `./gradlew testDebugUnitTest` |
| Lint sem erros | `./gradlew lintDebug` |
| Testes do serviço de reservas | `cd backend-sd && npm test` |
| Testes da API do catálogo | `cd backend && pytest -q` |
| CI verde no PR | Aba Actions ([ci.yml](../../.github/workflows/ci.yml)) |
| Teste de aceitação aprovado | [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md) (pendente) |
| Documentos atualizados | [Controle de Versões](CONTROLE_DE_VERSOES.md), [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md), [CHANGELOG](../../CHANGELOG.md) |
| Tag criada | `git tag -a vX.Y.Z -m "Versão X.Y.Z"` (`v2.3.0` e `v2.3.1` criadas em 01/12/2026; ver [Controle de Versões, seção 5](CONTROLE_DE_VERSOES.md)) |
| Health checks | `/saude` dos dois serviços respondendo |
| SHA da chave no Firebase | Conferida antes de distribuir um APK de release (seção 4.2) |

## 6. Automático x manual

| Etapa | Executor | Modo |
|---|---|---|
| Testes, lint e APK de debug a cada push/PR (artefato no Actions) | CI (GitHub Actions) | Automático |
| Republicar o serviço quando um push na `main` muda a pasta dele (`backend/` ou `backend-sd/`) | Render (deploy contínuo) | Automático |
| Criar e configurar o serviço de reservas (variáveis, health check) | Aluno, no painel do Render | Manual (uma vez) |
| Gerar e distribuir o APK | Aluno | Manual (o de release depende da chave secreta) |
| Criar tag e Release | Aluno | Manual |

## 7. Rollback

**Rollback** é voltar à última versão que funcionava; procedimento previsto, sem execução registrada nos documentos.

| Alvo | Procedimento |
|---|---|
| Serviços no Render | Painel → serviço → Deploys → escolher o deploy anterior → Rollback; ou `git revert` do merge + push |
| App | Gerar o APK a partir da tag anterior (ex.: `git switch --detach v2.2.0`); o Android recusa `versionCode` menor por cima, então é preciso desinstalar antes (apaga os dados locais) |

```bash
git revert -m 1 <hash-do-merge>   # desfaz um merge com novo commit, sem reescrever o histórico
git push origin main
```

## 8. Segredos e onde ficam

| Segredo | Local | No Git? |
|---|---|---|
| `API_KEY` do serviço de reservas | `backend-sd/.chave` (PC) e painel do Render | Não |
| Keystore e senhas | `rotadosabor-release.jks`, `keystore.properties` (PC) | Não |
| Configuração do Firebase | `app/google-services.json` (PC) | Não |
| `DATABASE_URL` da API do catálogo | Gerada pelo Render a partir de `rota-do-sabor-db` | Não |

## 9. Glossário

| Termo | Definição curta |
|---|---|
| Deploy | Publicar o software onde o usuário consegue usá-lo |
| Build | Compilar e empacotar (ex.: `assembleRelease` gera o APK) |
| Blueprint | `render.yaml`: infraestrutura descrita em arquivo |
| Web Service | Tipo de serviço HTTP do Render |
| Health check | Rota (`/saude`) que o Render e o app usam para saber se o serviço está no ar |
| Variável de ambiente | Configuração lida pelo processo, fora do código (`API_KEY`) |
| Disco efêmero | Armazenamento apagado a cada reinício do serviço |
| Proxy reverso | Intermediário do Render que repassa os pedidos; o IP real vem em `X-Forwarded-For` |
| Keystore | Arquivo com a chave de assinatura do APK de release |
| APK de debug / release | Instalador de teste (chave de debug) / instalador final (chave do autor) |
| SHA-1 / SHA-256 | Impressão digital da chave; o Firebase só aceita login Google de APK com impressão cadastrada |
| Rollback | Voltar à versão anterior estável |
| Deploy contínuo | Publicação automática a cada push na `main` |

---

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)
