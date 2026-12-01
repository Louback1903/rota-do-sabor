# Quadro estatístico do teste simulado (30 perfis de cliente + 3 restaurantes) — gráficos desenhados no próprio PDF
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from formal import *  # noqa: F401,F403
from reportlab.graphics.shapes import Circle

AZUL = colors.HexColor("#2a78d6")
AZUL_CLARO = colors.HexColor("#9cc3ee")
TXT = colors.HexColor("#0b0b0b")
TXT2 = colors.HexColor("#52514e")
GRADE = colors.HexColor("#e4e3df")
STATUS = {"baixa": colors.HexColor("#0ca30c"), "média": colors.HexColor("#fab219"), "alta": colors.HexColor("#d03b3b")}
RES = os.path.join(RAIZ, "docs", "segunda", "teste_simulado", "resultado_30-11-2026.txt")
linhas = open(RES, encoding="utf-8").read().split("\n\nFALHAS:")[0].splitlines()


def barras(dados, largura=470, rotulo_w=170, destaque=None, unidade=""):
    """Barras horizontais de uma cor (magnitude); valor escrito na ponta; barra destacada em tom mais claro."""
    alt_barra, passo = 13, 21
    h = len(dados) * passo + 8
    d = Drawing(largura, h)
    maximo = max(v for _, v in dados) or 1
    area = largura - rotulo_w - 40
    for i, (rot, v) in enumerate(dados):
        y = h - (i + 1) * passo + 4
        d.add(String(rotulo_w - 6, y + 3, rot, fontName="Arial", fontSize=8, fillColor=TXT2, textAnchor="end"))
        w = max(2, area * v / maximo)
        cor = AZUL_CLARO if destaque and rot in destaque else AZUL
        d.add(Rect(rotulo_w, y, w, alt_barra, rx=2, ry=2, fillColor=cor, strokeColor=None))
        d.add(String(rotulo_w + w + 4, y + 3, f"{v}{unidade}", fontName="Arial-B", fontSize=8, fillColor=TXT))
    d.add(Line(rotulo_w, 2, rotulo_w, h - 2, strokeColor=GRADE, strokeWidth=0.8))
    return d


def colunas(dados, largura=150, altura=110, titulo=""):
    """Colunas verticais pequenas (uma série) para os gráficos lado a lado."""
    d = Drawing(largura, altura + 30)
    d.add(String(largura / 2, altura + 18, titulo, fontName="Arial-B", fontSize=8.5, fillColor=TXT, textAnchor="middle"))
    n = len(dados)
    maximo = max(v for _, v in dados)
    passo = (largura - 10) / n
    for i, (rot, v) in enumerate(dados):
        x = 5 + i * passo + passo * 0.18
        w = passo * 0.64
        hh = (altura - 30) * v / maximo
        d.add(Rect(x, 18, w, hh, rx=2, ry=2, fillColor=AZUL, strokeColor=None))
        d.add(String(x + w / 2, 18 + hh + 3, str(v), fontName="Arial-B", fontSize=7.5, fillColor=TXT, textAnchor="middle"))
        d.add(String(x + w / 2, 6, rot, fontName="Arial", fontSize=7, fillColor=TXT2, textAnchor="middle"))
    d.add(Line(4, 18, largura - 4, 18, strokeColor=GRADE, strokeWidth=0.8))
    return d


# ---------- dados extraídos do resultado ----------
perfis = []
for l in linhas:
    m = re.match(r"(.+?): reserva (Mesa \d+) em (\w+) \((\S+) (\S+), (\d+) pessoas\) → (\d+) via (\S+)", l)
    if m:
        perfis.append(m.groups())
NOME_R = {"bargaco": "Bargaço", "leite": "Restaurante Leite", "kojima": "Kojima"}
cont = lambda chave: [(k, sum(1 for p in perfis if chave(p) == k)) for k in sorted({chave(p) for p in perfis})]

