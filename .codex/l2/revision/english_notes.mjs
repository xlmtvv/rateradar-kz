import fs from 'node:fs/promises';
import path from 'node:path';
import {FileBlob,PresentationFile} from '@oai/artifact-tool';
import {finalizePresentation} from '/Users/alishermutaliyev/.codex/plugins/cache/openai-primary-runtime/presentations/26.1015.12040/skills/presentations/container_tools/artifact_tool_utils.mjs';
const root='/Users/alishermutaliyev/Projects/kbtu_android';
const base=path.join(root,'.codex/l2');
const out=path.join(root,'output/presentations');
const skill='/Users/alishermutaliyev/.codex/plugins/cache/openai-primary-runtime/presentations/26.1015.12040/skills/presentations';
const p=await PresentationFile.importPptx(await FileBlob.load(path.join(out,'L2_Android_Studio_Project_Lifecycle.pptx')));
const notes=JSON.parse(await fs.readFile(path.join(base,'notes.json'),'utf8'));
const speech=JSON.parse(await fs.readFile(path.join(base,'revision/speech.json'),'utf8'));
for(let i=0;i<p.slides.items.length;i++){
 const n=notes[i],v=speech[i];
 p.slides.items[i].speakerNotes.text=`SLIDE ${i+1}: ${n.title}\n\nPRESENTATION SCRIPT\n${v.speech}\n\nDELIVERY\n${v.delivery}\n\nSOURCES\n${n.sources.join('\n')}`;
}
const candidate=path.join(base,'revision/english-candidate.pptx');
await (await PresentationFile.exportPptx(p)).save(candidate);
const result=await finalizePresentation({workspaceDir:root,candidatePath:candidate,finalPath:path.join(out,'L2_Android_Studio_Project_Lifecycle_EN.pptx'),
 pythonExecutable:'/Users/alishermutaliyev/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/bin/python3',
 integrityValidatorPath:path.join(skill,'container_tools/inspect_presentation_package_integrity.py'),
 layoutValidatorPath:path.join(skill,'container_tools/inspect_presentation_layout_geometry.py'),
 layoutArgs:['--expected-slide-size-emu','12192000,6858000','--validate-bullet-geometry','--validate-heading-fit'],
 fontPolicy:{basis:'design',families:['Arial','Menlo']},verifyArtifactToolImport:true,
 receiptPath:path.join(base,'revision/english-validation.json')});
console.log(JSON.stringify({finalPath:result.finalPath,passed:result.packageIntegrity.status}));
