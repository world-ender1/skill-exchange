# Dựng bản docx nháp của báo cáo tổng từ file nội dung markdown (Noi_dung_bao_cao_*.md).
#
# Chạy từ thư mục gốc dự án:
#     python docs/cong_cu/dung_bao_cao_docx.py
#     python docs/cong_cu/dung_bao_cao_docx.py --nguon docs/tuan_8/Noi_dung_bao_cao_rut_gon.md \
#         --khuon "docs/tuan_7/Báo cáo tổng.docx" --ra "docs/tuan_8/Báo cáo tổng.docx"
# Từ tuần 8, khuôn là báo cáo tổng của tuần trước (bản 121 trang "Update báo cáo tuần n" đã bỏ).
#
# Cách làm:
# 1. Lấy phần thân từ "# CHƯƠNG 1" tới hết file md; bỏ phần ghi chú làm việc ở đầu file.
# 2. Dùng docx khuôn (báo cáo tổng bản trước) làm reference-doc của pandoc, thêm các style pandoc cần:
#    thân bài canh đều, giãn dòng 1,3; chữ trong bảng cỡ 12; chú thích bảng / hình; bảng có viền,
#    hàng tiêu đề tô nền; mã giả Consolas. Mỗi chương sang trang mới.
# 3. Ghép phần đầu của docx khuôn (trang bìa, lời cam đoan, tóm tắt, danh mục) giữ nguyên XML,
#    dựng lại mục lục theo các tiêu đề mới, giữ chân trang đánh số trang. Nếu file md có mục
#    "# TÓM TẮT" ngay trước "# CHƯƠNG 1" thì chữ của mục đó thay cho phần chữ dưới tiêu đề TÓM TẮT.
#    Dưới tiêu đề "DANH MỤC HÌNH VẼ VÀ BẢNG BIỂU" dựng hai danh sách (hình, bảng) từ các chú thích,
#    mỗi danh sách là một field TOC lấy theo style chú thích. Dòng "Hà Nội, tháng m năm yyyy" trên bìa
#    đổi theo --thang-bia (mặc định: tháng hiện tại).
# 4. Nếu có LibreOffice và pdftotext: in ra PDF, tìm trang của từng tiêu đề, điền số trang vào mục lục,
#    lặp tới khi số trang không đổi. Không có thì để trống, Word điền khi mở file (file bật updateFields).
#
# Quy ước của file md: "# CHƯƠNG n. ..." và "## n.m. ..." là tiêu đề; chú thích viết nghiêng trên một dòng
# riêng dạng "*Bảng n.m: ...*" hoặc "*Hình n.m: ...*"; ảnh viết "![](../hinh/<tên>.png)" trên một dòng riêng.
#
# Cần: Python 3.10+, pandoc 3.x; tùy chọn LibreOffice (soffice) và pdftotext (Poppler) để điền số trang.
# Giả định về docx khuôn: trang bìa là một section riêng, số trang bắt đầu từ 1 ở trang ngay sau bìa,
# mục lục là field TOC nằm trong content control (w:sdt), như báo cáo tổng sau tuần 7.
import argparse
import json
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile
from datetime import date
from pathlib import Path
from xml.sax.saxutils import escape

sys.stdout.reconfigure(encoding="utf-8")
sys.stderr.reconfigure(encoding="utf-8")  # sys.exit("...") in thông báo lỗi ra stderr

ROOT = Path(__file__).resolve().parents[2]
MAC_DINH_NGUON = ROOT / "docs/tuan_7/Noi_dung_bao_cao_rut_gon.md"
MAC_DINH_KHUON = ROOT / "docs/tuan_7/Update báo cáo tuần 7.docx"
TEN_RA_MAC_DINH = "Báo cáo tổng rút gọn (nháp).docx"

# Bề rộng ảnh (inch), lấy theo cỡ ảnh trong docx cũ; ảnh không có trong bảng dùng ANH_MAC_DINH.
ANH_RONG = {
    "h3_1_use_case_t7.png": 3.65,  # thu còn 70% (bản cũ 5.22) để chung trang với chữ
    "h3_2_trang_thai_yeu_cau_vi.png": 4.72,
    "h3_3_trang_thai_phien_vi.png": 6.10,
    "h4_1_kien_truc.png": 6.10,
    "h4_2_erd_t7.png": 6.10,
    "h4_3_dieu_huong_t7.png": 6.10,
    "h5_3_s03_t6.png": 4.72,
    "h5_6_s05_t6.png": 5.12,
    "h5_10_a01_t6.png": 5.12,
    "h5_12_s07.png": 5.51,
    "h5_14_s09.png": 5.51,
    "h5_16_s09_danh_gia.png": 5.51,
    "h5_17_s06_danh_gia.png": 5.51,
    "h5_18_a02.png": 5.51,
    "h5_19_a03_360.png": 5.12,
    "h6_6_test_tuan_7.png": 6.30,
    "h6_7_test_tuan_9.png": 6.30,
}
ANH_MAC_DINH = 5.5

NGAT_TRANG = '```{=openxml}\n<w:p><w:r><w:br w:type="page"/></w:r></w:p>\n```\n'


# ---------------------------------------------------------------- tiền xử lý markdown

def tach_dong_bang(line):
    s = line.strip()
    s = s[1:-1] if s.startswith("|") and s.endswith("|") else s
    return re.split(r"(?<!\\)\|", s)


def cong_thuc_thanh_token(m):
    """Ước lượng bề rộng công thức khi hiển thị (chữ nghiêng, có khoảng cách quanh toán tử)."""
    s = re.sub(r"\\(cdot|times)", "··", m.group(1))
    s = re.sub(r"\\frac\{([^{}]*)\}\{([^{}]*)\}", lambda f: max(f.group(1), f.group(2), key=len), s)
    s = re.sub(r"\\[a-zA-Z]+", "", s)
    s = re.sub(r"[{}_^ ]", "", s)
    return "M" * max(3, int(len(s) * 1.25))


