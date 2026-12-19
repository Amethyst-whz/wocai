// node docs/check-card-sources.cjs [本地带番外的小说.txt [wocai-index.html]]
// 只读核对。小说和分章索引均留在仓库外。
const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');
const read = file => fs.readFileSync(path.resolve(__dirname, '..', file), 'utf8');
const html = read('docs/card-sources.html');
const block = id => JSON.parse(html.split('id="' + id + '" type="application/json">')[1].split('</script>')[0]);
const rows = block('data'), issues = block('issues');
const strings = JSON.parse(read('src/main/resources/wocai/localization/zhs/CardStrings.json'));
const registration = read('src/main/java/wocai/WocaiMod.java').replace(/\/\/.*|\/\*[\s\S]*?\*\//g, '');
const active = new Map([...registration.matchAll(/(YeLinRewards\.register|BaseMod\.addCard)\s*\(\s*new\s+(?:wocai\.cards\.)?(\w+)\s*\(/g)]
    .map(([, method, id]) => [id, method.endsWith('.register')]));
const [, , book, index] = process.argv;
function linesOf(file) {
    const bytes = fs.readFileSync(file);
    const encoding = bytes[0] === 255 ? 'utf-16le' : bytes.toString('utf8', 0, 600).includes('我才') ? 'utf-8' : 'gb18030';
    return new TextDecoder(encoding).decode(bytes).split(/\r?\n/);
}
const lines = book && linesOf(book);
const chapters = index && JSON.parse(fs.readFileSync(index,'utf8').split('let data=')[1].split(',keys=')[0]);
const seen = new Set(), totals = {};
for (const [name, id, who, group, kind, sources, key, scene, m] of rows) {
    assert(!seen.has(id), '重复 ID ' + id);
    seen.add(id);
    assert.equal(strings['wocai:' + id]?.NAME, name, id + ' 中文牌名不一致');
    assert.equal(active.has(id), group !== '旧档', name + ' 注册状态不一致');
    assert.equal(active.get(id) === true, group === '奖励', name + ' 奖励状态不一致');
    assert(who && ['原著场面','设定改编','配图建议'].includes(kind) && sources.length && key && scene, name + ' 缺少取材');
    assert(m?.memo && Number.isInteger(m.line) && m.line > 0, name + ' 缺少动作或行号');
    for (const [n, title] of sources) {
        assert(/^(番外)?\d+$/.test(n) && title, name + ' 缺少章节');
        if (!chapters) continue;
        const extra = n.startsWith('番外');
        const [heading, start, end] = chapters[extra ? 1360 + Number(n.slice(2)) : Number(n) - 1];
        assert(extra || heading.includes(title), name + ' 核对章节 ' + n + ' ' + heading);
        if (n === sources[0][0]) assert(start <= m.line && m.line <= end, name + ' 行号越出首章');
    }
    if (lines) assert(lines[m.line - 1]?.includes(key), name + ' 原文第 ' + m.line + ' 行未命中 ' + key);
    assert(['同场','改编','借图','未到','番外','待核'].includes(m.state), name + ' 漫画状态不明');
    if (m.issue || m.page || ['同场','改编','借图'].includes(m.state)) {
        const [title, code] = issues[m.issue] || [];
        assert(title && Number.isInteger(code) && code > 0 && /^[1-9]\d*(–[1-9]\d*)?$/.test(m.page), name + ' 缺少漫画来源或页码');
        const [a,b] = m.page.split('–').map(Number);
        assert(!b || b >= a, name + ' 页码倒序');
    }
    if (group !== '旧档') totals[m.state] = (totals[m.state] || 0) + 1;
}
for (const id of active.keys()) assert(seen.has(id), id + ' 尚未建立取材档案');
for (const key of Object.keys(strings)) assert(seen.has(key.replace(/^wocai:/,'')), key + ' 缺少记录');
console.log('现行', active.size, '旧档', rows.length - active.size, totals);
if (lines) console.log('首章检索词已逐行核对', rows.length, chapters ? '已检查分章范围' : '未传分章索引');
