# Teste de Aceitação — Rota do Sabor

O **teste de aceitação** é a parte **manual** do processo: quem decide se a versão está boa é o **usuário final** (morador ou visitante do Recife, ou dono de restaurante). A máquina (CI) só garante que o app compila e que os testes automáticos passam.

| Quem verifica | O que garante |
|---|---|
| CI (GitHub Actions) | O código compila, os 99 testes automáticos passam e o lint não acha erros |
| Desenvolvedor, no celular | As telas funcionam no aparelho real |
| **Usuário final** | O app atende ao que ele precisa. Só ele aprova a versão para ser lançada |

## Ficha do teste

| Campo | Valor |
|---|---|
| Versão testada | 2.2.0 (app + API no Render + Firebase + serviço de reservas + área do restaurante) |
| Data do teste | ____ / ____ / ________ |
| Quem testou (nome e perfil: visitante / morador / dono de restaurante) | ____________________ |
| Aparelho e versão do Android | ____________________ |

## Antes de começar

| Ponto | O que saber |
|---|---|
| Internet | O celular precisa de internet: a lista vem da API e o login Google usa o Firebase |
| API "dormindo" | A API gratuita do Render dorme sem uso. A primeira abertura pode demorar até 1 minuto; nesse intervalo o app mostra os restaurantes salvos no aparelho. Isso é esperado, não é falha |
| Acordar a API | Antes de testar, abrir `https://rota-do-sabor-api.onrender.com/saude` no navegador do celular |
| Login Google | Usa a conta Google de verdade de quem testa (item 18) |
| Login por e-mail | Validado só no aparelho (aceita qualquer e-mail com "@"). Limitação conhecida, não é falha |
| Facebook e Apple | Em demonstração (entram com conta de exemplo). Limitação conhecida, não é falha |
| Serviço de reservas (desde a 2.1.0) | No PC: `cd backend-sd` → `npm run cluster`. Com o celular no cabo: `adb reverse tcp:3000 tcp:3000` |

## Roteiro

Marque **OK** ou **Falhou** e anote o que viu. Se algo falhar, registre como nova mudança (tipo Correção de bug) no [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md).

