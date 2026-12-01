# Teste de Aceitação — Rota do Sabor

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)

Objetivo: definir o roteiro manual em que o usuário final aprova ou reprova a versão e registrar as execuções já feitas pelo desenvolvedor.

## Em poucas palavras

- **Teste de aceitação** é quando quem vai usar o app de verdade (cliente ou dono de restaurante) segue o roteiro da seção 4 e decide: **aprovado** ou **reprovado**. É uma etapa **manual**: a decisão é humana.
- Os testes automáticos (CI), os testes do desenvolvedor no celular e o teste simulado com perfis fictícios ajudam, mas **não substituem** essa decisão.
- Situação: o roteiro está pronto (30 itens) e o APK 2.3.1 já está com os testadores, mas a ficha de aprovação ainda **não foi preenchida**.

## Resumo

| Campo | Valor |
|---|---|
| Versão alvo | 2.3.1 (app + API do catálogo + serviço de reservas no Render + Firebase + área do restaurante) |
| APK do teste | `RotaDoSabor-2.3.1.apk` (build de debug, o mesmo distribuído aos testadores) |
| Status da aceitação | **PENDENTE** — teste com usuário final real ainda não feito (caixa APROVADO desmarcada) |
| Usuário final | Morador ou visitante do Recife; dono de restaurante |
| Itens do roteiro | 30 |
| Último teste do desenvolvedor | 30/11/2026, 2.3.1 no Galaxy A25: mapa com nomes e cartão do pino; perfil salvo após fechar e reabrir |
| Teste simulado | 30/11/2026, 30 perfis fictícios: 77/77 verificações. **Não conta como aprovação** |
| Efeito da pendência | Versões 1.1.0 a 2.3.1 continuam "Em revisão" |

## 1. Níveis de verificação

Só o último nível aprova uma versão para lançamento.

| Nível | Executor | Garante |
|---|---|---|
| CI (GitHub Actions) | Máquina | Build, testes automáticos e lint a cada push/PR |
| Teste no aparelho | Desenvolvedor | Telas e fluxos funcionam num celular real |
| Teste simulado | Script com perfis fictícios | Comportamento do servidor com vários usuários ao mesmo tempo |
| **Teste de aceitação** | **Usuário final real** | O app atende ao que ele precisa; aprova ou reprova |

## 2. Ficha do teste

| Campo | Valor |
|---|---|
| Versão testada | 2.3.1 (`RotaDoSabor-2.3.1.apk`) |
| Data | ____ / ____ / ________ |
| Testador (nome e perfil: visitante / morador / dono de restaurante) | ____________________ |
| Aparelho e versão do Android | ____________________ |

## 3. Pré-condições

| Ponto | Detalhe |
|---|---|
| Internet | Obrigatória: lista, reservas e login Google dependem de rede |
| Serviços "dormindo" (plano Free) | Primeiro pedido pode levar até ~50 s; o app acorda o serviço de reservas ao abrir. Lentidão inicial é esperada, não é falha |
| Acordar antes do teste | Abrir no navegador `https://rota-do-sabor-api.onrender.com/saude` e `https://rota-do-sabor-reservas-b0yd.onrender.com/saude` |
| Reservas | Na nuvem desde a 2.3.0; não precisa de PC nem cabo |
| Reservas de teste | Disco do serviço é efêmero: reservas somem quando o serviço reinicia |
| Login Google | Conta Google real do testador (item 18); o APK de debug usa o certificado de debug, que é o cadastrado no Firebase |
| Login por e-mail | Validado só no aparelho (aceita qualquer e-mail com "@"); limitação conhecida |
| Facebook e Apple | Em demonstração (conta de exemplo); limitação conhecida |
| Item 21 (failover) | Só com o serviço no PC (`cd backend-sd` → `npm run cluster`); a nuvem não tem terminal para `derrubar N` |

```bash
# demonstração local (somente item 21)
cd backend-sd && npm run cluster
adb reverse tcp:3000 tcp:3000      # celular no cabo, APK gerado com -PservidorUrl=http://127.0.0.1:3000
```

## 4. Roteiro

Marcar OK ou Falhou; falha vira nova mudança do tipo Correção de bug no [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md).

