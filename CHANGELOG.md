# Changelog

本项目遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/) 格式，版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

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