h = cabecalho("Configuração e Manutenção de Sistemas Cloud · Sistemas Distribuídos",
              "QUADRO ESTATÍSTICO DO TESTE SIMULADO COM 30 PERFIS E 3 RESTAURANTES",
              "Rota do Sabor — versão 2.2.0")

h.append(Paragraph("1 MÉTODO", H1))
h.append(Paragraph(
    "Em 30/11/2026 foi executado um teste simulado contra o serviço real de reservas (balanceador e três réplicas), "
    "com <b>30 perfis de cliente fictícios</b>, cada um com conta própria, e <b>3 restaurantes cadastrados</b> "
    "(Bargaço, Restaurante Leite e Kojima). Cada perfil consultou a lista, abriu a planta do salão e reservou uma "
    "mesa; em seguida foram provocadas situações de erro e de disputa. Durante a execução, uma réplica (api-2) foi "
    "desligada e religada para verificar a tolerância a falhas. Ao final, todas as reservas de teste foram "
    "canceladas. O roteiro está em " + gh("docs/segunda/teste_simulado/simular30.js", "simular30.js") + ".", P))
h.append(Paragraph(
    "<b>Observação:</b> os perfis são simulados pelo assistente de desenvolvimento. O teste mede o comportamento do "
    "sistema com vários usuários, mas <b>não substitui</b> a aprovação do teste de aceitação por um usuário final "
    "real, prevista no processo da disciplina.", NOTA))

h += quadro(1, "Indicadores gerais", [
    ["Perfis de cliente", "Restaurantes", "Requisições", "Verificações aprovadas", "Falhas", "Reservas restantes"],
    ["<b>30</b>", "<b>3</b>", "<b>157</b>", "<b>77 de 77</b>", "<b>0</b>", "<b>0</b> (limpeza concluída)"],
], [2.6, 2.4, 2.4, 3.4, 2.0, 4.2])

h.append(Paragraph("2 RESPOSTAS DO SERVIDOR", H1))
h.append(Paragraph(
    "O Gráfico 1 mostra quantas vezes cada resposta ocorreu. As respostas 4xx foram <b>provocadas de propósito</b> "
    "para conferir as regras: em todas, o servidor recusou corretamente.", P))
h += figura(1, "Respostas do servidor por tipo (157 requisições)", barras([
    ("200 consulta / repetição", 77), ("204 cancelado / saída", 34), ("201 reserva criada", 31),
    ("409 mesa já reservada", 10), ("401 sem login / senha errada", 2), ("403 dado de outra pessoa", 2),
    ("400 grupo maior que a mesa", 1)], destaque={"409 mesa já reservada", "401 sem login / senha errada",
                                                  "403 dado de outra pessoa", "400 grupo maior que a mesa"}),
    "Fonte: elaborado pelo autor (2026). Tom claro: recusas provocadas de propósito.")
h += figura(2, "Pedidos atendidos por réplica (balanceamento de carga)", barras([
    ("api-1", 56), ("api-3", 56), ("api-2 (desligada por 6 perfis)", 45)], rotulo_w=170),
    "Fonte: elaborado pelo autor (2026). Com a api-2 desligada, as outras duas réplicas assumiram sem erro.")

h.append(Paragraph("3 PERFIS DE TESTE", H1))
h.append(Paragraph(
    "Os 30 perfis foram distribuídos igualmente entre os 3 restaurantes, 2 dias e 5 horários, com grupos de 1 a 4 "
    "pessoas (Gráfico 3). Todos os 30 conseguiram reservar na primeira tentativa (HTTP 201).", P))
lado = Table([[colunas([(NOME_R[k].split()[-1], v) for k, v in cont(lambda p: p[2])], titulo="Por restaurante"),
               colunas([(k, v) for k, v in cont(lambda p: p[4])], titulo="Por horário"),
               colunas([(f"{k} p.", v) for k, v in cont(lambda p: p[5])], titulo="Por tamanho do grupo")]],
             colWidths=[5.6 * cm] * 3)
