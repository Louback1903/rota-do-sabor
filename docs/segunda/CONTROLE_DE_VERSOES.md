# Documento de Controle de Versões — Rota do Sabor

Este documento registra **cada versão do app** e **o que mudou em cada uma**. Ele é um dos dois documentos pedidos na N2 de Configuração e Manutenção de Software. O outro é o [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md).

| Base do formato | O que aproveitamos |
|---|---|
| Tabela de revisões de planos de controle de mudanças | Versão, autor, motivo, aprovador e data |
| **Keep a Changelog** (padrão de registro de alterações) | Alterações separadas em Adicionado, Alterado, Corrigido e Removido |
| **SemVer** (Versionamento Semântico) | Regra para numerar as versões |

## 1. Identificação

| Campo | Valor |
|---|---|
| Projeto | Rota do Sabor — guia de restaurantes do Recife (app Android) |
| Pacote | `br.edu.novaroma.rotadosabor` |
| Tecnologia | Kotlin + Jetpack Compose (minSdk 24, targetSdk 36) |
| Responsável | Thiago Louback |
| Disciplina | Configuração e Manutenção de Software — Projeto N2 |
| Público final | Moradores e visitantes do Recife que procuram onde comer; donos de restaurantes que querem divulgar seus estabelecimentos |
| Repositório | https://github.com/Louback1903/rota-do-sabor |
| API publicada (Render) | https://rota-do-sabor-api.onrender.com (documentação em `/docs`) |
| Última atualização deste documento | 2026-11-30 |

## 2. Como numeramos as versões (SemVer)

O número tem o formato `MAJOR.MINOR.PATCH`. Cada versão também ganha uma **tag** no Git (uma etiqueta fixa num ponto do histórico), no formato `vMAJOR.MINOR.PATCH`.

| Parte | Quando aumenta | Exemplo |
|---|---|---|
| MAJOR | Mudança grande, que altera o uso do app (ex.: troca total de layout, login real com servidor) | 1.0.0 → 2.0.0 |
| MINOR | Funcionalidade nova que não quebra o que já existe (ex.: avaliações dos restaurantes) | 1.0.0 → 1.1.0 |
| PATCH | Só correção de bug ou ajuste pequeno de texto ou cor | 1.0.0 → 1.0.1 |

| Campo no app | Regra |
|---|---|
| `versionName` | Segue o mesmo número da versão (ex.: 2.2.0) |
| `versionCode` | Número inteiro que sobe de 1 em 1 a cada versão publicada (hoje: 7) |

## 3. Situação de uma versão

| Situação | O que significa |
|---|---|
| Planejada | Ideia aprovada, ainda não começou |
| Em desenvolvimento | Sendo feita num ramo próprio |
| Em revisão | Aberta em **Pull Request** (pedido para juntar o ramo ao principal, com revisão e testes automáticos) |
| Aprovada | Passou na revisão e no teste de aceitação |
| Lançada | Publicada para o usuário final |

Regra do projeto: uma versão só vira **Lançada** depois do teste de aceitação com o usuário final ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)).

## 4. Tabela de revisões (resumo)

