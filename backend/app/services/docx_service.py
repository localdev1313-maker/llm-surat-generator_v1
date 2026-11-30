import copy
import uuid
import logging
from pathlib import Path
from typing import Dict, List, Any, Optional

from jinja2 import Template
import docx
from docx import Document
from docx.shared import Mm, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.section import WD_SECTION, WD_ORIENT
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
from bs4 import BeautifulSoup
from htmldocx import HtmlToDocx

from ..config import settings

logger = logging.getLogger(__name__)

BULAN_ID = [
    'Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni',
    'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'
]


def _set_para_text(para, text: str) -> None:
    runs = para.runs
    if not runs:
        para.add_run(text)
        return
    runs[0].text = text
    for r in runs[1:]:
        r.text = ''


def _set_labeled_para(para, label: str, content: str) -> None:
    runs = para.runs
    runs[0].text = label
    if len(runs) > 1:
        r1_el = runs[1]._r
        ts = r1_el.findall(qn('w:t'))
        for t in ts[1:]:
            r1_el.remove(t)
        if not ts:
            t = OxmlElement('w:t')
            r1_el.append(t)
            ts = [t]
        first_t = ts[0]
        prev = first_t.getprevious()
        if prev is None or prev.tag != qn('w:tab'):
            tab = OxmlElement('w:tab')
            first_t.addprevious(tab)
        first_t.text = content
        first_t.set(qn('xml:space'), 'preserve')
    for r in runs[2:]:
        r.text = ''


def _collect_wts(p_el):
    wts = []
    for r in p_el.findall(qn('w:r')):
        wts.extend(r.findall(qn('w:t')))
    return wts


def _set_t_preserve(t_el, text: str) -> None:
    t_el.text = text
    t_el.set(qn('xml:space'), 'preserve')


def _set_cell_border_none(cell) -> None:
    tcPr = cell._tc.get_or_add_tcPr()
    tcBorders = OxmlElement('w:tcBorders')
    for edge in ('top', 'left', 'bottom', 'right', 'insideH', 'insideV'):
        el = OxmlElement(f'w:{edge}')
        el.set(qn('w:val'), 'none')
        tcBorders.append(el)
    tcPr.append(tcBorders)


def _set_para_bottom_border(para, sz: str = '4') -> None:
    pPr = para._p.get_or_add_pPr()
    pBdr = OxmlElement('w:pBdr')
    bottom = OxmlElement('w:bottom')
    bottom.set(qn('w:val'), 'single')
    bottom.set(qn('w:sz'), sz)
    bottom.set(qn('w:space'), '2')
    bottom.set(qn('w:color'), '000000')
    pBdr.append(bottom)
    pPr.append(pBdr)


def _set_cell_valign(cell, val: str = 'bottom') -> None:
    tcPr = cell._tc.get_or_add_tcPr()
    vAlign = OxmlElement('w:vAlign')
    vAlign.set(qn('w:val'), val)
    tcPr.append(vAlign)


def _add_kep868_run(para, text: str, size_pt: float = 12, bold: bool = False):
    r = para.add_run(text)
    r.font.name = 'Arial'
    r.font.size = Pt(size_pt)
    r.font.bold = bold
    r.font.underline = False
    return r


