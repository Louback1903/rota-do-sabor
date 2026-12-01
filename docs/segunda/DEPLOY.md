# Deploy — Rota do Sabor

**Deploy** é colocar o software no ar, num lugar onde o usuário consegue usar. Este projeto tem dois deploys, um para cada parte:

| Parte | Onde fica | Como é publicada | Situação |
|---|---|---|---|
| **API + banco de dados** (`backend/`) | **Render**, plano gratuito | **Blueprint** `render.yaml` ligado ao GitHub (arquivo que descreve os serviços; o Render cria tudo a partir dele) | No ar em https://rota-do-sabor-api.onrender.com |
| **App Android** | **GitHub Release** (página de download da versão, com o APK assinado) | APK gerado pelo aluno e anexado à Release | APK assinado pronto; Release é opcional |
| Play Store / App Store | — | Exige conta de desenvolvedor paga | Evolução futura |

O app já vem apontando para a API do Render, nos builds `debug` e `release`. O endereço fica em `data/RestauranteRepository.kt` (`URL_PADRAO`).

## 1. Deploy da API no Render

| Passo | O que fazer | Resultado esperado |
|---|---|---|
| 1 | Entrar em render.com e criar a conta (pode ser com o login do GitHub) | Painel do Render aberto |
| 2 | **New → Blueprint** → escolher o repositório `rota-do-sabor` e a branch `main` → **Apply** | O Render lê o `render.yaml` e cria `rota-do-sabor-api` (serviço web) e `rota-do-sabor-db` (PostgreSQL), ambos no plano Free |
| 3 | Esperar o build terminar (alguns minutos) | O endereço aparece no topo da página do serviço |
| 4 | Abrir `<endereço>/saude` e `<endereço>/docs` no navegador | `/saude` mostra `{"status":"ok",...}` e `/docs` mostra todas as rotas |
| 5 | Se o endereço for diferente de `https://rota-do-sabor-api.onrender.com`, trocar `URL_PADRAO` no app e gerar o APK de novo | App aponta para a API certa |
| 6 | Nada: cada push na `main` faz o Render publicar de novo sozinho | **Deploy contínuo** (automação) |

### Limites do plano gratuito

| Limite | Efeito | Como lidar |
|---|---|---|
| A API "dorme" depois de uns 15 minutos sem uso | A primeira resposta pode levar cerca de 1 minuto | Abrir `/saude` antes de apresentar ou testar |
| O banco gratuito expira depois de algumas semanas | Os dados do Render somem | Publicar perto da data da apresentação e conferir o `/saude` |

## 1.1 Deploy do serviço de reservas no Render (2.3.0)

O serviço de reservas (`backend-sd/`, da cadeira de sexta) está no mesmo `render.yaml`. Na nuvem, o celular reserva por Wi-Fi ou 4G, sem cabo e sem o PC ligado.

| Item | Valor |
|---|---|
| Nome do serviço | `rota-do-sabor-reservas` |
| Pasta | `backend-sd/` |
| Build / início | `npm ci` / `npm run cluster` (balanceador + 3 cópias no mesmo serviço) |
| Saúde | `GET /saude` |
| Variáveis | `API_KEY` = conteúdo de `backend-sd/.chave` do PC (o app é compilado com essa chave) · `FIREBASE_PROJECT_ID=rota-do-sabor-f38e4` · `CONFIAR_PROXY=1` |
| Endereço usado pelo app | `https://rota-do-sabor-reservas-b0yd.onrender.com` |

| Limite do plano gratuito | Efeito | Como o projeto lida |
|---|---|---|
| Dorme depois de ~15 min sem uso | A primeira resposta demora até ~1 min | O app chama `/saude` ao abrir, para acordar o serviço antes da reserva |
| Disco apagado ao reiniciar | Reservas de teste somem | Contas dos restaurantes e mesas são recriadas sozinhas ao ligar |
| Sem terminal interativo | Os comandos `derrubar` / `subir` não existem na nuvem | A demonstração de tolerância a falhas continua no PC (`npm run cluster`) |

## 2. Checklist antes de publicar