| Versão | Data | Resumo das alterações | Tipos de mudança | PR / Tag | Situação |
|---|---|---|---|---|---|
| 1.0.0 | 2026-10-28 | Primeira versão completa e aprovada: 14 restaurantes, login e cadastro, busca por categoria, favoritos, reserva, perfil com foto, "Como chegar", tema Terra do Cariri | Interface, Funcionalidade | tag `baseline-aprovado` e `v1.0.0` | Lançada |
| 1.1.0 | 2026-11-23 | Primeira mudança sob controle do Git: API e banco de dados no Render; o app lê restaurantes e grava reservas pela API. Sem mudança visual | Back-end, Configuração | PR #1 · `v1.1.0` | Em revisão |
| 1.1.1 | 2026-11-25 | Correção: depois de "Ver minhas reservas", a aba Home voltava a mostrar o Perfil | Correção de bug | `fix/cm-013-aba-home` · `v1.1.1` | Em revisão |
| 2.0.0 | 2026-11-26 | Base trocada pela versão da quinta: login Google real (Firebase), sessão, SQLite, Firestore, aba Mapa e lista da API com cópia no aparelho | Funcionalidade, Back-end, Interface, Configuração | `feature/base-quinta-2.0.0` · `v2.0.0` | Em revisão |
| 2.0.1 | 2026-11-26 | Correções do teste no celular: busca sem acento, ícones do topo no tema claro, girar a tela sem perder o que foi digitado | Correção de bug, Interface | `fix/2.0.1-busca-tema-girar` · `v2.0.1` | Em revisão |
| 2.1.0 | 2026-11-27 | Projeto único das 3 disciplinas: serviço de reservas distribuído (sexta), token do Firebase conferido no servidor, reserva duplicada recusada (409), regras do Firestore mais fortes | Back-end, Funcionalidade, Interface, Configuração, Correção de bug | PR #6 · `v2.1.0` | Em revisão |
| 2.2.0 | 2026-11-29 | Área do restaurante (painel, reservas do dia, planta do salão) e reserva do cliente pela planta | Back-end, Funcionalidade, Interface | PR #9 · `v2.2.0` | Em revisão |
| 2.3.0 | 2026-11-30 | Serviço de reservas na nuvem (Render): o app reserva por qualquer rede, sem cabo nem PC ligado | Back-end, Configuração | `feature/reservas-na-nuvem` | Em desenvolvimento |

Autor de todas as versões: Thiago Louback. Revisão e aprovação técnica: o próprio aluno, nos Pull Requests.

## 5. Detalhe por versão

### [Não lançado]

Espaço para anotar o que está sendo feito antes de virar versão. Ao lançar, esta seção recebe o número da versão.

---

### [2.3.0] — em desenvolvimento (previsto para 03/12/2026)

| Campo | Valor |
|---|---|
| Autor | Thiago Louback |
| Ramo | `feature/reservas-na-nuvem` |
| Mudanças | CM-037, CM-038 |
| Situação | Em desenvolvimento: falta criar o serviço no Render e testar no celular fora do cabo |

#### Adicionado
- **Serviço de reservas no Render** (balanceador + 3 cópias), no mesmo `render.yaml` da API do catálogo (CM-037).
- O app "acorda" o serviço ao abrir, porque no plano gratuito ele dorme sem uso (CM-038).

#### Alterado
- Endereço padrão das reservas: nuvem em vez de `127.0.0.1:3000` pelo cabo (CM-038).
- Limite de pedidos conta pelo IP real de cada pessoa atrás do proxy do Render (CM-037).
- Tempo limite dos pedidos do app: 8 s (CM-038). `versionName` 2.3.0 e `versionCode` 8.

#### Testes
- 48 testes do serviço (1 novo, limite atrás de proxy) e 44 do app passando.

---

### [2.2.0] — 2026-11-29

| Campo | Valor |
|---|---|
| Autor | Thiago Louback |
| Revisor / Aprovador | Thiago Louback |
| Pull Request | #9 (`feature/area-do-restaurante`) |
| Tag | `v2.2.0` |
| Situação | Em revisão |
| Mudanças ligadas | CM-033 a CM-035 (CM-011 em parte) |

#### Adicionado

- **Área do restaurante no servidor** (`backend-sd/src/salao.js`): login do dono, sessão no banco compartilhado, planta do salão, tempo de espera e cadastro de restaurantes selecionados (CM-034).
- **Painel do restaurante no app** (reservas do dia e planta editável) e **reserva pela planta** para o cliente (CM-035).

#### Alterado

- Mensagem da mesa já reservada (409) (CM-033).
- `versionName` 2.2.0 e `versionCode` 7 (CM-035).

