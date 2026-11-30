import fs from 'node:fs/promises';
import {FileBlob,PresentationFile} from '@oai/artifact-tool';
const root='/Users/alishermutaliyev/Projects/kbtu_android';
const p=await PresentationFile.importPptx(await FileBlob.load(root+'/output/presentations/L2_Android_Studio_Project_Lifecycle_EN.pptx'));
for(let i=0;i<p.slides.items.length;i++){
 const b=await p.export({slide:p.slides.items[i],format:'png',scale:2});
 await fs.writeFile(root+`/.codex/l2/revision/en-${String(i+1).padStart(2,'0')}.png`,new Uint8Array(await b.arrayBuffer()));
 console.log(i+1);
}
