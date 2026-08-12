# More Create Burners With Ember Burner（余烬燃烧室）

**[English](README_EN.md)**

一款 **NeoForge 1.21.1** 模组，为 **Create 机械动力** 添加一个以 **Embers Re-Ignited** 余烬能量驱动的燃烧室：**余烬燃烧室（Ember Burner）**。

它是 **More Burners** 的扩展附属模组，继承其燃烧室框架（`BaseBurnerBlock` / `BaseBurnerBlockEntity`），可作为 Create 的工作盆、锅炉等一切需要热源的机器供热，替代 Blaze Burner。

## 功能特性

- **余烬驱动**：燃烧室消耗余烬能量（Ember Energy）逐步升温，提供 Create 标准热量（微燃 → 燃烧 → 炽热），燃起后同样可以为锅炉提供满额热量；
- **超大容量**：余烬容量 6000 点，每 tick 消耗 1 点余烬（无余烬时停止加热并逐渐冷却）；
- **余烬互联**：水平相邻的多个余烬燃烧室会自动均衡余烬储量，保证阵列均匀供能；
- **风箱联动**：与【大气风箱】（Atmospheric Bellows）配合可突破热量上限：
  | 风箱位置 | 最高热量 | 加热/冷却速度 |
  |---|---|---|
  | 无风箱 | 300 | ×1 |
  | 相邻（正对） | 400（可达到超级加热/炽热） | ×2 |
  | 距离 1 格（隔方块朝向） | 340 | ×1 |
- **任意面输入**：余烬能量可通过 Embers 的余烬接收器（Ember Receptor）从四个水平方向输入；
- **信息显示**：支持 Create 工程眼镜（Goggles）查看每秒余烬消耗，支持 Embers 仪表（Dial）读取当前/最高热量；
- **遮盖判定**：顶部被方块遮盖时停止冒出粒子火花（遮盖方块列表可随 More Burners 客户端配置调整）；
- **双语言**：内置简体中文（余烬燃烧室）与英文（Ember Burner）语言文件。

## 配置文件

所有数值均可通过 **`config/morecreateburnerswithemberburner-common.toml`** 调整，**修改后无需重启游戏，保存即生效**：

| 配置项 | 默认值 | 说明 |
|---|---|---|
| `[ember_burner] max_capacity` | 6000.0 | 余烬能量最大容量 |
| `ember_cost` | 1.0 | 每 tick 消耗的余烬量 |
| `heating_rate` | 1.5 | 消耗余烬时每秒获得的热量 |
| `cooling_rate` | 1.0 | 余烬耗尽时每秒流失的热量 |
| `rate_multiplier` | 2.0 | 相邻风箱时加热/冷却倍率 |
| `max_heat` | 300.0 | 无风箱时的最高热量 |
| `max_heat_1` | 400.0 | 相邻风箱时的最高热量 |
| `max_heat_2` | 340.0 | 隔一格风箱时的最高热量 |

## 依赖模组

| 模组 | 版本 | 类型 |
|---|---|---|
| NeoForge | 21.1.244+（MC 1.21.1） | 必需 |
| Create 机械动力 | 6.0.10+ | 必需 |
| More Burners | 1.21.1-0.3.6+ | 必需 |
| Embers Re-Ignited | 1.21.1-1.5.7+ | 必需 |

## 获取方式

### 合成配方

在普通工作台（Crafting Table）中按以下图案合成：

```
晨曦石板    晨曦石板    晨曦石板    (c:plates/dawnstone ×3)
铁锭    空烈焰燃烧室    铁锭        (c:ingots/iron ×2 + create:empty_blaze_burner)
       机械核心                (embers:mechanical_core)
```

即：顶行 3 块晨曦石板，中间是空烈焰燃烧室，左右各 1 个铁锭，底部中央 1 个机械核心（`embers:mechanical_core`）。

### 创造模式

余烬燃烧室也可在创造模式物品栏的 **More Burners** 标签页中找到（与 More Burners 的其他燃烧室放在一起）。

## 从源码构建

```bash
# 1. 将上述依赖模组的 jar 放入项目根目录的 libs/ 文件夹
#    （create / flywheel / ponder / moreburners / embers-reignited，该目录已被 git 忽略）
# 2. 构建
./gradlew build
# 产物位于 build/libs/ 下
```

开发环境运行：

```bash
./gradlew runClient
```

## 许可证与致谢

- 本模组以 **MIT** 许可发布；
- 基于 **More Burners**（MIT，作者 DragonEgg）的燃烧室框架开发，并复用其方块模型与贴图资源，感谢原作者；
- 使用 **Create 机械动力**（MIT）的热源 API 与 **Embers Re-Ignited**（MIT）的余烬能量 API。