| # | Desde | Ação | Resultado esperado | OK | Falhou | Obs. |
|---|---|---|---|---|---|---|
| 1 | 1.0.0 | Abrir o app | Tela de login com a logomarca | ☐ | ☐ | |
| 2 | 1.0.0 | Criar conta e entrar | Home com a lista de restaurantes | ☐ | ☐ | |
| 3 | 1.0.0 | Escolher categoria (ex.: Pizza) | Só restaurantes da categoria | ☐ | ☐ | |
| 4 | 1.0.0 | Buscar pelo nome na aba Busca | Restaurante encontrado | ☐ | ☐ | |
| 5 | 1.0.0 | Abrir um restaurante | Fotos, bairro, endereço, descrição | ☐ | ☐ | |
| 6 | 1.0.0 | Favoritar; abrir Favoritos; desmarcar | Aparece e depois sai da lista | ☐ | ☐ | |
| 7 | 1.0.0 | "Como chegar" | Rota no Google Maps (ou Waze) | ☐ | ☐ | |
| 8 | 2.2.0 | Reservar (dia, horário, mesa na planta, pessoas) e confirmar | Reserva confirmada e listada em "Minhas reservas" | ☐ | ☐ | |
| 9 | 1.0.0 | Cancelar a reserva no Perfil | Só aquela reserva some | ☐ | ☐ | |
| 10 | 1.0.0 | Salvar nome, telefone e endereço | Dados mantidos ao voltar à aba | ☐ | ☐ | |
| 11 | 1.0.0 | Adicionar foto da galeria; remover | Foto aparece e some | ☐ | ☐ | |
| 12 | 1.0.0 | Sair e apertar Voltar | Login; não reabre telas da sessão | ☐ | ☐ | |
| 13 | 1.0.0 | Temas claro e escuro | Textos legíveis; terracota, oliva, dourado | ☐ | ☐ | |
| 14 | 2.0.0 | Reservar e favoritar; fechar o app (recentes); reabrir | Abre na Home sem login; dados mantidos (SQLite) | ☐ | ☐ | |
| 15 | 1.1.0 | Ver aviso da Home; modo avião; fechar e abrir | Com rede: "Lista atualizada pelo servidor". Sem rede: "Sem conexão: mostrando a última lista salva" + "Tentar de novo", com a lista | ☐ | ☐ | |
| 16 | 2.0.0 | Aba Mapa; tocar num pino; tocar em "Ver restaurante" | Pinos no Recife; o pino abre um cartão (nome, categoria, bairro) e "Ver restaurante" abre os Detalhes (cartão desde a 2.3.1) | ☐ | ☐ | |
| 17 | 1.1.1 | Reservar → "Ver minhas reservas" → aba Home | Home mostra a lista, não o Perfil (CM-013) | ☐ | ☐ | |
| 18 | 2.0.0 | Sair; tocar no **G**; escolher a conta Google | Nome, e-mail e foto no Perfil + "Conta Google · dados salvos no aparelho e na nuvem" | ☐ | ☐ | |
| 19 | 2.0.0 | Com Google: favoritar, Sair, entrar de novo pelo Google | Favorito volta (Firestore) | ☐ | ☐ | |
| 20 | 2.1.0 | Reservar de novo a mesma mesa, dia e horário | Aviso de mesa já reservada (409); nada criado | ☐ | ☐ | |
| 21 | 2.1.0 | (PC) `derrubar 1` no terminal do servidor e reservar | Reserva confirmada por outra cópia (failover) | ☐ | ☐ | |
| 22 | 2.1.0 | Sem acesso ao servidor (modo avião, ou servidor do PC desligado), tentar reservar | "Sem conexão com o servidor. A reserva não foi feita" | ☐ | ☐ | |
| 23 | 2.1.0 | Entrar com conta de e-mail e reservar | Reserva confirmada como conta local | ☐ | ☐ | |
| 24 | 2.2.0 | Bargaço → Reservar mesa; escolher dia e horário | Planta do salão (cozinha no topo, entrada embaixo) com mesas e lugares | ☐ | ☐ | |
| 25 | 2.2.0 | Tocar mesa livre, informar pessoas, confirmar | Confirmada; no mesmo dia/horário a mesa aparece reservada | ☐ | ☐ | |
| 26 | 2.2.0 | Sair → "Sou restaurante parceiro" → conta de [RESTAURANTE_TESTE.md](../RESTAURANTE_TESTE.md) | Painel do Bargaço; aba Reservas mostra a reserva do item 25 com o nome | ☐ | ☐ | |
| 27 | 2.2.0 | Salão e mesas: arrastar mesa, **+ Mesa**, **Salvar planta** | Mesa move; nova mesa sem sobrepor; "Planta salva." | ☐ | ☐ | |
| 28 | 2.2.0 | Mesa → Ocupada · 30 min; cancelar reserva; Sair | Mesa mostra "~30min"; reserva some; volta ao login | ☐ | ☐ | |
| 29 | 2.3.1 | Aba Mapa: aproximar até o nível de rua | Mapa de ruas da Esri; nome de cada restaurante numa etiqueta abaixo do pino | ☐ | ☐ | |
| 30 | 2.3.1 | Perfil: com o teclado aberto, mudar telefone e endereço e tocar "Salvar dados"; fechar o app e reabrir | Botão visível acima do teclado; aviso "Dados salvos" e botão "Dados salvos ✓"; dados mantidos | ☐ | ☐ | |

