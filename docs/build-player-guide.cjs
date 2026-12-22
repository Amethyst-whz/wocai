// node docs/build-player-guide.cjs — refresh the self-contained public HTML after updating the review catalog.
const fs = require('node:fs');
const path = require('node:path');
const read = file => fs.readFileSync(path.join(__dirname,file),'utf8');
const catalog = read('card-review.html');
const live = JSON.parse(catalog.split('const live=')[1].split(',drafts=')[0]);
const cards = live.map(({key,name,who,cost,type,rarity,desc,cap}) => ({key,name,who,cost,type,rarity,desc,cap}));
// Only the installed entries and the fields needed to filter them go into the public guide.
const entries=JSON.parse(catalog.split('const bookEntries = ')[1].split('].map(([key,')[0]+']');
const stories=entries.filter(row=>row[2]==='已实装').map(([key,name,,who,origin,,,link])=>
  ({key,name,who,origin:origin.slice(0,3),link}));
const styles=/\/\* Finder start \*\/[\s\S]+?\/\* Finder end \*\//;
const tools=/\/\/ Shared card filters[\s\S]+?\/\/ End shared card filters/;
const shared=catalog.match(tools);
const original=read('player-guide.html');
if(!shared||!tools.test(original))throw Error('Missing shared card filters');
if(!styles.test(catalog)||!styles.test(original)||!original.includes('const storyData='))throw Error('Missing finder');
const page=original.replace(tools,()=>shared[0]).replace(styles,()=>catalog.match(styles)[0])
  .replace(/^const storyData=.*;$/m,()=> 'const storyData='+JSON.stringify(stories).replace(/</g,'\\u003c')+';');
const updated = page.replace(/^const cards=.*;$/m, ()=>'const cards='+JSON.stringify(cards).replace(/</g,'\\u003c')+';');
if(!updated.includes('const cards=['))throw Error('No card data block');
new Function(updated.split('<script>')[1].split('</script>')[0]);
fs.writeFileSync(path.join(__dirname,'player-guide.html'),updated);
console.log(cards.length+' cards, '+stories.length+' event/relic entries in public guide');