def cong_thuc_dai_thanh_chu(m):
    """Công thức dài không có phân số / tổng trong ô bảng: viết thành chữ để xuống dòng được."""
    s = m.group(1)
    if re.search(r"\\(frac|sum|max)", s) or len(re.sub(r"\\[a-zA-Z]+|[{} ]", "", s)) <= 22:
        return m.group(0)
    s = s.replace("\\cdot", " · ").replace("\\times", " × ").replace("\\min", "min")
    s = re.sub(r"\\[a-zA-Z]+", "", s).replace("{", "").replace("}", "")
    return re.sub(r"\s+", " ", s).strip()


def chia_cot_bang(lines):
    """Đặt số gạch ở dòng phân cách theo nội dung từng cột, để pandoc chia bề rộng cột hợp lý."""
    lines = [re.sub(r"\$([^$]*)\$", cong_thuc_dai_thanh_chu, l) for l in lines]
    rows = [tach_dong_bang(l) for i, l in enumerate(lines) if i != 1]
    n = len(rows[0])
    tong = 82.0  # bề rộng trang tính theo số ký tự Times New Roman cỡ 12
    toi_thieu, mong_muon = [], []
    for j in range(n):
        cells = [r[j] if j < len(r) else "" for r in rows]
        sach = [re.sub(r"[*`\\]", "", re.sub(r"\$([^$]*)\$", cong_thuc_thanh_token, c)).strip() for c in cells]
        # công thức không xuống dòng được nên tính như một từ dài; từ thường giới hạn 18
        tu_dai = max((min(len(w), 45 if w.startswith("MM") else 18) for c in sach for w in c.split()), default=1)
        toi_thieu.append(tu_dai + 3)
        do_dai_than = [len(c) for c in sach[1:]] or [0]
        # pha trộn ô dài nhất và độ dài trung bình, để một ô dài bất thường không chiếm cả cột
        tron = 0.4 * max(len(c) for c in sach) + 0.6 * sum(do_dai_than) / len(do_dai_than)
        mong_muon.append(max(min(tron, 60) + 3, toi_thieu[-1]))
    if sum(mong_muon) <= tong:
        rong = [d * tong / sum(mong_muon) for d in mong_muon]
    elif sum(toi_thieu) >= tong:
        rong = [m * tong / sum(toi_thieu) for m in toi_thieu]
    else:
        du = tong - sum(toi_thieu)
        khoang = sum(d - m for d, m in zip(mong_muon, toi_thieu)) or 1
        rong = [m + du * (d - m) / khoang for d, m in zip(mong_muon, toi_thieu)]
    phan_cach = "|" + "|".join("-" * max(3, round(w)) for w in rong) + "|"
    return [lines[0], phan_cach] + lines[2:]


class ThanBai:
    """Kết quả tiền xử lý: markdown cho pandoc, danh sách tiêu đề và chú thích, dòng mã dài nhất của các hình."""

    def __init__(self, md):
        self.tieu_de = []  # (cấp, chữ, tên bookmark)
        self.chu_thich = []  # ("hinh" hoặc "bang", chữ, tên bookmark), theo thứ tự trong bài
        self.dong_ma_dai_nhat = 0
        self.markdown = self._xu_ly(md)

    def _ten_bookmark(self, text):
        m = re.match(r"CHƯƠNG (\d+)", text)
        if m:
            return 1, f"h_c{m.group(1)}"
        m = re.match(r"(\d+)\.(\d+)\.", text)
        if m:
            return 2, f"h_{m.group(1)}_{m.group(2)}"
        return 1, f"h_x{len(self.tieu_de)}"  # Tài liệu tham khảo, Phụ lục

    def _xu_ly(self, md):
        if "# CHƯƠNG 1" not in md:
            sys.exit("Không thấy tiêu đề '# CHƯƠNG 1' trong file nguồn.")
        lines = md[md.index("# CHƯƠNG 1"):].split("\n")
        out, i, trong_ma, da_toi_phu_luc = [], 0, False, False
        while i < len(lines):
            l = lines[i]
            if l.startswith("```"):
                trong_ma = not trong_ma
                out.append(l)
                i += 1
                continue
            if trong_ma:
                if not da_toi_phu_luc:  # lệnh ở Phụ lục được phép xuống dòng
                    self.dong_ma_dai_nhat = max(self.dong_ma_dai_nhat, len(l.rstrip()))
                out.append(l)
                i += 1
                continue
            if l.startswith("|") and i + 1 < len(lines) and re.match(r"^\|\s*-", lines[i + 1]):
                bang = []
                while i < len(lines) and lines[i].startswith("|"):
                    bang.append(lines[i])
                    i += 1
                out.extend(chia_cot_bang(bang))
                continue
            m = re.match(r"^(#{1,2}) (.+)$", l)
            if m:
                muc, text = m.groups()
                cap, ten = self._ten_bookmark(text)
                self.tieu_de.append((cap, text, ten))
                da_toi_phu_luc = da_toi_phu_luc or text.startswith("PHỤ LỤC")
                if muc == "#":
                    out.append(NGAT_TRANG)  # mỗi chương sang trang mới
                out.append(f"{muc} {text} {{#{ten}}}")
                i += 1
                continue
            m = re.match(r"^!\[\]\(([^)]+)\)$", l)
            if m:
                duong_dan = m.group(1)
                ten_anh = Path(duong_dan).name
                if ten_anh not in ANH_RONG:
                    print(f"  ảnh {ten_anh} chưa có trong ANH_RONG, dùng bề rộng {ANH_MAC_DINH} inch")
                rong = ANH_RONG.get(ten_anh, ANH_MAC_DINH)
                out.append(f'::: {{custom-style="Hinh"}}\n![]({duong_dan}){{width={rong}in}}\n:::')
                i += 1
                continue
            m = re.match(r"^\*((Bảng|Hình) (\d+)\.(\d+): .*)\*$", l)
            if m:
                kieu = "Chu thich bang" if m.group(2) == "Bảng" else "Chu thich hinh"
                loai = "bang" if m.group(2) == "Bảng" else "hinh"
                self.chu_thich.append((loai, m.group(1), f"h_{loai}_{m.group(3)}_{m.group(4)}"))
                out.append(f'::: {{custom-style="{kieu}"}}\n{m.group(1)}\n:::')
                i += 1
                continue
            out.append(re.sub(r"<sub>([^<]+)</sub>", r"~\1~", l))
            i += 1
        return "\n".join(out)


