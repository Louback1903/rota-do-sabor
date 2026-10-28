# Teste de Aceitação — Rota do Sabor

Parte **manual** do processo: quem decide se a versão está boa é o **usuário final**
(morador/visitante do Recife ou dono de restaurante). A máquina (CI) só garante que o app compila e que os testes automáticos passam.

| Campo | Valor |
|---|---|
| Versão testada | 1.0.0 |
| Data do teste | ____ / ____ / ________ |
| Quem testou (nome e perfil: visitante / morador / dono de restaurante) | ____________________ |
| Aparelho e versão do Android | ____________________ |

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

## Resultado
- ☐ **APROVADO** — a versão pode ser lançada
- ☐ **REPROVADO** — corrigir e testar de novo (anotar quais itens falharam)

Assinatura / nome de quem aprovou: ____________________   Data: ____ / ____ / ________
