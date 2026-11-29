# InfinityExpansion 无尽贪婪 · 天工开物修改版

> **这是「天工开物」服务器的修改版（无尽贪婪·天工版），不是官方版本。** 问题请不要反馈到原作者或汉化仓库。
>
> - 原作：Mooy1/InfinityExpansion（Copyright © Mooy1 / Riley31415 及贡献者）；汉化：SlimefunGuguProject/InfinityExpansion。
> - 许可证：GNU General Public License v3.0（见 `LICENSE`，原文未改）。本修改版同样以 GPL-3.0 发布；向任何拿到 jar 的人提供对应源码（本仓库 `tiangong-balance` 分支）。
> - 修改日期：2026-11 起；修改者：天工开物项目组。
>
> ### 与原版的差异（改动清单）
>
> 数值的原值、新值与理由见 [`docs/balance-tiangong.md`](docs/balance-tiangong.md)；全部可在 `config.yml` 的 `tiangong` 一节调整。物品 ID 未改，存档兼容。
>
> 1. 数值重调：奇点成本 ×4；虚空发电机 3000 → 1000 J；自动农场周期 ×2；虚空矿机、无尽矿机产出 ÷4、耗电 ×2；振荡器命中率 0.5 → 0.25；凋灵与末影龙生物芯片每 8 次模拟掉落 1 次、经验 ÷4；无尽虚空收集者周期 ×4；无尽发电机 60000 → 12000 J；无尽反应堆 120000 → 40000 J；无尽锭配方每种材料 ×2。
> 2. 采石场（基础/高级/虚空/无尽矿机）与地理资源矿机只在配置的世界（默认矿权地块 `tg_claims`、`tg_claims_nether`）运转。
> 3. 采石场、地理资源矿机、生物模拟室、自动农场/植树机、虚空收集者、石材工厂改为按方块累计进度，被跳过的粘液刻按经过的时间补上（单次最多 10 分钟），不再依赖全服计数取模。
> 4. 存储单元的数量变化即时落盘（界面存取、放置、区块卸载、世界保存、停服）。
> 5. 无尽工作台、存储锻造台、生物芯片注入器合成前检查 MiaoSkyCore 的科技层锁定（软依赖）。
> 6. 继承 `tiangong` 分支的两处刷物品修复：高级铁砧预览物品、存储单元信任展示槽物品。
> 7. 构建依赖改为汉化版粘液 `master-277`。

---

此附属增加了许多的游戏后期物品，比如需要消耗大量资源的"无尽锭"。无尽锭可以用来制作功能强大的装备与机器。

## 下载

[下载 InfinityExpansion](https://resources.guizhanss.com/plugin/InfinityExpansion)

## Bug/建议

提交新的issue, pull request, 或在Discord上联系我:@Riley#5911

如使用非官方版本，请在此仓库提交issue或pull request。

[加入 Slimefun 官方Discord频道](https://discord.gg/slimefun)  
[加入 Slimefun 附属社区频道](https://discord.gg/SqD3gg5SAU)

## 材质包

适用于本附属插件的资源包(需要 Optifine):

https://github.com/Mooy1/InfinityExpansion/releases/tag/v1

ybw0014 整合的资源包:

https://ybw0014.net/post/guizhancraft-resource-pack

## 更新日志

前往 [官方版介绍页面](https://github.com/Mooy1/InfinityExpansion#changelog) 查看。