def _build_kep868_nota_dinas_docx(data: Dict) -> docx.Document:
    """
    Builder deterministik Nota Dinas 100% sesuai KEP/868/IX/2022 & Nota Dinas Dummy 002-051:
    - A4 210x297mm; Margin T=20.3mm, R=15.2mm, B=12.7mm, L=25.4mm
    - Arial 12pt regular, spasi tunggal (1.0), before/after 0pt
    - Kop Arial 11pt regular rata tengah simetris + garis tunggal 0.5pt
    - NOTA DINAS + Nomor (tanpa titik dua), Kepada Yth / Dari / Perihal + garis 0.5pt
    - 1. Dasar: (a., b., ...), 2. dst (+ sub_poin), penutup dinamis (perhatian/periksa)
    - Tajuk TTD kanan (tanggal, jabatan/a.n., nama tanpa garis bawah berakhiran '.', pangkat/NRP)
    - Tembusan sejajar baris nama pejabat (KEP/868 ¶1396)
    """
    doc = Document()
    sec = doc.sections[0]
    sec.orientation = WD_ORIENT.PORTRAIT
    sec.page_width = Mm(210)
    sec.page_height = Mm(297)
    sec.top_margin = Mm(20.3)
    sec.right_margin = Mm(15.2)
    sec.bottom_margin = Mm(12.7)
    sec.left_margin = Mm(25.4)

    normal = doc.styles['Normal']
    normal.font.name = 'Arial'
    normal.font.size = Pt(12)
    normal.paragraph_format.line_spacing = 1.0
    normal.paragraph_format.space_before = Pt(0)
    normal.paragraph_format.space_after = Pt(0)

    def add_blank():
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(0)
        p.paragraph_format.line_spacing = 1.0
        return p

    # 1. Kop Nama Badan (kiri atas, simetris rata tengah, Arial 11pt regular, garis tunggal 0.5pt)
    kop_utama = (data.get('kop_utama') or '').strip().upper()
    kop_sub = (data.get('kop_sub') or '').strip().upper()
    kop_tbl = doc.add_table(rows=1, cols=2)
    kop_tbl.autofit = False
    for row in kop_tbl.rows:
        for cell in row.cells:
            _set_cell_border_none(cell)
    kop_tbl.columns[0].width = Mm(82)
    kop_tbl.columns[1].width = Mm(87)
    c_kop = kop_tbl.cell(0, 0)
    p_k1 = c_kop.paragraphs[0]
    p_k1.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p_k1.paragraph_format.line_spacing = 1.0
    _add_kep868_run(p_k1, kop_utama, size_pt=11)
    if kop_sub:
        p_k2 = c_kop.add_paragraph()
        p_k2.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_k2.paragraph_format.line_spacing = 1.0
        _add_kep868_run(p_k2, kop_sub, size_pt=11)
        _set_para_bottom_border(p_k2, sz='4')
    else:
        _set_para_bottom_border(p_k1, sz='4')

    add_blank()

    # 2. Judul NOTA DINAS & Nomor (tanpa titik dua, Arial 12pt regular)
    p_title = doc.add_paragraph()
    p_title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    _add_kep868_run(p_title, 'NOTA DINAS', size_pt=12)

    p_no = doc.add_paragraph()
    p_no.alignment = WD_ALIGN_PARAGRAPH.CENTER
    nomor_val = (data.get('nomor_surat') or '').strip()
    _add_kep868_run(p_no, f'Nomor {nomor_val}', size_pt=12)

    add_blank()

    # 3. Metadata (Kepada Yth, Dari, Perihal) + garis penutup 0.5pt
    meta_rows = [
        ('Kepada Yth', data.get('kepada') or '-'),
        ('Dari', data.get('dari') or '-'),
        ('Perihal', data.get('perihal') or '-'),
    ]
    for idx, (label, val) in enumerate(meta_rows):
        pm = doc.add_paragraph()
        pm.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        pm.paragraph_format.left_indent = Mm(30.5)
        pm.paragraph_format.first_line_indent = Mm(-30.5)
        pm.paragraph_format.tab_stops.add_tab_stop(Mm(26))
        pm.paragraph_format.tab_stops.add_tab_stop(Mm(30.5))
        _add_kep868_run(pm, f'{label}\t:\t{val}', size_pt=12)
        if idx == len(meta_rows) - 1:
            pm.paragraph_format.space_after = Pt(4)
            _set_para_bottom_border(pm, sz='4')

    add_blank()

    # 4. Poin 1: Dasar (a., b., ...)
    p_d_head = doc.add_paragraph()
    p_d_head.paragraph_format.left_indent = Mm(10)
    p_d_head.paragraph_format.first_line_indent = Mm(-10)
    p_d_head.paragraph_format.tab_stops.add_tab_stop(Mm(10))
    _add_kep868_run(p_d_head, '1.\tDasar:', size_pt=12)

    dasar_list = [d.strip() for d in (data.get('dasar_list') or []) if str(d).strip()]
    if not dasar_list:
        dasar_list = ['-']
    for i, d_item in enumerate(dasar_list):
        pd = doc.add_paragraph()
        pd.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        pd.paragraph_format.left_indent = Mm(18)
        pd.paragraph_format.first_line_indent = Mm(-8)
        pd.paragraph_format.tab_stops.add_tab_stop(Mm(18))
        letter = chr(97 + i) if i < 26 else str(i + 1)
        _add_kep868_run(pd, f'{letter}.\t{d_item}', size_pt=12)

    add_blank()

    # 5. Poin 2, 3, ... Isi + Sub-Poin
    raw_isi = data.get('isi_list') or []
    if not raw_isi and data.get('isi_paragraf'):
        raw_isi = [data['isi_paragraf']]
    if not raw_isi:
        raw_isi = ['']

    for idx, item in enumerate(raw_isi):
        teks = item.get('teks', '') if isinstance(item, dict) else (getattr(item, 'teks', None) or str(item))
        sub_poins = item.get('sub_poin', []) if isinstance(item, dict) else (getattr(item, 'sub_poin', None) or [])
        pi = doc.add_paragraph()
        pi.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        pi.paragraph_format.left_indent = Mm(10)
        pi.paragraph_format.first_line_indent = Mm(-10)
        pi.paragraph_format.tab_stops.add_tab_stop(Mm(10))
        _add_kep868_run(pi, f'{2 + idx}.\t{str(teks).strip()}', size_pt=12)

        for j, sub in enumerate(sub_poins or []):
            ps = doc.add_paragraph()
            ps.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            ps.paragraph_format.left_indent = Mm(18)
            ps.paragraph_format.first_line_indent = Mm(-8)
            ps.paragraph_format.tab_stops.add_tab_stop(Mm(18))
            _add_kep868_run(ps, f'{chr(97 + j)}.\t{str(sub).strip()}', size_pt=12)
        add_blank()

    # 6. Kalimat Penutup (perhatian / periksa dinamis)
    penutup_text = (data.get('kalimat_penutup') or '').strip()
    if not penutup_text:
        jenis_p = str(data.get('jenis_penutup') or 'perhatian').lower()
        penutup_text = (
            'Demikian disampaikan mohon menjadi periksa.'
            if jenis_p == 'periksa'
            else 'Demikian disampaikan mohon menjadi perhatian.'
        )
    pp = doc.add_paragraph()
    pp.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    pp.paragraph_format.left_indent = Mm(10)
    pp.paragraph_format.first_line_indent = Mm(-10)
    pp.paragraph_format.tab_stops.add_tab_stop(Mm(10))
    _add_kep868_run(pp, f'{2 + len(raw_isi)}.\t{penutup_text}', size_pt=12)

    add_blank()

    # 7. Bagian Bawah: Tembusan (kiri sejajar baris nama pejabat) & Tanda Tangan (kanan)
    bot_tbl = doc.add_table(rows=1, cols=2)
    bot_tbl.autofit = False
    bot_tbl.columns[0].width = Mm(82)
    bot_tbl.columns[1].width = Mm(87)
    c_left, c_right = bot_tbl.cell(0, 0), bot_tbl.cell(0, 1)
    _set_cell_border_none(c_left)
    _set_cell_border_none(c_right)
    _set_cell_valign(c_left, 'bottom')
    _set_cell_valign(c_right, 'bottom')

    tembusan_list = [str(t).strip() for t in (data.get('tembusan_list') or []) if str(t).strip()]
    if tembusan_list:
        pt0 = c_left.paragraphs[0]
        _add_kep868_run(pt0, 'Tembusan:', size_pt=12)
        for ti, t_val in enumerate(tembusan_list):
            clean_t = t_val.lstrip('0123456789. ').strip() or t_val
            pt = c_left.add_paragraph()
            pt.paragraph_format.left_indent = Mm(7)
            pt.paragraph_format.first_line_indent = Mm(-7)
            _add_kep868_run(pt, f'{ti + 1}. {clean_t}', size_pt=12)

    tanggal_ttd = (data.get('tanggal_ttd') or '').strip()
    jabatan = (data.get('jabatan_pejabat') or 'Kepala Satuan').strip()
    jenis_ttd = str(data.get('jenis_ttd') or 'LANGSUNG').upper()
    nama = (data.get('nama_pejabat') or '').strip()
    if nama and not nama.endswith('.'):
        nama += '.'
    pangkat = (data.get('pangkat_pejabat') or '').strip()

    pr0 = c_right.paragraphs[0]
    pr0.alignment = WD_ALIGN_PARAGRAPH.CENTER
    if tanggal_ttd:
        _add_kep868_run(pr0, tanggal_ttd, size_pt=12)
        pr_j = c_right.add_paragraph()
    else:
        pr_j = pr0
    pr_j.alignment = WD_ALIGN_PARAGRAPH.CENTER
    if jenis_ttd == 'MEWAKILI':
        _add_kep868_run(pr_j, f'a.n. {jabatan}', size_pt=12)
        pr_m = c_right.add_paragraph()
        pr_m.alignment = WD_ALIGN_PARAGRAPH.CENTER
        _add_kep868_run(pr_m, 'mewakili,', size_pt=12)
    else:
        _add_kep868_run(pr_j, jabatan if jabatan.endswith(',') else f'{jabatan},', size_pt=12)

    for _ in range(3):
        sp = c_right.add_paragraph()
        sp.alignment = WD_ALIGN_PARAGRAPH.CENTER
        _add_kep868_run(sp, ' ', size_pt=12)

    pr_n = c_right.add_paragraph()
    pr_n.alignment = WD_ALIGN_PARAGRAPH.CENTER
    _add_kep868_run(pr_n, nama, size_pt=12, bold=False)

    if pangkat:
        pr_p = c_right.add_paragraph()
        pr_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        _add_kep868_run(pr_p, pangkat, size_pt=12, bold=False)

    return doc


