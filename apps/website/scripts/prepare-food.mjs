import { readFileSync, writeFileSync, mkdirSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';
const root = dirname(dirname(fileURLToPath(import.meta.url)));
const manifest = {
  coffee: [8, 10780097, '6bd4beae82a57f727b946540280169c22071a121f7ea285b0beb28737ba4ebc7'],
  burger: [9, 12570054, '982322cc6c9ac4838d59a2c1cd10c1dd7e938fa834d6544eb216704f462db00c'],
  pizza: [11, 15574062, '505b70fe365d9e197561472ca3c7e3aa76cac4ee1b701dd838caf231c54d9057']
};
const dest = join(root, 'public', 'labs', 'food');
mkdirSync(dest, {recursive:true});
for (const [name, [count, size, hash]] of Object.entries(manifest)) {
  const data = Buffer.concat(Array.from({length:count},(_,i)=>readFileSync(join(root,'media','food',name,String(i).padStart(2,'0')+'.part'))));
  if(data.length !== size || createHash('sha256').update(data).digest('hex') !== hash) throw new Error('Invalid approved food media: '+name);
  writeFileSync(join(dest,name+'.mp4'),data);
  console.log('Verified and assembled '+name+'.mp4 ('+data.length+' bytes)');
}
