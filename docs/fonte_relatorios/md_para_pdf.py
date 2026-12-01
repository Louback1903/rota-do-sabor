# Gera os PDFs das 3 cadeiras a partir dos .md (o .md é a fonte; o PDF é só a versão para imprimir/entregar)
import os
import posixpath
import re
import sys

from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4, landscape
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (CondPageBreak, Paragraph, Preformatted, SimpleDocTemplate, Spacer, Table,
                                TableStyle)

F = r"C:\Windows\Fonts"
pdfmetrics.registerFont(TTFont("Arial", os.path.join(F, "arial.ttf")))
pdfmetrics.registerFont(TTFont("Arial-B", os.path.join(F, "arialbd.ttf")))
pdfmetrics.registerFont(TTFont("Arial-I", os.path.join(F, "ariali.ttf")))
pdfmetrics.registerFont(TTFont("Mono", os.path.join(F, "consola.ttf")))
pdfmetrics.registerFontFamily("Arial", normal="Arial", bold="Arial-B", italic="Arial-I", boldItalic="Arial-B")

RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
REPO = "https://github.com/Louback1903/rota-do-sabor/blob/main/"
TINTA = colors.HexColor("#1E1E1E")
LINHA = colors.HexColor("#B9B9B9")

# cadeira -> (nome da disciplina, cor de destaque)
CADEIRAS = {
    "quinta": ("Programação e Dispositivos Móveis", colors.HexColor("#9A4A22")),
    "segunda": ("Configuração e Manutenção de Sistemas Cloud", colors.HexColor("#4E5A26")),
    "sexta": ("Sistemas Distribuídos", colors.HexColor("#1F4E79")),
}

# documento .md -> PDF (orientação deitada para tabelas largas)
DOCUMENTOS = [
    ("docs/quinta/README.md", "docs/quinta/RELATORIO_QUINTA_PROGRAMACAO_MOVEL.pdf", "quinta", False),
    ("docs/segunda/README.md", "docs/segunda/RELATORIO_SEGUNDA_CONFIG_MANUTENCAO.pdf", "segunda", False),
    ("docs/segunda/CONTROLE_DE_VERSOES.md", "docs/segunda/DOCUMENTO_CONTROLE_DE_VERSOES.pdf", "segunda", True),
    ("docs/segunda/CONTROLE_DE_MUDANCAS.md", "docs/segunda/DOCUMENTO_CONTROLE_DE_MUDANCAS.pdf", "segunda", True),
    ("docs/sexta/README.md", "docs/sexta/RELATORIO_SEXTA_SISTEMAS_DISTRIBUIDOS.pdf", "sexta", False),
]


def estilos(cor):
    s = {
        "sup": ParagraphStyle("sup", fontName="Arial", fontSize=8.8, leading=11, textColor=colors.HexColor("#555555")),
        "tit": ParagraphStyle("tit", fontName="Arial-B", fontSize=18, leading=22, textColor=cor, spaceBefore=4,
                              spaceAfter=10),
        "h2": ParagraphStyle("h2", fontName="Arial-B", fontSize=12.5, leading=16, textColor=cor, spaceBefore=12,
                             spaceAfter=5, keepWithNext=1),
        "h3": ParagraphStyle("h3", fontName="Arial-B", fontSize=10.8, leading=14, textColor=TINTA, spaceBefore=8,
                             spaceAfter=3, keepWithNext=1),
        "h4": ParagraphStyle("h4", fontName="Arial-B", fontSize=9.8, leading=13, textColor=TINTA, spaceBefore=5,
                             spaceAfter=2, keepWithNext=1),
        "p": ParagraphStyle("p", fontName="Arial", fontSize=9.8, leading=13.6, textColor=TINTA, spaceAfter=4,
                            alignment=TA_LEFT),
        "li": ParagraphStyle("li", fontName="Arial", fontSize=9.8, leading=13.4, textColor=TINTA, leftIndent=14,
                             bulletIndent=3, spaceAfter=2),
        "cita": ParagraphStyle("cita", fontName="Arial-I", fontSize=9.2, leading=12.6, leftIndent=8,
                               textColor=colors.HexColor("#444444"), borderColor=cor, borderWidth=0,
                               spaceAfter=5),
        "cel": ParagraphStyle("cel", fontName="Arial", fontSize=8.5, leading=10.8, textColor=TINTA),
        "cod": ParagraphStyle("cod", fontName="Mono", fontSize=7.6, leading=9.4, backColor=colors.HexColor("#F6F6F6"),
                              borderColor=LINHA, borderWidth=0.4, borderPadding=5, spaceBefore=3, spaceAfter=7),
    }
    return s