def _fill_docx(template_path: Path, data: Dict) -> docx.Document:
    return _build_kep868_nota_dinas_docx(data)


def preprocess_html_for_docx(html: str) -> str:
    """
    Bersihkan HTML sebelum diparsing oleh htmldocx agar tidak error pada tabel bersarang
    atau tag-tag kompleks.
    """
    soup = BeautifulSoup(html, 'html.parser')

    for tag in soup(['style', 'script']):
        tag.decompose()

    # Ratakan tabel bertingkat / bersarang (nested tables)
    for table in soup.find_all('table'):
        for nested in table.find_all('table'):
            div = soup.new_tag('div')
            for row in nested.find_all('tr'):
                p = soup.new_tag('p')
                cells = [c.get_text(strip=True) for c in row.find_all(['td', 'th'])]
                p.string = '    '.join(cells)
                div.append(p)
            nested.replace_with(div)

    return str(soup)


def _convert_complex_tables(soup_body, doc):
    """
    Konversi tabel HTML dengan colspan/rowspan menjadi tabel python-docx langsung.
    """
    tables = soup_body.find_all('table')
    for table in tables:
        rows = table.find_all('tr')
        if not rows:
            continue
        max_cols = 0
        for r in rows:
            cells = r.find_all(['td', 'th'])
            col_count = sum(int(c.get('colspan', 1)) for c in cells)
            if col_count > max_cols:
                max_cols = col_count

        if max_cols == 0:
            continue

        docx_tbl = doc.add_table(rows=len(rows), cols=max_cols)
        docx_tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
        for r_idx, r in enumerate(rows):
            cells = r.find_all(['td', 'th'])
            c_idx = 0
            for cell in cells:
                colspan = int(cell.get('colspan', 1))
                text = cell.get_text(separator=' ', strip=True)
                if c_idx < max_cols:
                    docx_cell = docx_tbl.cell(r_idx, c_idx)
                    docx_cell.text = text
                    for p in docx_cell.paragraphs:
                        for run in p.runs:
                            run.font.name = 'Arial'
                            run.font.size = Pt(8.5 if cell.name == 'th' else 8)
                            if cell.name == 'th':
                                run.font.bold = True
                c_idx += colspan
        table.decompose()


