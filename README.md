# FreeResidence

给新手玩家免费领地的 Minecraft 插件，基于 **Purpur 1.21.1**，依赖 **Residence**。

## 功能

- 新手玩家可使用命令或道具领取一个 **10×10×10** 的免费领地
- 领地以玩家为中心生成，名称默认使用玩家名
- 每个玩家**只能领取一次**，数据持久化到本地 YAML 文件
- 领地数量达到上限时自动**返还道具**
- 支持**世界黑名单/白名单**，可禁止在下界/末地等世界使用
- 道具使用 PDC 标记，普通相同材质物品无法冒充

## 依赖

| 插件 | 版本 |
|------|------|
| [Purpur](https://purpurmc.org/) | 1.21.1 |
| [Residence](https://www.spigotmc.org/resources/residence.11480/) | 6.0.1.8+ |

## 安装

1. 确保服务器已安装 **Residence** 插件
2. 将 `FreeResidence.jar` 放入 `plugins/` 文件夹
3. 重启服务器或执行 `/reload`
4. 编辑 `plugins/FreeResidence/config.yml` 按需配置

## 命令

| 命令 | 说明 | 权限 |
|------|------|------|
| `/freeres` | 直接领取免费领地 | `freeresidence.use` |
| `/freeres give [玩家]` | 发放免费领地券 | `freeresidence.admin` |
| `/freeres reload` | 重载配置文件 | `freeresidence.admin` |
| `/freeres reset <玩家>` | 重置玩家领取状态 | `freeresidence.admin` |

别名：`/freeclaim` `/freec` `/fres`

## 权限

```yaml
freeresidence.use:     # 允许领取免费领地（默认所有人）
  default: true
freeresidence.admin:   # 管理员权限（默认 OP）
  default: op
```

## 配置 (`config.yml`)

```yaml
# 领地尺寸 (长 × 高 × 宽)
residence-size:
  x: 10
  y: 10
  z: 10

# 黑名单 - 禁止使用的世界
disabled-worlds:
  - world_nether
  - world_the_end

# 白名单 - 不为空时只允许这些世界
enabled-worlds: []

# 领地券道具
claim-item:
  material: GOLDEN_SHOVEL     # 材质
  name: "&6&l免费领地券 &7(右键使用)"
  lore:
    - "&7右键点击地面使用"
    - "&7在脚下生成一个 &e10x10x10 &7的免费领地"
  consume: true               # 使用后是否消耗

# 提示消息 (支持颜色代码 &)
messages:
  prefix: "&8[&6免费领地&8] &r"
  already-claimed: "&c你已经领取过免费领地了，每个玩家限领一次！"
  world-disabled: "&c这个世界不允许使用免费领地！"
  residence-limit-reached: "&c你的领地数量已达上限，物品已返还。"
  claim-success: "&a成功创建领地 &e{name} &a！范围: &e{size}"
  claim-failed: "&c领地创建失败！可能与已有领地重叠。物品已返还。"
  # ... 更多消息见配置文件
```

## 构建

```bash
# 使用 Gradle Wrapper
./gradlew build

# 或 Windows 下直接
gradlew.bat build
```

编译产物在 `build/FreeResidence.jar`。

## 工作流程

1. 管理员执行 `/freeres give <玩家>` 发放领地券，或玩家直接 `/freeres`
2. 检查：是否已领取 → 世界是否允许 → 领地上限
3. 调用 Residence API 以玩家脚下为中心创建领地
4. 成功则记录玩家 UUID，失败则返还道具并提示原因

## License

MIT
