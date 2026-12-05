# Changelog

本项目遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/) 格式，版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [1.2.1] - 2026-12-05

### Fixed

- 不再把本模组注册到 MaLiLib 的配置切换下拉框（mod 列表）中，只保留 Tweakeroo 配置界面里的「后台挂机修复」标签页，和 1.1.0 的显示方式一致。

## [1.2.0] - 2026-12-05

### Changed

- 升级到 Minecraft 26.3，适配 Tweakeroo 0.30.x / MaLiLib 0.30.x。

## [1.1.0] - 2026-12-01

### Added

- 在 Tweakeroo 配置界面新增独立标签页「后台挂机修复」（与「全部 / 通用 / 修复项 / 列表 / 功能开关 …」同一行），所有选项都能在游戏内直接操作。
- 同一页面也注册到 MaLiLib 的配置切换下拉框（`enableConfigSwitcher`），可从下拉框进入。
- 新增独立开关：`afkFixPeriodicAttack`、`afkFixPeriodicUse`、`afkFixHoldAttack`、`afkFixHoldUse`，可分别控制界面中的「周期性攻击/使用」与「持续攻击/使用」。

### Changed

- 不再向 Tweakeroo 的 Disables 标签页注入开关，改为使用本模组的独立页面。

## [1.0.1] - 2026-12-01

### Fixed

- 修复开启 Tweakeroo 的「持续使用 / 持续攻击」（Hold Use / Hold Attack）后，打开 GUI 仍无法持续右键/左键的问题。
- 移除了 `afkFixIncludeContinuousHoldTweaks` 开关：现在 `Hold Attack/Use` 与 Tweakeroo 开关联动，无需额外配置。

## [1.0.0] - 2026-12-01

### Added

- 让 Tweakeroo 的 **Periodic Attack / Periodic Use**（自动左键 / 右键）在按下 Esc 或打开任意 GUI 时继续工作。
- 通过 Mixin 在 `Minecraft#tick` 末尾直接调用 `startAttack()` / `startUseItem()`，并清除打开界面时写入的 `missTime = 10000` 冷却戳。
- 支持 Tweakeroo 的 `Periodic Attack/Use`、`Periodic Hold Attack/Use`，以及可选的 `Hold Attack/Use`（默认关闭）。
- 总开关接入 Tweakeroo 配置界面（Disables 标签页），游戏内可开关；配置由 MaLiLib 管理。
- 双语 mod 名称、图标、作者 CNkiran。

### Notes

- 多人服务器下正常挂机；单人存档按 Esc 会暂停整合服务器（原版行为），此时无法点击。
