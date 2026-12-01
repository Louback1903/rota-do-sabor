# Roteiro da apresentação: Rota do Sabor (N2, quinta 03/12/2026)

[Relatório](README.md) · [Guia técnico](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) · [Roteiro da apresentação](ROTEIRO.md) · [Página inicial](../../README.md)

**Objetivo:** seguir uma ordem fixa na apresentação para provar, no celular, os 5 itens do Road Map da 2ª unidade.

## Resumo

- Primeiro a leitura (o que mostrar de documento), depois a demonstração no celular, passo a passo.
- Cada passo diz: o que fazer, o que deve aparecer e qual pedido do professor ele prova.
- Se a internet ou o servidor falharem, use o plano B no fim desta página.

## 1. Ordem de leitura dos documentos

| Ordem | Documento | O que a pessoa encontra |
|---|---|---|
| 1 | [Relatório da quinta](README.md) (também em [PDF](RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf)) | Resumo simples, tabela "pedido do professor x entrega", esquema do login, SHA-1/SHA-256, mudanças da 2.3.1 |
| 2 | Este roteiro | Ordem da demonstração e plano B |
| 3 | [Guia técnico](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) | Cada requisito no nível do código: classes, funções, tabelas do banco, rotas HTTP, testes |
| 4 | [Relatório da sexta](../sexta/README.md) | Serviço de reservas distribuído (balanceador, 3 réplicas, 409, idempotência), usado pelo passo 11 |
| 5 | [Deploy](../segunda/DEPLOY.md) | Publicação no Render, assinatura do APK e cadastro no Firebase |
| 6 | [Conta de teste do restaurante](../RESTAURANTE_TESTE.md) | E-mail e senha de demonstração do painel do restaurante (passo 15) |

## 2. Preparação (antes da aula)

| # | Ação | Resultado esperado |
|---|---|---|
| P1 | Instalar `RotaDoSabor-2.3.1.apk` (build debug) no celular | App "Rota do Sabor" 2.3.1 instalado |
| P2 | Ligar Wi-Fi ou 4G e carregar o celular | Internet funcionando |
| P3 | Uns 5 min antes, abrir no navegador do celular `https://rota-do-sabor-api.onrender.com/saude` e `https://rota-do-sabor-reservas-b0yd.onrender.com/saude` | Os dois respondem `status` ok (se estavam dormindo, levam cerca de 50 s) |
| P4 | Entrar no app com Google, abrir a aba Mapa e aproximar no Pina e em Boa Viagem; depois Perfil → Sair | Lista salva no SQLite e ruas do mapa no cache; app parado na tela de Login |
| P5 | (Opcional) No PC, abrir o console do Firebase: Authentication → Usuários e Firestore → `usuarios` | Pronto para mostrar a conta e o documento na nuvem |

## 3. Versão de 8 a 10 minutos (a apresentação)

Mostra os 5 itens do Road Map sem cansar. Os números de "Passos" são da demonstração completa (seção 4), que fica como reserva para perguntas.

| Tempo | Bloco | O que mostrar | Passos | Prova |
|---|---|---|---|---|
| 0:00–1:00 | Abertura (slide) | Problema: onde comer bem no Recife e reservar sem ligar. Solução: app com 14 restaurantes, mapa e reserva pela planta do salão | — | Contexto |
| 1:00–2:00 | Arquitetura (slide) | App → Firebase (login e nuvem) → API do catálogo e serviço de reservas no Render; os 5 itens do Road Map | — | Visão geral |
| 2:00–3:30 | Login e sessão | Entrar com Google → Perfil com nome, e-mail e foto → fechar e abrir: abre direto na Home | 1, 2, 3, 7 | 1. Google Auth; 2. Sessão |
| 3:30–4:30 | API | Home com "Lista atualizada pelo servidor"; Busca `japonesa` | 4, 8 | 3. APIs |
| 4:30–6:00 | Persistência | Favoritar um restaurante; Perfil → telefone → "Salvar dados" ("Dados salvos ✓"); modo avião → reabrir → "mostrando a última lista salva" | 5, 6, 12 | 4a. SQLite; 4b. Firebase |
| 6:00–7:30 | Mapas | Aba Mapa com os pinos → aproximar → nome no pino → cartão → "Ver restaurante" → "Como chegar" | 9, 10 | 5. Mapas |
| 7:30–8:30 | Reserva | Reservar mesa → planta do salão → mesa livre → "Reserva confirmada" | 11 | 3. APIs (serviço de reservas) |
| 8:30–9:30 | Encerramento (slide) | 45 testes automáticos, código no GitHub, versão 2.3.1 com o feedback dos testadores | — | Qualidade |

Dicas:
- Desligue o modo avião logo depois do bloco de persistência; a reserva precisa de internet.
- Se o tempo apertar, corte o modo avião e o "Como chegar"; os 5 itens continuam provados.
- Sugestão de slides com prints (pasta [docs/imagens](../imagens)): Home, Detalhes, Mapa (nome no pino + cartão), Planta do salão, Painel do restaurante.

## 4. Demonstração completa (reserva para perguntas)

