# Changelog

Todas as mudanças importantes do Rota do Sabor ficam neste arquivo.
Formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e versionamento [SemVer](https://semver.org/lang/pt-BR/).
Detalhes e responsáveis: [docs/segunda/CONTROLE_DE_VERSOES.md](docs/segunda/CONTROLE_DE_VERSOES.md) e [docs/segunda/CONTROLE_DE_MUDANCAS.md](docs/segunda/CONTROLE_DE_MUDANCAS.md).
Seções de cada versão: **Adicionado** (novo), **Alterado** (mudou algo que existia), **Corrigido** (bug), **Removido** (saiu).

## [Não lançado]

Nada além da 2.3.1.

## [2.3.1] — 2026-11-30
Feedback dos testadores do APK 2.3.0. **Aguardando tag** `v2.3.1`: entra pelo PR #13 (branch `feature/2.3.1-feedback`, commit `e5e5306`); depois, teste de aceitação.

### Alterado
- Mapa de ruas da Esri (sem chave) no lugar do OpenStreetMap padrão; nome do restaurante abaixo do pino ao aproximar; tocar no pino abre um cartão com "Ver restaurante" (CM-040).
- `versionName` 2.3.1 e `versionCode` 9 (CM-041).

### Corrigido
- Perfil: o teclado escondia "Salvar dados", faltava confirmação e a nuvem podia trazer o dado antigo; agora há aviso "Dados salvos" e o perfil mais recente vence (CM-041).

## [2.3.0] — 2026-11-30
Reservas na nuvem: o app reserva por qualquer rede, sem cabo nem PC ligado. Mesclada nos PRs #10, #11 e #12. **Aguardando tag** `v2.3.0` (no merge `ff761c4`) e o teste de aceitação.

### Adicionado
- Serviço de reservas publicado no Render, junto da API do catálogo (`render.yaml`) (CM-037).
- O app "acorda" o serviço de reservas ao abrir (o plano gratuito dorme sem uso) (CM-038).

### Alterado
- Endereço padrão das reservas no app: `https://rota-do-sabor-reservas-b0yd.onrender.com`; demonstração no PC com `-PservidorUrl=http://127.0.0.1:3000` (CM-038, CM-039).
- Limite de pedidos do balanceador conta pelo IP real (`X-Forwarded-For`) quando está atrás de proxy (CM-037).
- Tempo limite dos pedidos do app: 8 s; `versionName` 2.3.0 e `versionCode` 8 (CM-038).

### Corrigido
- O servidor recusava o app na nuvem (401) quando a `API_KEY` do Render tinha espaço ou quebra de linha no fim (CM-039).
- O app usava um endereço do Render que pertence a outra conta; passou ao endereço real `-b0yd` (CM-039).

## [2.2.0] — 2026-11-30
Área do restaurante e reserva pela planta do salão. Mesclada no PR #9 (código de 29/11). Aguarda o teste de aceitação.

### Adicionado
- Área do restaurante no servidor de reservas: login do dono (senha com hash scrypt, sessão no banco compartilhado), planta do salão, ocupação e tempo de espera das mesas, cadastro de restaurantes selecionados por `npm run conta-restaurante` (CM-034).
- No app: "Sou restaurante parceiro" no login → painel com as reservas do dia (quem reservou, quantas mesas, horário, pessoas, cancelar) e a planta do salão (arrastar, criar, editar e remover mesas; marcar ocupada com tempo de espera) (CM-035).
- O cliente escolhe a mesa direto na planta do salão e informa quantas pessoas vão (CM-035).

### Alterado
- Mensagem da mesa já reservada (409): "Essa mesa já está reservada nesse dia e horário" (CM-033).
- `versionName` 2.2.0 e `versionCode` 7 (CM-035).

## [2.1.0] — 2026-11-27
Projeto único das 3 disciplinas: entra o trabalho de Sistemas Distribuídos (sexta). Mesclada no PR #6. Aguarda o teste de aceitação.

### Adicionado
- Serviço de reservas (`backend-sd/`): balanceador + 3 cópias da API, token do Firebase conferido, reserva duplicada recusada (409), chave do app e limite de pedidos (CM-026).
- Reservas e cancelamentos pelo servidor, com o token do login Google (CM-027).
- Regras do Firestore no projeto e guia de segurança do Firebase (CM-030).
- Relatórios em PDF de cada disciplina em `docs/quinta`, `docs/segunda` e `docs/sexta`, gerados por `docs/fonte_relatorios` (CM-031).

### Alterado
- Sem conexão com o servidor de reservas, a reserva não é feita (CM-027).
- Lista de restaurantes com retry e espera crescente (CM-028); textos novos na reserva e no Perfil (CM-029).
- Documentos por disciplina, CI com o serviço de reservas, `versionName` 2.1.0 e `versionCode` 6 (CM-031).

### Corrigido
- "Minhas reservas" espelha o servidor; reserva antiga do aparelho não se mistura com uma do servidor de mesmo número (CM-032).

## [2.0.1] — 2026-11-26
Correções achadas no teste completo no celular. Mesclada no PR #5. Aguarda o teste de aceitação.

### Corrigido
- Busca ignora acentos, maiúsculas e espaços nas pontas (CM-022).
- Ícones da barra de status legíveis no tema claro (CM-023).
- Girar a tela não apaga o que foi digitado ou escolhido (CM-024).

### Alterado
- `versionName` 2.0.1 e `versionCode` 5 (CM-025).

## [2.0.0] — 2026-11-26
Base trocada pela versão do app feita na disciplina de quinta (Programação e Dispositivos Móveis). Mesclada no PR #4. Aguarda o teste de aceitação.

### Adicionado
- Login com Google de verdade (Firebase) (CM-014).
- Sessão: continua logado ao reabrir o app (CM-015).
- SQLite no aparelho para favoritos, reservas, perfil e foto (CM-016).
- Firestore (nuvem) com login Google (CM-017).
- Aba Mapa com os restaurantes (CM-019).

### Alterado
- Lista de restaurantes: API do Render → cópia salva → lista fixa; Home mostra de onde veio e tem "Tentar de novo" (CM-018, CM-020).
- Reservas ficam no aparelho/nuvem, não mais na API do Render (CM-018).
- `versionName` 2.0.0 e `versionCode` 4 (CM-021).

### Corrigido
- Correção da aba Home depois de "Ver minhas reservas" mantida na nova base (CM-013).

### Removido
- Envio de reservas para a API do Render (CM-018).

## [1.1.1] — 2026-11-25
Correção encontrada no teste no celular. Mesclada no PR #3. Aguarda o teste de aceitação.

### Corrigido
- Depois de "Ver minhas reservas", a aba Home mostrava o Perfil; agora volta à lista de restaurantes (CM-013).

### Alterado
- `versionName` 1.1.1 e `versionCode` 3 (CM-013).

## [1.1.0] — 2026-11-23
Primeira mudança feita por pull request (PRs #1 e #2). Aguarda o teste de aceitação.

### Adicionado
- API do Rota do Sabor (FastAPI + banco de dados) em `backend/`: restaurantes e reservas, com testes automáticos (CM-010).
- Publicação no Render (`render.yaml`): API e banco PostgreSQL em `https://rota-do-sabor-api.onrender.com` (CM-010).
- CI: job de testes da API somado ao do app (CM-010).

### Alterado
- O app lê restaurantes e reservas da API; sem internet usa os dados do aparelho (CM-010).
- `versionName` 1.1.0 e `versionCode` 2 (CM-012).

## [1.0.0] — 2026-10-28
Primeira versão sob controle do Git (estado aprovado do app + preparação do versionamento).

### Adicionado
- 14 restaurantes do Recife com categoria, bairro, endereço, descrição, capa e galeria de fotos reais (CM-003).
- Login, cadastro e botões de login social (CM-007).
- Busca e filtro por categoria; favoritos.
- Reserva de mesa e "Minhas reservas" com cancelamento (CM-004).
- Perfil com dados editáveis e foto da galeria (CM-005).
- "Como chegar" com Google Maps / Waze (CM-006).
- 8 testes unitários.
- Documentos do Projeto N2, CI no GitHub Actions (testes, lint e build do app) e modelo de pull request (CM-009).

### Alterado
- Paleta "Terra do Cariri" nos temas claro e escuro (CM-001).
- Logomarca e ícone do app (CM-002).
- `versionName` passa de "1.0" para "1.0.0"; assinatura de release opcional com chave fora do Git (CM-009).

### Corrigido
- Sair da conta esvazia a pilha de telas e limpa os dados do usuário (CM-008).

[Não lançado]: https://github.com/Louback1903/rota-do-sabor/compare/v2.2.0...main
[2.3.1]: https://github.com/Louback1903/rota-do-sabor/compare/ff761c4...e5e5306
[2.3.0]: https://github.com/Louback1903/rota-do-sabor/compare/v2.2.0...ff761c4
[2.2.0]: https://github.com/Louback1903/rota-do-sabor/compare/v2.1.0...v2.2.0
[2.1.0]: https://github.com/Louback1903/rota-do-sabor/compare/v2.0.1...v2.1.0
[2.0.1]: https://github.com/Louback1903/rota-do-sabor/compare/v2.0.0...v2.0.1
[2.0.0]: https://github.com/Louback1903/rota-do-sabor/compare/v1.1.1...v2.0.0
[1.1.1]: https://github.com/Louback1903/rota-do-sabor/compare/v1.1.0...v1.1.1
[1.1.0]: https://github.com/Louback1903/rota-do-sabor/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/Louback1903/rota-do-sabor/tree/v1.0.0
