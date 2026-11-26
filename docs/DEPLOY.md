# Deploy — Rota do Sabor

Dois deploys, um para cada parte do projeto:

| Parte | Onde | Como |
|---|---|---|
| **API + banco de dados** (`backend/`) | **Render** (plano gratuito) | Blueprint `render.yaml` ligado ao GitHub — veja a seção "Deploy da API no Render" |
| **App Android** | **GitHub Release** (APK assinado) | seções abaixo; a Play Store fica como evolução futura |

O app (2.0.0) já vem apontando para a API do Render, nos builds `debug` e `release`: o endereço fica em `data/RestauranteRepository.kt` (`URL_PADRAO`).

## Deploy da API no Render
1. Entrar em render.com e criar a conta (pode ser com o login do GitHub).
2. **New → Blueprint** → escolher o repositório `rota-do-sabor` e a branch `main` → o Render lê o `render.yaml` e propõe criar `rota-do-sabor-api` (serviço web) e `rota-do-sabor-db` (PostgreSQL), ambos no plano **Free** → **Apply**.
3. Esperar o build terminar (alguns minutos). O endereço aparece no topo da página do serviço, algo como `https://rota-do-sabor-api.onrender.com`.
4. Conferir no navegador: `<endereço>/saude` deve mostrar `{"status":"ok",...}` e `<endereço>/docs` mostra todas as rotas. Na primeira visita o servidor "acorda" e pode levar ~1 minuto.
5. Se o endereço for diferente de `https://rota-do-sabor-api.onrender.com`, trocar `URL_PADRAO` em `app/src/main/java/.../data/RestauranteRepository.kt` e gerar o APK de novo.
6. Cada push na `main` faz o Render publicar de novo sozinho (automação).

Limites do plano gratuito: a API dorme depois de uns 15 minutos sem uso, e o banco gratuito expira depois de algumas semanas — por isso publicar perto da data de apresentação e conferir o `/saude` antes.

## Antes de publicar (checklist)
- [ ] Testes passam: `./gradlew testDebugUnitTest`
- [ ] Lint sem erros: `./gradlew lintDebug`
- [ ] Teste de aceitação aprovado ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md))
- [ ] Os três documentos atualizados (versões, mudanças, CHANGELOG)
- [ ] Tag criada: `git tag -a vX.Y.Z -m "Versão X.Y.Z"`

## 1. Chave de assinatura (uma vez só)
O Android só instala APK assinado. A chave é **secreta e fica fora do Git** (`*.jks` e `keystore.properties` estão no `.gitignore`).

```bash
keytool -genkeypair -v -keystore rotadosabor-release.jks -alias rotadosabor -keyalg RSA -keysize 2048 -validity 10000
```

Crie o arquivo `keystore.properties` na raiz do projeto (também fora do Git):

```properties
storeFile=rotadosabor-release.jks
storePassword=SUA_SENHA
keyAlias=rotadosabor
keyPassword=SUA_SENHA
```

**Guarde uma cópia da chave e da senha em lugar seguro.** Sem ela não dá para publicar atualizações do mesmo app.

## 1.1 Firebase (login com Google) — uma vez só
O login com Google (2.0.0) usa o Firebase. Duas coisas ficam **só no computador do aluno**:
- `app/google-services.json` (baixado do console do Firebase; está no `.gitignore`). Sem ele o app compila e o botão Google entra em modo demonstração — é assim no CI.
- A **impressão digital (SHA-1) de cada chave** que assina o app precisa estar cadastrada no Firebase. A de debug já está; a de **release** precisa ser cadastrada, senão o botão Google falha no APK de release.

Para ver a SHA-1 da chave de release (sem mostrar a senha):
```bash
./gradlew signingReport      # procurar "Variant: release" → linha SHA1
```
Cadastrar: console.firebase.google.com → projeto **Rota do Sabor** → ⚙ **Configurações do projeto** → app Android `br.edu.novaroma.rotadosabor` → **Adicionar impressão digital** → colar a SHA-1 (e a SHA-256) → salvar → baixar o `google-services.json` de novo e trocar o de `app/` → gerar o APK de novo.

## 2. Gerar o APK de release
```bash
export JAVA_HOME="/c/Users/thg-p/.jdks/jbr-21.0.11"   # Git Bash nesta máquina
./gradlew assembleRelease
```
O arquivo sai em `app/build/outputs/apk/release/app-release.apk`. Se `keystore.properties` não existir, o build gera um APK **sem assinatura** (`app-release-unsigned.apk`), que serve só para conferir o build.

## 3. Publicar (só quando o aluno pedir)
```bash
git push origin main --tags
gh release create v2.0.0 app/build/outputs/apk/release/app-release.apk --title "Rota do Sabor 2.0.0" --notes-file CHANGELOG.md
```
Ou pelo site do GitHub: **Releases → Draft a new release →** escolher a tag e anexar o APK.

## 4. Instalar no celular
Baixar o APK da página da Release e abrir no aparelho (permitir "instalar apps desconhecidos" para o navegador/gerenciador de arquivos).

## 5. Automação
O CI (`.github/workflows/ci.yml`) roda testes, lint e gera o APK de **debug** a cada push e Pull Request, guardando-o como artefato. O APK de **release** é feito pelo aluno porque depende da chave secreta.

## Alternativas consideradas
Firebase App Distribution (envio do APK para testadores por e-mail) e Google Play (exige conta de desenvolvedor paga). Ficam como evolução futura.