def link(url, texto):
    return f'<a href="{url}" color="#1A5FB4"><u>{texto}</u></a>'


def inline(txt, pasta):
    """Markdown de uma linha -> marcação do reportlab (código e links protegidos antes do negrito/itálico)."""
    guard = []

    def guarda(valor):
        guard.append(valor)
        return f"\x01{len(guard) - 1}\x01"

    esc = lambda t: t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")  # noqa: E731
    txt = re.sub(r"`([^`]+)`", lambda m: guarda(f"<font face='Mono'>{esc(m.group(1))}</font>"), txt)

    def lk(m):
        texto, alvo = m.group(1), m.group(2)
        if not alvo.startswith("http"):
            alvo = REPO + posixpath.normpath(posixpath.join(pasta, alvo.split("#")[0])).rstrip("/")
        return guarda(link(esc(alvo), esc(texto)))

    txt = re.sub(r"\[([^\]]+)\]\(([^)\s]+)\)", lk, txt)
    txt = re.sub(r"(https?://[^\s|)<>]+)", lambda m: guarda(link(m.group(1), m.group(1))), txt)
    txt = esc(txt)
    txt = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", txt)
    txt = re.sub(r"(?<![\w*])\*(?!\s)(.+?)\*(?!\w)", r"<i>\1</i>", txt)
    txt = re.sub(r"(?<![\w])_(?!\s)(.+?)_(?![\w])", r"<i>\1</i>", txt)
    txt = txt.replace("[ ]", "☐").replace("[x]", "☒").replace("[X]", "☒")
    for _ in range(3):
        txt = re.sub(r"\x01(\d+)\x01", lambda m: guard[int(m.group(1))], txt)
    return txt


def tabela(linhas, st, cor, largura, pasta):
    cel = [[c.strip() for c in re.split(r"(?<!\\)\|", l.strip().strip("|"))]
           for l in linhas if not re.match(r"^\|[\s:|-]+\|?$", l.strip())]
    n = max(len(r) for r in cel)
    cel = [r + [""] * (n - len(r)) for r in cel]
    limpo = lambda s: re.sub(r"[*`_]|\]\([^)]*\)|\[", "", s)  # noqa: E731
    col = [[limpo(r[i]) for r in cel] for i in range(n)]
    minimo = [max(len(p) for c in cs for p in (c.split() or [""])) * 0.19 + 0.4 for cs in col]
    desejo = [max(m, min(70, max(len(c) for c in cs)) * 0.165 + 0.4) for m, cs in zip(minimo, col)]
    total = largura / cm
    if sum(minimo) > total:
        larg = [m * total / sum(minimo) for m in minimo]
    elif sum(desejo) <= total:
        larg = [d * total / sum(desejo) for d in desejo]
    else:
        k = (total - sum(minimo)) / max(0.01, sum(d - m for d, m in zip(desejo, minimo)))
        larg = [m + (d - m) * k for d, m in zip(desejo, minimo)]
    cab = ParagraphStyle("cab", parent=st["cel"], fontName="Arial-B", textColor=colors.white)
    dados = [[Paragraph(inline(c, pasta), cab if i == 0 else st["cel"]) for c in r] for i, r in enumerate(cel)]
    t = Table(dados, colWidths=[w * cm for w in larg], repeatRows=1)
    t.setStyle(TableStyle([
        ("VALIGN", (0, 0), (-1, -1), "TOP"), ("GRID", (0, 0), (-1, -1), 0.35, LINHA),
        ("BACKGROUND", (0, 0), (-1, 0), cor),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, colors.HexColor("#F7F7F5")]),
        ("LEFTPADDING", (0, 0), (-1, -1), 4), ("RIGHTPADDING", (0, 0), (-1, -1), 4),
        ("TOPPADDING", (0, 0), (-1, -1), 2.5), ("BOTTOMPADDING", (0, 0), (-1, -1), 2.5),
    ]))
    return [CondPageBreak(3 * cm), t, Spacer(1, 6)]


