# Passo a passo — Chaves e Segurança do Firebase (sexta)

O mesmo projeto Firebase da quinta é usado (`rota-do-sabor-f38e4`). São 3 partes; a 1ª já está feita.
Nada aqui cria conta nova. Faça você mesmo no navegador (o Claude não mexe na sua conta).

## 1. Chaves SHA-1 / SHA-256 (já feito na quinta)
- Para que servem: o Google só aceita o **login com Google** vindo de um app assinado com a chave cadastrada.
  Um app "pirata" com o mesmo nome de pacote, mas outra assinatura, não consegue entrar.
- Cadastradas: Configurações do projeto → Seus apps → Android `br.edu.novaroma.rotadosabor` → Impressões digitais.
- Para conferir a chave do seu PC: `gradlew signingReport` (Método 1 do quadro).
- **Atenção:** se for instalar no celular um APK assinado com a chave de *release* (o da segunda), a SHA-1 dessa
  chave também precisa estar cadastrada, senão o login com Google falha nesse APK.

## 2. Regras de segurança do Firestore (publicar as novas)
**Feito em 28/11/2026:** publicadas pelo aluno. Teste no celular (Galaxy A25, conta Google): favorito e reserva gravados no Firestore sem nenhum erro de permissão.

1. Console do Firebase → **Firestore Database** → aba **Regras**.
2. **Antes de apagar**, copie as regras atuais para um bloco de notas (para voltar atrás se precisar).
3. Apague tudo, cole o conteúdo de [`firebase/firestore.rules`](../firebase/firestore.rules) e clique em **Publicar**.
4. Teste no próprio console (botão **Testes de regras** / *Rules Playground*):
   - Tipo **create**, caminho `usuarios/abc/reservas/1`, **Autenticado** com uid `abc`,
     dados `{"id": 1, "restauranteId": "bargaco", "restauranteNome": "Bargaço", "dia": "Qui. 10/12", "horario": "20:00", "mesa": "Mesa para 4 pessoas", "pessoas": 4}` → **Permitido**.
   - Mesmo pedido com `"pessoas": 50` → **Negado** (dado inválido).
   - Mesmo pedido autenticado com uid `xyz` → **Negado** (dados de outra pessoa).
   - Sem autenticação → **Negado**.
5. Tire print dos 4 resultados: são evidência para o relatório.

## 3. Restringir a chave de API do Firebase (opcional, recomendado)
A `api_key` do `google-services.json` **não é senha**: ela só identifica o projeto e vai dentro de todo APK.
Quem protege os dados são as **regras** (parte 2). Mesmo assim, o certo é limitar onde a chave pode ser usada:
1. Abra o [Google Cloud Console](https://console.cloud.google.com/apis/credentials) com a mesma conta do Firebase
   e escolha o projeto **Rota do Sabor**.
2. Em **Credenciais**, abra a chave **"Android key (auto created by Firebase)"**.
3. **Restrições de aplicativo** → **Apps Android** → **Adicionar** → pacote `br.edu.novaroma.rotadosabor` +
   SHA-1 `22:63:91:C5:7E:1B:44:48:B9:DB:11:39:02:1D:68:9A:73:3E:25:07` (e a SHA-1 de release, se usar).
4. **Salvar**. Pode levar alguns minutos para valer.
5. Teste: abra o app e entre com o Google. Se der erro de login, volte em **Restrições de aplicativo → Nenhuma**
   e salve (desfaz).
6. Print da tela de restrição para o relatório.

## Como isso aparece no nosso servidor (já implementado)
- O app manda o **token do login Google** em cada reserva (`Authorization: Bearer ...`).
- O servidor (`backend-sd/src/firebaseToken.js`) baixa as **chaves públicas do Google** e confere a assinatura,
  o projeto (`rota-do-sabor-f38e4`) e a validade. Token falso, vencido ou de outro projeto → **401**.
- A reserva fica no nome do **uid verdadeiro** do token: não dá para reservar ou cancelar no nome de outra pessoa.
- Modo mais rígido (só Google pode reservar): iniciar o servidor com `EXIGIR_LOGIN_GOOGLE=1`.