h += figura(3, "Distribuição dos 30 perfis", lado)

tab = [["#", "Perfil (fictício)", "Restaurante", "Data", "Hora", "Pessoas", "Mesa", "Resposta", "Réplica"]]
for i, (nome, mesa, rest, data, hora, pes, st, inst) in enumerate(perfis, 1):
    tab.append([str(i), nome, NOME_R[rest], data[8:] + "/12", hora, pes, mesa, st, inst])
h += quadro(2, "Respostas por perfil de teste", tab, [0.7, 3.1, 3.0, 1.3, 1.2, 1.6, 1.6, 1.6, 1.4])

h.append(Paragraph("4 PROBLEMAS ENCONTRADOS PELOS PERFIS", H1))
h.append(Paragraph(
    "O Gráfico 4 conta quantos perfis passaram por cada situação de erro. A mais comum foi a <b>mesa já "
    "reservada</b>: quando 10 perfis tocaram em “Confirmar” na mesma mesa ao mesmo tempo, exatamente 1 conseguiu e "
    "9 receberam o aviso — o comportamento correto. Nenhum perfil encontrou falha do sistema.", P))
h += figura(4, "Situações de erro vividas pelos perfis", barras([
    ("Mesa já reservada (409)", 10), ("Grupo maior que a mesa (400)", 1), ("Cancelar reserva alheia (403)", 1),
    ("Senha errada do restaurante (401)", 1), ("Painel sem login (401)", 1), ("Restaurante mexe em outro (403)", 1),
    ("Falha do sistema", 0)], rotulo_w=190, unidade=" perfil(is)"))

h += quadro(3, "Verificações por grupo", [
    ["Grupo", "O que foi conferido", "Aprovadas"],
    ["Navegação dos clientes", "Lista com os 14 restaurantes para cada perfil", "30/30"],
    ["Reservas dos clientes", "Planta do salão e reserva de mesa livre, inclusive com réplica desligada", "30/30"],
    ["Regras de negócio", "Mesa repetida, idempotência, grupo maior que a mesa, cancelar reserva alheia, corrida de "
                          "10 perfis e “Minhas reservas”", "6/6"],
    ["Restaurantes", "Login dos 3, senha errada, painel só com as próprias reservas, sessão aceita por réplicas "
                     "diferentes, bloqueio entre restaurantes, tempo de espera e cancelamento", "11/11"],
    ["<b>Total</b>", "", "<b>77/77</b>"],
], [3.6, 11.0, 2.4])

h.append(Paragraph("5 PROBLEMAS QUE PESSOAS REAIS PODEM ENCONTRAR", H1))
h.append(Paragraph(
    "Além do que a simulação mede, foram levantados os problemas que um usuário real pode encontrar no uso do app. "
    "A probabilidade e a gravidade são <b>avaliações do autor</b> a partir dos testes no aparelho, não medições.", P))