| # | O que fazer | Resultado esperado | OK | Falhou | Observação |
|---|---|---|---|---|---|
| 1 | Abrir o app | Aparece a tela de login com a logomarca Rota do Sabor | ☐ | ☐ | |
| 2 | Criar conta (Cadastro) e entrar | Vai para a tela inicial com a lista de restaurantes | ☐ | ☐ | |
| 3 | Escolher uma categoria (ex.: Pizza) | A lista mostra só restaurantes dessa categoria | ☐ | ☐ | |
| 4 | Buscar um restaurante pelo nome na aba Busca | Aparece o restaurante procurado | ☐ | ☐ | |
| 5 | Abrir um restaurante | Mostra fotos, bairro, endereço e descrição | ☐ | ☐ | |
| 6 | Tocar no coração (favoritar) e abrir a aba Favoritos | O restaurante aparece em Favoritos; ao desmarcar, sai da lista | ☐ | ☐ | |
| 7 | Tocar em "Como chegar" | Abre a rota no Google Maps (ou Waze) | ☐ | ☐ | |
| 8 | Reservar uma mesa (dia, horário, mesa na planta do salão e pessoas) e confirmar | Mostra a reserva confirmada, e ela aparece em "Minhas reservas" no Perfil | ☐ | ☐ | |
| 9 | Cancelar a reserva no Perfil | Só aquela reserva some | ☐ | ☐ | |
| 10 | No Perfil, preencher nome, telefone e endereço e salvar | Os dados continuam preenchidos ao voltar para a aba | ☐ | ☐ | |
| 11 | Adicionar foto de perfil da galeria; depois remover | A foto aparece e depois some | ☐ | ☐ | |
| 12 | Sair da conta e apertar o botão Voltar do celular | Volta para o login e **não** reabre telas de quem estava logado | ☐ | ☐ | |
| 13 | Ler as telas nos temas claro e escuro | Textos legíveis, cores terracota, oliva e dourado | ☐ | ☐ | |
| 14 | **(2.0.0, sessão)** Fazer uma reserva e favoritar, **fechar o app** (tirar dos recentes) e abrir de novo | Abre direto na Home, sem pedir login; reserva e favorito continuam lá (SQLite) | ☐ | ☐ | |
| 15 | **(API)** Ver o aviso no topo da Home; depois ativar o modo avião, fechar e abrir o app | Com internet: "Lista atualizada pelo servidor". Sem internet: "Sem conexão: mostrando a última lista salva", com "Tentar de novo", e a lista aparece normalmente | ☐ | ☐ | |
| 16 | **(2.0.0, mapa)** Abrir a aba **Mapa** e tocar num pino | Pinos dos restaurantes no Recife; o pino abre os Detalhes daquele restaurante | ☐ | ☐ | |
| 17 | Fazer uma reserva, tocar em **"Ver minhas reservas"** e depois na aba **Home** | A aba Home mostra a lista de restaurantes, não o Perfil (correção CM-013) | ☐ | ☐ | |
| 18 | **(2.0.0, Google)** Sair, tocar no **G** e escolher a própria conta Google | Entra com **nome, e-mail e foto** da conta no Perfil, com o aviso "Conta Google · dados salvos no aparelho e na nuvem" | ☐ | ☐ | |
| 19 | **(2.0.0, nuvem)** Logado com Google, favoritar, **Sair** e entrar de novo com o Google | O favorito volta (veio do Firestore) | ☐ | ☐ | |
| 20 | **(2.1.0, concorrência)** Reservar de novo a mesma mesa, dia e horário | Aviso de mesa já reservada (servidor responde 409); nada é criado | ☐ | ☐ | |
| 21 | **(2.1.0, balanceamento)** No terminal do servidor digitar `derrubar 1` e fazer outra reserva | A reserva é confirmada por outra cópia (**failover**: outra cópia assume quando uma cai) | ☐ | ☐ | |
| 22 | **(2.1.0, sem servidor)** Desligar o servidor (ou tirar o cabo) e tentar reservar | "Sem conexão com o servidor. A reserva não foi feita" | ☐ | ☐ | |
| 23 | **(2.1.0, conta e-mail)** Entrar com uma conta de e-mail e reservar | Reserva confirmada pelo servidor como conta local | ☐ | ☐ | |
| 24 | **(2.2.0, planta)** Abrir **Bargaço → Reservar mesa**, escolher dia e horário | Aparece a planta do salão (cozinha no topo, entrada embaixo) com as mesas e os lugares | ☐ | ☐ | |
| 25 | **(2.2.0, planta)** Tocar numa mesa livre, escolher quantas pessoas vão e confirmar | Reserva confirmada; ao abrir o mesmo dia e horário de novo, a mesa aparece como **reservada** | ☐ | ☐ | |
| 26 | **(2.2.0, restaurante)** Sair, tocar em **Sou restaurante parceiro** e entrar com a conta de [RESTAURANTE_TESTE.md](../RESTAURANTE_TESTE.md) | Abre o painel do Bargaço; na aba **Reservas**, no dia escolhido, aparece a reserva do item 25 com o nome de quem reservou | ☐ | ☐ | |
| 27 | **(2.2.0, restaurante)** Na aba **Salão e mesas**, arrastar uma mesa, tocar em **+ Mesa** e em **Salvar planta** | A mesa muda de lugar, a mesa nova aparece sem ficar em cima de outra e aparece "Planta salva." | ☐ | ☐ | |
| 28 | **(2.2.0, restaurante)** Tocar numa mesa → **Ocupada · 30 min**; depois **Cancelar** a reserva na aba Reservas e tocar em **Sair** | A mesa mostra "~30min"; a reserva some; o app volta ao login | ☐ | ☐ | |

