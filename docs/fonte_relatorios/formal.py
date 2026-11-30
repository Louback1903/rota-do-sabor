# Estilo formal (acadêmico) dos 3 resumos: cabeçalho institucional, quadros/figuras numerados e texto justificado
from base import *  # noqa: F401,F403
from base import _caixa  # noqa: F401
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY

PRETO = colors.HexColor("#1A1A1A")
LINHA = colors.HexColor("#9A9A9A")

INST = ParagraphStyle("INST", fontName="Arial-B", fontSize=11, leading=14, alignment=TA_CENTER, textColor=PRETO)
DISC = ParagraphStyle("DISC", fontName="Arial", fontSize=10.5, leading=14, alignment=TA_CENTER, textColor=PRETO)
TIT = ParagraphStyle("TIT", fontName="Arial-B", fontSize=14, leading=18, alignment=TA_CENTER, textColor=PRETO,
                     spaceBefore=10, spaceAfter=2)
SUB = ParagraphStyle("SUB", fontName="Arial", fontSize=11, leading=14, alignment=TA_CENTER, textColor=PRETO,
                     spaceAfter=8)
H1 = ParagraphStyle("FH1", fontName="Arial-B", fontSize=11.5, leading=15, textColor=PRETO, spaceBefore=11,
                    spaceAfter=5)
P = ParagraphStyle("FP", fontName="Arial", fontSize=10.3, leading=14.6, alignment=TA_JUSTIFY, spaceAfter=5)
PI = ParagraphStyle("FPI", parent=P, leftIndent=12, spaceAfter=3)
CAP = ParagraphStyle("CAP", fontName="Arial", fontSize=9.2, leading=12, textColor=PRETO, spaceBefore=6, spaceAfter=3)
FONTE = ParagraphStyle("FONTE", fontName="Arial", fontSize=8.4, leading=11, textColor=colors.HexColor("#444444"),
                       spaceBefore=2, spaceAfter=8)
REF = ParagraphStyle("REF", fontName="Arial", fontSize=9.2, leading=12.5, spaceAfter=4)
CEL = ParagraphStyle("CEL", fontName="Arial", fontSize=8.6, leading=11)
COD = ParagraphStyle("FCOD", fontName="Mono", fontSize=7.6, leading=9.4, borderColor=LINHA, borderWidth=0.5,
                     borderPadding=6, spaceBefore=2, spaceAfter=4)


def cabecalho(disciplina, titulo, subtitulo):
    ident = Table([[Paragraph(f"<b>{a}</b>", CEL), Paragraph(b, CEL)] for a, b in [
        ("Aluno", "Thiago Louback"),
        ("Disciplina", disciplina),
        ("Projeto", "Rota do Sabor — projeto integrador da N2 (versão 2.2.0)"),
        ("Repositório", link(REPO)),
        ("Local e data", "Recife, 30 de novembro de 2026"),
    ]], colWidths=[3.4 * cm, 13.6 * cm])
    ident.setStyle(TableStyle([("LINEABOVE", (0, 0), (-1, 0), 0.6, PRETO), ("LINEBELOW", (0, -1), (-1, -1), 0.6, PRETO),
                               ("VALIGN", (0, 0), (-1, -1), "TOP"), ("TOPPADDING", (0, 0), (-1, -1), 2),
                               ("BOTTOMPADDING", (0, 0), (-1, -1), 2)]))
    return [Paragraph("FACULDADE NOVA ROMA", INST), Paragraph(disciplina, DISC),
            Paragraph(titulo, TIT), Paragraph(subtitulo, SUB), ident, Spacer(1, 4)]


def quadro(n, titulo, linhas, larguras):
    dados = [[Paragraph(c, CEL) for c in l] for l in linhas]
    t = Table(dados, colWidths=[w * cm for w in larguras], repeatRows=1)
    t.setStyle(TableStyle([
        ("VALIGN", (0, 0), (-1, -1), "TOP"), ("GRID", (0, 0), (-1, -1), 0.4, LINHA),
        ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#EDEDED")),
        ("LEFTPADDING", (0, 0), (-1, -1), 4), ("RIGHTPADDING", (0, 0), (-1, -1), 4),
        ("TOPPADDING", (0, 0), (-1, -1), 3), ("BOTTOMPADDING", (0, 0), (-1, -1), 3),
    ]))
    return [Paragraph(f"<b>Quadro {n}</b> – {titulo}", CAP), t, Paragraph("Fonte: elaborado pelo autor (2026).", FONTE)]


def figura(n, titulo, conteudo, fonte="Fonte: elaborado pelo autor (2026)."):
    corpo = Preformatted(conteudo.strip("\n"), COD) if isinstance(conteudo, str) else conteudo
    return [KeepTogether([Paragraph(f"<b>Figura {n}</b> – {titulo}", CAP), corpo, Paragraph(fonte, FONTE)])]


def topicos(lista):
    return [Paragraph(f"{chr(97 + i)}) {x}", PI) for i, x in enumerate(lista)]


def referencias(lista):
    return [Paragraph("REFERÊNCIAS", H1)] + [Paragraph(r, REF) for r in lista]


def gerar_formal(saida, titulo_pdf, disciplina, historia):
    def rodape(canvas, doc):
        canvas.saveState()
        canvas.setStrokeColor(LINHA)
        canvas.line(2 * cm, 1.55 * cm, A4[0] - 2 * cm, 1.55 * cm)
        canvas.setFont("Arial", 8)
        canvas.setFillColor(colors.HexColor("#555555"))
        canvas.drawString(2 * cm, 1.15 * cm, f"Faculdade Nova Roma · {disciplina} · Projeto N2 · Thiago Louback")
        canvas.drawRightString(A4[0] - 2 * cm, 1.15 * cm, str(doc.page))
        canvas.restoreState()

    doc = SimpleDocTemplate(saida, pagesize=A4, leftMargin=2 * cm, rightMargin=2 * cm, topMargin=1.7 * cm,
                            bottomMargin=2 * cm, title=titulo_pdf, author="Thiago Louback")
    doc.build(historia, onFirstPage=rodape, onLaterPages=rodape)
    print("ok", saida)
