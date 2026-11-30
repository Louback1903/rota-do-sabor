# Gera os PDFs formais do Controle de Versões e do Controle de Mudanças a partir dos .md de docs/segunda
import os
import posixpath
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from formal import *  # noqa: F401,F403
from reportlab.lib.pagesizes import landscape
from reportlab.platypus import CondPageBreak

DISCIPLINA = "Configuração e Manutenção de Software"
PASTA = os.path.join(RAIZ, "docs", "segunda")
LARG = landscape(A4)[0] - 4 * cm
H2F = ParagraphStyle("FH2", parent=H1, fontSize=10.8, spaceBefore=9, spaceAfter=3)
H3F = ParagraphStyle("FH3", parent=H1, fontName="Arial-B", fontSize=9.8, spaceBefore=5, spaceAfter=2)
LI = ParagraphStyle("FLI", parent=P, leftIndent=14, bulletIndent=4, spaceAfter=2)
for _e in (H1, H2F, H3F):
    _e.keepWithNext = 1
CITA = ParagraphStyle("FCITA", parent=P, fontName="Arial-I", fontSize=9, textColor=colors.HexColor("#444444"))


def inline(txt):
    """Markdown de uma linha -> marcação do reportlab."""
    codigos = []

    def guarda(m):
        codigos.append(m.group(1).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"))
        return f"\x00{len(codigos) - 1}\x00"

    txt = re.sub(r"`([^`]+)`", guarda, txt)
    txt = txt.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    def lk(m):
        texto, alvo = m.group(1), m.group(2)
        if alvo.startswith("http"):
            codigos.append(link(alvo, texto))
        else:
            codigos.append(gh(posixpath.normpath(posixpath.join("docs/segunda", alvo)), texto))
        return f"\x01{len(codigos) - 1}\x01"

    def nu(m):
        codigos.append(link(m.group(1)))
        return f"\x01{len(codigos) - 1}\x01"

    txt = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", lk, txt)
    txt = re.sub(r"(https://[^\s|)<]+)", nu, txt)
    txt = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", txt)
    txt = re.sub(r"(?<![\w*])\*(?!\s)(.+?)\*(?!\w)", r"<i>\1</i>", txt)
    txt = re.sub(r"(?<![\w])_(?!\s)(.+?)_(?![\w])", r"<i>\1</i>", txt)
    txt = re.sub(r"\x01(\d+)\x01", lambda m: codigos[int(m.group(1))], txt)
    return re.sub(r"\x00(\d+)\x00", lambda m: f"<font face='Mono'>{codigos[int(m.group(1))]}</font>", txt)


def tabela(linhas, n, titulo):
    cel = [[c.strip() for c in l.strip().strip("|").split("|")] for l in linhas if not re.match(r"^\|[\s:|-]+\|$", l)]
    limpo = lambda s: re.sub(r"[*`_]|\]\([^)]*\)|\[", "", s)  # noqa: E731
    col = [[limpo(r[i]) if i < len(r) else "" for r in cel] for i in range(len(cel[0]))]
    minimo = [max(len(p) for c in cs for p in (c.split() or [""])) * 0.19 + 0.4 for cs in col]
    desejo = [max(m, min(70, max(len(c) for c in cs)) * 0.165 + 0.35) for m, cs in zip(minimo, col)]
    total = LARG / cm
    if sum(desejo) <= total:
        larg = [d * total / sum(desejo) for d in desejo]
    else:
        k = (total - sum(minimo)) / max(0.01, sum(d - m for d, m in zip(desejo, minimo)))
        larg = [m + (d - m) * k for d, m in zip(desejo, minimo)]
    cab = [f"<b>{inline(c)}</b>" for c in cel[0]]
    res = quadro(n, titulo, [cab] + [[inline(c) for c in r] for r in cel[1:]], larg)
    res[0].style = ParagraphStyle(f"CAP{n}", parent=CAP, keepWithNext=int(len(cel) <= 8))
    return [CondPageBreak(4 * cm)] + res


def converter(md, titulo):
    hist, num, i = [], [0], 0
    linhas = md.splitlines()
    while i < len(linhas):
        l = linhas[i]
        if l.startswith("# "):
            i += 1
            continue
        if l.startswith("```"):
            bloco = []
            i += 1
            while i < len(linhas) and not linhas[i].startswith("```"):
                bloco.append(linhas[i])
                i += 1
            hist.append(Preformatted("\n".join(bloco), COD))
        elif l.startswith("|"):
            bloco = []
            while i < len(linhas) and linhas[i].startswith("|"):
                bloco.append(linhas[i])
                i += 1
            num[0] += 1
            hist += tabela(bloco, num[0], titulo)
            continue
        elif l.startswith("## "):
            titulo = re.sub(r"^\d+(\.\d+)*\.?\s*", "", l[3:]).strip()
            hist.append(Paragraph(inline(l[3:]).upper(), H1))
        elif l.startswith("### "):
            titulo = re.sub(r"[\[\]]", "", l[4:]).strip()
            hist.append(Paragraph(inline(l[4:]), H2F))
        elif l.startswith("#### "):
            hist.append(Paragraph(inline(l[5:]), H3F))
        elif l.startswith("> "):
            hist.append(Paragraph(inline(l[2:]), CITA))
        elif l.startswith("- "):
            hist.append(Paragraph(inline(l[2:]), LI, bulletText="•"))
        elif l.strip() == "---":
            hist.append(Spacer(1, 4))
        elif l.strip():
            hist.append(Paragraph(inline(l), P))
        i += 1
    return hist


def gerar(md_nome, pdf_nome, titulo, rotulo, primeiro, finalidade):
    md = open(os.path.join(PASTA, md_nome), encoding="utf-8").read()
    h = cabecalho(DISCIPLINA, titulo, "Documento exigido na N2 · Rota do Sabor")
    h.append(Paragraph("FINALIDADE", H1))
    h.append(Paragraph(finalidade, P))
    h += converter(md, primeiro)

    def rodape(canvas, doc):
        canvas.saveState()
        larg, _ = landscape(A4)
        canvas.setStrokeColor(LINHA)
        canvas.line(2 * cm, 1.55 * cm, larg - 2 * cm, 1.55 * cm)
        canvas.setFont("Arial", 8)
        canvas.setFillColor(colors.HexColor("#555555"))
        canvas.drawString(2 * cm, 1.15 * cm, f"Faculdade Nova Roma · {DISCIPLINA} · {rotulo} · Thiago Louback")
        canvas.drawRightString(larg - 2 * cm, 1.15 * cm, str(doc.page))
        canvas.restoreState()

    saida = os.path.join(PASTA, pdf_nome)
    doc = SimpleDocTemplate(saida, pagesize=landscape(A4), leftMargin=2 * cm, rightMargin=2 * cm, topMargin=1.6 * cm,
                            bottomMargin=2 * cm, title=f"Rota do Sabor — {rotulo}", author="Thiago Louback")
    doc.build(h, onFirstPage=rodape, onLaterPages=rodape)
    print("ok", saida)


gerar("CONTROLE_DE_VERSOES.md", "DOCUMENTO_CONTROLE_DE_VERSOES.pdf", "DOCUMENTO DE CONTROLE DE VERSÕES",
      "Controle de Versões", "Identificação do projeto",
      "Registrar cada versão do aplicativo Rota do Sabor (versionamento semântico, tag no Git e Pull Request) e as "
      "alterações que ela trouxe — adicionado, alterado, corrigido e removido —, com data, autor, situação e "
      "ligação com os identificadores do Documento de Controle de Mudanças (CM-001 a CM-035).")
gerar("CONTROLE_DE_MUDANCAS.md", "DOCUMENTO_CONTROLE_DE_MUDANCAS.pdf", "DOCUMENTO DE CONTROLE DE MUDANÇAS",
      "Controle de Mudanças", "Tipos de mudança adotados",
      "Registrar toda mudança feita no projeto, com identificador, data, descrição, arquivos afetados, versão e "
      "situação, classificada nos tipos solicitados pela disciplina: <b>Interface</b> (layout, cor e texto), "
      "<b>Back-end</b> (banco de dados e API), <b>Correção de bugs</b> e <b>Adição de funcionalidades</b>. Também "
      "descreve o processo de mudança, separando as atividades manuais das automatizadas.")
