# Documento de Controle de Versões — Rota do Sabor

> Formato baseado em: (1) tabela de revisões usada em planos de controle de mudanças acadêmicos
> (versão, autor, motivo, aprovador, data); (2) *Keep a Changelog*; (3) Versionamento Semântico (SemVer).

## 1. Identificação

| Campo | Valor |
|---|---|
| Projeto | Rota do Sabor — guia de restaurantes do Recife (app Android) |
| Pacote | `br.edu.novaroma.rotadosabor` |
| Tecnologia | Kotlin + Jetpack Compose (minSdk 24, targetSdk 36) |
| Responsável | Thiago Louback |
| Disciplina | Configuração e Manutenção de SW — Projeto N2 |
| Público final | Moradores e visitantes do Recife que procuram onde comer; donos de restaurantes que querem divulgar seus estabelecimentos |
| Repositório | https://github.com/Louback1903/rota-do-sabor |
| API publicada (Render) | https://rota-do-sabor-api.onrender.com (documentação em `/docs`) |
| Última atualização deste documento | 2026-11-26 |

## 2. Regra de numeração (SemVer)

Formato `MAJOR.MINOR.PATCH`, com tag no Git `vMAJOR.MINOR.PATCH`:

| Parte | Quando aumenta | Exemplo |
|---|---|---|
| MAJOR | Mudança grande que altera o uso do app (ex.: troca total de layout, login real com servidor) | 1.0.0 → 2.0.0 |
| MINOR | Funcionalidade nova que não quebra o que já existe (ex.: avaliações dos restaurantes) | 1.0.0 → 1.1.0 |
| PATCH | Só correção de bug ou ajuste pequeno de texto/cor | 1.0.0 → 1.0.1 |

No app, `versionName` segue o mesmo número e `versionCode` aumenta de 1 em 1 a cada versão publicada.

## 3. Tabela de revisões (resumo)

