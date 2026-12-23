<div align="center">

# Tinkers Mattock Harvest (`mattock-harvest`)

**匠魂鹤嘴锄 × Quark 范围收割联动与掉落物磁吸 / Tinkers' Construct Mattock × Quark tiered hoe-harvesting & drop magnet**

**简体中文** | [English](#english)

[![Release](https://img.shields.io/github/v/release/WanderingLea/mattock-harvest?include_prereleases&style=flat-square&logo=github&label=Release&color=0078D7)](https://github.com/WanderingLea/mattock-harvest/releases)
[![License](https://img.shields.io/github/license/WanderingLea/mattock-harvest?style=flat-square&logo=gnu&logoColor=white&label=License&color=2D2D2D)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A?style=flat-square&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Loader](https://img.shields.io/badge/Loader-Forge%2047%2B-1F4E79?style=flat-square&logo=curseforge&logoColor=white)](https://files.minecraftforge.net/)

[![Tinkers' Construct](https://img.shields.io/badge/Tinkers%27%20Construct-3.12%2B-107C10?style=flat-square&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct)
[![Quark](https://img.shields.io/badge/Quark-4.0%2B-008272?style=flat-square&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/quark)
[![Co-developed with Google Gemini](https://img.shields.io/badge/Co--developed%20with-Google%20Gemini-8E75B2?style=flat-square&logo=googlegemini&logoColor=white)](https://github.com/apps/gemini-code-assist)

</div>

---

## 简体中文

为 **Minecraft 1.20.1 (Forge)** 打通 **匠魂（Tinkers' Construct）鹤嘴锄（Mattock）** 与 **夸克（Quark）锄头范围收割（Hoe Harvesting）** 的联动兼容模组，并附带类似连锁挖矿的收割掉落物磁吸功能。

- **当前版本**：`v1.1.0`
- **代码仓库**：[WanderingLea/mattock-harvest](https://github.com/WanderingLea/mattock-harvest)
- **开源协议**：**GNU GPL-3.0-or-later**（[LICENSE](LICENSE)），附第 7 条链接例外（[LINKING-EXCEPTION.md](LINKING-EXCEPTION.md)）
- **贡献者**：[鲤愚 (WanderingLea)](https://github.com/WanderingLea)、[Gemini Code Assist](https://github.com/apps/gemini-code-assist)

### 核心特性

- **匠魂鹤嘴锄原生支持 Quark 范围收割**
  - 按匠魂工具头部的**材质挖掘等级**动态映射 Quark 收割范围（公式为 `(2 * radius - 1) × (2 * radius - 1)`）：
    - 木 / 金 / 石 / 铁级材料：默认 `radius = 2`（**3×3**）
    - 钻石级材料（钴、黏液钢、钢、青铜、玫瑰金、黄铜等）：默认 `radius = 3`（**5×5**）
    - 下界合金及以上材料（玛玉灵、赫帕提兹、女王黏液、余烬黏液等）：默认 `radius = 4`（**7×7**）
  - 支持多头部部件聚合策略：`MAX`（默认，取最高级，与匠魂面板一致）、`MIN`（取最低级）、`PRIMARY`（仅主头部）
  - 支持配置是否计入强化词条提升的挖掘等级（`IncludeModifierHarvestTier`），并可自定义 `SupportedTools` 列表扩展至其他匠魂工具
- **收割掉落物自动磁吸（Drop Magnet）**
  - 使用 Quark 右键单格收割（Simple Harvest）或锄头范围收割（Hoe Harvesting）时，将作物掉落物直接拉至玩家脚下并设为 `0` 拾取延迟，体验接近连锁挖矿，不再满地捡种子
  - 可配置全局生效（原版锄头、匠魂镰刀/鹤嘴锄均生效）或仅对 `SupportedTools` 生效

### 安装与运行环境

- **Minecraft**：`1.20.1`
- **加载器**：Forge `47+`（测试环境 `47.4.28`）
- **生效端**：服务端安装即可生效（配置了 `IGNORE_ALL_VERSION`，客户端不装也能进服，也可双端安装）
- **联动模组**：Quark `4.0+`（Zeta）+ Tinkers' Construct `3.12+`（Mantle）
- 配置文件：`config/mattock_harvest-common.toml`

### 从源码构建

需要 **JDK 17**、本地 Forge 1.20.1 服务端 `libraries` 目录，以及包含 `TConstruct`、`Mantle`、`Quark`、`Zeta` 的 `mods` 目录：

```powershell
.\build.ps1 -LibrariesDir "path\to\server\libraries" -ModsDir "path\to\mods"
```

### 开源协议与致谢

- **开源协议**：本项目遵循 **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)**，详见 [LICENSE](LICENSE)，并附带针对 Minecraft、Forge 及第三方模组（含 Quark / Zeta）运行时链接的 **GPLv3 第 7 条附加许可（[LINKING-EXCEPTION.md](LINKING-EXCEPTION.md)）**。本仓库仅包含独立编写的联动源码，不包含任何第三方模组源码或资源。
- **开发者与贡献者**：[鲤愚 (WanderingLea)](https://github.com/WanderingLea)、[Gemini Code Assist](https://github.com/apps/gemini-code-assist)。
- **致谢**：感谢 Tinkers' Construct (Slime Knights)、Quark / Zeta (VazkiiMods) 与 Minecraft Forge 社区。

---

<a id="english"></a>

## English

A **Minecraft 1.20.1 (Forge)** integration mod adding **Quark Hoe Harvesting** support to **Tinkers' Construct Mattocks**, with harvest area scaling by head material mining tier and a vein-mining-style crop drop magnet.

- **Current Version**: `v1.1.0`
- **Repository**: [WanderingLea/mattock-harvest](https://github.com/WanderingLea/mattock-harvest)
- **License**: **GNU GPL-3.0-or-later** ([LICENSE](LICENSE)) with Section 7 Linking Exception ([LINKING-EXCEPTION.md](LINKING-EXCEPTION.md))
- **Contributors**: [WanderingLea](https://github.com/WanderingLea), [Gemini Code Assist](https://github.com/apps/gemini-code-assist)

### Features

- **Tier-Scaled Quark Hoe Harvesting for Tinkers' Mattock**
  - Resolves harvest radius dynamically from the Tinkers' tool head mining tier (Quark area formula: `(2 * radius - 1) × (2 * radius - 1)`):
    - Wood / Gold / Stone / Iron tier: default `radius = 2` (**3×3**)
    - Diamond tier (Cobalt, Slimesteel, Steel, Bronze, Rose Gold, Brass, etc.): default `radius = 3` (**5×5**)
    - Netherite+ tier (Manyullyn, Hepatizon, Queen's Slime, Cinderslime, etc.): default `radius = 4` (**7×7**)
  - Configurable multi-head aggregation (`MAX`, `MIN`, `PRIMARY`), optional modifier harvest-tier inclusion (`IncludeModifierHarvestTier`), and customizable `SupportedTools` ID list.
- **Harvest Drop Magnet**
  - Pulls crop drops produced by Quark's `SimpleHarvestModule` and `HoeHarvestingModule` directly to the harvesting player with zero pickup delay (`ZeroPickupDelay`).
  - Configurable to work for all Quark harvests by default or restricted to `SupportedTools`.

### Requirements & Installation

- **Minecraft**: `1.20.1`
- **Mod Loader**: Forge `47+` (tested on `47.4.28`)
- **Side**: Server-side compatible (`displayTest="IGNORE_ALL_VERSION"`; optional on client)
- **Target Mods**: Quark `4.0+` (Zeta) & Tinkers' Construct `3.12+` (Mantle)
- Config file: `config/mattock_harvest-common.toml`

### Building from Source

Requires **JDK 17**, a local Forge 1.20.1 server `libraries` directory, and a `mods` directory containing `TConstruct`, `Mantle`, `Quark`, and `Zeta`:

```powershell
.\build.ps1 -LibrariesDir "path\to\server\libraries" -ModsDir "path\to\mods"
```

### License & Credits

- **License**: **GNU General Public License v3.0 or later** ([LICENSE](LICENSE)), with an **Additional Permission under GPLv3 Section 7** ([LINKING-EXCEPTION.md](LINKING-EXCEPTION.md)) permitting linking and runtime combination with Minecraft, Minecraft Forge, and independent third-party mods (including Quark and Zeta). No third-party source code or assets are bundled.
- **Contributors**: [WanderingLea](https://github.com/WanderingLea), [Gemini Code Assist](https://github.com/apps/gemini-code-assist).
