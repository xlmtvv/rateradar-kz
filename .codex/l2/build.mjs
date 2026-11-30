import fs from 'node:fs/promises';
import path from 'node:path';
import { Presentation, PresentationFile } from '@oai/artifact-tool';
import { finalizePresentation } from '/Users/alishermutaliyev/.codex/plugins/cache/openai-primary-runtime/presentations/26.1015.12040/skills/presentations/container_tools/artifact_tool_utils.mjs';

const root='/Users/alishermutaliyev/Projects/kbtu_android';
const tmp=path.join(root,'.codex/l2');
const out=path.join(root,'output/presentations');
const skill='/Users/alishermutaliyev/.codex/plugins/cache/openai-primary-runtime/presentations/26.1015.12040/skills/presentations';
const C={ink:'#10231D',paper:'#F6F8F4',dark:'#0C1D18',green:'#3DDC84',forest:'#087C49',muted:'#587066',pale:'#B7CFC0',white:'#FFFFFF',blue:'#8DB8FF',orange:'#F4B474'};
const FONT='Arial', MONO='Menlo';
const p=Presentation.create({slideSize:{width:1280,height:720}});
const S={
 studio:'https://developer.android.com/studio/intro',
 first:'https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app',
 project:'https://developer.android.com/studio/projects',
 build:'https://developer.android.com/build',
 compose:'https://developer.android.com/develop/ui/compose/tutorial',
 run:'https://developer.android.com/studio/run',
 log:'https://developer.android.com/studio/debug/logcat',
 life:'https://developer.android.com/guide/components/activities/activity-lifecycle',
 lab:'https://developer.android.com/codelabs/basic-android-kotlin-compose-activity-lifecycle',
 changes:'https://developer.android.com/guide/components/activities/state-changes',
 config:'https://developer.android.com/guide/topics/resources/runtime-changes',
 state:'https://developer.android.com/topic/libraries/architecture/saving-states'
};
const notes=[];
function tx(s,text,x,y,w,h,size=28,color=C.ink,bold=false,font=FONT){
 const q=s.shapes.add({geometry:'textbox',position:{left:x,top:y,width:w,height:h},fill:'none',line:{fill:'none',width:0}});
 q.text=text;q.text.style={fontSize:size,typeface:font,color,bold,autoFit:'none',insets:0,verticalAlignment:'top',wrap:'square'};
 return q;
}
async function pic(s,file,x,y,w,h,alt,crop){
 const f=file.startsWith('/')?file:path.join(tmp,'assets',file);
 const b=await fs.readFile(f);
 s.images.add({blob:b,contentType:f.endsWith('.svg')?'image/svg+xml':'image/png',alt,fit:'contain',position:{left:x,top:y,width:w,height:h},...(crop?{crop}:{} )});
}
function slide(title,{dark=false,kicker='',time=0,note='',say='',sources=[]}={}){
 const s=p.slides.add();s.background.fill=dark?C.dark:C.paper;
 const n=p.slides.items.length;
 if(kicker) tx(s,kicker.toUpperCase(),64,40,1120,28,17,dark?C.green:C.forest,true);
 if(title) tx(s,title,64,86,1152,84,46,dark?C.white:C.ink,true);
 tx(s,'L2  /  Android Studio, Project & Lifecycle',64,673,1020,20,13,dark?C.pale:C.muted);
 tx(s,String(n).padStart(2,'0'),1166,670,50,25,17,dark?C.pale:C.muted,false);
 const entry={n,title:title||'Android Studio, Project & Lifecycle',time,note,say,sources};notes.push(entry);
 s.speakerNotes.text=`СЛАЙД ${n}. ${entry.title}\nВремя: ${time} сек.\n\n${note}\n\nФраза на английском:\n${say}\n\nИсточники:\n${sources.join('\n')}`;
 return s;
}
function item(s,n,heading,body,x,y,w,{dark=false,size=30}={}){
 tx(s,n,x,y,55,46,32,dark?C.green:C.forest,true);
 tx(s,heading,x+70,y,w-70,46,size,dark?C.white:C.ink,true);
 if(body) tx(s,body,x+70,y+51,w-70,84,25,dark?C.pale:C.muted);
}