def create_docx_from_html(html_content: str, output_path: Path, landscape: bool = False) -> Path:
    """
    Render dokumen DOCX dari HTML dengan standar margin KEP/868/2022 Mabes TNI.
    """
    clean_html = preprocess_html_for_docx(html_content)
    doc = Document()

    for section in doc.sections:
        if landscape:
            section.orientation = WD_ORIENT.LANDSCAPE
            section.page_width = Mm(297)
            section.page_height = Mm(210)
            section.top_margin = Mm(15)
            section.right_margin = Mm(15)
            section.bottom_margin = Mm(15)
            section.left_margin = Mm(15)
        else:
            section.orientation = WD_ORIENT.PORTRAIT
            section.page_width = Mm(210)
            section.page_height = Mm(297)
            section.top_margin = Mm(20.3)
            section.right_margin = Mm(15.2)
            section.bottom_margin = Mm(12.7)
            section.left_margin = Mm(25.4)

    normal_style = doc.styles['Normal']
    normal_style.font.name = 'Arial'
    normal_style.font.size = Pt(12)

    parser = HtmlToDocx()
    parser.add_html_to_document(clean_html, doc)

    output_path.parent.mkdir(parents=True, exist_ok=True)
    doc.save(str(output_path))
    return output_path


def create_docx_nota_dinas(template_data: dict, output_path: Path) -> Path:
    """
    Buat file DOCX untuk Nota Dinas sesuai format baku KEP/868/2022.
    Menggunakan template DOCX resmi jika tersedia, fallback ke HTML render.
    """
    template_path = settings.TEMPLATE_DIR / 'nota_dinas_template.docx'
    if template_path.exists():
        try:
            doc = _fill_docx(template_path, template_data)
            output_path.parent.mkdir(parents=True, exist_ok=True)
            doc.save(str(output_path))
            return output_path
        except Exception as e:
            logger.warning(f"Gagal generate DOCX via template asli: {e}, fallback ke HTML render")

    template_file = settings.TEMPLATE_DIR / "nota_dinas_template.html"
    with open(template_file, "r", encoding="utf-8") as f:
        tmpl = Template(f.read())
    html_content = tmpl.render(**template_data)
    return create_docx_from_html(html_content, output_path, landscape=False)


