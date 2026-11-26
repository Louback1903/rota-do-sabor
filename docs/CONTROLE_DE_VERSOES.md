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
| Última atualização deste documento | 2026-11-25 |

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
| 1.2.0 | _(prevista)_ | Thiago Louback | _(próxima mudança, ex.: área do dono do restaurante — CM-011)_ | _(a definir)_ | _(a definir)_ | Planejada |

Status possíveis: **Planejada → Em desenvolvimento → Em revisão (Pull Request) → Aprovada → Lançada**.

## 4. Detalhe por versão

### [Não lançado]
_Espaço para registrar o que está sendo feito antes de virar versão. Ao lançar, esta seção vira o número da versão._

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
**Estado:** em revisão — falta o teste de aceitação com um usuário final (docs/TESTE_DE_ACEITACAO.md). Só passa a *Lançada* depois dele.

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