#### Observações técnicas

| Item | Detalhe |
|---|---|
| Testes | 44 do app + 8 da API do catálogo + 47 do serviço de reservas = **99 testes**, todos passando |
| Teste no Galaxy A25 (29/11) | Reserva pela planta (201); login do restaurante feito pela api-1 e painel servido pela api-2 com a mesma sessão; arrastar, criar e remover mesa; marcar ocupada 30 min; cancelar pelo painel; sair. Nenhum travamento |
| Banco de dados | O banco da 2.1.0 é atualizado sozinho ao ligar o servidor (colunas e tabelas novas; reservas antigas continuam) |

---

### [2.1.0] — 2026-11-27

| Campo | Valor |
|---|---|
| Autor | Thiago Louback |
| Revisor / Aprovador | Thiago Louback |
| Pull Request | #6 (`feature/ecossistema-2.1.0`) |
| Tag | `v2.1.0` |
| Situação | Em revisão — falta o teste de aceitação com um usuário final |
| Mudanças ligadas | CM-026 a CM-032 |

#### Adicionado

- **Serviço de reservas** (`backend-sd/`, Node.js): balanceador + 3 cópias da API, banco único com transação, verificação do token do Firebase, chave do app e limite de pedidos (CM-026).
- **Reservas pelo servidor** usando o token do login Google; as reservas da conta são trazidas do servidor ao entrar (CM-027).
- **Regras do Firestore** versionadas em `firebase/firestore.rules` e guia de segurança do Firebase (CM-030).

#### Alterado

- **Sem conexão com o servidor de reservas, a reserva não é feita.** Antes ela ficava só no aparelho. Agora é o servidor quem garante que a mesa não foi de outra pessoa (CM-027).
- Lista de restaurantes com até 3 tentativas e espera crescente (CM-028).
- Novos textos na reserva e no Perfil (CM-029).
- Documentos separados por disciplina (`docs/quinta`, `docs/segunda`, `docs/sexta`), CI com o serviço de reservas, `versionName` 2.1.0 e `versionCode` 6 (CM-031).

#### Corrigido

- Reserva antiga, só do aparelho, com o mesmo número de uma reserva do servidor. Agora "Minhas reservas" espelha o servidor e o cancelamento confere antes de apagar (CM-032).

#### Observações técnicas

| Item | Detalhe |
|---|---|
| Como as 3 disciplinas foram juntadas | **Mesclagem de 3 vias** (junta dois lados a partir de um ancestral comum). Base: app da quinta 2.0; lados: segunda 2.0.1 e sexta. 44 trechos em conflito foram resolvidos mantendo as duas contribuições |
| Exemplo de conflito resolvido | Na tela de reserva ficaram juntos o "girar a tela não apaga a escolha" (segunda, CM-024) e a reserva pelo servidor (sexta, CM-027) |
| Testes | 37 do app + 8 da API do catálogo (FastAPI) + 38 do serviço de reservas (Node) = **83 testes**, todos passando; lint sem erros |
| Para reservar | O serviço de reservas precisa estar rodando no PC (`backend-sd`, `npm run cluster`) e o celular precisa alcançar a porta 3000 (cabo USB com `adb reverse tcp:3000 tcp:3000`, ou Wi-Fi com `servidorUrl` no `gradle.properties`) |

---

### [2.0.1] — 2026-11-26

| Campo | Valor |
|---|---|
| Autor | Thiago Louback |
| Revisor / Aprovador | Thiago Louback |
| Pull Request | ramo `fix/2.0.1-busca-tema-girar` |
| Tag | `v2.0.1` |
| Situação | Em revisão — falta o teste de aceitação com um usuário final |
| Mudanças ligadas | CM-022 a CM-025 |

#### Corrigido

