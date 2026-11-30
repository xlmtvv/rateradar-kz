import json, re
from pathlib import Path
from xml.sax.saxutils import escape
from reportlab.pdfgen import canvas
from reportlab.lib.colors import HexColor
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import Paragraph, Table, TableStyle
from reportlab.lib.styles import ParagraphStyle

ROOT=Path('/Users/alishermutaliyev/Projects/kbtu_android')
BASE=ROOT/'.codex/l2'
OUT=ROOT/'output/presentations/L2_Preparation_Guide.pdf'
speech=json.loads((BASE/'revision/speech.json').read_text())
notes=json.loads((BASE/'notes.json').read_text())
pdfmetrics.registerFont(TTFont('Arial','/System/Library/Fonts/Supplemental/Arial.ttf'))
pdfmetrics.registerFont(TTFont('Arial-Bold','/System/Library/Fonts/Supplemental/Arial Bold.ttf'))
pdfmetrics.registerFont(TTFont('Mono','/System/Library/Fonts/Supplemental/Andale Mono.ttf'))
pdfmetrics.registerFontFamily('Arial',normal='Arial',bold='Arial-Bold')
C={k:HexColor(v) for k,v in {'ink':'#10231D','green':'#087C49','muted':'#587066','light':'#E8F0E9','paper':'#FFFFFF','line':'#D2DFD6'}.items()}
ST={
 'body':ParagraphStyle('body',fontName='Arial',fontSize=11.4,leading=16.3,textColor=C['ink']),
 'small':ParagraphStyle('small',fontName='Arial',fontSize=9.6,leading=13.1,textColor=C['muted']),
 'h':ParagraphStyle('h',fontName='Arial-Bold',fontSize=15.2,leading=19.5,textColor=C['green']),
 'speech':ParagraphStyle('speech',fontName='Arial',fontSize=11.7,leading=16.4,textColor=C['ink']),
 'script_title':ParagraphStyle('script_title',fontName='Arial-Bold',fontSize=12.8,leading=16,textColor=C['green']),
 'qa_title':ParagraphStyle('qa_title',fontName='Arial-Bold',fontSize=11.5,leading=14.5,textColor=C['green']),
 'qa_en':ParagraphStyle('qa_en',fontName='Arial',fontSize=10.7,leading=14.1,textColor=C['ink']),
 'cell':ParagraphStyle('cell',fontName='Arial',fontSize=10.7,leading=14.7,textColor=C['ink']),
 'mono':ParagraphStyle('mono',fontName='Mono',fontSize=10,leading=14.2,textColor=C['green'])
}
c=canvas.Canvas(str(OUT),pagesize=(595.28,841.89))
c.setTitle('L2: объяснение темы, текст выступления и вопросы')
c.setAuthor('')
page=0; y=0
def par(text,style='body',gap=10,x=42,w=511):
 global y
 p=Paragraph(text,ST[style]);_,h=p.wrap(w,900);p.drawOn(c,x,y-h);y-=h+gap
 return h
def heading(text):par(text,'h',7)
def start(title,section,subtitle=None):
 global y,page
 if page:end()
 page+=1
 c.bookmarkPage(f'page{page}')
 c.addOutlineEntry(title,f'page{page}',level=0,closed=False)
 c.setFillColor(C['green']);c.setFont('Arial-Bold',9.5);c.drawString(42,802,section.upper())
 c.setFillColor(C['ink']);c.setFont('Arial-Bold',25);c.drawString(42,766,title)
 y=742
 if subtitle:par(subtitle,'small',16)
def end():
 if y<63:raise ValueError(f'Overflow page {page}: content bottom {y:.1f}')
 c.setFillColor(C['muted']);c.setFont('Arial',9)
 c.drawString(42,30,'L2  /  Android Studio, Project & Lifecycle')
 c.drawRightString(553,30,str(page))
 c.showPage()
def table(rows,widths):
 global y
 data=[[Paragraph(t,ST['cell']) for t in row] for row in rows]
 t=Table(data,colWidths=widths,hAlign='LEFT')
 t.setStyle(TableStyle([('VALIGN',(0,0),(-1,-1),'TOP'),('BACKGROUND',(0,0),(-1,0),C['light']),('LINEBELOW',(0,0),(-1,-1),.4,C['line']),('LEFTPADDING',(0,0),(-1,-1),8),('RIGHTPADDING',(0,0),(-1,-1),8),('TOPPADDING',(0,0),(-1,-1),7),('BOTTOMPADDING',(0,0),(-1,-1),7)]))
 _,h=t.wrap(511,900);t.drawOn(c,42,y-h);y-=h+14
