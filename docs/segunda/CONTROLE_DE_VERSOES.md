# Documento de Controle de Versões — Rota do Sabor

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)

Objetivo: listar cada versão do app (número, data, pull request, tag, status) e as alterações de cada uma.

## Em poucas palavras

- Cada versão tem um número no formato **MAJOR.MINOR.PATCH** (ex.: 2.3.1). O primeiro número sobe em mudança grande, o segundo em função nova e o terceiro em correção.
- São **9 versões**, da 1.0.0 (app aprovado na 1ª unidade) à 2.3.1 (ajustes pedidos pelos testadores).
- Para cada versão, a seção 4 diz o que foi **Adicionado**, **Alterado**, **Corrigido** e **Removido**, com o ID da mudança (`CM-0XX`) que leva ao [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md).
- Cada versão fechada tem uma **tag** no Git (etiqueta fixa no commit), que permite abrir o código exatamente como estava.

## Resumo

| Campo | Valor |
|---|---|
| Projeto | Rota do Sabor — guia de restaurantes do Recife (app Android) |
| Pacote | `br.edu.novaroma.rotadosabor` |
| Tecnologia | Kotlin + Jetpack Compose (minSdk 24, targetSdk 36) |
| Responsável | Thiago Louback (autor, revisor e aprovador técnico nos PRs) |
| Disciplina | Configuração e Manutenção de Sistemas Cloud — Projeto N2 |
| Público final | Moradores e visitantes do Recife que procuram onde comer; donos de restaurantes |
| Versão atual | 2.3.1 (`versionCode` 9), PR [#13](https://github.com/Louback1903/rota-do-sabor/pull/13) mesclado em 01/12/2026 (merge [`ee9e52f`](https://github.com/Louback1903/rota-do-sabor/commit/ee9e52f)) |
| Tags existentes | `baseline-aprovado`, `v1.0.0`, `v1.1.0`, `v1.1.1`, `v2.0.0`, `v2.0.1`, `v2.1.0`, `v2.2.0`, `v2.3.0`, `v2.3.1` ([lista no GitHub](https://github.com/Louback1903/rota-do-sabor/tags)) |
| Formato | SemVer + Keep a Changelog (Adicionado, Alterado, Corrigido, Removido) |
| Repositório | https://github.com/Louback1903/rota-do-sabor |
| Última atualização | 2026-12-01 |

## 1. Regra de numeração (SemVer)

**SemVer** (versionamento semântico) usa `MAJOR.MINOR.PATCH`, e cada versão recebe uma **tag** Git `vMAJOR.MINOR.PATCH`.

| Parte | Sobe quando | Exemplo |
|---|---|---|
| MAJOR | Mudança que altera o uso do app (ex.: login real com servidor) | 1.1.1 → 2.0.0 |
| MINOR | Funcionalidade nova compatível com o que existe | 2.1.0 → 2.2.0 |
| PATCH | Só correção de bug ou ajuste pequeno de texto/cor | 2.3.0 → 2.3.1 |

| Campo no `app/build.gradle.kts` | Regra | Valor atual |
|---|---|---|
| `versionName` | Igual ao número SemVer | `2.3.1` |
| `versionCode` | Inteiro que sobe +1 a cada versão publicada | `9` |

## 2. Status de uma versão

| Status | Critério |
|---|---|
| Planejada | Aprovada como ideia, não iniciada |
| Em desenvolvimento | Em andamento num branch |
| Em revisão | Pronta e revisada no **pull request** (PR), mesclada ou a mesclar; falta o teste de aceitação |
| Aprovada | Passou na revisão e no teste de aceitação |
| Lançada | Publicada para o usuário final |

Regra: só vira **Lançada** depois do teste de aceitação com o usuário final ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)). A 1.0.0 é a exceção: foi aprovada pelo professor na 1ª unidade, antes do Git.

## 3. Tabela de revisões

| Versão | Data | Resumo | Tipos | PR | Tag | versionCode | Status |
|---|---|---|---|---|---|---|---|
| 1.0.0 | 2026-10-28 | App aprovado na 1ª unidade (14 restaurantes, login, busca, favoritos, reserva, perfil, "Como chegar", tema Terra do Cariri) + SemVer, documentos e CI | Interface, Funcionalidade, Correção, Config. | Merge local, sem PR | [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado), [`v1.0.0`](https://github.com/Louback1903/rota-do-sabor/tree/v1.0.0) | 1 | Lançada |
| 1.1.0 | 2026-11-23 | API + banco de dados no Render; app lê restaurantes e grava reservas pela API | Back-end, Config. | [#1](https://github.com/Louback1903/rota-do-sabor/pull/1), [#2](https://github.com/Louback1903/rota-do-sabor/pull/2) | [`v1.1.0`](https://github.com/Louback1903/rota-do-sabor/tree/v1.1.0) | 2 | Em revisão |
| 1.1.1 | 2026-11-25 | Aba Home voltava ao Perfil após "Ver minhas reservas" | Correção | [#3](https://github.com/Louback1903/rota-do-sabor/pull/3) | [`v1.1.1`](https://github.com/Louback1903/rota-do-sabor/tree/v1.1.1) | 3 | Em revisão |
| 2.0.0 | 2026-11-26 | Base da quinta: login Google (Firebase), sessão, SQLite, Firestore, aba Mapa | Funcionalidade, Back-end, Interface, Correção, Config. | [#4](https://github.com/Louback1903/rota-do-sabor/pull/4) | [`v2.0.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.0.0) | 4 | Em revisão |
| 2.0.1 | 2026-11-26 | Busca sem acento, ícones no tema claro, girar a tela | Correção, Interface, Config. | [#5](https://github.com/Louback1903/rota-do-sabor/pull/5) | [`v2.0.1`](https://github.com/Louback1903/rota-do-sabor/tree/v2.0.1) | 5 | Em revisão |
| 2.1.0 | 2026-11-27 | Projeto único das 3 disciplinas: serviço de reservas distribuído, token Firebase no servidor, 409, regras do Firestore | Back-end, Funcionalidade, Interface, Correção, Config. | [#6](https://github.com/Louback1903/rota-do-sabor/pull/6) (+ [#7](https://github.com/Louback1903/rota-do-sabor/pull/7), [#8](https://github.com/Louback1903/rota-do-sabor/pull/8), só documentos) | [`v2.1.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.1.0) | 6 | Em revisão |
| 2.2.0 | 2026-11-30 | Área do restaurante e reserva pela planta do salão | Back-end, Funcionalidade, Interface | [#9](https://github.com/Louback1903/rota-do-sabor/pull/9) | [`v2.2.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.2.0) | 7 | Em revisão |
| 2.3.0 | 2026-11-30 | Serviço de reservas na nuvem (Render); app reserva sem cabo nem PC | Back-end, Correção, Config. | [#10](https://github.com/Louback1903/rota-do-sabor/pull/10), [#11](https://github.com/Louback1903/rota-do-sabor/pull/11), [#12](https://github.com/Louback1903/rota-do-sabor/pull/12) | [`v2.3.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.3.0) | 8 | Em revisão |
| 2.3.1 | 2026-11-30 | Feedback dos testadores: mapa de ruas com nomes nos pinos e cartão; perfil salva com aviso e vale o dado mais recente | Interface, Correção, Back-end | [#13](https://github.com/Louback1903/rota-do-sabor/pull/13) | [`v2.3.1`](https://github.com/Louback1903/rota-do-sabor/tree/v2.3.1) | 9 | Em revisão |

- **Data** = dia do merge e da tag. O código da 2.2.0 é de 29/11; o merge do PR #9 e a tag foram em 30/11.
- Os branches mesclados foram apagados do GitHub em 01/12/2026; o histórico de cada um continua no PR e no commit de merge.

```text
main (commits com tag e merges da 2.3.0; demais merges omitidos)
 |
 o 6303ae0  Baseline: estado aprovado do app ........ baseline-aprovado
 o 98a9d90  merge chore/versionamento-semantico ..... v1.0.0
 o daf4570  merge PR #2 release/1.1.0 (após PR #1) .. v1.1.0
 o 57b397c  merge PR #3 fix/cm-013-aba-home ......... v1.1.1
 o e72b8e4  merge PR #4 feature/base-quinta-2.0.0 .. v2.0.0
 o c8840b6  merge PR #5 fix/2.0.1-busca-tema-girar . v2.0.1
 o fe000e3  merge PR #6 feature/ecossistema-2.1.0 .. v2.1.0
 o 91f7096  merge PR #9 feature/area-do-restaurante  v2.2.0
 o b62fd4b  merge PR #10 feature/reservas-na-nuvem
 o 3967733  merge PR #11 fix/chave-render
 o ff761c4  merge PR #12 fix/url-render ............. v2.3.0
 o ee9e52f  merge PR #13 feature/2.3.1-feedback ..... v2.3.1
```

```bash
git tag                                  # lista as tags
git log --oneline --graph main           # histórico com os merges
git show v2.2.0 --stat                   # o que entrou numa versão
git log v2.2.0..ff761c4 --oneline        # o que entrou na 2.3.0
```

## 4. Detalhe por versão

### [2.3.1] — 2026-11-30

| Campo | Valor |
|---|---|
| Pull request | [#13](https://github.com/Louback1903/rota-do-sabor/pull/13) (`feature/2.3.1-feedback`, commit [`e5e5306`](https://github.com/Louback1903/rota-do-sabor/commit/e5e5306)), mesclado em 01/12/2026 (merge [`ee9e52f`](https://github.com/Louback1903/rota-do-sabor/commit/ee9e52f)) |
| Tag | [`v2.3.1`](https://github.com/Louback1903/rota-do-sabor/tree/v2.3.1) |
| Status | Em revisão (falta o teste de aceitação com usuário final) |
| Mudanças | CM-040, CM-041 |
| Motivo | Testadores do APK 2.3.0 relataram: mapa com aparência antiga, pinos sem nome e perfil que parecia não salvar telefone e endereço |

#### Alterado
- Fundo do mapa: do OpenStreetMap padrão para o mapa de ruas da Esri (World Street Map, sem chave de API) (CM-040).
- Nome do restaurante numa etiqueta abaixo do pino a partir do zoom 15; tocar no pino abre um cartão com nome, categoria, bairro e "Ver restaurante" (CM-040).
- `versionName` 2.3.1, `versionCode` 9 (CM-041).

#### Corrigido
- Botão "Salvar dados" ficava escondido pelo teclado: a tela usa `imePadding()`; ao salvar, aparece o aviso "Dados salvos" e o botão "Dados salvos ✓" (CM-041).
- A junção aparelho + nuvem podia devolver o perfil antigo: o perfil ganha `atualizadoEm` (SQLite versão 2 via `ALTER TABLE`, sem perder dados; Firestore) e o mais recente vence (CM-041).

#### Observações técnicas

| Item | Evidência |
|---|---|
| Testes | 45 do app (1 novo: `juntarUsaOPerfilMaisRecente`) |
| Aparelho (30/11) | Galaxy A25: mapa carregado, cartão do pino, nomes no zoom 15, perfil salvo após fechar e reabrir |
| APK distribuído | 2.3.1 de **debug** (`RotaDoSabor-2.3.1.apk`, assinatura de debug), usado pelos testadores e na demonstração; instala por cima de um APK anterior com a mesma assinatura, sem desinstalar |
| APK de release | Gerado e assinado (2.3.1, `versionCode` 9); SHA da chave de release cadastrada no Firebase (conferida em 01/12/2026). Não distribuído: os testadores já têm o debug e a troca exigiria desinstalar ([DEPLOY.md](DEPLOY.md), seção 4.2) |

---

### [2.3.0] — 2026-11-30

| Campo | Valor |
|---|---|
| Pull requests | [#10](https://github.com/Louback1903/rota-do-sabor/pull/10) (`feature/reservas-na-nuvem`), [#11](https://github.com/Louback1903/rota-do-sabor/pull/11) (`fix/chave-render`), [#12](https://github.com/Louback1903/rota-do-sabor/pull/12) (`fix/url-render`), todos mesclados em 30/11/2026 |
| Tag | [`v2.3.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.3.0) (no merge [`ff761c4`](https://github.com/Louback1903/rota-do-sabor/commit/ff761c4)) |
| Status | Em revisão (falta o teste de aceitação com usuário final) |
| Mudanças | CM-037, CM-038, CM-039 |
| Motivo | Na 2.2.0 o serviço de reservas rodava só no PC, acessado pelo cabo (`adb reverse`); a apresentação pública de 03/12/2026 exige acesso pela internet |

#### Adicionado
- Serviço de reservas no Render: Web Service `rota-do-sabor-reservas`, balanceador + 3 cópias via `npm run cluster` (CM-037).
- O app chama `GET /saude` ao abrir para acordar o serviço, que dorme sem uso no plano Free (CM-038).

#### Alterado
- Endereço padrão das reservas no app: `https://rota-do-sabor-reservas-b0yd.onrender.com`; demo no PC com `-PservidorUrl=http://127.0.0.1:3000` (CM-038, CM-039).
- Limite de pedidos conta pelo IP real (`X-Forwarded-For`) atrás do proxy do Render, com `CONFIAR_PROXY=1` (CM-037).
- Tempo limite dos pedidos do app: de 3–4 s para 8 s; `versionName` 2.3.0, `versionCode` 8 (CM-038).

#### Corrigido
- O servidor faz trim da `API_KEY` (espaço ou quebra de linha vindos do painel causavam 401) — [PR #11](https://github.com/Louback1903/rota-do-sabor/pull/11) (CM-039).
- O app usava `rota-do-sabor-reservas.onrender.com`, nome que pertence a outra conta; passou ao endereço real `-b0yd` — [PR #12](https://github.com/Louback1903/rota-do-sabor/pull/12) (CM-039).

#### Observações técnicas

| Item | Evidência |
|---|---|
| Testes | 48 do serviço de reservas (1 novo: limite atrás de proxy) + 44 do app passando |
| Aparelho (30/11) | Galaxy A25 sem cabo (`adb reverse` removido): planta do salão carregou da nuvem e a reserva foi confirmada (servidor de 0 para 1 reserva) |
| Limitações do plano Free | Dorme após ~15 min sem uso (1º pedido até ~50 s); disco efêmero (reservas somem ao reiniciar) — ver [DEPLOY.md](DEPLOY.md) |
| Também no PR #10 | Documentos das 3 cadeiras reorganizados (README por cadeira, PDFs gerados do Markdown) e teste simulado com 30 perfis |

---

### [2.2.0] — 2026-11-30

| Campo | Valor |
|---|---|
| Pull request | [#9](https://github.com/Louback1903/rota-do-sabor/pull/9) (`feature/area-do-restaurante`), mesclado em 30/11/2026 (código de 29/11) |
| Tag | [`v2.2.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.2.0) |
| Status | Em revisão (falta aceitação com usuário final) |
| Mudanças | CM-033 a CM-035 (CM-011 em parte) |

#### Adicionado
- Área do restaurante no servidor (`backend-sd/src/salao.js`): login do dono, sessão no banco compartilhado, planta do salão, tempo de espera, cadastro de restaurantes selecionados (CM-034).
- Painel do restaurante no app (reservas do dia, planta editável) e reserva do cliente pela planta (CM-035).

#### Alterado
- Mensagem da mesa já reservada (409) (CM-033).
- `versionName` 2.2.0, `versionCode` 7 (CM-035).

#### Observações técnicas

| Item | Evidência |
|---|---|
| Testes | 44 do app + 8 da API do catálogo + 47 do serviço de reservas = **99**, todos passando |
| Galaxy A25 (29/11) | Reserva pela planta (201); login do restaurante na api-1 e painel servido pela api-2 com a mesma sessão; arrastar, criar e remover mesa; ocupada 30 min; cancelar pelo painel; sair. Sem travamento |
| Banco de dados | O banco da 2.1.0 é migrado ao ligar o servidor (colunas e tabelas novas; reservas antigas mantidas) |

---

### [2.1.0] — 2026-11-27

| Campo | Valor |
|---|---|
| Pull request | [#6](https://github.com/Louback1903/rota-do-sabor/pull/6) (`feature/ecossistema-2.1.0`); documentos complementares em [#7](https://github.com/Louback1903/rota-do-sabor/pull/7) e [#8](https://github.com/Louback1903/rota-do-sabor/pull/8) |
| Tag | [`v2.1.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.1.0) |
| Status | Em revisão (falta aceitação com usuário final) |
| Mudanças | CM-026 a CM-032 |

#### Adicionado
- Serviço de reservas (`backend-sd/`, Node.js): balanceador + 3 cópias, banco único com transação, token do Firebase, chave do app, limite de pedidos (CM-026).
- Reservas pelo servidor com o token do login Google; reservas da conta trazidas ao entrar (CM-027).
- Regras do Firestore em `firebase/firestore.rules` e guia de segurança do Firebase (CM-030).

#### Alterado
- Sem conexão com o servidor de reservas, a reserva não é feita (antes ficava só no aparelho) (CM-027).
- Lista de restaurantes com até 3 tentativas e espera crescente (CM-028).
- Novos textos na reserva e no Perfil (CM-029).
- Documentos por disciplina (`docs/quinta`, `docs/segunda`, `docs/sexta`), CI com o serviço de reservas, `versionName` 2.1.0, `versionCode` 6 (CM-031).

#### Corrigido
- Reserva antiga do aparelho com o mesmo número de uma do servidor; "Minhas reservas" espelha o servidor e o cancelamento confere antes de apagar (CM-032).

#### Observações técnicas

| Item | Evidência |
|---|---|
| Integração das 3 disciplinas | **Merge de 3 vias** (a partir de um ancestral comum): base quinta 2.0; lados segunda 2.0.1 e sexta; 44 trechos em conflito resolvidos mantendo as duas contribuições |
| Exemplo de conflito | Tela de reserva: "girar não apaga a escolha" (CM-024) + reserva pelo servidor (CM-027) |
| Testes | 37 do app + 8 da API do catálogo + 38 do serviço = **83**, todos passando; lint sem erros |
| Requisito para reservar | Serviço no PC (`npm run cluster`) e porta 3000 alcançável (cabo com `adb reverse tcp:3000 tcp:3000`, ou Wi-Fi com `servidorUrl` no `gradle.properties`) |

---

### [2.0.1] — 2026-11-26

| Campo | Valor |
|---|---|
| Pull request | [#5](https://github.com/Louback1903/rota-do-sabor/pull/5) (`fix/2.0.1-busca-tema-girar`) |
| Tag | [`v2.0.1`](https://github.com/Louback1903/rota-do-sabor/tree/v2.0.1) |
| Status | Em revisão (falta aceitação com usuário final) |
| Mudanças | CM-022 a CM-025 |

#### Corrigido
- Busca ignora acentos, maiúsculas e espaços nas pontas: "cafe" → "Café", "santo antonio" → "Santo Antônio", "kojima " → "Kojima" (CM-022).
- Tema claro: relógio e ícones da barra de status escuros sobre o fundo creme (CM-023).
- Girar a tela mantém busca, categoria, e-mail e escolhas da reserva; senhas não são guardadas, de propósito (CM-024).

#### Alterado
- `versionName` 2.0.1, `versionCode` 5 (CM-025).

#### Observações técnicas

| Item | Evidência |
|---|---|
| Testes | 23 do app (5 novos da busca) + lint sem erros |
| Aparelho | APK 2.0.1 instalado sobre o 2.0.0 no Galaxy A25; reteste dos 3 defeitos ([TESTE_DE_ACEITACAO.md](TESTE_DE_ACEITACAO.md)) |
| Cuidado com o aparelho | Tema e rotação do celular devolvidos como estavam |

---

### [2.0.0] — 2026-11-26

| Campo | Valor |
|---|---|
| Pull request | [#4](https://github.com/Louback1903/rota-do-sabor/pull/4) (`feature/base-quinta-2.0.0`) |
| Tag | [`v2.0.0`](https://github.com/Louback1903/rota-do-sabor/tree/v2.0.0) |
| Status | Em revisão (falta aceitação com usuário final) |
| Mudanças | CM-013 (reaplicada), CM-014 a CM-021 |
| Por que MAJOR | Login real com servidor (Google + Firebase) |
| Origem do código | App da disciplina de quinta ("versão 2.0"), que já usava a API desta disciplina; integrado por PR mantendo histórico, API, CI e documentos ([relatório da quinta](../quinta/README.md)) |

#### Adicionado
- Login com Google real (Credential Manager → token → FirebaseAuth): nome, e-mail e foto no Perfil (CM-014).
- Sessão persistente ao fechar e reabrir o app (CM-015).
- SQLite no aparelho: favoritos, reservas, perfil e foto (CM-016).
- Firestore: com login Google, os dados voltam ao entrar de novo (CM-017).
- Aba Mapa (OpenStreetMap) com pinos dos restaurantes (CM-019).

#### Alterado
- Lista: API do Render → cópia no SQLite → lista fixa; Home mostra a origem e "Tentar de novo" (CM-018, CM-020).
- Reservas no aparelho e na nuvem, não mais na API do Render (CM-018).
- Barra inferior com 5 abas: Home, Busca, Mapa, Favoritos, Perfil (CM-019).
- `versionName` 2.0.0, `versionCode` 4; `google-services.json` fora do Git (CM-021).

#### Corrigido
- Correção da aba Home (CM-013) reaplicada: não existia no código da quinta.

#### Removido
- Envio de reservas para a API do Render e a sincronização da 1.1.0 (`ApiRotaDoSabor.kt`, `ApiJson.kt`, `SincronizadorReservas.kt`) (CM-018).

#### Observações técnicas

| Item | Evidência |
|---|---|
| Testes | 18 do app + lint passaram |
| Instalação | APK 2.0.0 assinado sobre o 1.1.1 no Galaxy A25 (Android 16) |
| Conferido no aparelho | Lista do servidor; Mapa e pino → Detalhes; reserva + "Ver minhas reservas" + aba Home (CM-013); sessão mantida; modo avião e "Tentar de novo"; Sair + Voltar |
| Login Google no APK de release | Registrado em 26/11/2026 como feito ([`5059840`](https://github.com/Louback1903/rota-do-sabor/commit/5059840)), e conferido em 01/12/2026 no console do Firebase: SHA-1 e SHA-256 da chave de release cadastradas e iguais às do APK de release ([DEPLOY.md](DEPLOY.md), seção 4.2) |

---

### [1.1.1] — 2026-11-25

| Campo | Valor |
|---|---|
| Pull request | [#3](https://github.com/Louback1903/rota-do-sabor/pull/3) (`fix/cm-013-aba-home`) |
| Tag | [`v1.1.1`](https://github.com/Louback1903/rota-do-sabor/tree/v1.1.1) |
| Status | Em revisão (falta aceitação com usuário final) |
| Mudanças | CM-013 |

#### Corrigido
- Após confirmar reserva e tocar em "Ver minhas reservas", a aba Home mostrava o Perfil; agora volta à lista. Defeito da 1.0.0, achado no teste no aparelho (CM-013).

#### Alterado
- `versionName` 1.1.1, `versionCode` 3; nenhuma tela, cor ou texto mudou.

#### Observações técnicas

| Item | Evidência |
|---|---|
| Testes | 16 do app + lint passaram |
| Instalação | APK 1.1.1 sobre o 1.1.0 no Galaxy A25 (Android 16), mesma assinatura |
| Reteste | Caminho do defeito repetido: aba Home mostrou a lista; 4 abas e Voltar conferidos |

---

### [1.1.0] — 2026-11-23

| Campo | Valor |
|---|---|
| Pull requests | [#1](https://github.com/Louback1903/rota-do-sabor/pull/1) (`feature/api-backend`, mesclado em 22/11) e [#2](https://github.com/Louback1903/rota-do-sabor/pull/2) (`release/1.1.0`, mesclado em 23/11) |
| Tag | [`v1.1.0`](https://github.com/Louback1903/rota-do-sabor/tree/v1.1.0) |
| Status | Em revisão (só vira Lançada após a aceitação) |
| Mudanças | CM-010, CM-012 |

#### Adicionado
- API FastAPI em `backend/`: restaurantes (com filtro por categoria), opções de reserva, criar, listar e cancelar reservas.
- Banco de dados: SQLite nos testes, PostgreSQL no Render; os 14 restaurantes entram na primeira execução.
- Deploy no Render via `render.yaml` em `https://rota-do-sabor-api.onrender.com`.
- CI: job `backend` (testes da API) somado ao job `build` do app, que já existia desde a 1.0.0.
- Testes: 8 da API e 8 novos no app (16 no app).

#### Alterado
- App lê restaurantes e reservas da API; reservas no servidor, ligadas ao e-mail.
- Sem internet ou com a API fora do ar, o app usa os dados do aparelho.
- Permissão de internet; `versionName` 1.1.0, `versionCode` 2; nenhuma tela, cor ou texto alterado.

#### Corrigido
- Nada na versão; o `gradlew` sem permissão de execução no Linux (CI) foi corrigido antes do merge ([`b6ce760`](https://github.com/Louback1903/rota-do-sabor/commit/b6ce760)).

#### Observações técnicas

| Item | Evidência |
|---|---|
| Plano Free do Render | API dorme sem uso; banco gratuito expira após algumas semanas |
| Limitação | Sem login real no servidor: reserva ligada ao e-mail digitado (resolvido na 2.0.0 e 2.1.0) |
| Testes | 8 da API + 16 do app; CI do PR #1 verde; `/saude` e `/restaurantes` conferidos no ar |

---

### [1.0.0] — 2026-10-28

| Campo | Valor |
|---|---|
| Marco no Git | Commit [`6303ae0`](https://github.com/Louback1903/rota-do-sabor/commit/6303ae0) "Baseline", tag [`baseline-aprovado`](https://github.com/Louback1903/rota-do-sabor/tree/baseline-aprovado); tag [`v1.0.0`](https://github.com/Louback1903/rota-do-sabor/tree/v1.0.0) no merge [`98a9d90`](https://github.com/Louback1903/rota-do-sabor/commit/98a9d90) |
| Branches | `docs/controle-de-versoes-e-mudancas` (merge [`b6c191c`](https://github.com/Louback1903/rota-do-sabor/commit/b6c191c)) e `chore/versionamento-semantico` (merge `98a9d90`), mesclados localmente, sem PR |
| Status | Lançada (aprovada na 1ª unidade) |
| Mudanças | CM-001 a CM-009 |
| Observação | App feito antes do Git: um único marco, sem versões intermediárias inventadas; CM-009 só mudou `versionName` "1.0" → "1.0.0" e preparou documentos, CI e assinatura |

#### Adicionado
- 14 restaurantes do Recife com categoria, bairro, endereço, descrição, capa e galeria de fotos reais.
- Categorias (Frutos do Mar, Nordestina, Doceria, Bar, Pizza, Hambúrguer, Japonesa, entre outras) com filtro.
- Telas: Login, Cadastro, Home, Busca, Detalhes, Reserva, Favoritos, Perfil, com barra inferior.
- Login e cadastro por e-mail + botões de login social, sem servidor (dados em memória).
- Favoritos; reserva de mesa (6 dias, horário, tipo de mesa) com "Minhas reservas" e cancelamento.
- Perfil: nome, telefone, endereço, foto da galeria, Sair; "Como chegar" (Google Maps / Waze).
- 8 testes unitários (login, favoritos, perfil, reservas, logout, consistência dos dados).
- Documentos do Projeto N2, CI no GitHub Actions (job `build`: testes, lint e APK de debug) e modelo de pull request (CM-009, [`56a81d6`](https://github.com/Louback1903/rota-do-sabor/commit/56a81d6)).

#### Alterado
- Paleta "Terra do Cariri" (terracota, oliva, dourado) nos temas claro e escuro, contraste acima de 4,5:1.
- Fotos reais no lugar das de exemplo; logomarca e ícone do app.
- `versionName` "1.0" → "1.0.0" e assinatura de release opcional, lida de `keystore.properties` fora do Git (CM-009, [`b76f894`](https://github.com/Louback1903/rota-do-sabor/commit/b76f894)).

#### Corrigido
- Sair esvazia a pilha de telas (`popUpTo(0)`) e limpa foto, perfil, favoritos e reservas.

#### Observações técnicas

| Item | Evidência |
|---|---|
| Armazenamento | Sem banco nem API: estado em memória (`AppState`), perdido ao fechar; resolvido a partir da 1.1.0 |
| Bibliotecas | Jetpack Compose (Material 3), Navigation Compose, ícones Material estendidos |

## 5. Modelo para a próxima versão

```text
### [X.Y.Z] — AAAA-MM-DD
Pull request: #NN (branch)   Tag: vX.Y.Z   Status: ______   Mudanças: CM-__
#### Adicionado   - funcionalidade nova (CM-__)
#### Alterado     - mudança em algo existente: layout, cor, texto (CM-__)
#### Corrigido    - bug corrigido (CM-__)
#### Removido     - o que saiu (CM-__)
#### Observações técnicas  | Testes | Aparelho | Aceitação |
```

```bash
# como as tags v2.3.0 e v2.3.1 foram criadas (01/12/2026, depois do merge do PR #13)
git switch main && git pull
git tag -a v2.3.0 ff761c4 -m "Versão 2.3.0"   # 2.3.0 = merge do PR #12, não o topo da main
git tag -a v2.3.1 -m "Versão 2.3.1"           # 2.3.1 = merge do PR #13 (topo da main)
git push origin v2.3.0 v2.3.1
```

## 6. Ligação com os outros documentos

| De | Para | Como |
|---|---|---|
| Versão | [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) | Cada item cita o ID `CM-0XX` e o tipo (Interface, Back-end, Correção de bug, Funcionalidade) |
| Versão | Git | Uma tag `vX.Y.Z` por versão; opcionalmente uma Release no GitHub |
| Versão | [Teste de Aceitação](TESTE_DE_ACEITACAO.md) | Só vira Lançada após aprovação do usuário final |
| Versão | [CHANGELOG.md](../../CHANGELOG.md) | Mesmo histórico em formato curto (2.3.0 e 2.3.1 com tag) |
| Versão | [Deploy](DEPLOY.md) | Onde e como cada versão é publicada |

## 7. Glossário

| Termo | Definição curta |
|---|---|
| SemVer | Versionamento semântico `MAJOR.MINOR.PATCH` |
| Tag | Etiqueta fixa num commit que marca a versão |
| Branch | Ramo de trabalho separado da `main` |
| Pull request (PR) | Pedido para juntar um branch na `main`, com revisão e CI |
| Merge | Junção do branch na `main` |
| Merge de 3 vias | Merge que usa o ancestral comum dos dois lados para resolver diferenças |
| CI | Integração contínua: testes, lint e build automáticos a cada push/PR |
| `versionName` / `versionCode` | Versão exibida / número interno crescente exigido pelo Android |
| Keep a Changelog | Padrão de changelog com seções Adicionado, Alterado, Corrigido, Removido |
| Release (GitHub) | Página de download associada a uma tag |

---

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)