// 01
{
 const s=slide('',{dark:true,time:15,note:'Сегодня объясняю L2: среду Android Studio, файлы проекта и жизненный цикл Activity. Обещание группе: к концу будет понятно, что происходит с приложением при запуске, Home и повороте. В конце будут три вопроса.',say:'Today I will explain Android Studio, the project structure, and the Activity lifecycle.',sources:[S.studio,S.life,'Android Studio icon: installed application, Contents/Resources/studio.icns']});
 tx(s,'ANDROID DEVELOPMENT  /  LECTURE 02',64,62,1100,30,19,C.green,true);
 tx(s,'Android Studio',64,174,760,100,76,C.white,true);
 tx(s,'Project &\nLifecycle',64,281,760,198,76,C.white,true);
 tx(s,'What happens when an Android app runs?',68,543,900,60,29,C.pale);
 await pic(s,'studio-installed.png',872,204,330,330,'Original Android Studio application icon');
}
// 02
{
 const s=slide('Your workspace in Android Studio',{kicker:'01  /  The tools',time:35,note:'IDE означает integrated development environment, то есть среда разработки. На реальном скриншоте слева список файлов, в центре редактор Kotlin, справа Preview интерфейса. Preview помогает смотреть UI, а полноценное поведение проверяют запуском на устройстве или эмуляторе. Не нужно читать мелкий код на картинке: показывай три зоны.',say:'Android Studio is the official IDE for Android. The project is on the left, the code is in the center, and the UI preview is on the right.',sources:[S.studio,S.first,'Image: https://developer.android.com/static/codelabs/basic-android-kotlin-compose-first-app/img/c24906abb54b261a.png']});
 await pic(s,'create-c24906abb54b261a.png',52,181,826,450,'Official Android Studio screenshot, project editor and preview');
 item(s,'1','Project','Find your files',920,223,310);
 item(s,'2','Editor','Write Kotlin code',920,358,310);
 item(s,'3','Preview','See the interface',920,493,310);
}
// 03
{
 const s=slide('Creating a Compose project',{kicker:'01  /  The tools',time:30,note:'В окне New Project выбираем Empty Activity, если делаем Compose. Затем задаём имя, package name, папку и minimum SDK. Package name обычно выглядит как com.example.myapp. Minimum SDK означает самую старую поддерживаемую версию Android. После создания ждём Gradle Sync, чтобы IDE загрузила настройки проекта. Точное расположение элементов зависит от версии Studio.',say:'For a Compose project, choose Empty Activity, use Kotlin, set the minimum SDK, and let Gradle sync.',sources:[S.first,'https://developer.android.com/develop/ui/compose/setup']});
 await pic(s,'create-2411487f7f8d88c0.png',622,177,598,468,'Official New Project dialog with Empty Activity selected');
 item(s,'01','Empty Activity','A starting template for Compose',64,210,540);
 item(s,'02','Name + package','Identify the app and its code',64,356,540);
 item(s,'03','Minimum SDK','Choose device compatibility',64,502,540);
}
// 04
{
 const s=slide('Four places to know in a project',{kicker:'02  /  Project structure',time:45,note:'Начинающему достаточно запомнить четыре группы. Manifest описывает компоненты и разрешения. Kotlin-файлы содержат код, например MainActivity.kt. В res лежат изображения, строки и другие ресурсы. Gradle Scripts содержат настройки сборки. Android view группирует файлы для удобства, это не буквальное дерево папок на диске. Kotlin-файлы могут лежать в каталоге java, это нормально.',say:'The manifest describes the app. Kotlin files contain the code. Resources contain strings and images. Gradle files configure the build.',sources:[S.project,S.studio]});
 await pic(s,'project-tree.png',64,180,430,467,'Android Studio project tree from official documentation');
 const rows=[['AndroidManifest.xml','Components and permissions'],['kotlin+java','Kotlin source, including MainActivity.kt'],['res/','Strings, images and other resources'],['Gradle Scripts','Build settings and dependencies']];
 rows.forEach(([h,b],i)=>{tx(s,h,554,197+i*112,660,38,30,C.forest,true);tx(s,b,554,238+i*112,660,58,25,C.ink);});
}
// 05
{
 const s=slide('Gradle builds. The SDK provides APIs',{kicker:'02  /  Project structure',time:40,note:'Gradle управляет сборкой: обрабатывает код и ресурсы, подключает зависимости и создаёт пакет приложения. Android SDK даёт Android API и инструменты. Важно различать три параметра. minSdk: где приложение вообще можно установить. compileSdk: какие API известны компилятору. targetSdk: под какие изменения поведения Android приложение заявляет поддержку. Значения в примере взяты из RateRadar, их не надо учить как универсально правильные.',say:'Gradle builds the app. The SDK provides Android APIs and tools. Minimum, compile, and target SDK answer different questions.',sources:[S.build,'Local example: app/build.gradle.kts']});
 tx(s,'app/build.gradle.kts',64,192,600,40,26,C.forest,true,MONO);
 tx(s,'android {\n    compileSdk = 36\n\n    defaultConfig {\n        minSdk = 24\n        targetSdk = 36\n    }\n}',64,257,595,350,27,C.ink,false,MONO);
 tx(s,'minSdk',740,208,460,45,34,C.forest,true);tx(s,'Oldest supported Android version',740,254,460,74,26);
 tx(s,'compileSdk',740,350,460,45,34,C.forest,true);tx(s,'APIs available while compiling',740,396,460,74,26);
 tx(s,'targetSdk',740,491,460,45,34,C.forest,true);tx(s,'Android behavior the app targets',740,537,460,74,26);
 tx(s,'Example values from RateRadar',64,619,600,30,18,C.muted);
}
// 06
{
 const s=slide('MainActivity hosts the app’s UI',{dark:true,kicker:'02  /  Project structure',time:45,note:'Activity — компонент Android, через который пользователь взаимодействует с приложением. В современном Compose-приложении одна Activity может показывать несколько экранов. Система создаёт экземпляр и вызывает onCreate. Внутри мы сначала вызываем super.onCreate, затем setContent задаёт Compose UI. Это сокращённый учебный пример: импорты и оформление скрыты. Не нужно объяснять Compose подробно, это тема L4.',say:'An Activity hosts the user interface. Android calls onCreate when it creates that Activity instance. setContent defines the Compose UI.',sources:[S.compose,S.lab]});
 const lines=['class MainActivity : ComponentActivity() {','    override fun onCreate(state: Bundle?) {','        super.onCreate(state)','        setContent {','            Text("Hello, Android!")','        }','    }','}'];
 lines.forEach((t,i)=>tx(s,t,64,220+i*42,805,44,25,i===1?C.green:i===3?C.blue:C.white,false,MONO));
 tx(s,'onCreate()',930,236,290,45,27,C.green,true,MONO);
 tx(s,'Initialize this\nActivity instance',930,292,282,90,26,C.pale);
 tx(s,'setContent { }',930,432,300,45,25,C.blue,true,MONO);
 tx(s,'Describe the\nCompose interface',930,486,282,90,26,C.pale);
 tx(s,'Simplified example. Imports and theme omitted.',64,614,1100,30,18,C.pale);
}
// 07
{
 const s=slide('Running the app and reading Logcat',{kicker:'02  /  Running the project',time:40,note:'Вверху Android Studio выбираем эмулятор или подключённый телефон и нажимаем Run. Эмулятор запускает виртуальное Android-устройство. Logcat показывает сообщения приложения и системы. Чтобы наблюдать жизненный цикл, добавляем Log.d внутри callback. На скриншоте фильтр tag:MainActivity и сообщение onCreate Called. Это реальный пример из документации, не результат нового запуска RateRadar.',say:'Choose an emulator or a connected phone, then click Run. Logcat lets us see which lifecycle callbacks actually run.',sources:[S.run,S.log,S.lab]});
 tx(s,'1  Select a device',64,191,350,48,29,C.forest,true);tx(s,'2  Run',496,191,270,48,29,C.forest,true);tx(s,'3  Read Logcat',864,191,360,48,29,C.forest,true);
 await pic(s,'logcat.png',64,264,1152,330,'Official Logcat example filtered by tag MainActivity');
 tx(s,'Log.d("MainActivity", "onCreate Called")',64,611,1152,40,27,C.ink,false,MONO);
}
// 08
{
 const s=slide('The Activity lifecycle',{kicker:'03  /  Lifecycle',time:35,note:'Lifecycle — состояния одного экземпляра Activity и переходы между ними. Android вызывает callbacks при этих переходах. На официальной схеме снизу вверх Activity создаётся, становится видимой и активной. В обратную сторону она может приостановиться, перестать быть видимой и уничтожиться. Возврат возможен без создания нового экземпляра. Не перечисляй все стрелки: дальше разберём знакомые действия пользователя. Звёздочка у onRestart означает возврат после onStop.',say:'The lifecycle describes how an Activity changes state. Android calls methods when it is created, shown, paused, stopped, or destroyed.',sources:[S.lab,S.life]});
 tx(s,'Android controls\nthe transitions',64,219,520,130,47,C.ink,true);
 tx(s,'Your code responds\nthrough callbacks.',64,386,500,100,31,C.muted);
 tx(s,'Created\nVisible\nInteractive',64,515,500,126,28,C.forest,true);
 await pic(s,'lifecycle-simple.png',649,160,520,486,'Activity lifecycle diagram from Android Developers codelab');
}
// 09
{
 const s=slide('A new Activity starts in this order',{dark:true,kicker:'03  /  Lifecycle',time:25,note:'Три метода запуска идут по порядку. onCreate — подготовить новый экземпляр. onStart — Activity становится видимой. onResume — она активна и готова к взаимодействию. Запомни формулу: создать, показать, взаимодействовать. onCreate вызывается один раз для экземпляра, а не один раз за всё время существования приложения. После пересоздания будет новый onCreate.',say:'First, create the Activity. Then make it visible. Finally, make it interactive: onCreate, onStart, onResume.',sources:[S.life,S.lab]});
 const rows=[['01','onCreate()','Initialize'],['02','onStart()','Become visible'],['03','onResume()','Interact with the user']];
 rows.forEach(([n,h,b],i)=>{tx(s,n,64,222+i*133,105,70,46,C.green,true);tx(s,h,206,225+i*133,480,70,46,C.white,true,MONO);tx(s,b,790,237+i*133,420,60,31,C.pale);});
}
// 10
{
 const s=slide('Paused and stopped are different',{kicker:'03  /  Lifecycle',time:35,note:'onPause означает переход из активного состояния. Activity при этом ещё может быть видна, например под полупрозрачной Activity. onStop означает, что Activity уже не видна. Простой пример: полупрозрачная Activity может только приостановить нижнюю, а Home полностью её скрывает. Не говори, что любое обычное диалоговое окно обязательно вызывает onPause: диалог внутри той же Activity может его не вызвать.',say:'A paused Activity can still be visible. A stopped Activity is no longer visible. This difference matters for resources and UI work.',sources:[S.life,S.changes]});
 tx(s,'onPause()',64,225,550,75,53,C.forest,true,MONO);
 tx(s,'May still be visible',64,330,530,100,42,C.ink,true);
 tx(s,'Example: another translucent\nActivity covers part of it.',64,463,510,105,29,C.muted);
 tx(s,'onStop()',710,225,500,75,53,C.forest,true,MONO);
 tx(s,'No longer visible',710,330,500,100,42,C.ink,true);
 tx(s,'Example: the user goes\nto the Home screen.',710,463,500,105,29,C.muted);
}
// 11
{
 const s=slide('Home, then back to the app',{dark:true,kicker:'03  /  Lifecycle',time:40,note:'Представь: приложение открыто, нажали Home, затем сразу вернулись через список недавних приложений. При уходе будут onPause и onStop. Если тот же экземпляр остался в памяти, при возвращении будут onRestart, onStart и onResume. onCreate повторно не нужен. Условие важно: если Android завершил процесс в фоне, потребуется новый экземпляр и снова onCreate.',say:'If the same Activity instance survives, returning from Home calls onRestart, onStart, and onResume. It does not need a new onCreate.',sources:[S.changes]});
 tx(s,'LEAVING',64,200,490,35,20,C.pale,true);
 tx(s,'1   onPause()\n2   onStop()',64,271,555,160,40,C.white,true,MONO);
 tx(s,'RETURNING',710,200,490,35,20,C.green,true);
 tx(s,'1   onRestart()\n2   onStart()\n3   onResume()',710,271,530,236,40,C.white,true,MONO);
 tx(s,'Same Activity instance still in memory',64,573,1152,50,29,C.green,true);
}
// 12
{
 const s=slide('Rotation can create a new Activity',{kicker:'03  /  Lifecycle',time:45,note:'При обычной обработке изменения конфигурации Android уничтожает старую Activity и создаёт новую. Для активной Activity типичная последовательность: onPause, onStop, onDestroy, затем у нового экземпляра onCreate, onStart, onResume. Поэтому обычное поле внутри старого объекта может потеряться. На слайде скриншот твоего RateRadar в альбомной ориентации: строка поиска и фильтр — примеры состояния, которое пользователь ожидает сохранить. Скриншот иллюстрирует UI, сам по себе не доказывает последовательность callbacks. Для лёгкого состояния в Compose есть rememberSaveable, а ViewModel подробнее будет в L6.',say:'By default, rotation recreates the Activity. The old instance is destroyed and a new one is created. The user still expects the screen state to survive.',sources:[S.config,S.state,S.changes,'Local image: screenshots/sis4/rotated_list.png']});
 await pic(s,path.join(root,'screenshots/sis4/rotated_list.png'),64,187,750,335,'RateRadar local screenshot in landscape with search and filter state');
 tx(s,'OLD INSTANCE',874,198,350,30,19,C.muted,true);
 tx(s,'onPause()\nonStop()\nonDestroy()',874,243,350,132,26,C.ink,false,MONO);
 tx(s,'NEW INSTANCE',874,412,350,30,19,C.forest,true);
 tx(s,'onCreate()\nonStart()\nonResume()',874,457,350,132,26,C.ink,false,MONO);
 tx(s,'Search text and filters should survive recreation.',64,549,755,90,31,C.ink,true);
 tx(s,'Default configuration-change behavior',64,632,900,26,18,C.muted);
}
// 13
{
 const s=slide('What to remember',{kicker:'L2  /  Recap',time:30,note:'Повтори три главные мысли: Android Studio — место работы, проект содержит код/ресурсы/настройки, lifecycle описывает состояние экземпляра Activity. Отдельно запомни ловушку: при завершении процесса onDestroy может не вызваться. Поэтому нельзя рассчитывать только на него для сохранения данных. Лёгкое UI-состояние сохраняют через механизмы saved state, постоянные данные — в хранилище. Детали хранения будут в L7.',say:'Android Studio is our workspace. The project contains the app’s files. The lifecycle tells us what happens to an Activity. Never rely only on onDestroy to save data.',sources:[S.studio,S.project,S.changes,S.state]});
 item(s,'01','Android Studio','Edit, build, run and debug',64,208,1152);
 item(s,'02','Project structure','Code, resources, manifest and build settings',64,346,1152);
 item(s,'03','Activity lifecycle','Creation, visibility, interaction and destruction',64,484,1152);
 tx(s,'Process death may happen without onDestroy().',64,627,1152,34,25,C.forest,true);
}
// 14
{
 const s=slide('Three questions for the class',{dark:true,kicker:'Your turn',time:65,note:'Задавай вопросы по одному. Дай примерно 15–20 секунд на ответ. Не открывай следующий слайд, пока группа не ответила на все три. Ответы: 1) AndroidManifest.xml. 2) onRestart, onStart, onResume. 3) onPause. Во втором вопросе специально указано, что тот же экземпляр Activity сохранился. Первому правильно ответившему студенту преподаватель сможет начислить баллы по своим правилам.',say:'Let’s check our understanding. Please answer one question at a time.',sources:[S.project,S.changes,S.life]});
 item(s,'1','Which file declares app permissions?','Name the file.',64,205,1152,{dark:true,size:34});
 item(s,'2','Returning after Home: which callbacks run?','Assume the same Activity instance survives.',64,360,1152,{dark:true,size:34});
 item(s,'3','Which callback can leave the Activity visible?','onPause() or onStop()?',64,515,1152,{dark:true,size:34});
}
// 15
{
 const s=slide('Answers',{kicker:'Check your understanding',time:35,note:'Покажи ответы после обсуждения. Первый: разрешения указывают в AndroidManifest.xml. Второй: после Home сохранившийся экземпляр проходит onRestart, onStart и onResume. Третий: onPause допускает видимость, а после onStop Activity невидима. Закончить можно фразой: если помним, когда Activity создана, видна и активна, жизненный цикл уже понятен.',say:'The answers are AndroidManifest.xml, onRestart followed by onStart and onResume, and onPause.',sources:[S.project,S.changes,S.life]});
 item(s,'1','AndroidManifest.xml','The manifest declares app permissions.',64,203,1152,{size:37});
 item(s,'2','onRestart(), onStart(), onResume()','Returning to the same stopped Activity instance.',64,359,1152,{size:35});
 item(s,'3','onPause()','The Activity can still be visible. onStop() means it is hidden.',64,515,1152,{size:37});
}
// 16
{
 const s=slide('Sources and further reading',{kicker:'Reference',time:0,note:'Этот слайд служит справкой, его не нужно подробно проговаривать. Материал собран по официальным Android Developers. Иллюстрации Android Studio, дерева проекта, Logcat и lifecycle взяты из документации Google, лицензия контента обычно CC BY 4.0, кроме отдельно обозначенных элементов и торговых марок. Логотип Studio взят из установленного приложения, скриншот RateRadar из локального проекта.',say:'These are the official Android sources used for the presentation.',sources:Object.values(S)});
 const refs=[['Android Studio and projects','developer.android.com/studio/intro',S.studio],['Create your first Android app','developer.android.com/codelabs/basic-android-kotlin-compose-first-app',S.first],['Build configuration','developer.android.com/build',S.build],['Activity lifecycle','developer.android.com/guide/components/activities/activity-lifecycle',S.life],['Activity state changes','developer.android.com/guide/components/activities/state-changes',S.changes],['Lifecycle codelab','developer.android.com/codelabs/basic-android-kotlin-compose-activity-lifecycle',S.lab]];
 refs.forEach(([h,u,link],i)=>{const y=184+i*69;tx(s,h,64,y,510,35,24,C.ink,true);const q=tx(s,u,64,y+30,1152,33,17,C.forest);q.text.get(u).link={uri:link,isExternal:true};});
 tx(s,'Images: Google / Android Developers (CC BY 4.0, except trademarks).\nAndroid Studio icon: original app asset. RateRadar screenshot: local course project.',64,615,1152,49,16,C.muted);
}