def sources(items):
 global y
 text='Источники: '+', '.join(f'<a href="{u}" color="#087C49">{escape(t)}</a>' for t,u in items)+'.'
 par(text,'small',4)

start('L2: разобраться и выступить','01 / Объяснение темы',
 'Сначала прочитай страницы 1-4. На страницах 5-9 лежит текст выступления. Возможные вопросы преподавателя: 10-11. Три вопроса группе: 12.')
heading('Что мы вообще делаем')
par('Мы пишем приложение на компьютере, собираем его и запускаем на Android-устройстве. L2 объясняет инструменты для этой работы, устройство проекта и поведение Activity. Чтобы выступить, важнее понимать эти связи, чем помнить каждую кнопку в Android Studio.')
heading('Четыре названия, которые легко перепутать')
par('<b>Android</b> - операционная система на устройстве. <b>Android Studio</b> - программа для разработки на компьютере. Она называется IDE: integrated development environment. В ней есть редактор, работа с проектом и инструменты запуска и отладки.')
par('<b>Kotlin</b> - язык, на котором мы пишем код. <b>Jetpack Compose</b> - инструменты для создания интерфейса через Kotlin-функции. Например, Text("Hello") описывает текст на экране. Studio, Kotlin и Compose выполняют разные задачи.')
heading('Как выглядит обычная работа')
par('Создаём проект через <b>New Project</b> и выбираем <b>Empty Activity</b> для Compose. Указываем имя, package name, папку и minimum SDK. После создания Studio читает настройки Gradle. Затем меняем код, выбираем устройство и нажимаем <b>Run</b>.')
par('<b>Preview</b> показывает интерфейс прямо в редакторе. <b>Эмулятор</b> запускает виртуальное Android-устройство. На нём можно открыть приложение, нажать Home и повернуть экран. Такие проверки выполняют на эмуляторе или настоящем телефоне.')
heading('Как увидеть, что выполняется внутри')
par('<b>Logcat</b> показывает сообщения приложения и системы. Вызов Log.d("MainActivity", "onCreate Called") добавляет сообщение уровня Debug. Первый текст - тег для поиска, второй - само сообщение. Фильтр tag:MainActivity помогает убрать лишние записи.')
sources([('Android Studio','https://developer.android.com/studio/intro'),('Compose','https://developer.android.com/develop/ui/compose/tutorial'),('первое приложение','https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app'),('Logcat','https://developer.android.com/studio/debug/logcat')])

start('Файлы проекта и три SDK','01 / Объяснение темы','Соответствует слайдам 3-5. В примерах используется Kotlin и Compose.')
par('Проект содержит код, ресурсы, тесты и настройки сборки. Он может состоять из нескольких модулей. В простом приложении основной модуль обычно называется <b>app</b>.')
table([
 ['<b>Где искать</b>','<b>Что там находится</b>'],
 ['AndroidManifest.xml','Сведения для Android: компоненты приложения и нужные разрешения. Например, здесь объявляют Activity.'],
 ['kotlin+java / MainActivity.kt','Исходный код. Расширение .kt означает Kotlin. Такой файл может лежать в папке java.'],
 ['res/','Ресурсы: строки, изображения, значки и другие файлы. В Compose сам интерфейс обычно описывают в Kotlin.'],
 ['build.gradle.kts','Параметры сборки и зависимости. Зависимость - библиотека, код которой использует приложение.']
],[157,354])
par('<b>Android view</b> удобно группирует файлы. <b>Project view</b> показывает настоящие папки на диске.','small')
heading('Зачем нужны Gradle и SDK')
par('<b>Gradle</b> выполняет задачи сборки. Вместе с Android Gradle Plugin он обрабатывает код и ресурсы и создаёт пакет приложения. <b>SDK</b> - набор Android API и инструментов. API - готовые возможности, к которым обращается наш код.')
table([
 ['<b>Настройка</b>','<b>На какой вопрос отвечает</b>'],
 ['minSdk = 24','Какой самый старый Android API level поддерживаем? Устройство с API ниже 24 не подходит.'],
 ['compileSdk = 36','API какого уровня доступны компилятору при сборке?'],
 ['targetSdk = 36','Для поведения какого уровня Android подготовлено приложение? Это не максимальная версия и не требование иметь API 36 на устройстве.']
],[157,354])
par('Большой compileSdk сам по себе не добавляет новые возможности старому телефону. Если вызываем новый API на старой версии, нужна проверка доступности или подходящая совместимая реализация. Числа здесь - API levels, а не названия выпусков Android.','small')
par('<b>Sync</b> обновляет настройки проекта в IDE. <b>Build</b> компилирует и собирает приложение. Успешный Sync ещё не доказывает, что весь код собирается.','body',9)
sources([('Project files','https://developer.android.com/studio/projects'),('Manifest','https://developer.android.com/guide/topics/manifest/manifest-intro'),('настройки сборки','https://developer.android.com/build')])

