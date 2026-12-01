# Peças comuns dos 3 relatórios (estilos, links para o GitHub, tabelas e o desenho do ecossistema)
import os

from reportlab.graphics.shapes import Drawing, Line, Polygon, Rect, String
from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (Image, KeepTogether, PageBreak, Paragraph, Preformatted, SimpleDocTemplate, Spacer,
                                Table, TableStyle)

F = r"C:\Windows\Fonts"
pdfmetrics.registerFont(TTFont("Arial", os.path.join(F, "arial.ttf")))
pdfmetrics.registerFont(TTFont("Arial-B", os.path.join(F, "arialbd.ttf")))
pdfmetrics.registerFont(TTFont("Arial-I", os.path.join(F, "ariali.ttf")))
pdfmetrics.registerFont(TTFont("Mono", os.path.join(F, "consola.ttf")))
pdfmetrics.registerFontFamily("Arial", normal="Arial", bold="Arial-B", italic="Arial-I", boldItalic="Arial-B")

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.dirname(os.path.dirname(AQUI))
REPO = "https://github.com/Louback1903/rota-do-sabor"
REF = "main"  # links apontam para a branch principal (depois do merge da 2.1.0)
API = "https://rota-do-sabor-api.onrender.com"
FB = "https://console.firebase.google.com/project/rota-do-sabor-f38e4"
KT = "app/src/main/java/br/edu/novaroma/rotadosabor/"

TERRACOTA = colors.HexColor("#3D2817")
CARD = colors.HexColor("#F7EFE0")
OLIVA = colors.HexColor("#55612F")
DOURADO = colors.HexColor("#8A4B12")
AZUL = colors.HexColor("#1F4E79")
CINZA = colors.HexColor("#5A4A3A")
COR_DIA = {"quinta": colors.HexColor("#B5562B"), "segunda": colors.HexColor("#55612F"), "sexta": colors.HexColor("#1F4E79")}

T = ParagraphStyle("T", fontName="Arial-B", fontSize=22, leading=26, textColor=TERRACOTA, alignment=TA_LEFT, spaceAfter=4)
ST = ParagraphStyle("ST", fontName="Arial", fontSize=12, leading=15, textColor=DOURADO, spaceAfter=12)
H1 = ParagraphStyle("H1", fontName="Arial-B", fontSize=15, leading=18, textColor=OLIVA, spaceBefore=14, spaceAfter=6)
H2 = ParagraphStyle("H2", fontName="Arial-B", fontSize=11.5, leading=14, textColor=TERRACOTA, spaceBefore=8, spaceAfter=4)
P = ParagraphStyle("P", fontName="Arial", fontSize=10, leading=14, spaceAfter=4)
PC = ParagraphStyle("PC", parent=P, fontSize=8.6, leading=11, spaceAfter=0)
NOTA = ParagraphStyle("NOTA", parent=P, fontSize=8.8, leading=12, textColor=CINZA)
CODIGO = ParagraphStyle("COD", fontName="Mono", fontSize=7.8, leading=9.6, backColor=colors.HexColor("#FBF7F0"),
                        borderColor=colors.HexColor("#D3C2A8"), borderWidth=0.5, borderPadding=6, spaceBefore=4, spaceAfter=8)


def link(url, texto=None):
    return f'<a href="{url}" color="#1A5FB4"><u>{texto or url}</u></a>'


def gh(caminho, texto=None):
    """Link para um arquivo (ou pasta, se terminar em /) no GitHub."""
    tipo = "tree" if caminho.endswith("/") else "blob"
    return link(f"{REPO}/{tipo}/{REF}/{caminho.rstrip('/')}", texto or f"<font face='Mono'>{caminho}</font>")


def kt(arquivo):
    return gh(KT + arquivo, f"<font face='Mono'>{arquivo}</font>")


def tabela(linhas, larguras, cabecalho=True):
    dados = [[Paragraph(c, PC) for c in l] for l in linhas]
    t = Table(dados, colWidths=[w * cm for w in larguras], repeatRows=1 if cabecalho else 0)
    estilo = [
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#D3C2A8")),
        ("LEFTPADDING", (0, 0), (-1, -1), 4), ("RIGHTPADDING", (0, 0), (-1, -1), 4),
        ("TOPPADDING", (0, 0), (-1, -1), 3), ("BOTTOMPADDING", (0, 0), (-1, -1), 3),
    ]
    if cabecalho:
        estilo.append(("BACKGROUND", (0, 0), (-1, 0), CARD))
    t.setStyle(TableStyle(estilo))
    return t


def itens(lista, estilo=P):
    return [Paragraph(f"• {x}", estilo) for x in lista]


def codigo(texto):
    return Preformatted(texto.strip("\n"), CODIGO)


def imagem(nome, largura_cm):
    caminho = os.path.join(AQUI, "imagens", nome)
    img = Image(caminho)
    proporcao = img.imageHeight / img.imageWidth
    img.drawWidth = largura_cm * cm
    img.drawHeight = largura_cm * cm * proporcao
    return img


def lado_a_lado(blocos, larguras):
    t = Table([blocos], colWidths=[w * cm for w in larguras])
    t.setStyle(TableStyle([("VALIGN", (0, 0), (-1, -1), "TOP"), ("ALIGN", (0, 0), (-1, -1), "CENTER")]))
    return t