## 5. Resultado

| Decisão | Marque |
|---|---|
| **APROVADO** — a versão pode ser lançada | ☐ |
| **REPROVADO** — corrigir e testar de novo (anotar os itens que falharam) | ☐ |

Assinatura / nome de quem aprovou: ____________________   Data: ____ / ____ / ________

- Situação em 01/12/2026: nenhuma das caixas acima marcada; o teste com usuário final real **não foi feito**.
- Testes do desenvolvedor e perfis simulados (seção 6) **não substituem** este quadro.

---

## 6. Histórico de execuções (desenvolvedor)

Execuções feitas no aparelho ou por script antes da aprovação do usuário final.

| Data | Versão | Tipo | Resultado |
|---|---|---|---|
| 25/11/2026 | 1.1.0 / 1.1.1 | Roteiro no Galaxy A25 + reteste | 13 OK, 1 parcial, 1 não testado; defeito CM-013 achado e corrigido na 1.1.1 |
| 26/11/2026 | 2.0.0 | Funcional no aparelho | Itens principais OK; login Google anotado como OK no APK de release (não confirmado hoje: ver 6.8) |
| 26/11/2026 (madrugada) | 2.0.0 → 2.0.1 | Teste completo | 3 defeitos na 2.0.0 (CM-022, 023, 024), corrigidos na 2.0.1 |
| 26/11/2026 (manhã) | 2.0.1 | Sem internet | Tudo OK; nenhum travamento |
| 28/11/2026 | 2.1.0 | Roteiro completo (itens 1–23) | 22 OK, 1 não testado (11), nenhuma falha |
| 30/11/2026 | 2.2.0 | Teste simulado: 30 perfis, 3 restaurantes | 77/77 verificações (simulado, não é aceitação) |
| 30/11/2026 | 2.2.0 | Verificação geral no celular | Tudo OK; nenhum erro do app |
| 30/11/2026 | 2.3.0 | Reserva pela nuvem, sem cabo | Planta carregada da nuvem; reserva confirmada (servidor de 0 para 1 reserva); 48 testes do serviço passando |
| 30/11/2026 | 2.3.1 | Correções do feedback dos testadores | Mapa da Esri, nomes no zoom 15, cartão do pino; perfil salvo após fechar e reabrir; 45 testes do app passando |

### 6.1 Correções do feedback — 2.3.1 (30/11/2026, Galaxy A25)

| Verificação | Resultado |
|---|---|
| Mapa (CM-040) | Mapa de ruas da Esri carregado; nome dos restaurantes aparece a partir do zoom 15; toque no pino abre o cartão "Kojima · Japonesa · Pina" |
| Perfil (CM-041) | Endereço salvo continua após fechar e reabrir o app; apagar o endereço também fica salvo |
| Testes automáticos | 45 do app passando (1 novo: `juntarUsaOPerfilMaisRecente`) |

### 6.2 Reserva pela nuvem — 2.3.0 (30/11/2026, Galaxy A25)