def create_docx_telaahan_staf(template_data: dict, output_path: Path) -> Path:
    """
    Generate DOCX untuk telaahan staf baku TNI (KEP/868 Contoh 26).
    """
    data = dict(template_data)
    if "sections" in data and "pasal" not in data:
        data["pasal"] = data["sections"]
    elif "pasal" in data and "sections" not in data:
        data["sections"] = data["pasal"]

    nama = data.get("nama_pejabat") or data.get("nama_pejabat_atau_pasis") or "Budi Santoso"
    jabatan = data.get("jabatan_pejabat") or data.get("jabatan") or "Perwira Staf"
    pangkat = data.get("pangkat_pejabat") or data.get("pangkat_korps_nrp") or ""

    data["nama_pejabat"] = nama
    data["nama_pejabat_atau_pasis"] = nama
    data["jabatan_pejabat"] = jabatan
    data["jabatan"] = jabatan
    data["pangkat_pejabat"] = pangkat
    data["pangkat_korps_nrp"] = pangkat

    template_file = settings.TEMPLATE_DIR / "telaahan_staf_template.html"
    with open(template_file, "r", encoding="utf-8") as f:
        tmpl = Template(f.read())
    html_content = tmpl.render(**data)
    return create_docx_from_html(html_content, output_path, landscape=False)


