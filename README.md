# Tweakeroo 后台挂机修复 / Tweakeroo GUI AFK Fix

[![Build](https://github.com/CNkiran/Tweakeroo-GUI-AFK-Fix/actions/workflows/build.yml/badge.svg)](https://github.com/CNkiran/Tweakeroo-GUI-AFK-Fix/actions/workflows/build.yml)
[![License](https://img.shields.io/badge/license-LGPL--3.0--only-blue.svg)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.2-brightgreen.svg)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/mod%20loader-Fabric-dbd0b4.svg)](https://fabricmc.net/)

[![icon](src/main/resources/assets/tweakeroo-gui-afk-fix/icon.png)](src/main/resources/assets/tweakeroo-gui-afk-fix/icon.png)

- **项目名 / Project**：Tweakeroo-GUI-AFK-Fix
- **名称 / Name**：Tweakeroo 后台挂机修复 (Tweakeroo GUI AFK Fix)
- **作者 / Author**：CNkiran
- **版本 / Version**：1.0.0
- **mod id**：`tweakeroo-gui-afk-fix`
- **适用 / Target**：Minecraft 26.2 + Fabric Loader + Tweakeroo 0.29.x + MaLiLib

让 Tweakeroo 的 **Periodic Attack / Periodic Use（自动左键 / 右键）** 在按下 Esc、打开任何 GUI
（背包、箱子等；聊天除外）时也继续自动点击，实现开着界面后台挂机。

**总开关已接入 Tweakeroo 的配置界面**，可以在游戏里直接勾选启用/停用。

> README 中的仓库地址默认按 `CNkiran/Tweakeroo-GUI-AFK-Fix` 编写；如果你的 GitHub 用户名不同，
> 请把徽章与链接里的 `CNkiran` 替换成你的用户名。

## 功能 / Features

- ✅ 打开 Esc / 背包 / 箱子等任意界面时，Tweakeroo 的自动左键、右键继续工作
- ✅ 支持 `Periodic Attack` / `Periodic Use` / `Periodic Hold Attack` / `Periodic Hold Use`
- ✅ 可选支持连续按住 `Hold Attack` / `Hold Use`（默认关闭）
- ✅ 总开关接入 Tweakeroo 配置界面（Disables 标签页），游戏内可开关
- ✅ 焦点在聊天/文本框时自动暂停，避免边打字边乱点（可配置）

## 原理

- Tweakeroo 的自动点击在 `MiscTweaks#doPeriodicClicks` 里有一个 `GuiUtils.getCurrentScreen() == null`
  的判断：只要当前有界面，就直接 `reset()` 停止点击。这就是「焦点必须在游戏里」的根本原因。
- 参考 [JohannesGoodbye/Auto-Attack](https://github.com/JohannesGoodbye/Auto-Attack) 的做法，本补丁不依赖
  「按键按下」状态，而是每个客户端 tick 直接调用 `Minecraft.startAttack()` / `Minecraft.startUseItem()`
  （也就是原版处理左键/右键点击的私有方法）。
- Minecraft 26.x 已不再混淆（官方类名直接可用），所以本模组无需映射、无需 remap，直接以 Mixin 补丁加载。

补丁会在每 tick 末尾（`Minecraft#tick` 的 `TAIL`）执行：

1. 仅当 `mc.gui.screen() != null`（有界面打开）、本补丁开关开启、且 Tweakeroo 对应开关开启时生效；
2. 清除原版在打开界面时每 tick 写入的 `missTime = 10000` 冷却戳（否则 `startAttack()` 会直接返回 false）；
3. 按 Tweakeroo 配置里的 `periodicAttackInterval` / `periodicUseInterval` 等间隔，直接触发攻击 / 使用。

## 依赖 / Requirements

| 依赖 | 版本 |
|---|---|
| Minecraft | 26.2 |
| Fabric Loader | ≥ 0.19.0 |
| [Tweakeroo](https://github.com/sakura-ryoko/tweakeroo) | ≥ 0.29.0（26.2 分支） |
| [MaLiLib](https://github.com/sakura-ryoko/malilib) | ≥ 0.29.0 |

## 安装 / Installation

1. 安装 Fabric Loader 与对应版本的 Tweakeroo + MaLiLib；
2. 把 `Tweakeroo-GUI-AFK-Fix-1.0.0.jar` 放进 `.minecraft/mods/`；
3. 启动游戏，在 Tweakeroo 里打开你要的 Periodic Attack / Use 开关。打开 Esc / 背包等界面后会自动继续点击。

## 在 Tweakeroo 界面里开关本功能

- 打开 Tweakeroo 配置界面（默认 `X + C`，或用 Mod Menu 进入 Tweakeroo），切到 **Disables（禁用）** 标签页；
- 列表底部会多出 **Afk Fix Enabled**（本补丁总开关），直接点击即可启用/停用，改完照常关闭界面即保存。
- 它同时也会出现在 **All（全部）** 标签页里。

> 说明：Tweakeroo 只给第三方「附加模组」开放了 `GuiConfigs#YEET_LIST`（即 Disables 列表）这一处可追加点，
> 因此本开关被放在 Disables 标签页下；这是 masa 系附加模组的官方接入方式。

## 配置 / Configuration

配置保存在 `config/tweakeroo-gui-afk-fix.json`（由 MaLiLib 的配置系统读写，与 Tweakeroo 配置一起保存）：

```json
{
  "AfkFix": {
    "afkFixEnabled": true,
    "afkFixSkipTypingScreens": true,
    "afkFixIncludeContinuousHoldTweaks": false
  }
}
```

- `afkFixEnabled`：本补丁总开关（同界面里的开关）。
- `afkFixSkipTypingScreens`：焦点在文本框（聊天、告示牌、书、搜索框等）时暂停点击，避免边打字边乱点。
- `afkFixIncludeContinuousHoldTweaks`：是否同时把 Tweakeroo 的「Hold Attack / Hold Use」连续按住也搬到
  界面里（每 tick 都会点，默认关闭）。

## 说明与限制 / Notes

- **多人服务器**：Esc / 打开界面不会暂停服务器，补丁正常挂机。
- **单人存档**：Esc 暂停会冻结整合服务器（原版行为），此时客户端 tick 也会停止，任何模组都无法点击，
  与本补丁无关。
- 聊天界面默认跳过（`afkFixSkipTypingScreens`），避免打字时触发攻击/使用。

## 从源码构建 / Building

需要 **JDK 25**。仓库自带 Gradle Wrapper：

```bash
# 由于许可证原因，Minecraft 26.2 客户端 jar 不在仓库中：
# 请把未混淆的 26.2 client.jar 放到 libs/minecraft-client.jar
./gradlew build
```

产物位于 `build/libs/Tweakeroo-GUI-AFK-Fix-1.0.0.jar`。

> CI 会自动从 Mojang 官方版本清单下载 26.2 客户端 jar 再构建，见
> [`.github/workflows/build.yml`](.github/workflows/build.yml)。

## 发布到 GitHub

见 [PUBLISHING.md](PUBLISHING.md)（创建仓库、推送 `main`、打 `v1.0.0` 标签自动发布 Release）。

## 致谢 / Credits

- [Tweakeroo](https://github.com/sakura-ryoko/tweakeroo) by masa / Sakura-Ryoko
- [Auto-Attack](https://github.com/JohannesGoodbye/Auto-Attack)（本补丁的直连点击思路参考）
- [Fabric](https://fabricmc.net/) 与 [MaLiLib](https://github.com/sakura-ryoko/malilib)

## 许可证 / License

本项目基于 **LGPL-3.0-only** 发布，详见 [LICENSE](LICENSE)。
