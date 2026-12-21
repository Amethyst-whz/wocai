// node docs/build-player-guide.cjs — refresh the self-contained public HTML after updating the review catalog.
const fs = require('node:fs');
const path = require('node:path');
const read = file => fs.readFileSync(path.join(__dirname,file),'utf8');
const catalog = read('card-review.html');
const live = JSON.parse(catalog.split('const live=')[1].split(',drafts=')[0]);
const cards = live.map(({key,name,who,cost,type,rarity,desc,cap}) => ({key,name,who,cost,type,rarity,desc,cap}));
const tools=/\/\/ Shared card filters[\s\S]+?\/\/ End shared card filters/;
const shared=catalog.match(tools);
const original=read('player-guide.html');
if(!shared||!tools.test(original))throw Error('Missing shared card filters');
const page=original.replace(tools,()=>shared[0]);
const updated = page.replace(/^const cards=.*;$/m, ()=>'const cards='+JSON.stringify(cards).replace(/</g,'\\u003c')+';');
if(!updated.includes('const cards=['))throw Error('No card data block');
new Function(updated.split('<script>')[1].split('</script>')[0]);
fs.writeFileSync(path.join(__dirname,'player-guide.html'),updated);
console.log(cards.length+' cards in public guide');