| Versão | Data | Autor | Resumo das alterações | Tipos de mudança | Revisor / Aprovador | Status |
|---|---|---|---|---|---|---|
| 1.0.0 | 2026-10-28 | Thiago Louback | Primeira versão completa e aprovada do app: 14 restaurantes, login/cadastro, busca por categoria, favoritos, reserva de mesa, perfil com foto, "Como chegar", tema Terra do Cariri | Interface · Funcionalidade | Aluno (aprovação do app e dos documentos) | Lançada |
| 1.1.0 | 2026-11-23 | Thiago Louback | Primeira mudança feita sob controle do Git: API + banco de dados no Render; o app lê restaurantes e grava/cancela reservas pela API (sem internet usa os dados do aparelho). Sem mudança visual | Back-end · Configuração | Aluno (Pull Request #1 aceito); teste de aceitação pendente | Em revisão |
| 1.1.1 | 2026-11-25 | Thiago Louback | Correção: depois de "Ver minhas reservas", a aba Home voltava a mostrar o Perfil; agora volta à lista de restaurantes. Defeito encontrado no teste no celular (Galaxy A25) | Correção de bug | Aluno (Pull Request); teste de aceitação pendente | Em revisão |
| 2.0.0 | 2026-11-26 | Thiago Louback | Base trocada pela versão feita na disciplina de quinta: login com Google real (Firebase), sessão, SQLite, Firestore, aba Mapa e lista da API com cópia salva no aparelho. Visual aprovado mantido | Funcionalidade · Back-end · Interface · Configuração | Aluno (Pull Request); teste de aceitação pendente | Em revisão |
| 2.0.1 | 2026-11-26 | Thiago Louback | Correções achadas no teste no celular: busca sem diferença de acento/espaço, ícones do topo legíveis no tema claro, e girar a tela não apaga mais o que foi digitado | Correção de bug · Interface | Aluno (Pull Request); teste de aceitação pendente | Em revisão |
| 2.1.0 | 2026-11-27 | Thiago Louback | **Projeto único das 3 disciplinas.** Entra o trabalho da sexta (Sistemas Distribuídos): serviço de reservas com balanceador e 3 cópias, token do Firebase conferido no servidor, reserva duplicada recusada (409) e regras do Firestore mais fortes. A lista de restaurantes continua na API do Render, agora com retry. Documentos separados por disciplina. Corrigido número repetido entre reserva antiga e do servidor | Back-end · Funcionalidade · Interface · Configuração · Correção de bug | Aluno (Pull Request); teste de aceitação pendente | Em revisão |
| 2.2.0 | 2026-11-29 | Thiago Louback | **Área do restaurante.** O dono entra com e-mail e senha, vê quem reservou e quantas mesas, monta a planta do salão e marca mesas ocupadas com tempo de espera. O cliente escolhe a mesa na planta. Mensagem do 409 corrigida | Back-end · Funcionalidade · Interface | Aluno (Pull Request) | Em revisão |

Status possíveis: **Planejada → Em desenvolvimento → Em revisão (Pull Request) → Aprovada → Lançada**.

## 4. Detalhe por versão

### [Não lançado]
_Espaço para registrar o que está sendo feito antes de virar versão. Ao lançar, esta seção vira o número da versão._

---

### [2.2.0] — 2026-11-29
Autor: Thiago Louback   Revisor/Aprovador: Thiago Louback   Pull Request: feature/area-do-restaurante   Tag Git: v2.2.0 (depois do merge)
**Estado:** em revisão.

#### Added (Adicionado)
- **Área do restaurante no servidor** (`backend-sd/src/salao.js`): login do dono, sessão no banco compartilhado, planta do salão, tempo de espera e cadastro de restaurantes selecionados (CM-034).
- **Painel do restaurante no app** (reservas do dia e planta editável) e **reserva pela planta** para o cliente (CM-035).

#### Changed (Alterado)
- Mensagem da mesa já reservada (409) (CM-033); `versionName` 2.2.0 e `versionCode` 7 (CM-035).

#### Observações técnicas
- Mudanças relacionadas: CM-033 a CM-035 (CM-011 em parte).
- Testes: 44 do app + 8 da API do catálogo + 47 do serviço de reservas = **99 testes**, todos passando.
- Testado no Galaxy A25 em 29/11: reserva pela planta (201), login do restaurante (feito pela api-1, painel servido pela api-2 com a mesma sessão), arrastar/criar/remover mesa, marcar ocupada 30 min, cancelar pelo painel, sair; nenhum travamento.
- Banco da 2.1.0 é atualizado sozinho ao ligar o servidor (colunas e tabelas novas; reservas antigas continuam).

---

### [2.1.0] — 2026-11-27
Autor: Thiago Louback   Revisor/Aprovador: Thiago Louback   Pull Request: #6 (feature/ecossistema-2.1.0)   Tag Git: v2.1.0
**Estado:** em revisão — falta o teste de aceitação com um usuário final.

#### Added (Adicionado)
- **Serviço de reservas** (`backend-sd/`, Node.js): balanceador + 3 cópias da API, banco único com transação, verificação do token do Firebase, chave do app e limite de pedidos (CM-026).
- **Reservas pelo servidor** com o token do login Google; reservas da conta trazidas do servidor ao entrar (CM-027).
- **Regras do Firestore** versionadas em `firebase/firestore.rules` e guia de segurança do Firebase (CM-030).

#### Changed (Alterado)
- **Sem conexão com o servidor de reservas a reserva não é feita** (antes ficava só no aparelho): o servidor é quem garante que a mesa não foi de outra pessoa (CM-027).
- Lista de restaurantes com até 3 tentativas e espera crescente (CM-028); novos textos na reserva e no Perfil (CM-029).
- Documentos separados por disciplina (`docs/quinta`, `docs/segunda`, `docs/sexta`), CI com o serviço de reservas, `versionName` 2.1.0 e `versionCode` 6 (CM-031).

#### Fixed (Corrigido)
- Reserva antiga só do aparelho com o mesmo número de uma do servidor: "Minhas reservas" agora espelha o servidor e o cancelamento confere antes de apagar (CM-032).

#### Observações técnicas
- Mudanças relacionadas: CM-026 a CM-032.
- Junção feita por mesclagem de 3 vias (base: app da quinta 2.0; lados: segunda 2.0.1 e sexta). 44 trechos em conflito resolvidos mantendo as duas contribuições — ex.: na tela de reserva ficaram juntos o "girar a tela não apaga a escolha" (segunda, CM-024) e a reserva pelo servidor (sexta, CM-027).
- Testes: 37 do app + 8 da API do catálogo (FastAPI) + 38 do serviço de reservas (Node) = **83 testes**, todos passando; lint sem erros.
- Para reservar, o serviço de reservas precisa estar rodando no PC (`backend-sd`, `npm run cluster`) e o celular alcançando a porta 3000 (cabo USB com `adb reverse tcp:3000 tcp:3000`, ou Wi-Fi com `servidorUrl` no `gradle.properties`).

---

### [2.0.1] — 2026-11-26
Autor: Thiago Louback   Revisor/Aprovador: Thiago Louback   Pull Request: (fix/2.0.1-busca-tema-girar)   Tag Git: v2.0.1
**Estado:** em revisão — falta o teste de aceitação com um usuário final.

#### Fixed (Corrigido)
- **Busca** ignora acentos, maiúsculas e espaços nas pontas: "cafe" acha "Café", "santo antonio" acha "Santo Antônio", "kojima " acha "Kojima" (CM-022).
- **Tema claro:** relógio e ícones da barra de status agora aparecem (escuros sobre o fundo creme) (CM-023).
- **Girar a tela** não apaga mais a busca, a categoria escolhida, o e-mail digitado nem as escolhas da reserva; senhas, de propósito, não são guardadas (CM-024).

#### Changed (Alterado)
- `versionName` 2.0.1 e `versionCode` 5 (CM-025).

#### Observações técnicas
- Testes feitos: 23 testes do app (5 novos da busca) + lint sem erros; APK 2.0.1 instalado por cima do 2.0.0 no Galaxy A25 e reteste dos três defeitos (ver [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)). As configurações do celular (tema, rotação) foram devolvidas como estavam.

---

### [2.0.0] — 2026-11-26
Autor: Thiago Louback   Revisor/Aprovador: Thiago Louback   Pull Request: (feature/base-quinta-2.0.0)   Tag Git: v2.0.0
**Estado:** em revisão — falta o teste de aceitação com um usuário final.
**Por que MAJOR:** entra login real com servidor (Google + Firebase), o exemplo de MAJOR da regra SemVer acima.
**Origem:** o código veio do mesmo app desenvolvido na disciplina de Programação e Dispositivos Móveis (quinta-feira, "versão 2.0"), que já usava a API publicada nesta disciplina. Foi integrado aqui por Pull Request, mantendo o histórico do Git, a API, o CI e os documentos.

#### Added (Adicionado)
- **Login com Google de verdade** (Credential Manager → token → FirebaseAuth): nome, e-mail e foto da conta vão para o Perfil (CM-014).
- **Sessão:** continua logado ao fechar e reabrir o app (CM-015).
- **SQLite no aparelho:** favoritos, reservas, perfil e foto ficam salvos (CM-016).
- **Firestore (nuvem):** com login Google, os dados voltam ao entrar de novo (CM-017).
- **Aba Mapa** (OpenStreetMap) com pinos dos restaurantes (CM-019).

#### Changed (Alterado)
- Lista de restaurantes: API do Render → cópia salva no SQLite → lista fixa; a Home mostra de onde veio e tem "Tentar de novo" (CM-018, CM-020).
- **Reservas** passam a ficar no aparelho/nuvem em vez da API do Render (CM-018).
- Barra inferior com 5 abas (Home, Busca, Mapa, Favoritos, Perfil) (CM-019).
- `versionName` 2.0.0 e `versionCode` 4; `google-services.json` fora do Git (CM-021).

#### Fixed (Corrigido)
- A correção da aba Home depois de "Ver minhas reservas" (CM-013) foi mantida: não existia no código de quinta e foi reaplicada.

#### Removed (Removido)
- Envio de reservas para a API do Render e a sincronização feita na 1.1.0 (`ApiRotaDoSabor`, `SincronizadorReservas`).

#### Observações técnicas
- Mudanças relacionadas: CM-013, CM-014 a CM-021.
- Testes feitos: 18 testes do app + lint passaram; APK 2.0.0 assinado instalado por cima do 1.1.1 no Galaxy A25 (Android 16). Conferido no aparelho: lista vinda do servidor, aba Mapa e pino abrindo os Detalhes, reserva + "Ver minhas reservas" + aba Home (CM-013), sessão e reserva mantidas ao fechar e reabrir, modo avião ("última lista salva") e "Tentar de novo", Sair + Voltar.
- **Login com Google no APK de release:** a SHA-1 e a SHA-256 da chave de release foram cadastradas no Firebase em 26/11/2026 (ver [DEPLOY.md](DEPLOY.md)); com o `google-services.json` novo, o aluno entrou com a própria conta Google no Galaxy A25 e o Perfil mostrou os dados da conta (nuvem ativa).

---

### [1.1.1] — 2026-11-25
Autor: Thiago Louback   Revisor/Aprovador: Thiago Louback   Pull Request: (fix/cm-013-aba-home)   Tag Git: v1.1.1
**Estado:** em revisão — falta o teste de aceitação com um usuário final.

#### Fixed (Corrigido)
- **Aba Home depois de uma reserva:** ao confirmar uma reserva e tocar em "Ver minhas reservas", a aba Home mostrava o Perfil em vez da lista de restaurantes (só o botão Voltar do celular resolvia). Agora a aba Home sempre volta à lista. O defeito já existia na 1.0.0 e foi achado no teste no aparelho (CM-013).

#### Changed (Alterado)
- `versionName` 1.1.1 e `versionCode` 3. Nenhuma tela, cor ou texto mudou.

#### Observações técnicas
- Mudanças relacionadas: CM-013.
- Testes feitos: 16 testes do app + lint passaram; APK 1.1.1 instalado por cima do 1.1.0 no Galaxy A25 (Android 16) — a atualização manteve a assinatura; o caminho do defeito foi repetido e a aba Home mostrou a lista; as 4 abas e o botão Voltar foram conferidos.
- Roteiro completo do teste no aparelho: [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md).

---

### [1.1.0] — 2026-11-23
Autor: Thiago Louback   Revisor/Aprovador: Thiago Louback   Pull Request: #1 (aceito) + PR de release   Tag Git: v1.1.0
**Estado:** em revisão — falta o teste de aceitação com um usuário final (docs/segunda/TESTE_DE_ACEITACAO.md). Só passa a *Lançada* depois dele.

#### Added (Adicionado)
- **API do Rota do Sabor** (Python, FastAPI) em `backend/`: lista de restaurantes (com filtro por categoria), opções de reserva, criar, listar e cancelar reservas.
- **Banco de dados** SQLite no computador (testes) e PostgreSQL no Render; os 14 restaurantes entram no banco na primeira execução.
- **Publicação no Render** (`render.yaml`): API e banco criados de uma vez; endereço `https://rota-do-sabor-api.onrender.com`.
- **Integração contínua** (GitHub Actions): testes, lint e build do app + testes da API a cada Pull Request.
- **Testes automáticos:** 8 da API e 8 novos no app (16 no total).

#### Changed (Alterado)
- O app passa a ler os restaurantes e as reservas da API; reservas ficam guardadas no servidor, ligadas ao e-mail do usuário. **Sem internet (ou com a API fora do ar), o app continua com os dados do aparelho**, como na 1.0.0.
- App ganha a permissão de internet; `versionName` 1.1.0 e `versionCode` 2.
- Nenhuma tela, cor ou texto foi alterado.

#### Fixed (Corrigido)
- Nada nesta versão. (Durante o desenvolvimento, o CI falhava porque o `gradlew` não era executável no Linux; corrigido antes do merge.)

#### Observações técnicas
- Plano gratuito do Render: a API "dorme" sem uso (primeira resposta leva ~1 min) e o banco gratuito expira depois de algumas semanas.
- Ainda não há login real no servidor: a reserva é ligada ao e-mail informado no app (candidato a versão futura).
- Mudanças relacionadas (Controle de Mudanças): CM-010, CM-012.
- Testes feitos: 8 testes da API + 16 do app passaram; CI do PR #1 verde; API publicada conferida (`/saude`, `/restaurantes`). Teste no celular e teste de aceitação: pendentes.

---

### [1.0.0] — 2026-10-28
**Estado:** baseline do projeto (commit `Baseline`, tag `baseline-aprovado`) + preparação do controle de versões (CM-009: `versionName` passa de "1.0" para "1.0.0"; sem mudança visual). O app foi desenvolvido e aprovado **antes** de existir controle de versões no Git;
por isso esta versão reúne tudo num único marco, sem inventar versões intermediárias.

#### Added (Adicionado)
- **Restaurantes:** 14 restaurantes do Recife (ex.: Parraxaxá, Tio Pepe, Bargaço, Leite, Yokocho, Café Tokyo's), cada um com categoria, bairro, endereço, descrição, foto de capa e galeria de fotos reais.
- **Categorias:** Frutos do Mar, Nordestina, Doceria, Bar, Pizza, Hambúrguer, Japonesa, entre outras, com filtro por categoria.
- **Telas:** Login, Cadastro, Início (Home), Busca, Detalhes do restaurante, Reserva, Favoritos e Perfil, com barra de navegação inferior.
- **Login e cadastro** com e-mail, mais botões de login social (Google, Facebook, Apple) — sem servidor: os dados ficam só na memória do app.
- **Favoritos:** marcar/desmarcar restaurante, lista própria de favoritos.
- **Reserva de mesa:** escolha de dia (6 opções), horário e tipo de mesa; lista "Minhas reservas" no perfil com opção de cancelar.
- **Perfil:** editar nome, telefone e endereço; adicionar, alterar e remover foto da galeria do celular; botão Sair.
- **Como chegar:** abre a rota no Google Maps (com opção de Waze).
- **Testes automatizados:** 8 testes unitários (login, favoritos, perfil, reservas, logout, consistência dos dados dos restaurantes).

#### Changed (Alterado)
- **Paleta "Terra do Cariri"** (terracota, oliva e dourado) aplicada nos temas claro e escuro, com contraste de texto acima de 4,5:1 para facilitar a leitura de quem tem baixa visão.
- Fotos reais dos restaurantes no lugar de imagens de exemplo; logomarca "Rota do Sabor" e ícone do app.

#### Fixed (Corrigido)
- **Sair da conta:** ao sair, a pilha de telas é esvaziada (`popUpTo(0)`), então o botão Voltar não reabre telas de quem estava logado.
- **Logout** limpa foto, dados do perfil, favoritos e reservas.

#### Observações técnicas
- Sem banco de dados e sem API: todo o estado fica em memória (`AppState`) e é perdido ao fechar o app. Isto está registrado como limitação conhecida da v1.0.0 (candidata a uma versão futura — mudança do tipo *Back-end*).
- Bibliotecas: Jetpack Compose (Material 3), Navigation Compose, ícones Material estendidos.

---

### Modelo para as próximas versões (copiar e preencher)

```
### [X.Y.Z] — AAAA-MM-DD
Autor: ______   Revisor/Aprovador: ______   Pull Request: #__   Tag Git: vX.Y.Z

#### Added      - (funcionalidade nova)
#### Changed    - (alteração em algo que já existia — ex.: layout, cor, texto)
#### Fixed      - (bug corrigido)
#### Removed    - (algo que saiu)
Mudanças relacionadas (IDs do Controle de Mudanças): CM-__, CM-__
Testes feitos: ______ (unitários passaram? teste de aceitação feito por quem?)
```

## 5. Ligação com os outros documentos
- Cada item de uma versão aponta para o(s) ID(s) do **Controle de Mudanças** (`CM-001`, `CM-002`...), em [CONTROLE_DE_MUDANCAS.md](CONTROLE_DE_MUDANCAS.md), que classifica a mudança como *Interface*, *Back-end*, *Correção de bug* ou *Adição de funcionalidade*.
- Cada versão corresponde a uma **tag do Git** (`v1.0.0`...) e, quando houver, a uma **Release** no GitHub.
- A versão só é marcada como **Lançada** depois do teste de aceitação (usuário final aprova).