- **Busca** ignora acentos, maiúsculas e espaços nas pontas: "cafe" acha "Café", "santo antonio" acha "Santo Antônio", "kojima " acha "Kojima" (CM-022).
- **Tema claro:** relógio e ícones da barra de status agora aparecem, escuros sobre o fundo creme (CM-023).
- **Girar a tela** não apaga mais a busca, a categoria escolhida, o e-mail digitado nem as escolhas da reserva. As senhas, de propósito, não são guardadas (CM-024).

#### Alterado

- `versionName` 2.0.1 e `versionCode` 5 (CM-025).

#### Observações técnicas

| Item | Detalhe |
|---|---|
| Testes | 23 testes do app (5 novos da busca) + lint sem erros |
| Teste no aparelho | APK 2.0.1 instalado por cima do 2.0.0 no Galaxy A25 e reteste dos três defeitos ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)) |
| Cuidado com o aparelho | As configurações do celular (tema, rotação) foram devolvidas como estavam |

---

### [2.0.0] — 2026-11-26

| Campo | Valor |
|---|---|
| Autor | Thiago Louback |
| Revisor / Aprovador | Thiago Louback |
| Pull Request | ramo `feature/base-quinta-2.0.0` |
| Tag | `v2.0.0` |
| Situação | Em revisão — falta o teste de aceitação com um usuário final |
| Mudanças ligadas | CM-013, CM-014 a CM-021 |
| Por que MAJOR | Entra login real com servidor (Google + Firebase), que é o exemplo de MAJOR da regra SemVer acima |
| Origem do código | App desenvolvido na disciplina de Programação e Dispositivos Móveis (quinta-feira, "versão 2.0"), que já usava a API publicada nesta disciplina. Foi integrado por Pull Request, mantendo histórico, API, CI e documentos |

#### Adicionado

- **Login com Google de verdade** (Credential Manager → token → FirebaseAuth): nome, e-mail e foto da conta vão para o Perfil (CM-014).
- **Sessão:** continua logado ao fechar e reabrir o app (CM-015).
- **SQLite no aparelho:** favoritos, reservas, perfil e foto ficam salvos (CM-016).
- **Firestore (nuvem):** com login Google, os dados voltam ao entrar de novo (CM-017).
- **Aba Mapa** (OpenStreetMap) com pinos dos restaurantes (CM-019).

#### Alterado

- Lista de restaurantes: API do Render → cópia salva no SQLite → lista fixa. A Home mostra de onde veio a lista e tem "Tentar de novo" (CM-018, CM-020).
- **Reservas** passam a ficar no aparelho e na nuvem, em vez da API do Render (CM-018).
- Barra inferior com 5 abas: Home, Busca, Mapa, Favoritos, Perfil (CM-019).
- `versionName` 2.0.0 e `versionCode` 4; `google-services.json` fora do Git (CM-021).

#### Corrigido

- A correção da aba Home depois de "Ver minhas reservas" (CM-013) foi mantida. Ela não existia no código de quinta e foi reaplicada.

#### Removido

- Envio de reservas para a API do Render e a sincronização feita na 1.1.0 (`ApiRotaDoSabor`, `SincronizadorReservas`).

#### Observações técnicas

| Item | Detalhe |
|---|---|
| Testes | 18 testes do app + lint passaram |
| Instalação | APK 2.0.0 assinado instalado por cima do 1.1.1 no Galaxy A25 (Android 16) |
| Conferido no aparelho | Lista vinda do servidor; aba Mapa e pino abrindo os Detalhes; reserva + "Ver minhas reservas" + aba Home (CM-013); sessão e reserva mantidas ao fechar e reabrir; modo avião ("última lista salva") e "Tentar de novo"; Sair + Voltar |
| Login Google no APK de release | SHA-1 e SHA-256 da chave de release cadastradas no Firebase em 26/11/2026 ([DEPLOY.md](DEPLOY.md)). Com o `google-services.json` novo, o aluno entrou com a própria conta Google no Galaxy A25 e o Perfil mostrou os dados da conta (nuvem ativa) |

