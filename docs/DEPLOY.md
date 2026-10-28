# Deploy — Rota do Sabor

**Deploy**, neste projeto, é colocar uma versão pronta do app à disposição de quem vai usar: gerar o **APK de release assinado** e publicá-lo como **GitHub Release**, ligado à tag da versão (ex.: `v1.0.0`).
_(Interpretação adotada para a "Parte 2 — Deploy" do Projeto N2; confirmar com o professor.)_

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

## 2. Gerar o APK de release
```bash
export JAVA_HOME="/c/Users/thg-p/.jdks/jbr-21.0.11"   # Git Bash nesta máquina
./gradlew assembleRelease
```
O arquivo sai em `app/build/outputs/apk/release/app-release.apk`. Se `keystore.properties` não existir, o build gera um APK **sem assinatura** (`app-release-unsigned.apk`), que serve só para conferir o build.

## 3. Publicar (só quando o aluno pedir)
```bash
git push origin main --tags
gh release create v1.0.0 app/build/outputs/apk/release/app-release.apk --title "Rota do Sabor 1.0.0" --notes-file CHANGELOG.md
```
Ou pelo site do GitHub: **Releases → Draft a new release →** escolher a tag e anexar o APK.

## 4. Instalar no celular
Baixar o APK da página da Release e abrir no aparelho (permitir "instalar apps desconhecidos" para o navegador/gerenciador de arquivos).

## 5. Automação
O CI (`.github/workflows/ci.yml`) roda testes, lint e gera o APK de **debug** a cada push e Pull Request, guardando-o como artefato. O APK de **release** é feito pelo aluno porque depende da chave secreta.

## Alternativas consideradas
Firebase App Distribution (envio do APK para testadores por e-mail) e Google Play (exige conta de desenvolvedor paga). Ficam como evolução futura.
