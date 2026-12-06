# InfinityExpansion · 天工开物维护版

本仓库 fork 自 [SlimefunGuguProject/InfinityExpansion](https://github.com/SlimefunGuguProject/InfinityExpansion)（原作者项目：[Riley31415/InfinityExpansion](https://github.com/Riley31415/InfinityExpansion)），基于上游 `4c4064a`。`tiangong` 分支是 MiaoMC「天工开物」服务器使用的版本，下方保留上游原有说明。

本版不是官方版本，问题请不要反馈给原作者或汉化仓库。物品 ID 未改，存档兼容。

## 相对上游的改动

### 修复
- **高级铁砧预览物品可被双击吸走（刷物品）**：状态槽里的预览物品没有写入说明，与真实产物完全相同；双击背包可把预览物品收走，ticker 每个粘液刻又会补上，可无限复制。现在写入预览说明并加 PDC 标记，预览物品不会与真实物品堆叠（上游 issue #34）。
- **存储单元信任展示槽里的物品（刷物品）**：存储的物品种类只记在界面展示槽，数量记在方块数据；两者不同步时（重启后显示有数量但没有物品，或缓存先于方块数据创建），往空的展示槽或输出槽塞入任意物品，即可把全部库存变成该物品。现在物品种类序列化到方块数据（`stored_item`），作为唯一依据，展示槽据此重建；数量大于 0 却不知道种类时重置并记录警告，方块数据读取之前不回写数量（上游 issue #33/#35/#39）。
- **存储单元的数量只在 ticker 里落盘**：放置已装物品的存储单元、界面存取和货运输入只改内存；下一次 tick 前区块卸载或服务器崩溃，会丢失存入的物品或撤销已完成的取出。现在数量一变就标记待写入，在界面操作后、放置载入后、每次 tick 结束、每个粘液刻周期的主线程扫描、区块卸载、世界保存和停服时写入，数量与菜单格子同批落盘。放置后 1 刻内破坏不再抛 NPE；缓存表改为并发安全。
- **按全服计数取模决定产出**：采石场、地理资源矿机、生物模拟室、自动农场与自动植树机、虚空收集者、石材工厂原来用附属的全服 tick 计数对 N 取模来决定是否产出；方块被降频跳过时，要么永远错过产出刻却照常扣电，要么每次都命中。现在每台机器在自己的方块数据里累计进度，按距上次被 tick 经过的游戏刻折算粘液刻补上（单次最多 1200 粘液刻，即 10 分钟），按实际结算的刻数扣电，电容不足时只结算付得起的部分；这些机器的电容提高到 20 刻耗电量。石材工厂保留每台独立的四段循环，虚空收集者产出后保留余数，进度键缺失时不再抛异常。
- **加工机器输出槽只放得下一部分时吞掉产物**：`EXTREME_FREEZER`、`DUST_EXTRACTOR`、`INGOT_FORMER` 等基于 InfinityLib `MachineBlock` 的机器，输出槽空间不足时仍会放入部分成品并扣掉全部原料，放不下的成品被丢弃。依赖改为 InfinityLib 维护版 `1.3.10-tiangong-20261204`，先确认能容纳整批再放入并扣料，随机产物只抽取一次。
- **无尽胸甲说明与实际效果不符**：说明写「生命提升 I」，实际效果是抗性提升 I。说明改为「抗性提升 I」。

### 调整
所有新值都可在 `config.yml` 的 `balance-options`、`quarry-options` 与新增的 `tiangong` 一节调整；原值、新值与理由见 [docs/balance-tiangong.md](docs/balance-tiangong.md)。

- **数值**：奇点成本倍率 1.0 → 4.0；五种振荡器命中率 0.5 → 0.25；虚空矿机每 10 粘液刻 6 个 → 每 20 粘液刻 3 个，耗电 3600 → 7200 J/粘液刻；无尽矿机每次 64 → 16 个，耗电 36000 → 72000 J/粘液刻；自动农场周期 ×2（300/60/12 → 600/120/24 粘液刻），自动植树机不变；无尽虚空收集者每个虚空粒所需进度 1024 → 4096；凋灵与末影龙生物芯片每 8 次模拟掉落 1 次，经验 32/96 → 8/24；虚空发电机 3000 → 1000、无尽发电机 60000 → 12000、无尽反应堆 120000 → 40000 J/粘液刻；冶炼炉中无尽锭配方的每种材料由 1 个改为 2 个，种类不变。
- **采石场限定世界**：基础、高级、虚空、无尽矿机只在 `tiangong.quarry.allowed-worlds` 列出的世界运转（默认 `tg_claims`、`tg_claims_nether`），地理资源矿机由 `tiangong.geo-quarry.world-restricted` 控制、默认同样限制。在其他世界可以放置，放置时提示「只能在矿权地块中运转」，界面显示原因，不产出也不耗电；未通电时同样显示该原因。列表留空即不限制。
- **科技层锁定**：无尽工作台、存储锻造台、生物芯片注入器自行匹配配方、不经过粘液科技的合成事件。合成前通过反射查询 MiaoSkyCore 的锁定接口，产物或任一粘液科技原料所属科技层未开放时拒绝合成并提示；未安装 MiaoSkyCore 或关闭 `tiangong.locks.respect-miaoskycore` 时照常合成。`plugin.yml` 增加软依赖 `MiaoSkyCore`。
- **自动更新**：`auto-update` 默认值改为 `false`。

### 兼容与构建
- 粘液科技依赖由 `com.github.StarWishsama:Slimefun4:2024.3` 改为 `com.github.SlimefunGuguProject:Slimefun4:master-277`（provided）。
- InfinityLib 依赖改为维护版 `com.github.SlimefunGuguProject:InfinityLib:1.3.10-tiangong-20261204`（shade 进本插件）。
- Lombok 1.18.32 → 1.18.36，以支持 JDK 21 构建。

## 验证
`src/test` 中的 `TickClockTest` 覆盖按方块补刻的换算：无降频、每两个周期 tick 一次、间隔抖动、单次补刻上限，以及时钟回退。其余改动未附自动化测试；冶炼炉按数量匹配与扣除无尽锭原料等实测结论记在 [docs/balance-tiangong.md](docs/balance-tiangong.md)。

## 构建
需要 JDK 21 与 Maven。先在 [McatMC/InfinityLib](https://github.com/McatMC/InfinityLib) 的 `tiangong` 分支执行 `mvn clean install`，把 `com.github.SlimefunGuguProject:InfinityLib:1.3.10-tiangong-20261204` 安装到本地仓库，再在本仓库执行：

```sh
mvn clean package
```

粘液科技依赖为 `com.github.SlimefunGuguProject:Slimefun4:master-277`（provided）。

## 许可证
沿用上游 GPL-3.0，见 LICENSE。

---

> 以下为上游原 README。

# InfinityExpansion 无尽贪婪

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
