# Teste de Aceitação — Rota do Sabor

Parte **manual** do processo: quem decide se a versão está boa é o **usuário final**
(morador/visitante do Recife ou dono de restaurante). A máquina (CI) só garante que o app compila e que os testes automáticos passam.

| Campo | Valor |
|---|---|
| Versão testada | 1.1.1 (app + API no Render) |
| Data do teste | ____ / ____ / ________ |
| Quem testou (nome e perfil: visitante / morador / dono de restaurante) | ____________________ |
| Aparelho e versão do Android | ____________________ |

## Antes de começar
- O celular precisa de **internet** (os itens 14 e 15 usam a API).
- A API gratuita do Render "dorme" sem uso. Se o app estiver parado há um tempo, a **primeira abertura pode demorar até 1 minuto** para trazer os dados do servidor; nesse intervalo o app já mostra os restaurantes do aparelho. Isso é esperado, não é falha.
- **O login é simulado:** o cadastro aceita qualquer e-mail com "@", e os botões **Google, Facebook e Apple** entram com uma conta de exemplo, **sem pedir a conta Google** de quem testa. Isso é esperado (limitação conhecida, ver README) e **não é falha**. Para os itens 2 e 14, use o cadastro por e-mail.
- Antes de testar, abra uma vez `https://rota-do-sabor-api.onrender.com/saude` no navegador do celular para "acordar" a API.

## Roteiro
Marque **OK** ou **Falhou** e anote o que viu. Se falhar, registre como nova mudança (tipo *Correção de bug*) no [CONTROLE_DE_MUDANCAS.md](CONTROLE_DE_MUDANCAS.md).

| # | O que fazer | Resultado esperado | OK | Falhou | Observação |
|---|---|---|---|---|---|
| 1 | Abrir o app | Aparece a tela de login com a logomarca Rota do Sabor | ☐ | ☐ | |
| 2 | Criar conta (Cadastro) e entrar | Vai para a tela inicial com a lista de restaurantes | ☐ | ☐ | |
| 3 | Escolher uma categoria (ex.: Pizza) | A lista mostra só restaurantes dessa categoria | ☐ | ☐ | |
| 4 | Buscar um restaurante pelo nome na aba Busca | Aparece o restaurante procurado | ☐ | ☐ | |
| 5 | Abrir um restaurante | Mostra fotos, bairro, endereço e descrição | ☐ | ☐ | |
| 6 | Tocar no coração (favoritar) e abrir a aba Favoritos | O restaurante aparece em Favoritos; ao desmarcar, sai da lista | ☐ | ☐ | |
| 7 | Tocar em "Como chegar" | Abre a rota no Google Maps (ou Waze) | ☐ | ☐ | |
| 8 | Reservar uma mesa (dia, horário, tipo de mesa) e confirmar | Mostra a reserva confirmada e ela aparece em "Minhas reservas" no Perfil | ☐ | ☐ | |
| 9 | Cancelar a reserva no Perfil | Só aquela reserva some | ☐ | ☐ | |
| 10 | No Perfil, preencher nome, telefone e endereço e salvar | Os dados continuam preenchidos ao voltar para a aba | ☐ | ☐ | |
| 11 | Adicionar foto de perfil da galeria; depois remover | A foto aparece e depois some | ☐ | ☐ | |
| 12 | Sair da conta e apertar o botão Voltar do celular | Volta para o login e **não** reabre telas de quem estava logado | ☐ | ☐ | |
| 13 | Ler as telas nos temas claro e escuro | Textos legíveis, cores terracota/oliva/dourado | ☐ | ☐ | |
| 14 | **(novo, API)** Fazer uma reserva, sair da conta e entrar de novo com o **mesmo e-mail** | A reserva continua em "Minhas reservas" (ficou guardada no servidor) | ☐ | ☐ | |
| 15 | **(novo, API)** Ativar o modo avião, fechar e abrir o app | O app abre e a lista de restaurantes aparece normalmente (usa os dados do aparelho) | ☐ | ☐ | |

## Teste funcional no aparelho (feito pelo desenvolvedor) — 25/11/2026

Antes do teste com o usuário final, o roteiro foi executado pelo cabo USB (adb) num **Samsung Galaxy A25 (SM-A256E), Android 16**, com o APK de release 1.1.0 assinado e a API publicada no Render. **Este teste não substitui o teste de aceitação**: quem aprova é o usuário final, no quadro acima.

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

**Defeito encontrado (fora do roteiro):** depois de confirmar uma reserva e tocar em **"Ver minhas reservas"**, a aba **Home** passa a mostrar o Perfil em vez da lista de restaurantes. Só o botão Voltar do celular leva de volta à lista. Reproduzido 2 vezes. O defeito **já existia na versão 1.0.0** (a navegação não foi alterada na 1.1.0) — registrado como **CM-013** (Correção de bug) no [CONTROLE_DE_MUDANCAS.md](CONTROLE_DE_MUDANCAS.md).

**Reteste na versão 1.1.1 (25/11/2026, mesmo aparelho):** o APK 1.1.1 foi instalado por cima do 1.1.0 (atualização normal, mesma assinatura). O caminho do defeito foi repetido (reserva → "Ver minhas reservas" → aba Home) e a aba Home **mostrou a lista de restaurantes**: defeito corrigido. As 4 abas (Home, Busca, Favoritos, Perfil) e o botão Voltar foram conferidos de novo e continuam funcionando.

Dados de teste: conta e reservas de teste criadas durante o teste foram canceladas/apagadas no servidor ao final.

## Resultado
- ☐ **APROVADO** — a versão pode ser lançada
- ☐ **REPROVADO** — corrigir e testar de novo (anotar quais itens falharam)

Assinatura / nome de quem aprovou: ____________________   Data: ____ / ____ / ________
