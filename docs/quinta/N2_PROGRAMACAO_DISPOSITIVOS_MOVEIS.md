# N2 — Programação e Dispositivos Móveis · Rota do Sabor (versão 2.0)

Aluno: Thiago Louback · Faculdade Nova Roma · 2ª Unidade

O Road Map da 2ª Unidade (quadro de 22/10) pediu: **Google Auth, controle de sessão, APIs em Android,
persistência (SQLite local e Cloud/Firebase) e mapas**, seguindo a arquitetura **View → ViewModel → AuthRepository →
Credential Manager → token de identidade → FirebaseAuth**. Tudo foi feito em cima do app já aprovado na 1ª unidade,
sem mudar o visual.

---

## 1. Resumo do que entrou

| Item do quadro | Como ficou no app | Arquivos principais |
|---|---|---|
| **Google Auth** (login com Google) | Botão "G" da tela de login abre a escolha de conta Google (Credential Manager), pega o **token de identidade** e entra no **FirebaseAuth**. O Firebase devolve **uid, nome, e-mail e URL da foto**, que vão para o Perfil. | `auth/AuthRepository.kt`, `auth/AuthViewModel.kt`, `screens/LoginScreen.kt` |
| **Arquitetura do quadro** | View (telas) ⇄ **ViewModel** (estado da tela) ⇄ **AuthRepository** → Credential Manager → token → FirebaseAuth | `auth/`, `viewmodel/AppViewModel.kt` |
| **Controle de sessão** | Quem entrou fica logado ao fechar e reabrir o app (abre direto na Home). Sessão do Google é conferida no FirebaseAuth. **Sair** encerra a sessão, desconecta do Google e esvazia a pilha de telas. | `data/SessaoRepository.kt`, `auth/AuthViewModel.kt`, `navigation/AppNavigation.kt` |
| **APIs em Android** | Lista de restaurantes vem de uma **API REST** (`GET /restaurantes`, JSON) publicada no Render. Sem internet: usa a **última resposta salva no SQLite** e, por último, a lista fixa. A Home avisa de onde veio a lista e tem "Tentar de novo". | `data/RestauranteRepository.kt`, `screens/HomeScreen.kt` |
| **Persistência local (SQLite)** | Banco `rotadosabor.db` com as tabelas `perfil`, `favoritos`, `reservas` e `cache_api`. Favoritos, reservas, dados do perfil e foto **continuam salvos depois de fechar o app**. | `data/BancoLocal.kt`, `state/AppState.kt` |
| **Persistência na nuvem (Firebase)** | Com login Google, cada mudança também vai para o **Firestore** (`usuarios/{uid}` e `usuarios/{uid}/reservas`). Ao entrar com a mesma conta em outro aparelho (ou depois de sair), os dados voltam da nuvem. | `data/NuvemRepository.kt`, `data/ArmazenamentoCombinado.kt` |
| **Mapas** | Nova aba **Mapa** com um pino por restaurante (OpenStreetMap). Tocar no pino abre os Detalhes. O botão "Como chegar" (Google Maps / Waze) continua nos Detalhes. | `screens/MapaScreen.kt`, `navigation/BottomBar.kt` |
| **Chaves SHA-1 / SHA-256** (quadro) | Tiradas do `debug.keystore` (Método 2 do quadro, senha `android`) e cadastradas no Firebase. | ver seção 4 |

---

## 2. Arquitetura (igual ao quadro)

```
 LoginScreen (View)
      │  toque no "G"
      ▼
 AuthViewModel ── atualiza o "estado da tela" (carregando / erro) ──► LoginScreen
      │
      ▼
 AuthRepository
      │ 1) Credential Manager  → define o método de login (conta Google)
      │ 2) token de identidade do Google
      │ 3) FirebaseAuth        → confere a conta e libera: uid, nome, e-mail, URL da foto
      ▼
 AppViewModel ── AppState (perfil, favoritos, reservas) ──► telas
      │
      ├── BancoLocal (SQLite)        → dados no aparelho
      ├── NuvemRepository (Firestore) → dados na nuvem (só com login Google)
      └── RestauranteRepository       → API REST → cache SQLite → lista fixa
```

- **View** = arquivos em `screens/` (Compose). Não falam com banco nem com rede.
- **ViewModel** = `AuthViewModel` (login e sessão) e `AppViewModel` (dados). Sobrevivem a girar a tela.
- **Repository** = `AuthRepository`, `RestauranteRepository`, `NuvemRepository`, `BancoLocal`, `SessaoRepository`.