def converter(md, st, cor, largura, pasta):
    hist, titulo, i = [], None, 0
    linhas = md.splitlines()
    while i < len(linhas):
        l = linhas[i].rstrip()
        if l.startswith("```"):
            bloco = []
            i += 1
            while i < len(linhas) and not linhas[i].startswith("```"):
                bloco.append(linhas[i])
                i += 1
            hist.append(Preformatted("\n".join(bloco), st["cod"]))
        elif l.lstrip().startswith("|"):
            bloco = []
            while i < len(linhas) and linhas[i].lstrip().startswith("|"):
                bloco.append(linhas[i])
                i += 1
            hist += tabela(bloco, st, cor, largura, pasta)
            continue
        elif l.startswith("# ") and titulo is None:
            titulo = re.sub(r"[*`]", "", l[2:]).strip()
            hist.append(Paragraph(inline(l[2:], pasta), st["tit"]))
        elif l.startswith("#### "):
            hist.append(Paragraph(inline(l[5:], pasta), st["h4"]))
        elif l.startswith("### "):
            hist.append(Paragraph(inline(l[4:], pasta), st["h3"]))
        elif l.startswith("## ") or l.startswith("# "):
            hist.append(Paragraph(inline(l.split(" ", 1)[1], pasta), st["h2"]))
        elif l.startswith(">"):
            hist.append(Paragraph(inline(l.lstrip("> "), pasta), st["cita"]))
        elif re.match(r"^\s*[-*] ", l):
            hist.append(Paragraph(inline(re.sub(r"^\s*[-*] ", "", l), pasta), st["li"], bulletText="•"))
        elif re.match(r"^\s*\d+[.)] ", l):
            n, resto = re.match(r"^\s*(\d+)[.)] (.*)", l).groups()
            hist.append(Paragraph(inline(resto, pasta), st["li"], bulletText=f"{n}."))
        elif l.strip() in ("---", "***"):
            hist.append(Spacer(1, 6))
        elif l.strip():
            hist.append(Paragraph(inline(l, pasta), st["p"]))
        i += 1
    return hist, titulo or "Rota do Sabor"


def gerar(md_rel, pdf_rel, cadeira, deitado):
    disciplina, cor = CADEIRAS[cadeira]
    pagina = landscape(A4) if deitado else A4
    largura = pagina[0] - 3.6 * cm
    st = estilos(cor)
    md = open(os.path.join(RAIZ, md_rel), encoding="utf-8").read()
    corpo, titulo = converter(md, st, cor, largura, posixpath.dirname(md_rel))
    topo = [Paragraph(f"Faculdade Nova Roma · {disciplina} · Projeto N2 · Rota do Sabor", st["sup"])]

    def rodape(canvas, doc):
        canvas.saveState()
        canvas.setStrokeColor(cor)
        canvas.setLineWidth(1.2)
        canvas.line(1.8 * cm, pagina[1] - 1.15 * cm, pagina[0] - 1.8 * cm, pagina[1] - 1.15 * cm)
        canvas.setStrokeColor(LINHA)
        canvas.setLineWidth(0.5)
        canvas.line(1.8 * cm, 1.45 * cm, pagina[0] - 1.8 * cm, 1.45 * cm)
        canvas.setFont("Arial", 7.8)
        canvas.setFillColor(colors.HexColor("#555555"))
        canvas.drawString(1.8 * cm, 1.05 * cm, f"{titulo} · Thiago Louback · Recife, 2026")
        canvas.drawRightString(pagina[0] - 1.8 * cm, 1.05 * cm, f"página {doc.page}")
        canvas.restoreState()

    saida = os.path.join(RAIZ, pdf_rel)
    doc = SimpleDocTemplate(saida, pagesize=pagina, leftMargin=1.8 * cm, rightMargin=1.8 * cm, topMargin=1.5 * cm,
                            bottomMargin=1.9 * cm, title=f"Rota do Sabor — {titulo}", author="Thiago Louback",
                            subject=disciplina)
    doc.build(topo + corpo, onFirstPage=rodape, onLaterPages=rodape)
    print("ok", pdf_rel)


if __name__ == "__main__":
    filtro = sys.argv[1:]
    for item in DOCUMENTOS:
        if not filtro or any(f in item[0] for f in filtro):
            gerar(*item)