riscos = [
    (1, "Primeira abertura do dia lenta (o servidor gratuito do Render “dorme”)", "Todos os clientes", "alta", "baixa",
     "Tenta 3 vezes; se não responder, mostra a última lista salva e o botão Tentar de novo"),
    (2, "Serviço de reservas desligado (roda no PC do aluno)", "Todos que reservam", "alta", "alta",
     "Avisa “sem conexão” e não reserva; publicar o serviço em nuvem resolve"),
    (3, "Mesa disputada no mesmo horário", "Clientes em horário de pico", "média", "baixa",
     "Aviso de mesa já reservada; a planta é recarregada"),
    (4, "Login Facebook/Apple apenas em demonstração", "Quem não usa Google", "média", "média",
     "Entra com conta de exemplo; implementar ou ocultar os botões"),
    (5, "Conta por e-mail fica só no aparelho", "Quem troca de celular", "média", "média",
     "Dados não vão para a nuvem; orientar o uso do Google"),
    (6, "Tempo de espera depende do restaurante atualizar", "Clientes", "média", "baixa",
     "Mostra o último tempo informado"),
    (7, "Planta pequena em telas pequenas ou para baixa visão", "Pessoas com baixa visão", "baixa", "média",
     "Mesas com nome e lugares; leitor de tela descreve cada mesa"),
    (8, "Sessão do restaurante expira após 12 horas", "Restaurantes", "baixa", "baixa", "Volta ao login com aviso"),
]
POS = {"baixa": 0, "média": 1, "alta": 2}
W, H = 300, 182
mat = Drawing(W, H)
x0, y0, cel = 70, 30, 74
for gi, g in enumerate(["baixa", "média", "alta"]):
    mat.add(String(x0 + gi * cel + cel / 2, y0 - 12, g, fontName="Arial", fontSize=8, fillColor=TXT2,
                   textAnchor="middle"))
    mat.add(String(x0 - 6, y0 + gi * 40 + 17, g, fontName="Arial", fontSize=8, fillColor=TXT2, textAnchor="end"))
    for pj in range(3):
        mat.add(Rect(x0 + gi * cel, y0 + pj * 40, cel, 40, fillColor=colors.HexColor("#f6f6f4"), strokeColor=GRADE))
mat.add(String(x0 + 1.5 * cel, 6, "Gravidade", fontName="Arial-B", fontSize=8, fillColor=TXT, textAnchor="middle"))
mat.add(String(x0 - 6, y0 + 3 * 40 + 6, "Probabilidade", fontName="Arial-B", fontSize=8, fillColor=TXT, textAnchor="end"))
ocup = {}
for n, _, _, prob, grav, _ in riscos:
    k = (POS[grav], POS[prob])
    j = ocup.get(k, 0)
    ocup[k] = j + 1
    cx = x0 + k[0] * cel + 16 + j * 20
    cy = y0 + k[1] * 40 + 20
    cor = STATUS[grav]
    mat.add(Circle(cx, cy, 8, fillColor=cor, strokeColor=colors.white, strokeWidth=1.5))
    mat.add(String(cx, cy - 3, str(n), fontName="Arial-B", fontSize=8, fillColor=TXT, textAnchor="middle"))
h += figura(5, "Matriz de probabilidade × gravidade dos problemas possíveis (números do Quadro 4)", mat,
            "Fonte: elaborado pelo autor (2026). Cor do círculo = gravidade (verde baixa, amarelo média, vermelho alta).")
h += quadro(4, "Problemas possíveis para pessoas reais", [["#", "Problema", "Quem pode encontrar", "Probabilidade",
                                                         "Gravidade", "O que o app faz / sugestão"]] +
            [[str(n), p, q, pr, g, f] for n, p, q, pr, g, f in riscos], [0.6, 4.6, 2.8, 1.9, 1.7, 5.4])

h.append(Paragraph("6 CONCLUSÃO", H1))
h.append(Paragraph(
    "O sistema atendeu os 30 perfis e os 3 restaurantes sem nenhuma falha: todas as 77 verificações foram "
    "aprovadas, a carga foi distribuída entre as réplicas, a queda de uma réplica não interrompeu o serviço e as "
    "regras de concorrência e segurança recusaram corretamente cada situação indevida. O principal risco para "
    "pessoas reais é o serviço de reservas depender do computador local (problema 2); a evolução recomendada é "
    "publicá-lo em nuvem. Resta a aprovação do teste de aceitação por um usuário final real.", P))

gerar_formal(os.path.join(RAIZ, "docs", "segunda", "teste_simulado", "QUADRO_ESTATISTICO_TESTE_SIMULADO.pdf"),
             "Rota do Sabor — Quadro estatístico do teste simulado", "Teste simulado (30 perfis)", h)
