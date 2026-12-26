// node docs/check-install.cjs <installed wocai.jar> [--write]
// Read only the registration code, not the list of classes: retired cards are still packaged.
const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const {execFileSync} = require('node:child_process');
const root = path.resolve(__dirname, '..');
const read = name => fs.readFileSync(path.join(root, name), 'utf8');
const installed = process.argv[2];
if (!installed) throw Error('请提供游戏 mods 目录中 wocai.jar 的路径。');
const built = path.join(root, 'target', 'wocai.jar');
const javap = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME, 'bin', 'javap') : 'javap';
function registry(jar) {
    const code = execFileSync(javap, ['-c', '-p', '-classpath', jar, 'wocai.WocaiMod'],
        {encoding: 'utf8', windowsHide: true});
    const cards = [...code.matchAll(/\bnew\s+#[0-9]+\s+\/\/ class wocai\/cards\/(\w+)/g)].map(m => m[1]);
    assert(cards.length > 0, '无法解析卡牌注册，请检查 JDK 及 JAR。');
    const relics = [...code.matchAll(/\bnew\s+#[0-9]+\s+\/\/ class wocai\/relics\/(\w+)/g)].map(m => m[1]);
    assert(relics.length > 0, '无法解析遗物注册，请检查 JDK 及 JAR。');
    const story = code.includes('wocai/events/StoryEvent.register:')
        ? execFileSync(javap, ['-c','-p','-classpath',jar,'wocai.events.StoryEvent'],
            {encoding: 'utf8', windowsHide: true}) : '';
    return {cards, relics, trueName: story.includes('class wocai/events/StoryEvent$TrueName'),
        angels: code.includes('wocai/potions/AngelShop.register:')};
}
const src = read('src/main/java/wocai/WocaiMod.java').replace(/\/\/.*|\/\*[\s\S]*?\*\//g,'');
const registered = [...src.matchAll(/(?:YeLinRewards\.register|BaseMod\.addCard)\s*\(\s*new\s+(?:wocai\.cards\.)?(\w+)\s*\(/g)].map(x => x[1]);
const page = read('docs/card-review.html');
const live = JSON.parse(page.split('const live=')[1].split(',drafts=')[0]);
const text = JSON.parse(read('src/main/resources/wocai/localization/zhs/CardStrings.json'));
const latest = registry(built);
assert.deepEqual(latest.cards.slice().sort(), registered.sort(), '请先重新执行 clean package');
assert.deepEqual(live.map(c => c.id.slice(6)).sort(), registered, '校对页与源码不一致');
const registeredRelics = [...src.matchAll(/BaseMod\.addRelic\(new wocai\.relics\.(\w+)\(/g)].map(m => m[1]).sort();
const relicRows = page.split(/\r?\n/).filter(l => /^\s*\["R\d+","[^"]+","已实装",/.test(l))
    .map(l => JSON.parse(l.trim().replace(/,$/,'')));
assert.deepEqual(latest.relics.slice().sort(), registeredRelics, '遗物变更后请先重新执行 clean package');
assert.deepEqual(relicRows.map(row => row[8].slice(6)).sort(), registeredRelics, '图鉴遗物与源码不一致');
const relicText = JSON.parse(read('src/main/resources/wocai/localization/zhs/RelicStrings.json'));
for (const row of relicRows) assert.equal(relicText[row[8]].NAME, row[1], row[8]);
assert.equal(latest.angels, src.includes('wocai.potions.AngelShop.register('));
assert.equal(latest.trueName, read('src/main/java/wocai/events/StoryEvent.java').includes('event(TrueName.ID,'));
const game = registry(installed);
const missing = registered.filter(x => !game.cards.includes(x));
// Registration alone cannot detect revisions to cards that kept the same ID.
const comparison=fs.mkdtempSync(path.join(root,'target','check-cards-'));
function readCards(jarPath,folder) {
    const cwd = path.join(comparison,folder);
    fs.mkdirSync(cwd);
    const name = 'wocai/localization/zhs/CardStrings.json';
    const jar = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME,'bin','jar') : 'jar';
    execFileSync(jar,['xf',path.resolve(jarPath),name,'wocai/cards','wocai/powers'],{cwd,windowsHide:true});
    const file=path.join(cwd,name);
    const descriptions=fs.existsSync(file) ? JSON.parse(fs.readFileSync(file,'utf8')) : {};
    function classHash(folder,id,strings) {
        const classes = path.join(cwd,'wocai',folder);
        const files = fs.existsSync(classes) ? fs.readdirSync(classes) : [];
        const hash=crypto.createHash('sha256').update(JSON.stringify(strings||null));
        for(const entry of files.filter(n=>n===id+'.class'||n.startsWith(id+'$')).sort())
            hash.update(fs.readFileSync(path.join(classes,entry)));
        return hash.digest('hex');
    }
    return {
        card: card=>classHash('cards',card.id.slice(6),descriptions[card.id]),
        aim: classHash('powers','AimPower')
    };
}
let changed, aimChanged;
try {
    const before=readCards(installed,'installed'),after=readCards(built,'built');
    aimChanged=before.aim!==after.aim;
    changed=live.filter(c=>!missing.includes(c.id.slice(6))&&before.card(c)!==after.card(c)).map(c=>c.id.slice(6));
} finally {
    fs.rmSync(comparison,{recursive:true,force:true});
}
const pending = live.filter(c => missing.includes(c.id.slice(6)) || changed.includes(c.id.slice(6)))
    .map(c => [c.name,'#card-'+c.key]);
if (aimChanged) pending.push(['瞄准结算与接住！联动','#compare']);
for (const row of relicRows) {
    if (!game.relics.includes(row[8].slice(6))) pending.push([row[1], '#' + row[0]]);
}
if (latest.trueName && !game.trueName) pending.push(['真正的名字','#E43']);
if (latest.angels && !game.angels) {
    pending.push(['灰天使','player-guide.html#angels'], ['黑天使','player-guide.html#angels']);
}
const retired = game.cards.filter(x => !registered.includes(x)).map(x => text['wocai:'+x]?.NAME || x);
const date = new Date().toLocaleDateString('sv-SE');
const hash = crypto.createHash('sha256').update(fs.readFileSync(installed)).digest('hex').slice(0,12).toUpperCase();
const status = {date, game:hash, missing, changed, pending, retired};
console.log('核对注册项',status);
// Only copy selected review sizes from the installed package. The artwork itself stays git-ignored.
function installedArt() {
    const prefix = 'wocai/images/';
    const files = read('docs/local-art.txt').split(/\r?\n/).filter(name =>
        /^(?:cards\/(attack|skill|power)\/\w+_p|relics\/large\/\w+)\.png$/.test(name));
    if (!files.length) return [];
    const cwd = path.join(root, 'local-art', 'installed', hash);
    fs.mkdirSync(cwd, {recursive:true});
    const jar = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME,'bin','jar') : 'jar';
    execFileSync(jar, ['xf', path.resolve(installed), ...files.map(name => prefix+name)],
        {cwd, windowsHide:true});
    return files.filter(name => fs.existsSync(path.join(cwd, prefix, name)));
}
if (process.argv.includes('--write')) {
    status.art = installedArt();
    console.log('本机图鉴预览',status.art.length,'张');
    const line = [date+' 核对游戏包 '+hash,
        pending.length ? '已实装，待安装　'+pending.map(x=>x[0]).join('、') : '本批新增内容已安装',
        retired.length ? '旧包仍有　'+retired.join('、') : '', '卡牌指令按源码列出。'].filter(Boolean).join('　·　');
    const consolePage = read('docs/console.html');
    const marker = /\/\*installed\*\/.*?\/\*end-installed\*\//;
    const hint = /<!--build-state-->.*?<!--end-build-state-->/;
    assert(marker.test(page) && hint.test(consolePage));
    fs.writeFileSync(path.join(__dirname, 'card-review.html'),page.replace(marker,
        ()=>'/*installed*/'+JSON.stringify(status).replace(/</g,'\\u003c')+'/*end-installed*/'));
    fs.writeFileSync(path.join(__dirname, 'console.html'),consolePage.replace(hint,
        ()=>'<!--build-state-->'+line.replace(/&/g,'&amp;').replace(/</g,'&lt;')+'<!--end-build-state-->'));
}