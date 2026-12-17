# 我才 · wocai

《我才不会被女孩子欺负呢》同人角色 Mod，适用于《杀戮尖塔》一代。当前为叶麟开发原型 0.1.0。

叶麟初始拥有 75 点生命、3 点能量、5 张叶麟打击、5 张防御、1 张化劲和 1 张狂战士模式。初始遗物「擎天柱大哥」在战斗开始时提供 4 点金属化。头像、卡图和角色动画仍有占位内容。发劲、伙伴连携与专属事件尚未实装。

## 起始牌与验证

- 化劲（1 费技能）获得 6 / 9 点化劲格挡，按正常卡牌格挡计算敏捷和脆弱。血条只显示总格挡，优先扣除化劲。状态栏青色太极显示剩余化劲格挡，金色太极在下回合显示上回合成功次数，仅作记录。每完整挡住一段敌方普通攻击记一次，普通防御、金属化和药水不能补足判定。当回合首次成功时下回合额外抽 1 张，多张化劲共用一次奖励。卡牌不再保留或消耗。
- 狂战士模式（2 / 1 费能力）打出时清除虚弱、易伤、脆弱，并免疫后续施加的这三种状态。每个玩家回合结束时获得 1 点力量，打出当回合即可触发。胜利结算失去 3 / 2 点最大生命，最低保留 1 点。重复打出会分别累计收益与代价。红色气焰使用游戏的愤怒动画，不改变姿态或伤害倍率。
- 构建后运行 `java -cp "target/test-classes;target/classes" wocai.block.HuaJinChecks` 检查计数与额外抽牌条件（Windows）。游戏内可用 6 点化劲加 4 点金属化对照 8 点单击和 3×2 连击，预期分别为 0 次与 2 次成功，后者仅多抽 1 张。

## 在 IDEA 中构建

1. 安装 JDK 8，使用 Maven 3.9。确保 Steam 已安装游戏，并订阅 ModTheSpire、BaseMod 和 StSLib。游戏与前置依赖应在同一 Steam 库。
2. Windows 默认使用 C:/Program Files (x86)/Steam/steamapps。若路径不同，在项目根目录创建 .mvn/maven.config，单独写一行 `-Dsteam.windows=你的Steam库/steamapps`，使用绝对路径和正斜杠。该配置仅保留在本机。
3. 打开 pom.xml 作为 Maven 项目，导入后选择 JDK 8。运行 `mvn clean package` 仅生成 target/wocai.jar。运行 `mvn clean verify` 会额外复制到游戏 mods 目录，覆盖同名文件。
4. 用 ModTheSpire 启动，勾选 BaseMod、StSLib 和我才。请勿同时启用旧 basicmod.jar。旧原型的卡牌和遗物 ID 已变更，建议另开新局，先备份旧存档。

## 设计档案

先读 [关键对话与设计决策](docs/decisions.md)，其中汇总当前规则、取舍原因、未定方案与实测清单。下列版本是历史草稿。

- [0.4 · 纸条的背面](docs/wocai-choice-v04.md) 优先于 0.3 的自动救援方案。
- [0.3 · 并肩作战](docs/wocai-team-v03.md) 记录六人连携与遗物方案。
- [0.2 · 伙伴资料和数值牌](docs/wocai-companions.md) 保留早期候选设计。
- [0.1 · 叶麟设计草案](docs/wocai-design.md) 记录最初方向。

新增内容时同步更新 src/main/resources/wocai/localization/zhs 下的文本。新卡请记录费用、目标、效果、升级和触发时机。事件请记录出现条件、选项、代价和重复触发规则。

基于 [Alchyr/BasicMod](https://github.com/Alchyr/BasicMod) 开发。模板许可见 [LICENSE](LICENSE)。仓库不含原著全文、游戏本体和前置依赖。
