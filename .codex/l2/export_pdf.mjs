import fs from 'node:fs/promises';
import {FileBlob,PresentationFile} from '@oai/artifact-tool';
const root='/Users/alishermutaliyev/Projects/kbtu_android';
const file=root+'/output/presentations/L2_Android_Studio_Project_Lifecycle.pptx';
const p=await PresentationFile.importPptx(await FileBlob.load(file));
const blob=await p.export({format:'pdf'});
await fs.writeFile(root+'/output/presentations/L2_Android_Studio_Project_Lifecycle.pdf',new Uint8Array(await blob.arrayBuffer()));
console.log('Exported PDF with '+p.slides.items.length+' slides');