| Item | Detalhe |
|---|---|
| Ambiente | Serviço de reservas em `https://rota-do-sabor-reservas-b0yd.onrender.com` (Render, plano Free) |
| Conexão | **Sem cabo**: `adb reverse` removido; celular usando a internet |
| Planta do salão | Carregou da nuvem |
| Reserva | Confirmada; `/saude` passou de 0 para 1 reserva |
| Testes automáticos | 48 do serviço de reservas passando |
| Correções que permitiram o teste | Trim da `API_KEY` (PR #11) e endereço real `-b0yd` (PR #12), CM-039 |

### 6.3 Verificação geral no celular — 2.2.0 (30/11/2026, Galaxy A25)

| Verificação | Resultado |
|---|---|
| Versão instalada | APK no aparelho com o mesmo **SHA-256** (hash do arquivo) do APK compilado do código (2.2.0, código 7) |
| Testes automáticos | 44 do app e 47 do serviço de reservas passando |
| Lint | Sem erros (só avisos de rotina: recursos sem uso, versões de bibliotecas) |
| Telas (conta de e-mail de teste) | Cadastro → Home ("Lista atualizada pelo servidor"), filtro Frutos do Mar, favoritar, Busca "cafe" (Café Tão e Tokyo's Café), Detalhes, "Como chegar" (Google Maps, Waze, outro), Mapa (pino → Kojima), Favoritos, Perfil (telefone salvo) |
| Reserva pela planta | Restaurante Leite, Mesa 6, 3 pessoas → 201; mesa "já reservada"; "Ver minhas reservas" → Home na lista; cancelar → 204 |
| Sair | Login; Voltar fecha o app |
| Área do restaurante | Painel do Restaurante Leite e do Kojima (Reservas, Salão e mesas) e Sair |
| logcat | Nenhum travamento, nenhum **ANR** (app sem responder), nenhum erro do app |
| Limpeza | Conta e reserva de teste apagadas |

### 6.4 Teste simulado — 2.2.0 (30/11/2026)

| Item | Detalhe |
|---|---|
| Executor | Assistente de desenvolvimento, contra o serviço real (balanceador + 3 cópias) |
| Participantes | **30 perfis de cliente fictícios** e 3 restaurantes (Bargaço, Restaurante Leite, Kojima) |
| Ação de cada perfil | Abrir lista e planta; reservar uma mesa |
| Situações provocadas | Mesa repetida; pedido repetido; grupo maior que a mesa; cancelar reserva alheia; 10 perfis disputando a mesma mesa ao mesmo tempo; senha errada; restaurante mexendo em outro |
| Falha simulada | Cópia api-2 desligada e religada durante o teste |
| Resultado | 157 requisições, **77/77** verificações, nenhuma falha; reservas de teste canceladas |
| Evidência | [QUADRO_ESTATISTICO_TESTE_SIMULADO.pdf](teste_simulado/QUADRO_ESTATISTICO_TESTE_SIMULADO.pdf) · [resultado_30-11-2026.txt](teste_simulado/resultado_30-11-2026.txt) · [simular30.js](teste_simulado/simular30.js) |

Aviso: perfis simulados medem o sistema sob carga, mas **não contam como aprovação** do usuário final real.

### 6.5 Roteiro completo — 2.1.0 (28/11/2026)

| Item | Detalhe |
|---|---|
| Aparelho | Galaxy A25 (Android 16), cabo USB |
| Ambiente | Serviço de reservas no PC (balanceador + 3 cópias); API do Render no ar |
| Conta | Conta Google do aluno, escolhida por ele na janela do Google (item 18) |
| logcat | Sem travamento e sem erro de permissão do Firestore (regras publicadas em 28/11) |
| Executor | O aluno, com apoio do assistente pelo cabo; aprovação final continua com o usuário final |

| # | Resultado | Observado |
|---|---|---|
| 1 | OK | Login com a logomarca |
| 2 | OK | Cadastro → Home com "Lista atualizada pelo servidor" |
| 3 | OK | Pizza: só Magalhães Pizza e Lupi Pizzeria |
| 4 | OK | Busca "Tio": só Tio Pepe |
| 5 | OK | Detalhes com foto, endereço, bairro, descrição e galeria |
| 6 | OK | Tio Pepe entrou e saiu de Favoritos |
| 7 | OK | Google Maps abriu (pediu ponto de partida: Maps sem permissão de localização) |
| 8 | OK | Bargaço, Dom. 29/11, 12:00, mesa para 2: "Reserva confirmada" (201) |
| 9 | OK | Com 2 reservas, cancelar a das 13:00 removeu só ela (204) |
| 10 | OK | Endereço salvo e mantido após fechar e abrir; depois restaurado |
| 11 | Não testado | Abriria a galeria pessoal do dono do aparelho |
| 12 | OK | Sair → login; Voltar fechou o app |
| 13 | OK | Temas claro e escuro legíveis |
| 14 | OK | Fechado à força e reaberto: Home com reserva e favoritos |
| 15 | OK | Modo avião: "Sem conexão: mostrando a última lista salva"; "Tentar de novo" com rede → "Lista atualizada pelo servidor" |
| 16 | OK | Pino no Pina abriu o Kojima |
| 17 | OK | Após "Ver minhas reservas", Home mostrou a lista |
| 18 | OK | Login pelo **G**: nome, foto e "Conta Google · dados salvos no aparelho e na nuvem" |
| 19 | OK | Favoritos voltaram do Firestore; reserva voltou do servidor |
| 20 | OK | Mesma mesa: "Esse horário já foi reservado…" (409 na api-2) |
| 21 | OK | `derrubar 1` → api-1 fora da fila; reserva confirmada pela api-3 |
| 22 | OK | Sem servidor: "Sem conexão com o servidor. A reserva não foi feita" |
| 23 | OK | Conta de e-mail reservou (201) e cancelou (204) como conta local |

| Resumo | Detalhe |
|---|---|
| Placar | 22 OK, 1 não testado (11), nenhuma falha |
| Observação | Item 20 dizia "por outra pessoa" mesmo para a própria pessoa: registrado como CM-033, corrigido na 2.2.0 |
| Limpeza | Reservas canceladas; favorito, endereço, modo avião e tema restaurados |

### 6.6 Sem internet — 2.0.1 (26/11/2026, manhã)

Galaxy A25 pelo cabo, sem internet (Wi-Fi sem rede, sem dados móveis); logcat sem travamento.

| Verificação | Resultado |
|---|---|
| Login vazio, e-mail sem "@", senha de 2 caracteres | OK: "Entrar" desativado + "Informe um e-mail válido e uma senha com 4 ou mais caracteres." |
| Cadastro com senhas diferentes / iguais | OK: "As senhas não coincidem." / entra na Home |
| Home sem internet | OK: "Sem conexão: mostrando a última lista salva", lista completa |
| Perfil salvo, fechar e abrir | OK: dados mantidos (SQLite); abre na Home (sessão) |
| Reserva e favorito sem internet, fechar e abrir | OK: mantidos |
| Cancelar; Sair; Voltar; reabrir | OK: reserva some; Voltar fecha; reabre no login |
| Entrar de novo com o mesmo e-mail | Perfil e favoritos vazios: esperado ("Sair" apaga os dados do aparelho; só a conta Google restaura da nuvem) |
| Mapa sem internet | OK: mapa e pinos (imagens em cache), sem travar |
| Botão Google | Janela "Escolha uma conta" fechada sem escolher; volta ao login sem erro |

### 6.7 Teste completo — 2.0.0 → 2.0.1 (26/11/2026, madrugada)

Galaxy A25 (Android 16) pelo cabo, logado na conta Google do aluno, sem alterar os dados dele; **logcat** (log do Android) sem travamento.

| Verificação | 2.0.0 | 2.0.1 |
|---|---|---|
| Home "Lista atualizada pelo servidor"; 8 categorias somando 14 restaurantes | OK | OK |
| Busca por nome, bairro, categoria; termo inexistente → "Nenhum resultado" | OK | OK |
| Busca "CAFE" e "kojima " | **Falhou** | OK (CM-022) |
| Detalhes e menu "Como chegar" | OK | — |
| Favoritar/desfavoritar; aba Favoritos | OK | — |
| Tema claro: telas legíveis | OK | OK |
| Tema claro: relógio e ícones do topo | **Falhou** (quase invisíveis) | OK (CM-023) |
| Girar a tela com busca / reserva preenchidas | **Falhou** (apagava) | OK (CM-024) |
| Tema escuro: ícones do topo | OK | OK |

### 6.8 Funcional — 2.0.0 (26/11/2026)

Galaxy A25 (Android 16) pelo cabo (adb), APK 2.0.0 assinado instalado sobre o 1.1.1.

| Itens | Resultado | Observado |
|---|---|---|
| 1, 2 | OK | Login com logomarca; e-mail → Home |
| 15 | OK | "Lista atualizada pelo servidor"; modo avião → "última lista salva"; "Tentar de novo" com rede → servidor |
| 16 | OK | Pinos pelo Recife; pino no Pina → Detalhes |
| 8, 17 | OK | Reserva → "Ver minhas reservas" → Home na lista (CM-013 mantida) |
| 14 | OK | Fechado à força e reaberto: Home, e-mail do perfil e reserva mantidos |
| 9, 12 | OK | Reserva cancelada; Sair → login; Voltar fecha; reabrir pede login |
| 18 | OK (não confirmado hoje) | Anotado em 26/11: após cadastrar SHA-1/SHA-256 da chave de release e trocar o `google-services.json`, login pelo **G** com a conta do aluno. Porém o `google-services.json` atual só lista o certificado de debug; repetir este item com o APK de release depois de conferir a SHA no Firebase ([DEPLOY.md](DEPLOY.md), seção 4.2) |
| 19 | Não testado | Feito depois, no roteiro da 2.1.0 |
| 3–7, 10, 11, 13 | Não repetidos | Iguais à 1.1.x, testados em 25/11 |

### 6.9 Funcional — 1.1.0 / 1.1.1 (25/11/2026)

Samsung Galaxy A25 (SM-A256E), Android 16, pelo cabo (adb), APK de release 1.1.0 assinado e API no Render.

| # | Resultado | Observado |
|---|---|---|
| 1 | OK | Login com logomarca (tema escuro) |
| 2 | OK | Cadastro → lista |
| 3 | OK | Pizza: Magalhães Pizza e Lupi Pizzeria |
| 4 | OK | "Tio": só Tio Pepe |
| 5 | OK | Detalhes com foto, endereço, bairro, descrição e 3 fotos |
| 6 | OK | Favorito aparece; desmarcado, lista vazia |
| 7 | OK | Menu (Google Maps, Waze, outro); Maps em modo rota |
| 8 | OK | Reserva em "Minhas reservas" **e no banco do Render** |
| 9 | OK | Cancelar uma de 2 removeu só ela, no app e no servidor |
| 10 | OK | Telefone e endereço salvos ("Dados salvos.") |
| 11 | Não testado | Galeria pessoal do dono do aparelho |
| 12 | OK | Sair; Voltar fechou o app |
| 13 | Parcial | Tema escuro OK; claro não verificado |
| 14 | OK | Sair e entrar com o mesmo e-mail: reserva voltou **do servidor** |
| 15 | OK | Modo avião: abriu, entrou e mostrou a lista |

| Achado | Detalhe |
|---|---|
| Defeito (fora do roteiro) | Após "Ver minhas reservas", a aba Home mostrava o Perfil; reproduzido 2 vezes |
| Origem | Já existia na 1.0.0 |
| Registro | CM-013 (Correção de bug) no [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) |
| Reteste na 1.1.1 | APK 1.1.1 sobre o 1.1.0 (mesma assinatura): Home mostrou a lista; 4 abas e Voltar OK |
| Limpeza | Conta e reservas de teste apagadas no servidor |

## 7. Glossário

| Termo | Definição curta |
|---|---|
| Teste de aceitação | Teste manual em que o usuário final aprova ou reprova a versão |
| Usuário final | Quem usa o app de fato (cliente ou dono de restaurante), não o desenvolvedor |
| Teste simulado | Script que imita vários usuários; mede o sistema, não aprova a versão |
| Failover | Outra cópia do servidor assume quando uma cai |
| logcat | Log do sistema Android, usado para ver erros e travamentos |
| ANR | "Application Not Responding": app parado sem responder |
| `adb reverse` | Redireciona uma porta do celular para o PC pelo cabo USB |
| 201 / 204 / 409 | Códigos HTTP: criado / removido sem conteúdo / conflito (mesa já reservada) |

---

[Relatório](README.md) · [Controle de Versões](CONTROLE_DE_VERSOES.md) · [Controle de Mudanças](CONTROLE_DE_MUDANCAS.md) · [Deploy](DEPLOY.md) · [Teste de Aceitação](TESTE_DE_ACEITACAO.md) · [Página inicial](../../README.md)