| Passo | Ação | Resultado esperado | Prova |
|---|---|---|---|
| 1 | Abrir o app | Tela de Login (não há sessão) | 2. Sessão |
| 2 | Tocar no botão do Google ("Continuar com Google") e escolher a conta | Janela de contas do Google; depois a Home | 1. Google Auth; O1; O2 (login só funciona com o SHA-1 cadastrado) |
| 3 | Aba Perfil | Nome, e-mail e foto da conta Google; texto "Conta Google · dados salvos no aparelho e na nuvem" | 1. Google Auth; 4b. Firebase |
| 4 | Aba Home | Aviso "Lista atualizada pelo servidor" e os 14 restaurantes | 3. APIs |
| 5 | Abrir o Kojima e tocar no coração (favoritar); abrir a aba Favoritos | Kojima aparece em Favoritos | 4a. SQLite; 4b. Firebase |
| 6 | Perfil → preencher o telefone → "Salvar dados" | Teclado não cobre o botão; aviso "Dados salvos"; botão vira "Dados salvos ✓" | 4a e 4b; mudança da 2.3.1 |
| 7 | Fechar o app (tirar dos recentes) e abrir de novo | Abre direto na Home; telefone e favorito continuam | 2. Sessão; 4a. SQLite |
| 8 | Aba Busca → digitar `cafe` (sem acento) | Aparecem Café Tão e Tokyo's Café | Extra: busca sem acento |
| 9 | Aba Mapa → aproximar com dois dedos → tocar no pino do Kojima | Nomes aparecem abaixo dos pinos (zoom 15 ou mais); cartão "Kojima", "Japonesa • Pina"; "Ver restaurante" abre os Detalhes ([print](../imagens/app_mapa.jpg)) | 5. Mapas; mudança da 2.3.1 |
| 10 | Detalhes → "Como chegar" → Google Maps (ou Waze); voltar ao app | O app de mapas abre com a rota até o restaurante | 5. Mapas (Intent) |
| 11 | Detalhes → "Reservar mesa" → dia, horário, mesa livre na planta, pessoas → "Confirmar reserva" → "Ver minhas reservas" | Diálogo "Reserva confirmada"; a reserva aparece em "Minhas reservas" no Perfil ([print](../imagens/app_planta_reserva.jpg)) | 3. APIs (serviço de reservas) |
| 12 | Ligar o modo avião → fechar e abrir o app → esperar uns segundos (3 tentativas) | Abre na Home, mesmo sem internet, com "Sem conexão: mostrando a última lista salva" | 4a. SQLite (cache); 2. Sessão sem rede |
| 13 | Desligar o modo avião → "Tentar de novo" | Volta a "Lista atualizada pelo servidor" | 3. APIs |
| 14 | Perfil → "Sair" → tocar em Voltar do Android | Tela de Login; Voltar não reabre a conta | 2. Sessão |
| 15 | Entrar de novo com Google → Perfil e Favoritos | Telefone e Kojima voltam (o "Sair" apagou o SQLite; os dados vieram do Firestore); reserva em "Minhas reservas" | 4b. Firebase |
| 16 | (Opcional, no PC) Console do Firebase | Usuário em Authentication; documento `usuarios/{uid}` com `telefone`, `favoritos` e `atualizadoEm` | 1 e 4b |
| 17 | (Opcional) Perfil → Sair → "Sou restaurante parceiro" → conta do Kojima ([conta de teste](../RESTAURANTE_TESTE.md)) → escolher o dia da reserva | Painel com a reserva feita no passo 11 ([print](../imagens/app_painel_restaurante.jpg)) | Extra: área do restaurante (2.2.0) |

Fazer o passo 17 logo depois da demonstração: as reservas do Render somem se o serviço reiniciar (plano grátis).

## 5. Plano B

| Problema | O que fazer | O que ainda dá para provar |
|---|---|---|
| Servidor do Render dormindo | Abrir as duas URLs `/saude` (P3) e esperar cerca de 50 s; o próprio app também acorda o serviço na abertura (`acordarServidor()`) | Tudo, depois que acordar |
| Home mostra "Sem conexão" com internet ligada | Esperar e tocar em "Tentar de novo" | API, assim que o servidor responder |
| Sem internet na sala | Usar 4G do celular; se não houver, seguir só com o que é local | Sessão (abre na Home), SQLite (lista salva, perfil, favoritos), busca, mapa com as ruas guardadas na P4 |
| Reserva falha ("Sem conexão com o servidor...") | É o comportamento correto: sem servidor não há reserva. Mostrar o [print da planta](../imagens/app_planta_reserva.jpg) e o [relatório da sexta](../sexta/README.md) | Tratamento de falha de rede |
| Login Google falha | Conferir a internet; mostrar o SHA-1 cadastrado no console do Firebase e a seção SHA do [relatório](README.md) | Configuração do Firebase |
| Mapa sem ruas (cinza) | Sem internet o mapa só mostra as ruas já guardadas; os pinos, nomes e cartão continuam funcionando | Pinos, cartão e "Ver restaurante" |
| Celular com problema | Mostrar os prints em [docs/imagens](../imagens) e o código pelos links do relatório | Implementação no código e testes (45) |

## 6. Respostas rápidas para perguntas prováveis

| Pergunta | Resposta curta |
|---|---|
| Onde está o esquema do login do quadro? | Seção "Arquitetura do login" do [relatório](README.md): LoginScreen → AuthViewModel → AuthRepository → Credential Manager → token → FirebaseAuth |
| Como obteve o SHA-1? | `gradlew signingReport` (Método 1); o Keystore Explorer com `~/.android/debug.keystore` e senha `android` (Método 2) mostra o mesmo valor |
| Por que o APK é debug? | Os testadores já tinham o debug instalado; o de release tem outra assinatura e exigiria desinstalar. As duas chaves estão cadastradas no Firebase |
| O que vai para o SQLite e o que vai para a nuvem? | SQLite: perfil, favoritos, reservas e cache da lista. Firestore: perfil, favoritos e reservas da conta Google |
| E se aparelho e nuvem tiverem perfis diferentes? | Vence o editado mais recente (`atualizadoEm`), em `juntar()` |
| Por que osmdroid e não Google Maps SDK? | Não exige chave de API nem cobrança; ruas da Esri gratuitas |

---

[Relatório](README.md) · [Guia técnico](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) · [Roteiro da apresentação](ROTEIRO.md) · [Página inicial](../../README.md)