---

## 3. Roteiro de demonstração (5 minutos)

1. **Sessão**: entre com e-mail e senha → favorite 1 restaurante e faça 1 reserva → **feche o app** (tire da lista de recentes) → abra de novo: entra **direto na Home** e o favorito/reserva **continuam lá** (SQLite).
2. **API**: mostre o aviso "Lista atualizada pelo servidor" na Home. Ative o **modo avião** → toque "Tentar de novo" → aparece "Sem conexão: mostrando a última lista salva" e o app continua funcionando (cache SQLite).
3. **Mapa**: aba Mapa → pinos no Recife → toque num pino → abre os Detalhes.
4. **Sair** (Perfil): volta ao Login; o botão voltar não retorna para dentro do app (pilha esvaziada).
5. **Google Auth**: toque no **G** → escolha a conta → entra com **nome, e-mail e foto da conta Google** no Perfil ("Conta Google · dados salvos no aparelho e na nuvem").
6. **Nuvem**: favorite algo → **Sair** → entre de novo com o Google → o favorito volta (veio do Firestore). Se quiser, mostre o dado no console do Firebase (Firestore → `usuarios`).

---

## 4. Configuração do Firebase (feita pelo aluno)

- Projeto Firebase "Rota do Sabor" (plano gratuito Spark).
- App Android `br.edu.novaroma.rotadosabor` com:
  - SHA-1 `22:63:91:C5:7E:1B:44:48:B9:DB:11:39:02:1D:68:9A:73:3E:25:07`
  - SHA-256 `8D:58:FE:EF:84:44:E0:C5:97:9D:E3:CA:3B:54:27:3D:F8:CD:CC:70:A9:55:0A:20:63:0C:C7:64:8A:F9:A9:BA`
- Authentication → provedor **Google** ativado.
- Firestore em `southamerica-east1`, regra: cada usuário só lê/grava `usuarios/{seu uid}`.
- Arquivo `app/google-services.json`. **Sem esse arquivo o app compila e funciona**, e o botão G entra em modo demonstração (como na 1ª unidade).

Como obter o SHA pelo **Método 1 (Gradle)** do quadro: no Android Studio, aba **Gradle → app → Tasks → android → signingReport** (ou no terminal: `gradlew signingReport`).

---

## 5. Testes

- **16 testes unitários** (`app/src/test`): regras do AppState, persistência (dados sobrevivem a fechar/abrir, numeração das reservas, sair apaga o aparelho, troca pelos dados da nuvem, foto do Google), conversão do JSON da API, coordenadas dos restaurantes.
- `gradlew testDebugUnitTest lintDebug assembleDebug`: tudo verde (lint com 0 erros).

---

## 6. Limitações (dizer com honestidade)

- **Facebook e Apple** continuam em modo demonstração (o quadro pediu só o Google; os dois exigem contas de desenvolvedor próprias).
- O login por **e-mail e senha** valida no aparelho (não usa o Firebase Email/Password).
- A API de restaurantes é a mesma publicada para a cadeira de Configuração e Manutenção de SW; o servidor gratuito do Render "dorme" e a 1ª chamada pode levar ~1 minuto (o app mostra a lista salva enquanto isso).
- A posição do **Café Tão** no mapa é aproximada (centro de Casa Amarela): o endereço não foi encontrado no OpenStreetMap.
- Reservas ainda não avisam o restaurante (ficam no aparelho e, com Google, na nuvem da pessoa).

## 7. Depois da N2: versão 2.2.0 (29/11/2026)

- **Área do restaurante:** na tela de login, "Sou restaurante parceiro" abre o painel do restaurante, com as abas **Reservas** (quem reservou, quantas mesas, horário, pessoas, cancelar) e **Salão e mesas** (arrastar, criar, editar e remover mesas; marcar ocupada com 15/30/45/60 min de espera).
- **Reserva pela planta:** o cliente escolhe a mesa tocando na planta do salão e diz quantas pessoas vão.
- **Arquivos novos:** `data/SalaoApi.kt`, `model/Salao.kt`, `viewmodel/DonoViewModel.kt`, `screens/PlantaDoSalao.kt`, `screens/DonoLoginScreen.kt`, `screens/DonoScreen.kt`. Testes do app: 44 (7 novos em `SalaoTest`).
- **Conta de teste:** `docs/RESTAURANTE_TESTE.md`.