## Resultado

| Decisão | Marque |
|---|---|
| **APROVADO** — a versão pode ser lançada | ☐ |
| **REPROVADO** — corrigir e testar de novo (anotar quais itens falharam) | ☐ |

Assinatura / nome de quem aprovou: ____________________   Data: ____ / ____ / ________

---

## Histórico de execuções

Os testes abaixo foram feitos pelo desenvolvedor, no aparelho, antes da aprovação do usuário final. **Nenhum deles substitui o quadro "Resultado" acima.**

| Data | Versão | Tipo de teste | Resultado |
|---|---|---|---|
| 25/11/2026 | 1.1.0 / 1.1.1 | Roteiro no Galaxy A25 + reteste do defeito | 13 OK, 1 parcial, 1 não testado; achado o defeito CM-013, corrigido na 1.1.1 |
| 26/11/2026 | 2.0.0 | Funcional no aparelho | Itens principais OK; login Google OK no APK de release |
| 26/11/2026 (madrugada) | 2.0.0 → 2.0.1 | Teste completo | 3 defeitos achados na 2.0.0 (CM-022, 023, 024) e corrigidos na 2.0.1 |
| 26/11/2026 (manhã) | 2.0.1 | Sem internet | Tudo OK; nenhum travamento |
| 28/11/2026 | 2.1.0 | Roteiro completo (itens 1–23) | 22 OK, 1 não testado (11), nenhuma falha |
| 30/11/2026 | 2.2.0 | Teste simulado com 30 perfis e 3 restaurantes | 77 de 77 verificações aprovadas |
| 30/11/2026 | 2.2.0 | Verificação geral no celular | Tudo OK; nenhum erro do app |

### Verificação geral no celular — 2.2.0 (30/11/2026, Galaxy A25)

