import json
from pathlib import Path
from xml.sax.saxutils import escape
from reportlab.pdfgen import canvas
from reportlab.lib.colors import HexColor
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import Paragraph
from reportlab.lib.styles import ParagraphStyle

ROOT=Path('/Users/alishermutaliyev/Projects/kbtu_android')
TMP=ROOT/'.codex/l2'
notes=json.loads((TMP/'notes.json').read_text())
pdfmetrics.registerFont(TTFont('Arial','/System/Library/Fonts/Supplemental/Arial.ttf'))
pdfmetrics.registerFont(TTFont('Arial-Bold','/System/Library/Fonts/Supplemental/Arial Bold.ttf'))
pdfmetrics.registerFontFamily('Arial',normal='Arial',bold='Arial-Bold')
dest=ROOT/'output/presentations/L2_Speaker_Guide_RU.pdf'
c=canvas.Canvas(str(dest),pagesize=(595.28,841.89))
c.setTitle('L2: памятка для выступления')
c.setAuthor('')
ink=HexColor('#10231D'); green=HexColor('#087C49'); muted=HexColor('#587066')
styles={
 'body':ParagraphStyle('body',fontName='Arial',fontSize=10,leading=13,textColor=ink),
 'small':ParagraphStyle('small',fontName='Arial',fontSize=9,leading=12,textColor=muted),
 'title':ParagraphStyle('title',fontName='Arial-Bold',fontSize=12,leading=15,textColor=green),
 'en':ParagraphStyle('en',fontName='Arial',fontSize=9.2,leading=12,textColor=green)
}
def para(text,x,top,w,style='body'):
 p=Paragraph(text,styles[style]); _,h=p.wrap(w,800);p.drawOn(c,x,top-h);return top-h
for page in range(5):
 c.setFillColor(HexColor('#F6F8F4'));c.rect(0,0,595.28,841.89,fill=1,stroke=0)
 c.setFillColor(ink);c.setFont('Arial-Bold',22);c.drawString(35,798,'L2: памятка для выступления')
 c.setFillColor(muted);c.setFont('Arial',10);c.drawString(35,777,'16 слайдов  /  около 10 минут  /  слайды EN, объяснения RU')
 if page==0:
  para('Прочитай пояснения, затем один раз расскажи по слайдам с таймером. На экране оставляй презентацию. Заметки в PPTX можно открыть в режиме докладчика.',35,758,525,'small')
 else:
  para('Пояснения помогают понять материал. Английская фраза ниже даёт начало рассказа своими словами.',35,758,525,'small')
 for j,n in enumerate(notes[page*3:(page+1)*3]):
  top=709-j*210
  c.drawImage(str(TMP/'render'/f'slide-{n["n"]:02d}.png'),35,top-86,width=150,height=84.375)
  c.setFillColor(muted);c.setFont('Arial',9)
  timing=f'{n["time"]} сек.' if n['time'] else 'справочный слайд'
  c.drawString(35,top-101,f'Слайд {n["n"]:02d}  /  {timing}')
  bottom=para(escape(n['title']),203,top,357,'title')
  bottom=para(escape(n['note']),203,bottom-5,357,'body')
  if n['n']!=16:
   bottom=para('<b>EN:</b> '+escape(n['say']),203,bottom-5,357,'en')
  if bottom<top-200:
   raise ValueError(f'Notes overflow slide {n["n"]}: {top-bottom:.1f}pt')
 c.setFillColor(muted);c.setFont('Arial',9)
 c.drawString(35,28,'Вопросы группе: слайд 14. Ответы: слайд 15. Источники: слайд 16.')
 c.drawRightString(560,28,str(page+1))
 c.showPage()
c.save()
print(dest)
