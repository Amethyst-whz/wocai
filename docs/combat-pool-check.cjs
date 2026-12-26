// 用 node docs/combat-pool-check.cjs 复算。只建模普通战选牌，不预测战斗胜负。
// 三列依次是普通、罕见、稀有。每条路线单独统计，已有起始牌不计入新增牌。
const assert = require("node:assert/strict")
const pools = [
  {label:"艾米威慑 75", sizes:[26,35,14], shield:[6,4,0], release:[2,4,3]},
  {label:"出牌顺序调整 74", sizes:[25,35,14], shield:[6,4,0], release:[2,4,3]},
  {label:"三路调整 75", sizes:[26,35,14], shield:[6,4,0], release:[3,4,3]},
  {label:"调整前 75", sizes:[26,35,14], shield:[6,4,0], release:[2,4,2]},
  {label:"首轮 35", sizes:[15,16,4], shield:[2,0,0], release:[1,1,0]},
  {label:"第二轮 43", sizes:[19,20,4], shield:[3,1,0], release:[2,2,0]},
  {label:"散手 48", sizes:[20,23,5], shield:[5,3,0], release:[2,2,0]},
  {label:"彩彩 51", sizes:[21,24,6], shield:[5,3,0], release:[2,2,0]},
  // 不含初始牌。直接化劲按单卡自给，发劲攻击含怒意释放。高层特效只计明确写到 2 / 3 层的五张。
  {label:"伙伴改版 76", sizes:[27,36,13], shield:[6,4,0], release:[2,4,2]},
  {label:"艾米苏巧 76", sizes:[27,36,13], shield:[7,4,0], release:[2,4,2]},
  {label:"孤狼 72", sizes:[27,33,12], shield:[7,4,0], release:[2,4,2]},
  {label:"舒莎 71", sizes:[27,33,11], shield:[7,4,0], release:[2,4,2]},
  {label:"维尼 66", sizes:[26,31,9], shield:[7,3,0], release:[2,4,2]},
  {label:"舒莎 64", sizes:[26,29,9], shield:[7,3,0], release:[2,4,2]},
  {label:"只扩到 71，关键牌不增加", sizes:[19,35,17], shield:[2,0,0], release:[1,1,0]}
]
const clamp = x => Math.max(0,Math.min(100,x))
const add = (map,key,value) => map.set(key,(map.get(key)||0)+value)

// 本机一代的掉牌逻辑见 AbstractDungeon.getRewardCards、
// rollRarity 和 AbstractRoom.getCardRarity。一次三选一内同稀有度不重复。
function offer(pool,a,b,offset) {
  const result = new Map()
  const slots = [0,0,0]
  function roll(n,delta,prob) {
    if(n<3) {
      const rare = clamp(3-delta), common = 100-clamp(40-delta)
      const odds = [common,100-common-rare,rare]
      for(let i=0;i<3;i++) if(odds[i]) {
        slots[i]++
        roll(n+1,i===0?Math.max(-40,delta-1):i===2?5:delta,prob*odds[i]/100)
        slots[i]--
      }
      return
    }
    function miss(counts) {
      let p=1
      for(let i=0;i<3;i++) for(let j=0;j<slots[i];j++) {
        p*=Math.max(0,pool.sizes[i]-counts[i]-j)/(pool.sizes[i]-j)
      }
      return p
    }
    const noA=miss(a), noB=miss(b), neither=miss(a.map((x,i)=>x+b[i]))
    const dist=[neither,noB-neither,noA-neither,1-noA-noB+neither]
    dist.forEach((p,mask)=>add(result,delta+","+mask,prob*p))
  }
  roll(0,offset,1)
  return result
}