start('Activity и её жизненный цикл','01 / Объяснение темы','Соответствует слайдам 6, 8-10. Lifecycle означает «жизненный цикл».')
par('<b>Activity</b> - компонент Android, который размещает пользовательский интерфейс. Activity не равна всему приложению. В Compose одна Activity может показывать несколько экранов. <b>Экземпляр</b> - конкретный созданный объект Activity в памяти.')
heading('Как прочитать код на слайде 6')
par('<b>MainActivity : ComponentActivity()</b> означает, что наш класс наследует поведение ComponentActivity. <b>override fun onCreate(...)</b> задаёт нашу реализацию метода. Android вызывает его при создании экземпляра. Такой вызов системы называется <b>callback</b>: мы заранее описали, как на него реагировать.')
par('<b>super.onCreate(state)</b> запускает необходимую работу родительского класса. Затем наш код вызывает <b>setContent</b>, чтобы задать Compose-интерфейс. Внутри <b>Text</b> выводит строку. state: Bundle? - параметр для ранее сохранённого состояния. Знак ? означает, что значение может быть null.')
heading('Что означают названия callbacks')
table([
 ['<b>Метод</b>','<b>Смысл</b>'],
 ['onCreate()','Создали новый экземпляр. Здесь выполняют начальную настройку.'],
 ['onStart()','Activity становится видимой.'],
 ['onResume()','Activity активна и готова к взаимодействию.'],
 ['onPause()','Activity выходит из активного состояния, но ещё может быть видна.'],
 ['onStop()','Activity больше не видна пользователю.'],
 ['onRestart()','Возвращаемся к тому же экземпляру после onStop. Затем будет onStart.'],
 ['onDestroy()','Экземпляр уничтожается при обычном завершении или пересоздании. При завершении процесса этот вызов не гарантирован.']
],[157,354])
par('Для нового экземпляра запомни: <b>onCreate, onStart, onResume</b>. Это «создать, показать, взаимодействовать». onCreate вызывается один раз для данного экземпляра. После пересоздания появляется другой объект, и у него будет свой onCreate.')
sources([('Activity API','https://developer.android.com/reference/android/app/Activity'),('lifecycle','https://developer.android.com/guide/components/activities/activity-lifecycle'),('учебный разбор','https://developer.android.com/codelabs/basic-android-kotlin-compose-activity-lifecycle')])

start('Home, поворот и состояние','01 / Объяснение темы','Соответствует слайдам 10-13. Здесь удобнее думать о действиях пользователя.')
heading('1. Нажали Home и сразу вернулись')
par('Открытая Activity уходит с экрана: сначала <b>onPause</b>, затем <b>onStop</b>. Если тот же экземпляр остался в памяти, при возвращении выполняются <b>onRestart, onStart, onResume</b>. Новый onCreate не нужен: объект уже существует.')
par('Если система успела завершить фоновый процесс, старого объекта больше нет. Тогда возврат потребует создания нового экземпляра. Поэтому в ответе про Home всегда добавляй: <b>if the same Activity instance survives</b>.')
heading('2. Повернули устройство')
par('Поворот меняет конфигурацию. При стандартном поведении Android пересоздаёт Activity. У активного старого экземпляра обычно идут <b>onPause, onStop, onDestroy</b>, а у нового - <b>onCreate, onStart, onResume</b>. Слово «обычно» важно: приложение может отдельно обрабатывать некоторые изменения конфигурации.')
par('Обычное поле старого объекта не переезжает в новый само. Например, пользователь ввёл поиск и выбрал город. После поворота он ожидает увидеть те же значения. На слайде 12 поиск и фильтр RateRadar показывают, что именно мы называем <b>UI state</b>, состоянием интерфейса.')
heading('3. Система завершила процесс')
par('Чтобы освободить память, Android может завершить фоновый процесс приложения. При этом <b>onDestroy может не вызваться</b>. Нельзя откладывать всё сохранение до этого метода. И сам вызов onDestroy не означает, что пользователь закрыл приложение: он бывает и при пересоздании.')
heading('Как сохранить нужное')
par('Для небольшого UI-состояния в Compose есть <b>rememberSaveable</b>. Он использует механизм сохранённого состояния и помогает восстановиться после пересоздания, в том числе после системного завершения процесса при подходящих условиях. Это не постоянное хранилище и не обещание восстановить всё после любого закрытия. ViewModel помогает пережить смену конфигурации, но сам по себе не переживает смерть процесса. Долговременные данные сохраняют отдельно. Подробности относятся к L6 и L7.')
par('<b>Два частых промаха:</b> onPause не означает «уже невидима», и не любой диалог вызывает onPause. Обычный диалог внутри той же Activity может не менять её lifecycle. Также не стоит выполнять долгие операции в onPause.','small')
sources([('изменения состояния','https://developer.android.com/guide/components/activities/state-changes'),('конфигурация','https://developer.android.com/guide/topics/resources/runtime-changes'),('сохранение UI state','https://developer.android.com/topic/libraries/architecture/saving-states')])