| O que foi verificado | Resultado |
|---|---|
| Versão instalada é a última | Sim: o APK do aparelho tem o mesmo **SHA-256** (impressão digital do arquivo) do APK compilado do código atual (2.2.0, código 7) |
| Testes automáticos | 44 do app e 47 do serviço de reservas passando |
| Lint | Sem erros (só avisos de rotina: recursos sem uso, versões de bibliotecas) |
| Telas com conta de teste por e-mail | Cadastro → Home ("Lista atualizada pelo servidor"), filtro Frutos do Mar, favoritar, Busca "cafe" (acha Café Tão e Tokyo's Café), Detalhes, "Como chegar" (Google Maps, Waze, outro), Mapa (pino abre o Kojima), Favoritos, Perfil (telefone salvo) |
| Reserva pela planta | Restaurante Leite, Mesa 6, 3 pessoas → 201; a mesa aparece "já reservada"; "Ver minhas reservas" → Home volta à lista; cancelar → 204 |
| Sair | Volta ao login, e o Voltar fecha o app |
| Área do restaurante | Painel do Restaurante Leite e do Kojima (Reservas e Salão e mesas) e Sair |
| Registro de erros do Android | Nenhum travamento, nenhum **ANR** (app parado sem responder) e nenhum erro do app |
| Limpeza | Conta e reserva de teste apagadas no fim |

### Teste simulado com 30 perfis e 3 restaurantes — 2.2.0 (30/11/2026)

| Item | Detalhe |
|---|---|
| Quem executou | Assistente de desenvolvimento, contra o serviço real de reservas (balanceador + 3 cópias) |
| Participantes | **30 perfis de cliente fictícios** e **3 restaurantes** (Bargaço, Restaurante Leite e Kojima) |
| O que cada perfil fez | Abriu a lista e a planta do salão e reservou uma mesa |
| Situações provocadas | Mesa repetida; repetição do mesmo pedido; grupo maior que a mesa; cancelamento de reserva alheia; 10 perfis disputando a mesma mesa ao mesmo tempo; senha errada; um restaurante mexendo em outro |
| Falha simulada | A cópia api-2 foi desligada e religada durante o teste |
| Resultado | **157 requisições, 77 de 77 verificações aprovadas, nenhuma falha**; todas as reservas de teste canceladas no fim |
| Gráficos e quadro por perfil | [QUADRO_ESTATISTICO_TESTE_SIMULADO.pdf](teste_simulado/QUADRO_ESTATISTICO_TESTE_SIMULADO.pdf) |

**Aviso:** os perfis são simulados. O teste mede o sistema com vários usuários ao mesmo tempo, mas **não substitui** a aprovação do usuário final real (quadro "Resultado").

### Roteiro completo — 2.1.0 (28/11/2026)

| Item | Detalhe |
|---|---|
| Aparelho | Galaxy A25 (Android 16), pelo cabo USB |
| Ambiente | Serviço de reservas ligado no PC (balanceador + 3 cópias) e API do Render no ar |
| Conta | Conta Google do aluno; ele mesmo escolheu a conta na janela do Google (item 18) |
| Registro de erros | Nenhum travamento e nenhum erro de permissão do Firestore (regras novas publicadas em 28/11) |
| Quem executou | O aluno, com apoio do assistente pelo cabo USB. A aprovação final continua sendo do usuário final |

| # | Resultado | O que foi visto |
|---|---|---|
| 1 | OK | Tela de login com a logomarca |
| 2 | OK | Cadastro (conta de teste) levou à Home com "Lista atualizada pelo servidor" |
| 3 | OK | Categoria Pizza: só Magalhães Pizza e Lupi Pizzeria |
| 4 | OK | Busca "Tio": só o Tio Pepe |
| 5 | OK | Detalhes com foto, endereço com bairro, descrição e galeria |
| 6 | OK | Tio Pepe entrou em Favoritos e saiu ao desmarcar |
| 7 | OK | "Como chegar" → Google Maps abriu (pediu o ponto de partida porque o Maps está sem permissão de localização) |
| 8 | OK | Bargaço, Dom. 29/11, 12:00, mesa para 2: "Reserva confirmada" (201) e em "Minhas reservas" |
| 9 | OK | Com 2 reservas, cancelar a das 13:00 removeu só ela (204 no servidor) |
| 10 | OK | Endereço salvo ("Dados salvos.") e mantido depois de fechar e abrir o app; depois voltou ao valor original |
| 11 | Não testado | Abriria a galeria de fotos pessoal do dono do aparelho |
| 12 | OK | "Sair" levou ao login; o Voltar fechou o app |
| 13 | OK | Tema claro e escuro legíveis, com terracota, oliva e dourado |
| 14 | OK | Fechado à força e aberto de novo: entrou direto na Home, com reserva e favoritos |
| 15 | OK | Modo avião: "Sem conexão: mostrando a última lista salva" com a lista; sem modo avião, "Tentar de novo" → "Lista atualizada pelo servidor" |
| 16 | OK | Pino no Pina abriu os Detalhes do Kojima |
| 17 | OK | Depois de "Ver minhas reservas", a aba Home mostrou a lista |
| 18 | OK | Entrou pelo **G** com a conta Google: nome, foto e "Conta Google · dados salvos no aparelho e na nuvem" |
| 19 | OK | Depois de Sair e entrar de novo pelo Google, os favoritos voltaram do Firestore e a reserva voltou do servidor |
| 20 | OK | Mesma mesa de novo: "Esse horário já foi reservado…" (409 na api-2) |
| 21 | OK | `derrubar 1` → api-1 saiu da fila; a reserva foi confirmada pela api-3 |
| 22 | OK | Sem o servidor: "Sem conexão com o servidor. A reserva não foi feita" |
| 23 | OK | Conta de e-mail reservou (201) e cancelou (204) como conta local |

| Resumo | Detalhe |
|---|---|
| Placar | 22 OK, 1 não testado (11), nenhuma falha |
| Observação (não é falha) | No item 20, a mensagem dizia "reservado por outra pessoa" mesmo quando era a própria pessoa repetindo. Registrada como **CM-033** e corrigida na 2.2.0 |
| Limpeza | Reservas de teste canceladas; favorito e endereço de teste desfeitos; modo avião e tema voltaram como estavam |

### Teste sem internet — 2.0.1 (26/11/2026, manhã)

Galaxy A25 pelo cabo USB, com o celular **sem internet** (Wi-Fi ligado sem rede, sem dados móveis), o caso mais exigente. Registro de erros acompanhado: **nenhum travamento**.

| O que foi testado | Resultado |
|---|---|
| Login vazio, e-mail sem "@" e senha com 2 caracteres | OK — botão "Entrar" desativado e aviso "Informe um e-mail válido e uma senha com 4 ou mais caracteres." |
| Cadastro com senhas diferentes / iguais | OK — "As senhas não coincidem." / entra na Home |
| Home sem internet | OK — "Sem conexão: mostrando a última lista salva", com a lista completa |
| Perfil: salvar telefone e endereço, fechar e abrir o app | OK — dados mantidos (SQLite) e o app abre direto na Home (sessão) |
| Reserva e favorito sem internet, fechar e abrir o app | OK — continuam salvos |
| Cancelar reserva; Sair; Voltar; reabrir | OK — a reserva some; o Voltar fecha o app; reabre no login |
| Entrar de novo com o mesmo e-mail | Perfil e favoritos vazios. **Comportamento esperado:** "Sair" apaga os dados do aparelho; só a conta Google traz de volta da nuvem (limitação anotada no README) |
| Aba Mapa sem internet | OK — mapa e pinos aparecem (imagens já salvas), sem travar |
| Botão Google | A janela "Escolha uma conta" abriu; foi fechada sem escolher conta e o app voltou ao login sem erro |

### Teste completo — 2.0.0 → 2.0.1 (26/11/2026, madrugada)

Pelo cabo USB no Galaxy A25 (Android 16), logado na conta Google do aluno, sem alterar os dados dele (o favorito de teste foi desmarcado e nenhuma reserva foi confirmada). O **logcat** (registro de erros do Android) foi acompanhado o tempo todo: **nenhum travamento**.

| O que foi testado | 2.0.0 | 2.0.1 |
|---|---|---|
| Home "Lista atualizada pelo servidor" e as 8 categorias (somam os 14 restaurantes) | OK | OK |
| Busca por nome, bairro e categoria; termo inexistente mostra "Nenhum resultado" | OK | OK |
| Busca "CAFE" (sem acento) e "kojima " (espaço no fim) | **Falhou** (nenhum resultado) | OK — CM-022 |
| Detalhes (fotos, endereço, descrição) e menu "Como chegar" (Google Maps, Waze, outro) | OK | — |
| Favoritar e desfavoritar; aba Favoritos | OK | — |
| Tema claro: telas legíveis com as cores do app | OK | OK |
| Tema claro: relógio e ícones do topo | **Falhou** (quase invisíveis) | OK — CM-023 |
| Girar a tela com busca digitada / com dia, horário e mesa escolhidos | **Falhou** (apagava) | OK — CM-024 |
| Tema escuro: ícones do topo | OK | OK |

### Teste funcional — 2.0.0 (26/11/2026)

Pelo cabo USB (adb) no **Galaxy A25 (Android 16)**, com o APK 2.0.0 assinado instalado por cima do 1.1.1.

| Item | Resultado | O que foi visto |
|---|---|---|
| 1, 2 | OK | Login com a logomarca; entrada por e-mail leva à Home |
| 15 | OK | "Lista atualizada pelo servidor"; em modo avião, "Sem conexão: mostrando a última lista salva" com a lista normal; "Tentar de novo" com internet voltou a "Lista atualizada pelo servidor" |
| 16 | OK | Aba Mapa com pinos pelo Recife; tocar num pino (Pina) abriu os Detalhes |
| 8, 17 | OK | Reserva confirmada → "Ver minhas reservas" → aba Home mostrou a lista (CM-013 mantida) |
| 14 | OK | App fechado à força e aberto de novo: entrou direto na Home; o e-mail do perfil e a reserva continuavam lá |
| 9, 12 | OK | Reserva cancelada; "Sair" levou ao login, o Voltar fechou o app e, ao reabrir, pediu login de novo |
| 18 | OK | Depois de cadastrar a SHA-1/SHA-256 da chave de release no Firebase e trocar o `google-services.json`, o aluno entrou pelo **G** com a própria conta Google; o Perfil mostrou os dados da conta e o aviso "Conta Google · dados salvos no aparelho e na nuvem" |
| 19 | Não testado | Ficou para o teste de aceitação (feito depois, na 2.1.0) |
| 3–7, 10, 11, 13 | Não repetidos | Telas e regras iguais às da 1.1.x, já testadas em 25/11 |

### Teste funcional — 1.1.0 / 1.1.1 (25/11/2026)

Pelo cabo USB (adb) num **Samsung Galaxy A25 (SM-A256E), Android 16**, com o APK de release 1.1.0 assinado e a API publicada no Render.

| # | Resultado | O que foi visto |
|---|---|---|
| 1 | OK | Tela de login com a logomarca (tema escuro) |
| 2 | OK | Cadastro com dados de teste levou à lista de restaurantes |
| 3 | OK | Categoria Pizza mostrou só Magalhães Pizza e Lupi Pizzeria |
| 4 | OK | Busca "Tio" mostrou só o Tio Pepe |
| 5 | OK | Detalhes com foto, endereço com bairro, descrição e 3 fotos |
| 6 | OK | Favorito aparece na aba Favoritos; ao desmarcar, a lista fica vazia |
| 7 | OK | Abriu um menu (Google Maps, Waze, outro app); o Google Maps abriu em modo rota |
| 8 | OK | Reserva confirmada, apareceu em "Minhas reservas" **e no banco do Render** |
| 9 | OK | Com 2 reservas, cancelar uma removeu só ela, no app e no servidor |
| 10 | OK | Telefone e endereço salvos ("Dados salvos.") e mantidos ao trocar de aba |
| 11 | Não testado | Abriria a galeria de fotos pessoal do dono do aparelho; fica para o usuário final |
| 12 | OK | Depois de Sair, o Voltar fechou o app sem reabrir telas de quem estava logado |
| 13 | Parcial | Tema escuro legível e com as cores do app; tema claro não verificado |
| 14 | OK | Depois de sair e entrar com o mesmo e-mail, a reserva voltou **vinda do servidor** |
| 15 | OK | Em modo avião, o app abriu, entrou e mostrou a lista normalmente |

| Achado | Detalhe |
|---|---|
| Defeito (fora do roteiro) | Depois de confirmar uma reserva e tocar em **"Ver minhas reservas"**, a aba **Home** mostrava o Perfil em vez da lista. Só o Voltar do celular levava de volta. Reproduzido 2 vezes |
| Origem | O defeito **já existia na 1.0.0** (a navegação não foi alterada na 1.1.0) |
| Registro | **CM-013** (Correção de bug) no [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) |
| Reteste na 1.1.1 (mesmo dia, mesmo aparelho) | APK 1.1.1 instalado por cima do 1.1.0 (mesma assinatura). O caminho do defeito foi repetido e a aba Home **mostrou a lista**: corrigido. As 4 abas e o Voltar continuam funcionando |
| Limpeza | Conta e reservas de teste canceladas e apagadas no servidor ao final |