# ---------------------------------------------------------------- docx khuôn và hậu xử lý

def id_style(styles_xml, ten):
    m = re.search(r'<w:style [^>]*w:styleId="([^"]+)"[^>]*>\s*<w:name w:val="' + re.escape(ten) + '"', styles_xml)
    if not m:
        sys.exit(f"docx khuôn không có style '{ten}'.")
    return m.group(1)


def style_them(styles_xml, co_chu_ma):
    normal = id_style(styles_xml, "Normal")
    bang_thuong = id_style(styles_xml, "Normal Table")
    vien = "".join(f'<w:{c} w:val="single" w:sz="4" w:space="0" w:color="808080"/>'
                   for c in ["top", "left", "bottom", "right", "insideH", "insideV"])
    vien_doan = "".join(f'<w:{c} w:val="single" w:sz="4" w:space="4" w:color="808080"/>'
                        for c in ["top", "left", "bottom", "right"])
    return f"""
<w:style w:type="paragraph" w:customStyle="1" w:styleId="BodyText"><w:name w:val="Body Text"/><w:basedOn w:val="{normal}"/><w:qFormat/><w:pPr><w:spacing w:before="0" w:after="120" w:line="312" w:lineRule="auto"/><w:jc w:val="both"/></w:pPr></w:style>
<w:style w:type="paragraph" w:customStyle="1" w:styleId="FirstParagraph"><w:name w:val="First Paragraph"/><w:basedOn w:val="BodyText"/><w:next w:val="BodyText"/><w:qFormat/></w:style>
<w:style w:type="paragraph" w:customStyle="1" w:styleId="Compact"><w:name w:val="Compact"/><w:basedOn w:val="BodyText"/><w:qFormat/><w:pPr><w:spacing w:before="0" w:after="60" w:line="312" w:lineRule="auto"/></w:pPr></w:style>
<w:style w:type="paragraph" w:customStyle="1" w:styleId="Bang"><w:name w:val="Bang"/><w:basedOn w:val="{normal}"/><w:qFormat/><w:pPr><w:spacing w:before="40" w:after="40" w:line="264" w:lineRule="auto"/><w:jc w:val="left"/></w:pPr><w:rPr><w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr></w:style>
<w:style w:type="paragraph" w:customStyle="1" w:styleId="ChuthichBang"><w:name w:val="Chu thich bang"/><w:basedOn w:val="{normal}"/><w:qFormat/><w:pPr><w:keepNext/><w:spacing w:before="120" w:after="120"/><w:jc w:val="center"/></w:pPr><w:rPr><w:i/><w:iCs/><w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr></w:style>
<w:style w:type="paragraph" w:customStyle="1" w:styleId="ChuthichHinh"><w:name w:val="Chu thich hinh"/><w:basedOn w:val="{normal}"/><w:qFormat/><w:pPr><w:spacing w:before="60" w:after="200"/><w:jc w:val="center"/></w:pPr><w:rPr><w:i/><w:iCs/><w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr></w:style>
<w:style w:type="paragraph" w:customStyle="1" w:styleId="Hinh"><w:name w:val="Hinh"/><w:basedOn w:val="{normal}"/><w:qFormat/><w:pPr><w:keepNext/><w:spacing w:before="120" w:after="0"/><w:jc w:val="center"/></w:pPr></w:style>
<w:style w:type="paragraph" w:customStyle="1" w:styleId="SourceCode"><w:name w:val="Source Code"/><w:basedOn w:val="{normal}"/><w:qFormat/><w:pPr><w:keepNext/><w:keepLines/><w:pBdr>{vien_doan}</w:pBdr><w:spacing w:before="120" w:after="60" w:line="240" w:lineRule="auto"/><w:ind w:left="113" w:right="113"/></w:pPr><w:rPr><w:rFonts w:ascii="Consolas" w:hAnsi="Consolas" w:eastAsia="Consolas" w:cs="Consolas"/><w:sz w:val="{co_chu_ma}"/><w:szCs w:val="{co_chu_ma}"/></w:rPr></w:style>
<w:style w:type="character" w:customStyle="1" w:styleId="VerbatimChar"><w:name w:val="Verbatim Char"/><w:rPr><w:rFonts w:ascii="Consolas" w:hAnsi="Consolas" w:cs="Consolas"/></w:rPr></w:style>
<w:style w:type="table" w:customStyle="1" w:styleId="Table"><w:name w:val="Table"/><w:basedOn w:val="{bang_thuong}"/><w:qFormat/><w:tblPr><w:tblBorders>{vien}</w:tblBorders><w:tblCellMar><w:top w:w="0" w:type="dxa"/><w:left w:w="85" w:type="dxa"/><w:bottom w:w="0" w:type="dxa"/><w:right w:w="85" w:type="dxa"/></w:tblCellMar></w:tblPr><w:tblStylePr w:type="firstRow"><w:rPr><w:b/><w:bCs/></w:rPr><w:tcPr><w:shd w:val="clear" w:color="auto" w:fill="D9E2F3"/></w:tcPr></w:tblStylePr></w:style>
"""