await fs.writeFile(path.join(tmp,'notes.json'),JSON.stringify(notes,null,2));
await fs.mkdir(path.join(tmp,'render'),{recursive:true});
await fs.mkdir(out,{recursive:true});
for(let i=0;i<p.slides.items.length;i++){
 const s=p.slides.items[i];
 const blob=await p.export({slide:s,format:'png',scale:1});
 await fs.writeFile(path.join(tmp,'render',`slide-${String(i+1).padStart(2,'0')}.png`),new Uint8Array(await blob.arrayBuffer()));
 const layout=await s.export({format:'layout'});
 await fs.writeFile(path.join(tmp,'render',`slide-${String(i+1).padStart(2,'0')}.json`),await layout.text());
 console.log(`Rendered ${i+1}/${p.slides.items.length}`);
}
const candidate=path.join(tmp,'draft.pptx');
await (await PresentationFile.exportPptx(p)).save(candidate);
await fs.writeFile(path.join(tmp,'deck.proto.json'),JSON.stringify(p.toProto()));
const result=await finalizePresentation({
 workspaceDir:root,candidatePath:candidate,finalPath:path.join(out,'L2_Android_Studio_Project_Lifecycle.pptx'),
 pythonExecutable:'/Users/alishermutaliyev/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/bin/python3',
 integrityValidatorPath:path.join(skill,'container_tools/inspect_presentation_package_integrity.py'),
 layoutValidatorPath:path.join(skill,'container_tools/inspect_presentation_layout_geometry.py'),
 layoutArgs:['--expected-slide-size-emu','12192000,6858000','--validate-bullet-geometry','--validate-heading-fit'],
 fontPolicy:{basis:'design',families:[FONT,MONO]},verifyArtifactToolImport:true,
 receiptPath:path.join(tmp,'validation.json')
});
console.log(JSON.stringify(result));