# Five separate script pages. The script is also copied into the English PPTX notes.
groups=[[1,2,3],[4,5,6],[7,8,9],[10,11,12],[13,14,15,16]]
for group in groups:
 start(f'Что говорить: слайды {group[0]}-{group[-1]}','02 / Текст выступления на английском',
 'Говори своими словами, если так легче. Текст целиком содержит около 850 слов. С паузами и ответами группы ориентируйся примерно на 10 минут.')
 for number in group:
  item=speech[number-1]; n=notes[number-1]
  block_top=y
  thumb=135 if len(group)==3 else 110
  c.drawImage(str(BASE/'render'/f'final-{number:02d}.png'),42,y-thumb*9/16,width=thumb,height=thumb*9/16)
  c.setFillColor(C['muted']);c.setFont('Arial-Bold',10);c.drawString(42,y-thumb*9/16-17,f'SLIDE {number:02d}')
  right=197 if len(group)==3 else 172
  width=553-right
  par(escape(n['title']),'script_title',7,x=right,w=width)
  par(escape(item['speech']),'speech',8,x=right,w=width)
  par(escape(item['cue']),'small',0,x=right,w=width)
  y=min(y,block_top-thumb*9/16-22)-24

qa=[
 ('Is MainActivity the whole application?',
  'No. An Activity is one Android component that hosts a user interface. One Compose Activity can show several screens.',
  'Activity - часть приложения. Не каждый экран обязан быть отдельной Activity.'),
 ('Who calls onCreate? What does setContent do?',
  'Android calls onCreate when it creates an Activity instance. We call setContent inside it to define the Compose UI.',
  'onCreate вызывает система, а setContent уже вызываем мы в своём коде.'),
 ('Why can a Kotlin file be inside a java folder?',
  'Android projects allow Kotlin files in the java directory. The .kt extension tells us it is Kotlin code.',
  'Такой каталог допустим. Android view может показывать общую группу kotlin+java.'),
 ('What is the manifest used for?',
  'It declares important information about the app, including its components and the permissions it needs.',
  'Manifest содержит декларации. Логику поведения пишут в Kotlin.'),
 ('What is the difference between Sync and Build?',
  'Sync loads the Gradle configuration into Android Studio. A build compiles and packages the app. A successful sync does not guarantee a successful build.',
  'Sync обновил настройки IDE, но ошибка в коде всё ещё может сломать сборку.'),
 ('How are minSdk, compileSdk, and targetSdk different?',
  'Minimum SDK is the oldest supported API level. Compile SDK controls the APIs available to the compiler. Target SDK selects the Android behavior the app targets.',
  'Большой compileSdk не добавляет новый API старому телефону. targetSdk - не потолок версии.'),
 ('Why use an emulator if Preview already shows the UI?',
  'Preview helps us inspect the interface. An emulator runs Android and the app, so we can test lifecycle changes and device behavior.',
  'Home, возврат и поворот проверяем запущенным приложением на устройстве.'),
 ('Does onCreate run only once?',
  'Once for that Activity instance. If Android creates a new instance, it calls onCreate again, followed by onStart and onResume.',
  'Один раз для объекта, а не один раз навсегда для приложения.'),
 ('What is the difference between onPause and onStop?',
  'After onPause, the Activity can still be visible. After onStop, it is no longer visible.',
  'Пример: полупрозрачная Activity может оставить нижнюю видимой, а Home полностью скрывает её.'),
 ('What happens after Home and return?',
  'Leaving calls onPause and onStop. If the same instance survives, returning calls onRestart, onStart, and onResume.',
  'Если процесс завершили, нужен новый экземпляр и будет onCreate.'),
 ('Why can rotation call onCreate again?',
  'Rotation changes the device configuration. By default, Android destroys the old Activity and creates a new one.',
  'Поэтому состояние обычного поля старого объекта само не сохраняется.'),
 ('Is onDestroy guaranteed? How can UI state survive?',
  'No. Android can kill a background process without calling onDestroy. Small UI state can use rememberSaveable to help restore it after recreation.',
  'Не рассчитывай только на onDestroy. rememberSaveable не заменяет постоянное хранилище.'),
 ('Why do we call super.onCreate?',
  'It lets the parent Activity class perform its required setup before we add our own behavior.',
  'override меняет реализацию, а super вызывает реализацию родителя.'),
 ('What is Bundle? Why is there a question mark?',
  'A Bundle holds key-value data. Here it can contain saved instance state. The question mark means the parameter can be null.',
  'Если ранее сохранённого состояния нет, параметр может быть null. На слайде он назван state.')
]
for offset in (0,7):
 start('Если преподаватель спросит','03 / Возможные вопросы',
  f'Вопросы {offset+1}-{offset+7}. Английский ответ можно сказать почти дословно. Строка ниже объясняет его смысл.')
 for index,(q,a,ru) in enumerate(qa[offset:offset+7],offset+1):
  par(f'{index:02d}. '+escape(q),'qa_title',4)
  par(escape(a),'qa_en',4)
  par(escape(ru),'small',12)
 sources([('официальные материалы','https://developer.android.com/guide/components/activities/activity-lifecycle'),('Activity API','https://developer.android.com/reference/android/app/Activity'),('Build','https://developer.android.com/build')])

