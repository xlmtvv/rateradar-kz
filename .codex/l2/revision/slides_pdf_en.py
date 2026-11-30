from pathlib import Path
from reportlab.pdfgen import canvas
root=Path('/Users/alishermutaliyev/Projects/kbtu_android')
dest=root/'output/presentations/L2_Android_Studio_Project_Lifecycle_EN.pdf'
c=canvas.Canvas(str(dest),pagesize=(960,540))
c.setTitle('L2 - Android Studio, Project & Lifecycle')
c.setSubject('Lecture review with three classroom questions')
c.setAuthor('')
for i in range(1,17):
 c.drawImage(str(root/'.codex/l2/revision'/f'en-{i:02d}.png'),0,0,960,540)
 if i==16:
  urls=['https://developer.android.com/studio/intro','https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app','https://developer.android.com/build','https://developer.android.com/guide/components/activities/activity-lifecycle','https://developer.android.com/guide/components/activities/state-changes','https://developer.android.com/codelabs/basic-android-kotlin-compose-activity-lifecycle']
  for j,u in enumerate(urls):
   y=184+j*69+30
   c.linkURL(u,(48,540-(y+33)*.75,912,540-y*.75),relative=0,thickness=0)
 c.showPage()
c.save()
print(dest)