def create_docx_kajian(kategori: str, kka_model: str, template_data: dict, output_path: Path) -> Path:
    """
    Generate DOCX untuk Modul Kajian Dual-Mode:
    - TELAAHAN_STAF: KEP/868/IX/2022 Contoh 26
    - KKA_SESKO: STUDI_KASUS, ANALISIS_MOE, PEMECAHAN_MASALAH
    """
    data = dict(template_data)
    if "sections" in data and "pasal" not in data:
        data["pasal"] = data["sections"]
    elif "pasal" in data and "sections" not in data:
        data["sections"] = data["pasal"]

    nama = data.get("nama_pejabat") or data.get("nama_pejabat_atau_pasis") or "Budi Santoso"
    jabatan = data.get("jabatan_pejabat") or data.get("jabatan") or "Perwira Staf"
    pangkat = data.get("pangkat_pejabat") or data.get("pangkat_korps_nrp") or ""

    data["nama_pejabat"] = nama
    data["nama_pejabat_atau_pasis"] = nama
    data["jabatan_pejabat"] = jabatan
    data["jabatan"] = jabatan
    data["pangkat_pejabat"] = pangkat
    data["pangkat_korps_nrp"] = pangkat

    kat_upper = str(kategori).upper()
    if kat_upper == "TELAAHAN_STAF" or "TELAAHAN" in kat_upper:
        template_file = settings.TEMPLATE_DIR / "telaahan_staf_template.html"
    else:
        model_upper = str(kka_model).upper()
        if "STUDI_KASUS" in model_upper or "KASUS" in model_upper:
            template_file = settings.TEMPLATE_DIR / "kka_studi_kasus_template.html"
        elif "ANALISIS" in model_upper or "MOE" in model_upper:
            template_file = settings.TEMPLATE_DIR / "kka_analisis_moe_template.html"
        elif "MASALAH" in model_upper or "SOM" in model_upper:
            template_file = settings.TEMPLATE_DIR / "kka_pemecahan_masalah_template.html"
        else:
            template_file = settings.TEMPLATE_DIR / "kka_studi_kasus_template.html"

    with open(template_file, "r", encoding="utf-8") as f:
        tmpl = Template(f.read())
    html_content = tmpl.render(**data)
    return create_docx_from_html(html_content, output_path, landscape=False)


def create_docx_surat(template_data: dict, output_path: Path) -> Path:
    """
    Generate DOCX untuk surat dinas resmi.
    """
    template_file = settings.TEMPLATE_DIR / "surat_template.html"
    with open(template_file, "r", encoding="utf-8") as f:
        tmpl = Template(f.read())
    html_content = tmpl.render(**template_data)
    return create_docx_from_html(html_content, output_path, landscape=False)


def create_docx_lapju(template_data: dict, output_path: Path) -> Path:
    """
    Generate DOCX resmi terpadu Laporan Kemajuan (LAPJU) Belanja Modal:
    Bagian 1: Portrait A4 Surat Pengantar resmi
    Bagian 2: Landscape A4 Matriks Tabel Realisasi
    """
    with open(settings.TEMPLATE_DIR / "lapju_surat_pengantar_template.html", "r", encoding="utf-8") as f:
        tmpl_p = Template(f.read())
    html_p = tmpl_p.render(**template_data)

    with open(settings.TEMPLATE_DIR / "lapju_lampiran_tabel_template.html", "r", encoding="utf-8") as f:
        tmpl_l = Template(f.read())
    html_l = tmpl_l.render(**template_data)

    doc = Document()

    # Section 1: Portrait
    sec1 = doc.sections[0]
    sec1.orientation = WD_ORIENT.PORTRAIT
    sec1.page_width = Mm(210)
    sec1.page_height = Mm(297)
    sec1.top_margin = Mm(20.3)
    sec1.right_margin = Mm(15.2)
    sec1.bottom_margin = Mm(12.7)
    sec1.left_margin = Mm(25.4)

    normal_style = doc.styles['Normal']
    normal_style.font.name = 'Arial'
    normal_style.font.size = Pt(12)

    clean_p = preprocess_html_for_docx(html_p)
    parser = HtmlToDocx()
    parser.add_html_to_document(clean_p, doc)

    # Section 2: Landscape
    sec2 = doc.add_section(WD_SECTION.NEW_PAGE)
    sec2.orientation = WD_ORIENT.LANDSCAPE
    sec2.page_width = Mm(297)
    sec2.page_height = Mm(210)
    sec2.top_margin = Mm(15)
    sec2.right_margin = Mm(15)
    sec2.bottom_margin = Mm(15)
    sec2.left_margin = Mm(15)

    soup_l = BeautifulSoup(html_l, 'html.parser')
    for tag in soup_l(['style', 'script']):
        tag.decompose()

    # Render non-table header texts first
    table_tag = soup_l.find('table')
    if table_tag:
        # Extra tags before table
        _convert_complex_tables(soup_l, doc)
    
    clean_l = str(soup_l)
    if clean_l.strip():
        parser.add_html_to_document(clean_l, doc)

    output_path.parent.mkdir(parents=True, exist_ok=True)
    doc.save(str(output_path))
    return output_path