// 首次同时出现两类优先 A，之后补缺的一类。一场只能拿一张。
// seen 记录见过什么，picked 记录实际能拿到什么。
function evaluate(pool,a,b,fights) {
  assert(pool.sizes.every((n,i)=>n>=3 && a[i]+b[i]<=n))
  let states=new Map([["5,0,0",1]])
  const cache=new Map()
  for(let round=0;round<fights;round++) {
    const next=new Map()
    for(const [key,p] of states) {
      const [offset,seen,picked]=key.split(",").map(Number)
      if(!cache.has(offset)) cache.set(offset,offer(pool,a,b,offset))
      for(const [k,q] of cache.get(offset)) {
        const [d,m]=k.split(",").map(Number)
        const available=m & ~picked
        const chosen=available & 1 ? 1 : available & 2
        add(next,[d,seen|m,picked|chosen].join(","),p*q)
      }
    }
    states=next
  }
  let first=0,second=0,both=0,sum=0
  for(const [key,p] of states) {
    const [,seen,picked]=key.split(",").map(Number)
    sum+=p
    if(seen & 1) first+=p
    if(seen & 2) second+=p
    if(picked===3) both+=p
  }
  assert(Math.abs(sum-1)<1e-9 && both<=Math.min(first,second)+1e-9)
  return [first,second,both]
}
// 普通战三选一，统计奖励里见过的牌，不计初始、商店、药水与事件。
for(const fights of [3,6]){
  // 解决他们与刑部五虎同时挂两种减益，分开求边际概率，避免把同一张牌算成两个牌位。
  const seen=counts=>evaluate(pools[0],counts,[0,0,0],fights)[0]
  const vulnerable=seen([2,2,1]), weak=seen([2,2,1])
  console.log(fights+" 场见易伤 / 虚弱", [vulnerable,weak].map(p=>(100*p).toFixed(1)+"%").join(" / "))
}
const current = pools[0];
// 现行命令来源，普通三张、罕见四张、稀有一张。对比同池中缺少解决他们的情况。
for(const issuers of [[2,4,1],[3,4,1]]) {
  const rate=evaluate(current,issuers,[0,0,0],6)[0];
  console.log("前六场见发令牌",issuers.join("/"),(rate*100).toFixed(1)+"%");
}
for(const pool of pools) {
  console.log(pool.label,"见化劲来源 / 见发劲 / 能各拿一张")
  for(const n of [1,3,6]) {
    const values=[...evaluate(pool,pool.shield,pool.release,n)]
    if(n===1) assert(values[2]===0)
    console.log(n+" 场",values.map(x=>(100*x).toFixed(1)+"%").join(" / "))
  }
}

// 下列旧样本只衡量完整化解。部分抵挡也能蓄劲，不计入此处的完整化解概率。
// 历史样本用旧版 12 张初始（无发劲），加入指定奖励。敌人第一回合单击 8。
// 假设本回合至多用两费化劲；除特别标明保留外起手的发劲牌照常弃掉，
// 下一回合只看能否抽到至少一张发劲牌，不模拟击杀与其他牌的效果。
function choose(n,k) {
  if(k<0 || k>n) return 0
  let result=1
  for(let i=1;i<=k;i++) result=result*(n+1-i)/i
  return result
}
function twoTurns(extras,releases,retain) {
  const n=12+extras.length+releases
  const ways=choose(n,5)
  let covered=0,usable=0
  // 分别枚举起手是否抽到初始化劲和每张额外化劲牌。
  const shields=[[1,6],...extras]
  for(let mask=0;mask<2**shields.length;mask++){
    const hand=shields.filter((_,i)=>mask & (1<<i))
    let best=0,draw=0
    for(let subset=1;subset<2**hand.length;subset++){
      const played=hand.filter((_,i)=>subset & (1<<i))
      if(played.reduce((s,c)=>s+c[0],0)>2)continue
      const block=played.reduce((s,c)=>s+c[1],0)
      if(block>=8){
        best=1
        if(played.includes(shields[0]))draw=1
      }
    }
    if(!best)continue
    for(let early=0;early<=releases;early++){
      // 其余 11 张起始牌都不能提供化劲。
      const weight=choose(11,5-hand.length-early)*choose(releases,early)/ways
      covered+=weight
      const miss=retain && early>0 ? 0 : choose(n-5-releases+early,5+draw)/choose(n-5,5+draw)
      usable+=weight*(1-miss)
    }
  }
  assert(usable<=covered && covered<=1+1e-9)
  return [covered,usable]
}
for(const [name,extras,r,retain] of [
  ["只拿借力打力",[],1],["再拿陪练（只算起手化劲）",[[0,2]],1],
  ["再拿顺水推舟",[[2,14]],1],["再拿卸力",[[1,8]],1],
  ["卸力加一张可保留的发劲牌",[[1,8]],1,true],["拿两张卸力",[[1,8],[1,8]],1],["两张卸力和两张发劲",[[1,8],[1,8]],2]
]){
  console.log(name,"完整化解 / 同时下回合有发劲牌",twoTurns(extras,r,retain).map(x=>(100*x).toFixed(1)+"%").join(" / "))
}

// 20 张混合牌组，全牌重新洗匀时随机抽 5 张。只比较开启模式对散手的影响，不模拟能量。
const sample=[
  ...Array(5).fill("打击"),...Array(5).fill("防御"),"化劲","发劲",
  "陪练","顺水推舟","借力打力","殃及池鱼","断骨飞踢","无痛无惧","飞石脱手","扫堂腿"
]
for(const active of [false,true]){
  const affected=sample.filter(card=>active && ["发劲","借力打力","殃及池鱼","化劲","陪练","顺水推舟"].includes(card))
  const count=affected.length
  const prob=1-choose(sample.length-count,5)/choose(sample.length,5)
  console.log((active?"狂战士":"常态")+"，散手效果受限",count,"张，五张中至少一张受限",(100*prob).toFixed(1)+"%，平均受限",5*count/sample.length)
}