---

### [1.1.1] — 2026-11-25

| Campo | Valor |
|---|---|
| Autor | Thiago Louback |
| Revisor / Aprovador | Thiago Louback |
| Pull Request | ramo `fix/cm-013-aba-home` |
| Tag | `v1.1.1` |
| Situação | Em revisão — falta o teste de aceitação com um usuário final |
| Mudanças ligadas | CM-013 |

#### Corrigido

- **Aba Home depois de uma reserva:** ao confirmar uma reserva e tocar em "Ver minhas reservas", a aba Home mostrava o Perfil em vez da lista de restaurantes (só o Voltar do celular resolvia). Agora a aba Home sempre volta à lista. O defeito já existia na 1.0.0 e foi achado no teste no aparelho (CM-013).

#### Alterado

- `versionName` 1.1.1 e `versionCode` 3. Nenhuma tela, cor ou texto mudou.

#### Observações técnicas

| Item | Detalhe |
|---|---|
| Testes | 16 testes do app + lint passaram |
| Instalação | APK 1.1.1 instalado por cima do 1.1.0 no Galaxy A25 (Android 16); a atualização manteve a assinatura |
| Reteste | O caminho do defeito foi repetido e a aba Home mostrou a lista; as 4 abas e o botão Voltar foram conferidos |
| Roteiro completo | [TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md) |

---

### [1.1.0] — 2026-11-23

| Campo | Valor |
|---|---|
| Autor | Thiago Louback |
| Revisor / Aprovador | Thiago Louback |
| Pull Request | #1 (aceito) + PR de release |
| Tag | `v1.1.0` |
| Situação | Em revisão — falta o teste de aceitação com um usuário final. Só passa a Lançada depois dele |
| Mudanças ligadas | CM-010, CM-012 |

#### Adicionado

- **API do Rota do Sabor** (Python, FastAPI) em `backend/`: lista de restaurantes (com filtro por categoria), opções de reserva, criar, listar e cancelar reservas.
- **Banco de dados:** SQLite no computador (testes) e PostgreSQL no Render. Os 14 restaurantes entram no banco na primeira execução.
- **Publicação no Render** (`render.yaml`): API e banco criados de uma vez, no endereço `https://rota-do-sabor-api.onrender.com`.
- **Integração contínua** (GitHub Actions): testes, lint e build do app + testes da API a cada Pull Request.
- **Testes automáticos:** 8 da API e 8 novos no app (16 no total).

#### Alterado

- O app passa a ler os restaurantes e as reservas da API. As reservas ficam no servidor, ligadas ao e-mail do usuário.
- **Sem internet, ou com a API fora do ar, o app continua com os dados do aparelho**, como na 1.0.0.
- O app ganha a permissão de internet; `versionName` 1.1.0 e `versionCode` 2.
- Nenhuma tela, cor ou texto foi alterado.

#### Corrigido

- Nada nesta versão. Durante o desenvolvimento, o CI falhava porque o `gradlew` não era executável no Linux; isso foi corrigido antes do merge.

#### Observações técnicas

| Item | Detalhe |
|---|---|
| Plano gratuito do Render | A API "dorme" sem uso (a primeira resposta leva cerca de 1 minuto) e o banco gratuito expira depois de algumas semanas |
| Limitação | Ainda não havia login real no servidor: a reserva era ligada ao e-mail informado no app (resolvido depois, na 2.0.0 e 2.1.0) |
| Testes | 8 testes da API + 16 do app passaram; CI do PR #1 verde; API publicada conferida (`/saude`, `/restaurantes`) |

---

### [1.0.0] — 2026-10-28