| Item | Como conferir |
|---|---|
| Testes passam | `./gradlew testDebugUnitTest` |
| Lint sem erros | `./gradlew lintDebug` |
| Teste de aceitação aprovado | [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md) |
| Documentos atualizados | [Controle de Versões](CONTROLE_DE_VERSOES.md), [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) e [CHANGELOG](../../CHANGELOG.md) |
| Tag criada | `git tag -a vX.Y.Z -m "Versão X.Y.Z"` |

## 3. Chave de assinatura (uma vez só)

O Android só instala APK **assinado** (marcado com uma chave digital que prova quem publicou). A chave é **secreta e fica fora do Git**: `*.jks` e `keystore.properties` estão no `.gitignore`.

Gerar a chave:

```text
keytool -genkeypair -v -keystore rotadosabor-release.jks -alias rotadosabor -keyalg RSA -keysize 2048 -validity 10000
```

Criar o arquivo `keystore.properties` na raiz do projeto (também fora do Git):

```text
storeFile=rotadosabor-release.jks
storePassword=SUA_SENHA
keyAlias=rotadosabor
keyPassword=SUA_SENHA
```

**Importante:** guarde uma cópia da chave e da senha em lugar seguro. Sem ela não dá para publicar atualizações do mesmo app.

## 4. Firebase e login com Google (uma vez só)

O login com Google usa o Firebase. Duas coisas ficam **só no computador do aluno**:

| Item | Por que fica fora do Git | O que acontece sem ele |
|---|---|---|
| `app/google-services.json` | Arquivo de configuração do projeto Firebase, baixado do console | O app compila e o botão Google entra em modo demonstração (é assim no CI) |
| **Impressão digital SHA-1 / SHA-256** de cada chave que assina o app | Precisa estar cadastrada no Firebase | O botão Google falha no APK assinado com aquela chave |

| Passo | O que fazer |
|---|---|
| 1 | Ver a SHA-1 da chave de release (sem mostrar a senha): `./gradlew signingReport` e procurar "Variant: release" |
| 2 | console.firebase.google.com → projeto **Rota do Sabor** → Configurações do projeto → app Android `br.edu.novaroma.rotadosabor` → **Adicionar impressão digital** |
| 3 | Colar a SHA-1 e a SHA-256 e salvar |
| 4 | Baixar o `google-services.json` de novo e trocar o de `app/` |
| 5 | Gerar o APK de novo |

Situação: as impressões da chave de release foram cadastradas em 26/11/2026, e o login Google funcionou no APK de release no Galaxy A25.

## 5. Gerar o APK de release

```text
JAVA_HOME apontando para um JDK 21
./gradlew assembleRelease
```

| Situação | Arquivo gerado |
|---|---|
| Com `keystore.properties` | `app/build/outputs/apk/release/app-release.apk` (assinado, instalável) |
| Sem `keystore.properties` | `app-release-unsigned.apk` (sem assinatura; serve só para conferir o build) |

## 6. Publicar (só quando o aluno pedir)

```text
git push origin main --tags
gh release create vX.Y.Z app/build/outputs/apk/release/app-release.apk --title "Rota do Sabor X.Y.Z" --notes-file CHANGELOG.md
```

Pelo site do GitHub: **Releases → Draft a new release →** escolher a tag e anexar o APK.

## 7. Instalar no celular

Baixar o APK da página da Release e abrir no aparelho. É preciso permitir "instalar apps desconhecidos" para o navegador ou gerenciador de arquivos.

## 8. O que é automático e o que é manual

| Etapa | Quem faz | Tipo |
|---|---|---|
| Testes, lint e APK de **debug** a cada push e Pull Request (guardado como artefato) | CI ([ci.yml](../../.github/workflows/ci.yml)) | Automático |
| Publicar a API de novo a cada push na `main` | Render | Automático |
| Gerar o APK de **release** | Aluno | Manual (depende da chave secreta) |
| Criar tag e Release | Aluno | Manual |

## 9. Alternativas consideradas

| Alternativa | O que é | Situação |
|---|---|---|
| Firebase App Distribution | Envio do APK para testadores por e-mail | Evolução futura |
| Google Play | Loja oficial do Android; exige conta de desenvolvedor paga | Evolução futura |