def co_chu_ma(dong_dai_nhat):
    """Cỡ chữ (nửa điểm) để dòng mã dài nhất của các hình vừa khung (~430 pt, Consolas ~0.62 em)."""
    pt = min(10.0, 430 / (0.62 * max(dong_dai_nhat, 1)))
    return int(pt * 2)


def tao_khuon(khuon, dich, than):
    with zipfile.ZipFile(khuon) as zin, zipfile.ZipFile(dich, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            data = zin.read(item.filename)
            if item.filename == "word/styles.xml":
                s = data.decode("utf8")
                # Normal của docx tạo bằng WPS khai báo zh-CN; LibreOffice khi đó ngắt dòng giữa từ theo luật CJK
                s = s.replace('<w:lang w:val="zh-CN"', '<w:lang w:val="vi-VN"')
                s = s.replace("</w:styles>", style_them(s, co_chu_ma(than.dong_ma_dai_nhat)) + "</w:styles>")
                data = s.encode("utf8")
            zout.writestr(item, data)


def doc_tom_tat(md):
    """Các đoạn của mục "# TÓM TẮT" (đặt ngay trước "# CHƯƠNG 1") trong file md; None nếu không có mục này."""
    m = re.search(r"^# TÓM TẮT[ \t]*\n(.*?)^# CHƯƠNG 1", md, re.M | re.S)
    if not m:
        return None
    doan = [re.sub(r"\s*\n\s*", " ", d.strip()) for d in re.split(r"\n\s*\n", m.group(1))]
    return [d for d in doan if d and d != "---"]


def doan_tom_tat(chu):
    """Một đoạn TÓM TẮT, cùng định dạng với đoạn hướng dẫn của mẫu (canh đều, giãn dòng 1,3); **...** in đậm."""
    runs = []
    for i, phan in enumerate(chu.split("**")):
        if phan:
            dam = "<w:rPr><w:b/><w:bCs/></w:rPr>" if i % 2 else ""
            runs.append(f'<w:r>{dam}<w:t xml:space="preserve">{escape(phan)}</w:t></w:r>')
    return ('<w:p><w:pPr><w:spacing w:after="120" w:line="312" w:lineRule="auto"/><w:jc w:val="both"/></w:pPr>'
            + "".join(runs) + "</w:p>")


def dau_doan(s, pos):
    """Vị trí thẻ mở <w:p ...> hoặc <w:p> của đoạn chứa pos."""
    return max(s.rfind("<w:p ", 0, pos), s.rfind("<w:p>", 0, pos))


def chu_cua(xml):
    return "".join(re.findall(r"<w:t[^>]*>([^<]*)</w:t>", xml))


class PhanDau:
    """Phần đầu lấy từ docx khuôn: bìa, cam đoan, tóm tắt, mục lục (dựng lại), danh mục."""

    def __init__(self, khuon_xml, styles_xml, bo_viet_tat, thang_bia, tom_tat=None):
        body = khuon_xml[khuon_xml.index("<w:body>") + len("<w:body>"):]
        h1 = id_style(styles_xml, "heading 1")
        self.h1 = h1
        self.toc1 = id_style(styles_xml, "toc 1")
        self.toc2 = id_style(styles_xml, "toc 2")
        self.hyperlink = id_style(styles_xml, "Hyperlink")
        sect = re.findall(r"<w:sectPr>.*?</w:sectPr>", khuon_xml, re.S)[-1]
        rong = int(re.search(r'<w:pgSz w:w="(\d+)"', sect).group(1))
        le_trai = int(re.search(r'w:left="(\d+)"', sect).group(1))
        le_phai = int(re.search(r'w:right="(\d+)"', sect).group(1))
        self.tab = rong - le_trai - le_phai - 10

        lenh_toc = body.index('TOC \\h \\o "1-3"')
        self.dau_toc = body.rfind("<w:sdtContent>", 0, lenh_toc) + len("<w:sdtContent>")
        self.cuoi_toc = body.index("</w:sdtContent>", lenh_toc)
        # phần đầu kết thúc trước mục "Sửa đổi theo nhận xét" (nếu có) hoặc trước tiêu đề Chương 1
        sua = body.find(">SỬA ĐỔI THEO NHẬN XÉT", self.cuoi_toc)
        ket_thuc = dau_doan(body, sua if sua >= 0 else body.index(">CHƯƠNG 1.", self.cuoi_toc))
        duoi = body[self.cuoi_toc:ket_thuc]
        # Khuôn là báo cáo tổng do chính script này dựng: pandoc đặt bookmarkStart của Chương 1 (h_c1)
        # giữa đoạn ngắt trang và tiêu đề. Bỏ các bookmarkStart ở cuối, nếu không thì đoạn ngắt trang
        # dưới đây không bị bỏ (thừa một trang trắng) và tên h_c1 bị trùng với bookmark của phần thân.
        duoi = re.sub(r'(?:\s*<w:bookmarkStart [^>]*/>)+\s*$', "", duoi)
        # bỏ đoạn chỉ có ngắt trang ở cuối (phần thân tự thêm ngắt trang trước Chương 1)
        duoi = re.sub(r'<w:p[ >](?:(?!</w:p>|<w:t[ >]).)*<w:br w:type="page"/>(?:(?!</w:p>|<w:t[ >]).)*</w:p>\s*$',
                      "", duoi, flags=re.S)
        for viet_tat in bo_viet_tat:
            dong = [r for r in re.findall(r"<w:tr[ >].*?</w:tr>", duoi, re.S) if f">{viet_tat}<" in r]
            if len(dong) == 1:
                duoi = duoi.replace(dong[0], "")
            else:
                print(f"  không thấy đúng một dòng '{viet_tat}' trong danh mục từ viết tắt, giữ nguyên")
        self.truoc_toc = self._doi_thang_bia(body[:self.dau_toc], thang_bia)
        if tom_tat:
            self.truoc_toc = self._thay_tom_tat(self.truoc_toc, h1, tom_tat)
        self.sau_toc = duoi
        # vùng của danh mục hình, bảng: từ sau tiêu đề của nó tới tiêu đề cấp 1 kế tiếp (Danh mục từ viết tắt)
        self.danh_muc_dau, self.danh_muc_cuoi = self._tach_danh_muc(duoi, h1)
        # các tiêu đề cấp 1 của phần đầu (Lời cam đoan, Tóm tắt, ...) kèm tên bookmark để mục lục trỏ tới
        self.tieu_de = []
        for p in re.findall(r"<w:p[ >](?:(?!</w:p>).)*</w:p>", self.truoc_toc + self.sau_toc, re.S):
            if f'<w:pStyle w:val="{h1}"/>' in p:
                bm = re.search(r'<w:bookmarkStart [^>]*w:name="([^"]+)"', p)
                if bm:
                    self.tieu_de.append((1, chu_cua(p), bm.group(1)))

    @staticmethod
    def _doi_thang_bia(xml, thang_bia):
        """Đổi "Hà Nội, tháng 11 năm 2026" trên bìa; dòng ngày của lời cam đoan ghi "…" nên không bị đổi."""
        thang, nam = thang_bia
        moi, so_cho = re.subn(r"Hà Nội, tháng \d{1,2} năm \d{4}", f"Hà Nội, tháng {thang} năm {nam}", xml)
        if so_cho != 1:
            print(f"  thấy {so_cho} dòng 'Hà Nội, tháng … năm …' có số trên bìa (cần đúng 1), giữ nguyên")
            return xml
        print(f"Bìa: Hà Nội, tháng {thang} năm {nam}")
        return moi

    @staticmethod
    def _tach_danh_muc(xml, h1):
        """Trả (phần tới hết tiêu đề danh mục hình, bảng; phần từ tiêu đề cấp 1 kế tiếp); (None, None) nếu không thấy."""
        doan = list(re.finditer(r"<w:p[ >](?:(?!</w:p>).)*</w:p>", xml, re.S))
        la_h1 = [re.search(f'<w:pStyle w:val="{h1}"\\s*/>', m.group(0)) is not None for m in doan]
        vt = [i for i, m in enumerate(doan) if la_h1[i] and chu_cua(m.group(0)).strip() == "DANH MỤC HÌNH VẼ VÀ BẢNG BIỂU"]
        sau = [m for i, m in enumerate(doan) if vt and i > vt[0] and la_h1[i]]
        if len(vt) != 1 or not sau:
            print("  không thấy tiêu đề DANH MỤC HÌNH VẼ VÀ BẢNG BIỂU và tiêu đề kế tiếp; giữ nguyên phần danh mục")
            return None, None
        return xml[:doan[vt[0]].end()], xml[sau[0].start():]

    @staticmethod
    def _thay_tom_tat(xml, h1, tom_tat):
        """Thay các đoạn giữa tiêu đề TÓM TẮT và tiêu đề cấp 1 kế tiếp (MỤC LỤC) bằng chữ lấy từ file md."""
        doan = list(re.finditer(r"<w:p[ >](?:(?!</w:p>).)*</w:p>", xml, re.S))
        la_h1 = [f'<w:pStyle w:val="{h1}"/>' in m.group(0) for m in doan]
        vt = [i for i, m in enumerate(doan) if la_h1[i] and chu_cua(m.group(0)).strip() == "TÓM TẮT"]
        if len(vt) != 1:
            sys.exit("Không thấy đúng một tiêu đề TÓM TẮT ở phần đầu của docx khuôn.")
        sau = [m for i, m in enumerate(doan) if i > vt[0] and la_h1[i]]
        if not sau:
            sys.exit("Không thấy tiêu đề cấp 1 nào sau TÓM TẮT ở phần đầu của docx khuôn.")
        return xml[:doan[vt[0]].end()] + "".join(doan_tom_tat(d) for d in tom_tat) + xml[sau[0].start():]

    def truong_toc(self, lenh, cac_dong, so_trang):
        """Một field TOC của Word, phần kết quả điền sẵn: mỗi dòng là link tới bookmark, tab chấm, số trang.
        Word dựng lại phần kết quả theo lệnh `lenh` khi cập nhật field (file bật updateFields)."""
        doan = []
        for i, (cap, chu, neo) in enumerate(cac_dong):
            style = self.toc1 if cap == 1 else self.toc2
            mo = (f'<w:fldChar w:fldCharType="begin" w:dirty="true"/><w:instrText xml:space="preserve">{lenh}'
                  '</w:instrText><w:fldChar w:fldCharType="separate"/>') if i == 0 else ""
            doan.append(
                f'<w:p><w:pPr><w:pStyle w:val="{style}"/><w:tabs><w:tab w:val="right" w:leader="dot" w:pos="{self.tab}"/>'
                f'</w:tabs></w:pPr><w:r>{mo}<w:fldChar w:fldCharType="begin"/><w:instrText xml:space="preserve"> HYPERLINK \\l "{neo}" '
                f'</w:instrText><w:fldChar w:fldCharType="separate"/></w:r><w:r><w:rPr><w:rStyle w:val="{self.hyperlink}"/></w:rPr>'
                f'<w:t xml:space="preserve">{escape(chu)}</w:t></w:r><w:r><w:tab/><w:fldChar w:fldCharType="begin"/><w:instrText xml:space="preserve"> PAGEREF '
                f'{neo} \\h </w:instrText><w:fldChar w:fldCharType="separate"/><w:t>{so_trang.get(chu, "")}</w:t>'
                f'<w:fldChar w:fldCharType="end"/><w:fldChar w:fldCharType="end"/></w:r></w:p>')
        doan.append('<w:p><w:r><w:fldChar w:fldCharType="end"/></w:r></w:p>')
        return "".join(doan)

    def muc_luc(self, tieu_de_than, so_trang):
        return self.truong_toc('TOC \\h \\o "1-3"', self.tieu_de + tieu_de_than, so_trang)

    def danh_muc(self, chu_thich, so_trang):
        """Danh sách hình rồi danh sách bảng; mỗi danh sách lấy theo style chú thích (\\t), nên Word xếp vào style toc 1."""
        doan = []
        for loai, nhan, ten_style in [("hinh", "Hình vẽ", "Chu thich hinh"), ("bang", "Bảng biểu", "Chu thich bang")]:
            cac_dong = [(1, chu, neo) for l, chu, neo in chu_thich if l == loai]
            if not cac_dong:
                continue
            doan.append('<w:p><w:pPr><w:keepNext/><w:spacing w:before="120" w:after="60"/></w:pPr>'
                        f'<w:r><w:rPr><w:b/><w:bCs/></w:rPr><w:t>{nhan}</w:t></w:r></w:p>')
            doan.append(self.truong_toc(f'TOC \\h \\z \\t "{ten_style},1"', cac_dong, so_trang))
        return "".join(doan)

    def xml(self, than, so_trang):
        if self.danh_muc_dau is None:
            sau_toc = self.sau_toc
        else:
            sau_toc = self.danh_muc_dau + self.danh_muc(than.chu_thich, so_trang) + self.danh_muc_cuoi
        fm = self.truoc_toc + self.muc_luc(than.tieu_de, so_trang) + sau_toc
        fm = re.sub(r'\s+w14:[A-Za-z]+="[^"]*"', "", fm)  # document.xml của pandoc không khai báo namespace w14
        if re.search(r"<(?!w:)[a-zA-Z0-9]+:", fm):
            sys.exit("Phần đầu của docx khuôn có phần tử ngoài namespace w:, script chưa xử lý được.")
        # đổi id bookmark của phần đầu để không trùng với bookmark pandoc sinh
        return re.sub(r'(<w:bookmark(?:Start|End) [^>]*w:id=")(\d+)"', lambda m: f'{m.group(1)}{90000 + int(m.group(2))}"', fm)


def dat_neo_chu_thich(doc, chu_thich):
    """Đặt bookmark (tên lấy từ file md) quanh từng đoạn chú thích để danh mục hình, bảng trỏ tới.
    Đoạn chú thích thứ k có style ChuthichHinh ứng với chú thích "Hình" thứ k trong file md (bảng cũng vậy)."""
    con_lai = {loai: [neo for l, _, neo in chu_thich if l == loai] for loai in ("hinh", "bang")}
    so_id = [80000]  # id riêng, không trùng bookmark của pandoc (số nhỏ) và của phần đầu (từ 90000)

    def dat(m):
        loai = "hinh" if m.group(2) == "Hinh" else "bang"
        if not con_lai[loai]:
            sys.exit(f"Trong docx có nhiều đoạn chú thích {loai} hơn trong file md.")
        neo, so_id[0] = con_lai[loai].pop(0), so_id[0] + 1
        return (f'{m.group(1)}<w:bookmarkStart w:id="{so_id[0]}" w:name="{neo}"/>{m.group(3)}'
                f'<w:bookmarkEnd w:id="{so_id[0]}"/></w:p>')
    doc = re.sub(r'(<w:p><w:pPr><w:pStyle w:val="Chuthich(Hinh|Bang)"\s*/>.*?</w:pPr>)(.*?)</w:p>', dat, doc, flags=re.S)
    if any(con_lai.values()):
        sys.exit(f"Không thấy đoạn chú thích trong docx cho: {con_lai}")
    return doc


def hau_xu_ly(docx_pandoc, docx_ra, khuon_xml, phan_dau, than, so_trang):
    sect_khuon = re.findall(r"<w:sectPr>.*?</w:sectPr>", khuon_xml, re.S)[-1]
    with zipfile.ZipFile(docx_pandoc) as zin:
        files = {n: zin.read(n) for n in zin.namelist() if not n.endswith("/")}
    doc = dat_neo_chu_thich(files["word/document.xml"].decode("utf8"), than.chu_thich)

    def sua_bang(m):  # chữ trong ô dùng style Bang; thêm khoảng trống sau bảng như bản cũ
        t = re.sub(r'<w:pStyle w:val="(Compact|BodyText|FirstParagraph)" ?/>', '<w:pStyle w:val="Bang"/>', m.group(0))
        return t + '<w:p><w:pPr><w:spacing w:after="60"/></w:pPr></w:p>'
    doc = re.sub(r"<w:tbl>.*?</w:tbl>", sua_bang, doc, flags=re.S)

    # giữ section cuối của docx khuôn (chân trang có số trang, đánh số từ 1)
    rels = files["word/_rels/document.xml.rels"].decode("utf8")
    chan = (re.search(r'Id="([^"]+)"[^>]*relationships/footer"', rels)
            or re.search(r'relationships/footer"[^>]*Id="([^"]+)"', rels))
    if chan:
        sect = re.sub(r'r:id="[^"]+"', f'r:id="{chan.group(1)}"', sect_khuon)
    else:
        print("  pandoc không giữ chân trang của docx khuôn; bản nháp sẽ không có số trang")
        sect = re.sub(r"<w:(header|footer)Reference [^>]*/>", "", sect_khuon)
    doc = re.sub(r"<w:sectPr[ >].*?</w:sectPr>\s*</w:body>", sect + "</w:body>", doc, flags=re.S)
    i = doc.index("<w:body>") + len("<w:body>")
    doc = doc[:i] + phan_dau.xml(than, so_trang) + doc[i:]
    files["word/document.xml"] = doc.encode("utf8")

    # Word hỏi cập nhật field khi mở file, để số trang mục lục theo đúng cách Word dàn trang.
    # updateFields phải đứng trước các phần tử dưới đây theo thứ tự của lược đồ settings.
    st = files["word/settings.xml"].decode("utf8")
    if "updateFields" not in st:
        sau = ["w:hdrShapeDefaults", "w:footnotePr", "w:endnotePr", "w:compat", "w:docVars", "w:rsids", "m:mathPr",
               "w:attachedSchema", "w:themeFontLang", "w:clrSchemeMapping", "w:doNotIncludeSubdocsInStats",
               "w:doNotAutoCompressPictures", "w:forceUpgrade", "w:captions", "w:readModeInkLockDown",
               "w:smartTagType", "sl:schemaLibrary", "w:shapeDefaults", "w:doNotEmbedSmartTags",
               "w:decimalSymbol", "w:listSeparator"]
        vi_tri = [p for p in (st.find("<" + t) for t in sau) if p >= 0]
        o = min(vi_tri) if vi_tri else st.index("</w:settings>")
        st = st[:o] + '<w:updateFields w:val="true"/>' + st[o:]
    files["word/settings.xml"] = st.encode("utf8")

    # thứ tự phần tử trong style theo lược đồ: uiPriority đứng trước semiHidden / unhideWhenUsed / qFormat
    def sua_style(m):
        khoi = m.group(0)
        up = re.search(r"<w:uiPriority [^>]*/>", khoi)
        if not up:
            return khoi
        con_lai = khoi.replace(up.group(0), "", 1)
        sau = re.search(r"<w:(semiHidden|unhideWhenUsed|qFormat|locked|personal|rsid|pPr|rPr|tblPr|trPr|tcPr|tblStylePr)\b",
                        con_lai)
        return con_lai[:sau.start()] + up.group(0) + con_lai[sau.start():] if sau else khoi
    sty = files["word/styles.xml"].decode("utf8")
    files["word/styles.xml"] = re.sub(r"<w:style [^>]*>.*?</w:style>", sua_style, sty, flags=re.S).encode("utf8")

    ct = files["[Content_Types].xml"].decode("utf8")
    for duoi, kieu in [("png", "image/png"), ("jpeg", "image/jpeg"), ("jpg", "image/jpeg")]:
        if f'Extension="{duoi}"' not in ct:
            ct = ct.replace('<Default Extension="xml"', f'<Default Extension="{duoi}" ContentType="{kieu}"/><Default Extension="xml"', 1)
    files["[Content_Types].xml"] = ct.encode("utf8")

    with zipfile.ZipFile(docx_ra, "w", zipfile.ZIP_DEFLATED) as zout:
        for n, data in files.items():
            zout.writestr(n, data)


# ---------------------------------------------------------------- đo số trang

def tim_soffice():
    for ung_vien in [shutil.which("soffice"), shutil.which("soffice.exe"),
                     "C:/Program Files/LibreOffice/program/soffice.exe", "/Applications/LibreOffice.app/Contents/MacOS/soffice"]:
        if ung_vien and Path(ung_vien).exists():
            return ung_vien
    return None


def do_so_trang(docx, thu_muc, soffice, tieu_de, chu_thich, tieu_de_dau_than):
    """In ra PDF bằng LibreOffice, trả về {tiêu đề hoặc chú thích: số trang hiển thị} và tổng số trang của PDF."""
    subprocess.run([soffice, "--headless", "--convert-to", "pdf", "--outdir", str(thu_muc), str(docx)],
                   check=True, capture_output=True)
    pdf = Path(thu_muc) / (Path(docx).stem + ".pdf")
    chu = subprocess.run(["pdftotext", "-enc", "UTF-8", "-layout", str(pdf), "-"],
                         capture_output=True, check=True).stdout.decode("utf8")
    trang = chu.split("\f")
    if trang and not trang[-1].strip():
        trang = trang[:-1]
    tim_thay, bat_dau = {}, 0
    for t in tieu_de:
        for p in range(bat_dau, len(trang)):
            if any(dong.strip() == t for dong in trang[p].split("\n")):
                tim_thay[t] = str(p)  # trang bìa (chỉ số 0) không đánh số, nên số hiển thị = chỉ số tính từ 0
                bat_dau = p
                break
    # Chú thích dài có thể xuống dòng, nên tìm dòng bắt đầu bằng "Bảng 3.1:" thay vì cả câu. Tìm từ trang của
    # tiêu đề đầu tiên của phần thân, để không lấy nhầm chính dòng đó trong danh mục hình, bảng ở phần đầu.
    bat_dau = int(tim_thay.get(tieu_de_dau_than, 0))
    for t in chu_thich:
        tien_to = t.split(":")[0] + ":"
        for p in range(bat_dau, len(trang)):
            if any(dong.strip().startswith(tien_to) for dong in trang[p].split("\n")):
                tim_thay[t] = str(p)
                bat_dau = p
                break
    return tim_thay, len(trang)


# ---------------------------------------------------------------- chạy

def dung(nguon, khuon, ra, bo_viet_tat, thang_bia):
    md = nguon.read_text(encoding="utf8")
    than = ThanBai(md)
    print(f"Chú thích: {sum(l == 'hinh' for l, _, _ in than.chu_thich)} hình, "
          f"{sum(l == 'bang' for l, _, _ in than.chu_thich)} bảng.")
    with zipfile.ZipFile(khuon) as z:
        khuon_xml = z.read("word/document.xml").decode("utf8")
        styles_xml = z.read("word/styles.xml").decode("utf8")
    tom_tat = doc_tom_tat(md)
    if tom_tat:
        print(f"TÓM TẮT lấy từ file nguồn ({len(tom_tat)} đoạn).")
    phan_dau = PhanDau(khuon_xml, styles_xml, bo_viet_tat, thang_bia, tom_tat)
    soffice = tim_soffice() if shutil.which("pdftotext") else None

    with tempfile.TemporaryDirectory() as tmp:
        tmp = Path(tmp)
        (tmp / "than.md").write_text(than.markdown, encoding="utf8")
        tao_khuon(khuon, tmp / "khuon.docx", than)
        subprocess.run(["pandoc", str(tmp / "than.md"), "-f", "markdown", "--columns=30", "-M", "lang=vi-VN",
                        f"--resource-path={nguon.parent}", f"--reference-doc={tmp / 'khuon.docx'}",
                        "-o", str(tmp / "pandoc.docx")], check=True)
        tat_ca_tieu_de = [t[1] for t in phan_dau.tieu_de + than.tieu_de]
        tat_ca_chu_thich = [c[1] for c in than.chu_thich]
        ban_nhap = tmp / "ban_nhap.docx"
        if not soffice:
            print("Không có LibreOffice hoặc pdftotext: mục lục và danh mục để trống số trang, Word điền khi mở file.")
            hau_xu_ly(tmp / "pandoc.docx", ban_nhap, khuon_xml, phan_dau, than, {})
            tong = None
        else:
            # lượt đầu dùng số giả "0" để dòng mục lục khác dòng tiêu đề khi tìm trong PDF; lặp tới khi ổn định
            so_trang = {t: "0" for t in tat_ca_tieu_de + tat_ca_chu_thich}
            for _ in range(3):
                hau_xu_ly(tmp / "pandoc.docx", ban_nhap, khuon_xml, phan_dau, than, so_trang)
                moi, tong = do_so_trang(ban_nhap, tmp, soffice, tat_ca_tieu_de, tat_ca_chu_thich, than.tieu_de[0][1])
                thieu = [t for t in tat_ca_tieu_de + tat_ca_chu_thich if t not in moi]
                if thieu:
                    print("  không tìm thấy trong PDF:", ", ".join(thieu))
                if moi == so_trang:
                    break
                so_trang = moi
            else:
                hau_xu_ly(tmp / "pandoc.docx", ban_nhap, khuon_xml, phan_dau, than, so_trang)
        try:
            shutil.copyfile(ban_nhap, ra)
        except PermissionError:
            sys.exit(f"Không ghi được {ra}: file đang mở trong Word / WPS. Đóng file rồi chạy lại, hoặc dùng --ra.")

    print(f"Đã ghi {ra}")
    if tong:
        print(f"{tong} trang khi in bằng LibreOffice (kể cả trang bìa); Word / WPS có thể lệch vài trang.")
        chuong = [t[1] for t in than.tieu_de if t[0] == 1]
        print("Trang bắt đầu:", ", ".join(f"{c.split('.')[0]} → {so_trang.get(c, '?')}" for c in chuong))


def main():
    ap = argparse.ArgumentParser(description="Dựng bản docx nháp của báo cáo tổng từ file nội dung markdown.")
    ap.add_argument("--nguon", type=Path, default=MAC_DINH_NGUON, help="file markdown nội dung báo cáo")
    ap.add_argument("--khuon", type=Path, default=MAC_DINH_KHUON,
                    help="docx báo cáo tổng bản trước, lấy kiểu chữ, trang bìa và phần đầu")
    ap.add_argument("--ra", type=Path, help=f"docx đầu ra (mặc định: '{TEN_RA_MAC_DINH}' cạnh file nguồn)")
    ap.add_argument("--bo-viet-tat", nargs="*", default=["CORS"],
                    help="từ viết tắt cần bỏ khỏi danh mục của docx khuôn")
    hom_nay = date.today()
    ap.add_argument("--thang-bia", default=f"{hom_nay.month}/{hom_nay.year}",
                    help="tháng ghi trên bìa, dạng m/yyyy (mặc định: tháng hiện tại)")
    a = ap.parse_args()
    m = re.fullmatch(r"(\d{1,2})/(\d{4})", a.thang_bia)
    if not m or not 1 <= int(m.group(1)) <= 12:
        sys.exit(f"--thang-bia phải có dạng m/yyyy, ví dụ 12/2026 (nhận: {a.thang_bia})")
    thang_bia = (int(m.group(1)), m.group(2))
    nguon, khuon = a.nguon.resolve(), a.khuon.resolve()
    ra = (a.ra or nguon.parent / TEN_RA_MAC_DINH).resolve()
    for p in (nguon, khuon):
        if not p.exists():
            sys.exit(f"Không thấy {p}")
    if not shutil.which("pandoc"):
        sys.exit("Cần cài pandoc 3.x.")
    dung(nguon, khuon, ra, a.bo_viet_tat, thang_bia)


if __name__ == "__main__":
    main()