| Campo | Valor |
|---|---|
| Marco no Git | commit `Baseline`, tag `baseline-aprovado` |
| Situação | Lançada (versão aprovada na primeira unidade) |
| Mudanças ligadas | CM-001 a CM-009 |
| Observação | O app foi desenvolvido e aprovado **antes** de existir controle de versões no Git. Por isso esta versão reúne tudo num único marco, sem inventar versões intermediárias. A preparação (CM-009) só mudou o `versionName` de "1.0" para "1.0.0", sem mudança visual |

#### Adicionado

- **Restaurantes:** 14 restaurantes do Recife (ex.: Parraxaxá, Tio Pepe, Bargaço, Leite, Yokocho, Café Tokyo's), com categoria, bairro, endereço, descrição, foto de capa e galeria de fotos reais.
- **Categorias:** Frutos do Mar, Nordestina, Doceria, Bar, Pizza, Hambúrguer, Japonesa, entre outras, com filtro por categoria.
- **Telas:** Login, Cadastro, Início (Home), Busca, Detalhes, Reserva, Favoritos e Perfil, com barra de navegação inferior.
- **Login e cadastro** com e-mail, mais botões de login social (Google, Facebook, Apple), ainda sem servidor: os dados ficavam só na memória do app.
- **Favoritos:** marcar e desmarcar restaurante, com lista própria.
- **Reserva de mesa:** dia (6 opções), horário e tipo de mesa; lista "Minhas reservas" no Perfil com opção de cancelar.
- **Perfil:** editar nome, telefone e endereço; adicionar, alterar e remover foto da galeria; botão Sair.
- **Como chegar:** abre a rota no Google Maps (com opção de Waze).
- **Testes automatizados:** 8 testes unitários (login, favoritos, perfil, reservas, logout, consistência dos dados).

#### Alterado

- **Paleta "Terra do Cariri"** (terracota, oliva e dourado) nos temas claro e escuro, com contraste de texto acima de 4,5:1 para quem tem baixa visão.
- Fotos reais dos restaurantes no lugar de imagens de exemplo; logomarca "Rota do Sabor" e ícone do app.

#### Corrigido

- **Sair da conta:** a pilha de telas é esvaziada (`popUpTo(0)`), então o botão Voltar não reabre telas de quem estava logado.
- **Logout** limpa foto, perfil, favoritos e reservas.

#### Observações técnicas

| Item | Detalhe |
|---|---|
| Armazenamento | Sem banco de dados e sem API: o estado ficava em memória (`AppState`) e era perdido ao fechar o app. Limitação resolvida a partir da 1.1.0 (mudança do tipo Back-end) |
| Bibliotecas | Jetpack Compose (Material 3), Navigation Compose, ícones Material estendidos |

---

## 6. Modelo para as próximas versões

```text
### [X.Y.Z] — AAAA-MM-DD
Autor: ______   Revisor/Aprovador: ______   Pull Request: #__   Tag Git: vX.Y.Z

#### Adicionado   - (funcionalidade nova)
#### Alterado     - (mudança em algo que já existia: layout, cor, texto)
#### Corrigido    - (bug corrigido)
#### Removido     - (algo que saiu)
Mudanças ligadas (Controle de Mudanças): CM-__, CM-__
Testes feitos: ______ (unitários passaram? aceitação feita por quem?)
```

## 7. Ligação com os outros documentos

| Ligação | Como funciona |
|---|---|
| Versão → Controle de Mudanças | Cada item de uma versão cita o ID da mudança (`CM-001`, `CM-002`...) em [CONTROLE_DE_MUDANCAS.md](CONTROLE_DE_MUDANCAS.md), onde ela é classificada como Interface, Back-end, Correção de bug ou Adição de funcionalidade |
| Versão → Git | Cada versão corresponde a uma tag (`v1.0.0`...) e, quando houver, a uma **Release** no GitHub (página de download da versão) |
| Versão → Teste de aceitação | A versão só vira Lançada depois que o usuário final aprova ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)) |
| Versão → CHANGELOG | O [CHANGELOG.md](../../CHANGELOG.md) na raiz traz o mesmo histórico, em formato curto |