def identificacao(disciplina, dia, papel, versao="2.2.0 · 29/11/2026"):
    return tabela([
        ["Aluno", "Thiago Louback"],
        ["Instituição", "Faculdade Nova Roma"],
        ["Disciplina", f"{disciplina} ({dia})"],
        ["Projeto", "Rota do Sabor — projeto único da N2 de 3 disciplinas"],
        ["O que esta disciplina põe no projeto", papel],
        ["Versão / data", versao],
        ["Código-fonte", link(REPO)],
    ], [4.6, 12.4], cabecalho=False)


# ---------- desenho do ecossistema (a parte da disciplina fica em destaque) ----------
def _caixa(d, x, y, w, h, titulo, linhas, cor, destaque):
    d.add(Rect(x, y, w, h, rx=6, ry=6, fillColor=cor if destaque else colors.white,
               strokeColor=cor, strokeWidth=2 if destaque else 1))
    tc = colors.white if destaque else cor
    d.add(String(x + w / 2, y + h - 14, titulo, fontName="Arial-B", fontSize=9, fillColor=tc, textAnchor="middle"))
    for i, l in enumerate(linhas):
        d.add(String(x + w / 2, y + h - 27 - i * 10, l, fontName="Arial", fontSize=7,
                     fillColor=tc if destaque else colors.HexColor("#333333"), textAnchor="middle"))


def _seta(d, x1, y1, x2, y2, texto="", dx=0, dy=4, cor=colors.HexColor("#555555")):
    d.add(Line(x1, y1, x2, y2, strokeColor=cor, strokeWidth=1))
    import math
    a = math.atan2(y2 - y1, x2 - x1)
    p1 = (x2 - 6 * math.cos(a - 0.4), y2 - 6 * math.sin(a - 0.4))
    p2 = (x2 - 6 * math.cos(a + 0.4), y2 - 6 * math.sin(a + 0.4))
    d.add(Polygon([x2, y2, p1[0], p1[1], p2[0], p2[1]], fillColor=cor, strokeColor=cor))
    if texto:
        d.add(String((x1 + x2) / 2 + dx, (y1 + y2) / 2 + dy, texto, fontName="Arial", fontSize=6.5,
                     fillColor=colors.HexColor("#333333"), textAnchor="middle"))


def ecossistema(destaque):
    W, H = 480, 270
    d = Drawing(W, H)
    q, s, x = COR_DIA["quinta"], COR_DIA["segunda"], COR_DIA["sexta"]
    fb = colors.HexColor("#B8860B")
    # Firebase (topo)
    _caixa(d, 150, 205, 180, 55, "Firebase (Google)", ["Authentication: login Google", "Cloud Firestore: dados da pessoa"],
           fb, False)
    # App (centro esquerda)
    _caixa(d, 10, 100, 150, 75, "App Android — quinta", ["Kotlin + Jetpack Compose", "SQLite no aparelho",
                                                         "Mapa (OpenStreetMap)"], q, destaque == "quinta")
    # Catálogo (direita alto)
    _caixa(d, 315, 120, 160, 62, "API do catálogo — segunda", ["FastAPI + PostgreSQL", "hospedada no Render",
                                                               "GET /restaurantes"], s, destaque == "segunda")
    # Reservas (direita baixo)
    _caixa(d, 315, 10, 160, 92, "Reservas — sexta", ["Balanceador :3000", "api-1 · api-2 · api-3",
                                                     "banco único (transação)", "confere token do Firebase",
                                                     "PC do aluno"], x, destaque == "sexta")
    # GitHub (baixo esquerda)
    _caixa(d, 10, 10, 150, 62, "GitHub — segunda", ["repositório + Pull Requests", "Actions: CI dos 3 projetos",
                                                    "versões e tags"], s, destaque == "segunda")
    _seta(d, 85, 175, 175, 205, "login Google / dados", dx=-48, dy=4)
    _seta(d, 160, 150, 315, 150, "lista de restaurantes (JSON)", dy=4)
    _seta(d, 160, 115, 315, 60, "reserva + token + X-API-Key", dx=-8, dy=8)
    d.add(Line(315, 85, 290, 85, strokeColor=fb, strokeWidth=1))
    _seta(d, 290, 85, 290, 205, "", cor=fb)
    d.add(String(295, 190, "chaves públicas do Google", fontName="Arial", fontSize=6.5,
                 fillColor=colors.HexColor("#333333")))
    _seta(d, 85, 72, 85, 100, "testa e compila", dx=28, dy=-2)
    return d


def legenda_ecossistema():
    return Paragraph(
        "<font color='#B5562B'>■</font> quinta: Programação e Dispositivos Móveis   "
        "<font color='#55612F'>■</font> segunda: Configuração e Manutenção de Sistemas Cloud   "
        "<font color='#1F4E79'>■</font> sexta: Sistemas Distribuídos   "
        "<font color='#B8860B'>■</font> serviço do Google", NOTA)


def gerar(saida, titulo_pdf, rodape_txt, historia):
    def rodape(canvas, doc):
        canvas.saveState()
        canvas.setFont("Arial", 8)
        canvas.setFillColor(colors.HexColor("#8A7A66"))
        canvas.drawString(2 * cm, 1.2 * cm, rodape_txt)
        canvas.drawRightString(A4[0] - 2 * cm, 1.2 * cm, f"Página {doc.page}")
        canvas.restoreState()

    doc = SimpleDocTemplate(saida, pagesize=A4, leftMargin=2 * cm, rightMargin=2 * cm, topMargin=1.8 * cm,
                            bottomMargin=1.8 * cm, title=titulo_pdf, author="Thiago Louback")
    doc.build(historia, onFirstPage=rodape, onLaterPages=rodape)
    print("ok", saida)


__all__ = [n for n in dir() if not n.startswith("_")] + ["_caixa"]
