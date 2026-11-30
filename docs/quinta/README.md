# Programação e Dispositivos Móveis — Rota do Sabor

Relatório da N2 da cadeira de quinta-feira. Aqui você encontra o que o professor pediu, o que foi entregue, como o app está organizado e como demonstrar.

| Campo | Valor |
|---|---|
| Aluno | Thiago Louback |
| Disciplina | Programação e Dispositivos Móveis |
| Dia | Quinta-feira |
| Projeto | Rota do Sabor — guia gastronômico do Recife (app Android) |
| Versão | 2.2.0 (`versionCode` 7) |
| Repositório | [github.com/Louback1903/rota-do-sabor](https://github.com/Louback1903/rota-do-sabor) |
| Guia técnico (código, telas e fluxos) | [N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) |

## O app em poucas palavras

- Mostra 14 restaurantes do Recife, com fotos, categoria, bairro e endereço.
- Permite buscar, filtrar por categoria, favoritar e ver os restaurantes no mapa.
- O cliente reserva uma mesa escolhendo o lugar na **planta do salão** (desenho das mesas do restaurante).
- O dono do restaurante tem um painel próprio para ver reservas e organizar as mesas.
- Entra com a conta Google e guarda os dados no aparelho e na nuvem.
- É o mesmo projeto das três cadeiras da N2; aqui o foco é o **aplicativo Android**.

## O que foi pedido x o que foi entregue

O roteiro da 2ª unidade (quadro de 22/10/2026) pediu cinco itens, mais duas orientações de configuração.

| Pedido | Como foi feito | Onde ver |
|---|---|---|
| Login com Google | O **Credential Manager** (API do Android que mostra a escolha de conta) entrega um **token de identidade** (prova assinada pelo Google de quem é o usuário). O **FirebaseAuth** confere o token e devolve nome, e-mail e foto | [AuthRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth/AuthRepository.kt), [AuthViewModel.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth/AuthViewModel.kt) |
| Controle de sessão | A sessão fica salva no aparelho. Ao reabrir o app, ele vai direto para a Home. "Sair" encerra a sessão e limpa a pilha de telas | [SessaoRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/SessaoRepository.kt), [AppNavigation.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/navigation/AppNavigation.kt) |
| Consumo de APIs | A lista de restaurantes vem de uma **API REST** (serviço web que responde em JSON) publicada no Render. As reservas vão para o serviço de reservas | [RestauranteRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/RestauranteRepository.kt), [ReservasApi.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ReservasApi.kt) |
| Persistência local (SQLite) | Banco `rotadosabor.db` com perfil, favoritos, reservas e cópia da última lista recebida | [BancoLocal.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/BancoLocal.kt) |
| Persistência em nuvem (Firebase) | Com login Google, os dados também vão para o **Cloud Firestore** (banco na nuvem do Google) e voltam no próximo login | [NuvemRepository.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/NuvemRepository.kt), [ArmazenamentoCombinado.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/data/ArmazenamentoCombinado.kt) |
| Mapas | Aba Mapa com **OpenStreetMap** (mapa aberto, sem chave de API) e um pino por restaurante. "Como chegar" abre o Google Maps ou o Waze | [MapaScreen.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/MapaScreen.kt), [ComoChegar.kt](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens/ComoChegar.kt) |
| Orientação: arquitetura do login | Fluxo View → ViewModel → AuthRepository → Credential Manager → token → FirebaseAuth, igual ao quadro | [pacote auth/](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth) |
| Orientação: impressões digitais | **SHA-1 e SHA-256** (códigos que identificam o certificado do app) obtidos com o `signingReport` do Gradle e cadastrados no Firebase | [Guia técnico, seção 6](N2_PROGRAMACAO_DISPOSITIVOS_MOVEIS.md) |

## Arquitetura em camadas

Cada camada tem uma única responsabilidade. A tela não fala com banco nem com rede: ela pede ao ViewModel, que pede ao repositório.

```text
 TELA (screens/)  →  VIEWMODEL (viewmodel/, auth/)  →  REPOSITÓRIO (data/, auth/)  →  FONTE DE DADOS
 mostra o estado     guarda o estado da tela            sabe falar com uma fonte       SQLite, Firestore,
 e repassa toques    e decide o que fazer               de dados                       APIs, Google
```

| Camada | Pacote | Responsabilidade |
|---|---|---|
| Tela | [screens/](../../app/src/main/java/br/edu/novaroma/rotadosabor/screens) | Telas em **Jetpack Compose** (forma moderna de desenhar telas no Android, por código Kotlin). Só exibem dados e avisam as ações do usuário |
| ViewModel | [viewmodel/](../../app/src/main/java/br/edu/novaroma/rotadosabor/viewmodel), [auth/](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth) | **ViewModel** (classe que guarda o estado da tela e sobrevive à rotação). São três: `AppViewModel` (dados), `AuthViewModel` (login e sessão) e `DonoViewModel` (área do restaurante) |
| Repositório | [data/](../../app/src/main/java/br/edu/novaroma/rotadosabor/data), [auth/](../../app/src/main/java/br/edu/novaroma/rotadosabor/auth) | **Repositório** (classe que esconde de onde vem o dado). Há um por fonte: SQLite, Firestore, catálogo, reservas, sessão e salão |
| Estado | [state/](../../app/src/main/java/br/edu/novaroma/rotadosabor/state) | Usuário, perfil, favoritos e reservas em memória enquanto o app está aberto |
| Modelo | [model/](../../app/src/main/java/br/edu/novaroma/rotadosabor/model) | Entidades do domínio: restaurante, reserva, mesa e regras de busca |
| Navegação | [navigation/](../../app/src/main/java/br/edu/novaroma/rotadosabor/navigation) | Rotas entre telas, barra inferior e escolha da tela inicial pela sessão |

## Principais fluxos

| Fluxo | O que acontece | Peças envolvidas |
|---|---|---|
| Abertura e sessão | A navegação pergunta ao `AuthViewModel` se há sessão. Se houver, abre a Home; se não, o Login | `AppNavigation`, `AuthViewModel`, `SessaoRepository` |
| Login com Google | O usuário escolhe a conta, o token vai ao FirebaseAuth e os dados da nuvem são juntados aos do aparelho | `LoginScreen`, `AuthRepository`, `ArmazenamentoCombinado` |
| Lista de restaurantes | Até 3 tentativas na API (espera de 2 s e 4 s). Sem resposta, usa o **cache** (cópia salva da última resposta) no SQLite e, por último, a lista fixa do app. A Home avisa de onde veio a lista | `RestauranteRepository`, `BancoLocal`, `HomeScreen` |
| Favoritos | Tocar no coração salva no SQLite e, com Google, no Firestore | `AppViewModel`, `ArmazenamentoCombinado` |
| Reserva pela planta | O cliente escolhe dia, horário e mesa na planta. O servidor confirma (**HTTP 201**, "criado") ou recusa mesa já ocupada (**HTTP 409**, "conflito"). A reserva confirmada é salva no aparelho e na nuvem | `ReservationScreen`, `PlantaDoSalao`, `ReservaRepository`, `SalaoApi` |
| Mapa e Como chegar | Pinos no mapa abrem os Detalhes. "Como chegar" oferece Google Maps, Waze ou outro app | `MapaScreen`, `DetailsScreen`, `ComoChegar` |
| Área do restaurante | "Sou restaurante parceiro" leva ao login do dono. O painel tem as abas Reservas e Salão e mesas | `DonoLoginScreen`, `DonoScreen`, `DonoViewModel`, `SalaoApi` |
| Sair | Encerra a sessão no Firebase e no Google e esvazia a pilha de telas. O botão Voltar não reabre a conta | `AuthViewModel`, `AppNavigation` (`popUpTo(0)`) |

## Integração com as outras cadeiras

| Cadeira | O que ela fornece ao app | Como o app usa |
|---|---|---|
| Configuração e Manutenção de Software (segunda) | API do catálogo publicada no Render, com versionamento e CI | `GET /restaurantes` na abertura e no "Tentar de novo" |
| Sistemas Distribuídos (sexta) | Serviço de reservas com balanceador e três réplicas | Reservas, planta do salão e painel do restaurante, com token do Google e chave do app em cada pedido |

## Evolução por versão

| Versão | Data | O que mudou no app |
|---|---|---|
| 1.0.0 | 28/10/2026 | Base aprovada da 1ª unidade: telas, favoritos, reserva simples, perfil e visual "Terra do Cariri" |
| 2.0.0 | 26/11/2026 | Itens da 2ª unidade: login Google, sessão, SQLite, Firestore, mapa e API com cache |
| 2.0.1 | 26/11/2026 | Correções: busca sem acento, ícones no tema claro e girar a tela sem perder o que foi digitado |
| 2.1.0 | 27/11/2026 | Integração com as outras cadeiras: catálogo no Render e serviço de reservas |
| 2.2.0 | 29/11/2026 | Área do restaurante e reserva pela planta do salão |

## Testes e qualidade

| Verificação | Resultado |
|---|---|
| **Testes unitários** (testes automáticos de partes isoladas do código) | 44 testes, todos passando: estado (8), busca (5), persistência (10), planta do salão (7), reservas pelo servidor (14) |
| **Lint** (análise automática que procura erros e más práticas) | 0 erros |
| Integração contínua | Os testes rodam a cada envio ao GitHub (GitHub Actions) |
| Teste no aparelho | Samsung Galaxy A25 com Android 16, em 27, 29 e 30/11/2026 |
| Verificação geral (30/11) | APK instalado igual ao último build; todas as telas percorridas; nenhum travamento no registro do Android |

## Limitações

| Limitação | Motivo |
|---|---|
| Facebook e Apple em modo demonstração | O roteiro pediu só o Google; os outros exigem contas de desenvolvedor próprias |
| Login por e-mail e senha validado só no aparelho | Não usa o login por e-mail do Firebase |
| Reserva depende do serviço de reservas rodando no computador | O serviço da sexta roda localmente; o celular acessa por cabo USB ou Wi-Fi |
| Primeira resposta do catálogo pode levar cerca de 1 minuto | O plano gratuito do Render "dorme" sem uso; o app mostra a lista salva enquanto isso |
| Posição do Café Tão no mapa é aproximada | O endereço não foi encontrado no OpenStreetMap |

## Como demonstrar

| Ordem | Tela | O que mostrar |
|---|---|---|
| 1 | Login | Botão do Google → escolha da conta → Perfil com nome, e-mail e foto |
| 2 | Home | Aviso "Lista atualizada pelo servidor" e filtro por categoria |
| 3 | Fechar e reabrir | O app abre direto na Home (sessão mantida) |
| 4 | Modo avião + "Tentar de novo" | Aviso de lista salva: o app continua funcionando (cache SQLite) |
| 5 | Mapa | Pinos no Recife; tocar num pino abre os Detalhes |
| 6 | Detalhes → Reservar | Escolher a mesa na planta e confirmar |
| 7 | Perfil | Reserva em "Minhas reservas"; cancelar |
| 8 | Login → "Sou restaurante parceiro" | Painel com reservas e planta do salão (conta em [RESTAURANTE_TESTE.md](../RESTAURANTE_TESTE.md)) |
| 9 | Sair | Volta ao Login; o Voltar não reabre a conta |

## Glossário

| Termo | O que significa | Onde aparece no projeto |
|---|---|---|
| Jetpack Compose | Biblioteca para desenhar telas por código Kotlin | Todas as telas em `screens/` |
| ViewModel | Classe que guarda o estado da tela e sobrevive à rotação | `AppViewModel`, `AuthViewModel`, `DonoViewModel` |
| Repositório | Classe que esconde de onde vem o dado | `data/` e `auth/AuthRepository.kt` |
| Credential Manager | API do Android que mostra a escolha de conta para login | `AuthRepository.kt` |
| Token de identidade (JWT) | Prova assinada pelo Google de quem é o usuário | Login e cada reserva enviada ao servidor |
| FirebaseAuth | Serviço do Google que confere o login e identifica o usuário | `AuthRepository.kt` |
| Cloud Firestore | Banco de dados na nuvem do Firebase | `NuvemRepository.kt` |
| SQLite | Banco de dados leve gravado no próprio celular | `BancoLocal.kt` |
| Cache | Cópia salva da última resposta, usada quando não há conexão | Tabela `cache_api` |
| API REST | Serviço web acessado por endereços e que responde em JSON | Catálogo no Render e serviço de reservas |
| Código HTTP (201, 409) | Número da resposta do servidor: 201 = criado, 409 = conflito | Confirmação ou recusa da reserva |
| SHA-1 / SHA-256 | Impressões digitais do certificado que assina o app | Cadastro do app no Firebase |
| Pilha de telas | Histórico de telas que o botão Voltar percorre | `AppNavigation.kt` (`popUpTo(0)`) |

## Referências

- ANDROID DEVELOPERS. *Jetpack Compose*. Disponível em: https://developer.android.com/compose. Acesso em: 30 nov. 2026.
- ANDROID DEVELOPERS. *Credential Manager*. Disponível em: https://developer.android.com/identity/sign-in/credential-manager. Acesso em: 30 nov. 2026.
- FIREBASE. *Firebase Authentication e Cloud Firestore*. Disponível em: https://firebase.google.com/docs. Acesso em: 30 nov. 2026.
- OSMDROID. *osmdroid: OpenStreetMap-Tools for Android*. Disponível em: https://github.com/osmdroid/osmdroid. Acesso em: 30 nov. 2026.
