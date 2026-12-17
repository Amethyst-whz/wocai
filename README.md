# 我才 · wocai

《我才不会被女孩子欺负呢》同人角色 Mod，适用于《杀戮尖塔》一代。当前为叶麟开发原型 0.1.0。

叶麟初始拥有 75 点生命、3 点能量、5 张叶麟打击、5 张防御和 1 张化劲。初始遗物「擎天柱大哥」在战斗开始时提供 4 点金属化。头像、卡图和角色动画仍有占位内容。狂战士、伙伴连携与专属事件尚在设计中。

## 在 IDEA 中构建

1. 安装 JDK 8，使用 Maven 3.9。确保 Steam 已安装游戏，并订阅 ModTheSpire、BaseMod 和 StSLib。游戏与前置依赖应在同一 Steam 库。
2. Windows 默认使用 C:/Program Files (x86)/Steam/steamapps。若路径不同，在项目根目录创建 .mvn/maven.config，单独写一行 `-Dsteam.windows=你的Steam库/steamapps`，使用绝对路径和正斜杠。该配置仅保留在本机。
3. 打开 pom.xml 作为 Maven 项目，导入后选择 JDK 8。运行 `mvn clean package` 仅生成 target/wocai.jar。运行 `mvn clean verify` 会额外复制到游戏 mods 目录，覆盖同名文件。
4. 用 ModTheSpire 启动，勾选 BaseMod、StSLib 和我才。请勿同时启用旧 basicmod.jar。旧原型的卡牌和遗物 ID 已变更，建议另开新局，先备份旧存档。

## 设计档案

- [0.4 · 纸条的背面](docs/wocai-choice-v04.md) 优先于 0.3 的自动救援方案。
- [0.3 · 并肩作战](docs/wocai-team-v03.md) 记录六人连携与遗物方案。
- [0.2 · 伙伴资料和数值牌](docs/wocai-companions.md) 保留早期候选设计。
- [0.1 · 叶麟设计草案](docs/wocai-design.md) 记录最初方向。

新增内容时同步更新 src/main/resources/wocai/localization/zhs 下的文本。新卡请记录费用、目标、效果、升级和触发时机。事件请记录出现条件、选项、代价和重复触发规则。

基于 [Alchyr/BasicMod](https://github.com/Alchyr/BasicMod) 开发。模板许可见 [LICENSE](LICENSE)。仓库不含原著全文、游戏本体和前置依赖。