start('Три вопроса группе','04 / Вопросы после объяснения','Вопросы уже находятся на слайде 14. Слайд 15 содержит ответы. Не показывай его заранее.')
par('В объявлении просят подготовить 2-3 вопроса после объяснения лекции. Задавай их по одному и оставляй примерно 15-20 секунд на ответ. По правилам объявления баллы получает первый студент, ответивший правильно. Начисление баллов оставь преподавателю.')
heading('1. Which file declares app permissions?')
par('<b>Правильный ответ:</b> AndroidManifest.xml.')
par('<b>Что сказать:</b> “Correct. The manifest declares app permissions.”<br/><b>Если молчат:</b> “Think about the file that describes the app to Android.”','body',17)
heading('2. When returning after Home, which callbacks run?')
par('Добавь условие вслух: <b>“Assume the same Activity instance survives.”</b>')
par('<b>Правильный ответ, по порядку:</b> onRestart(), onStart(), onResume().')
par('<b>Что сказать:</b> “Correct. The same instance returns, so we do not need another onCreate.”<br/><b>Если отвечают onCreate:</b> “That would be needed for a new instance. Here, the old instance is still in memory.”','body',17)
heading('3. Which callback can leave the Activity visible?')
par('Дай два варианта: <b>“onPause or onStop?”</b>')
par('<b>Правильный ответ:</b> onPause().')
par('<b>Что сказать:</b> “Correct. A paused Activity may still be visible. A stopped Activity is no longer visible.”<br/><b>Если молчат:</b> “Think about another translucent Activity covering only part of it.”','body',17)
heading('Одна репетиция перед выступлением')
par('Открой только слайды и проговори текст с таймером. Если забываешь фразу, объясни мысль проще. Проверь, что без подсказки можешь назвать три метода запуска, последовательность возврата после Home и отличие onPause от onStop. Заранее произнеси вслух слова Activity, lifecycle, Gradle и callback.')
par('Лекция преподавателя не была предоставлена. Если она у тебя есть, сверь с ней термины и выбранные примеры. Эта памятка объясняет содержание подготовленных слайдов по официальной документации Android.','small',4)
end();c.save()
(BASE/'revision/qa.json').write_text(json.dumps(qa,ensure_ascii=False,indent=2))
print(json.dumps({'path':str(OUT),'pages':page,'speech_words':sum(len(s['speech'].split()) for s in speech)},ensure_ascii=False))
