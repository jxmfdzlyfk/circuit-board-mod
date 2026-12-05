# 红石电路板 · Circuit Board（Forge 1.20.1）

把一整套红石逻辑电路做进 **一块 2×2 方块大的电路板**里：在板子上画线路、插逻辑门零件，
板边会自动长出针脚，再用电线接到别的电路板、红石灯、门、活塞、红石粉上。

移植自 [xiaoshi54188/circuit-board](https://github.com/xiaoshi54188/circuit-board)（NeoForge 1.21.1 工程），
按 Forge 1.20.1 的 API 重写。源码结构与玩法与原工程一致。

- 目标：Minecraft **1.20.1** + Forge **47.2.0**，JDK 17
- 产物：`build/libs/circuit_board-1.0.0.jar`

## 玩法

- **电路板**：占 2×2 个方块。点地面平放，点墙竖贴。
- **面板**：空手右键板子打开面板。左键拖动画线路，右键擦掉；线路画到板边就在那一面长出一根针脚。
- **逻辑门与零件（15 种物品）**：
  电容、二极管、三极管、电阻、开关、非门、延迟器、计时器、
  **与门、或门、与非门、或非门、异或门、同或门**；另有跳线、飞线、电线、复制电路板。
  面板里每种零件都有一句提示说清它怎么导通。
  - 与门 / 或门：箭头左右两侧是输入，箭头那一面是输出。
  - 与非 / 或非 / 异或 / 同或：同样两入一出，按对应真值表导通。
  - 非门：箭头那一面一直通电，直到背后也被通电。
- **针脚**：既能输出也能输入，板子自己判断方向。
- **接线**：拿电线右键板子 → 打开「选针脚」面板，挑一根针脚，关掉面板后再右键目标方块（32 格内）。
  电线接到普通方块上时会自动在旁边装一个接线端子，有电就朝四周发红石信号 15。
- **跳线 / 飞线**：跳线右键两个方块拉一根双向通电的铜线；飞线在面板里点两格跨接。
- **复制电路板**：蹲下右键一块画好的板子，复制出一份「N号电路板复制品1、2、3…」。
- **拆线**：空手右键端子打开面板，左键点一根线先变红，再点一次才删掉，右键取消。

## 从源码构建

工程内自带工具链（`.toolchain/`：Gradle 8.1.1 + 已反编译好的 Minecraft / Forge 缓存），
依赖已下载完，重建一次约 2 分钟：

```bash
export JAVA_HOME=/data/user/0/com.dsh.webview/files/termux/usr/lib/jvm/java-17-openjdk
export TMPDIR=$PWD/.toolchain/tmp
export GRADLE_USER_HOME=$PWD/.toolchain/gradle-home
export GRADLE_OPTS="-Dorg.gradle.native=false"      # Android 上加载不了 Gradle 的 native 库
sh .toolchain/gradle-8.1.1/bin/gradle build --no-daemon --max-workers=1
```

产物在 `build/libs/`。

> 本机（Android）特有的两处坑：Gradle 的 `libnative-platform.so` 在 Android 上加载不了，
> 必须带 `-Dorg.gradle.native=false`；sdcard 文件系统没有执行权限位，所以用 `sh` 来跑 gradle 脚本，
> 不能直接 `./gradlew`。内存有限，`gradle.properties` 里把构建 JVM 限制在 900m。

## 目录结构

```
src/main/java/cn/blockforge/generated/circuitboard/
├── GeneratedMod.java              模组入口（注册 + 网络）
├── ModRegistry.java               方块 / 物品 / 方块实体 / 创造栏
├── ModNetwork.java                SimpleChannel 网络（7 种包）
├── CircuitBoardBlock(Entity).java  电路板方块与数据、逻辑门传播
├── WireTerminalBlock(Entity).java  接线端子
├── BoardData / BoardDesign / BoardPart / BoardNumbers / CableColors / LinkSupport
├── *_Payload.java                 客户端 ↔ 服务端的包
├── CopperWireItem / JumperItem / CircuitPartItem / CopyBoardItem / BoardItem
└── client/                        面板界面、渲染器、导线几何
```

## 相对原工程的移植改动

| 位置 | 1.21.1 (NeoForge) | 1.20.1 (Forge) |
| --- | --- | --- |
| 模组入口 | 构造注入 `IEventBus` | `FMLJavaModLoadingContext.get().getModEventBus()` |
| 注册表 | `DeferredRegister.Blocks/Items` + `registerBlock/registerItem` | `DeferredRegister.create(ForgeRegistries.*)` + `register` |
| 网络 | `CustomPacketPayload` + `StreamCodec` + `RegisterPayloadHandlersEvent` | `SimpleChannel`（`messageBuilder` 手写 encode/decode） |
| 物品数据 | `DataComponents.CUSTOM_DATA` | `ItemStack#getOrCreateTag` |
| 存档计数 | `SavedData.Factory` + `HolderLookup.Provider` | `computeIfAbsent(loader, supplier, name)` |
| 方块实体存档 | `saveAdditional(tag, registries)` / `loadAdditional` | `saveAdditional(tag)` / `load(tag)` |
| 方块交互 | `useWithoutItem` + `useItemOn`（`ItemInteractionResult`） | 统一的 `use(...)`（`InteractionResult`） |
| 物品提示 | `appendHoverText(stack, TooltipContext, ...)` | `appendHoverText(stack, Level, ...)` |
| 滚轮事件 | `mouseScrolled(x, y, scrollX, scrollY)` | `mouseScrolled(x, y, scrollY)` |
| 顶点写入 | `addVertex/setColor/setUv/setOverlay/setLight/setNormal` | `vertex/color/uv/overlayCoords/uv2/normal` |
| 元数据 | `META-INF/neoforge.mods.toml`（`type="required"`） | `META-INF/mods.toml`（`mandatory=true`） |
| 资源包格式 | `pack_format` 34 | `pack_format` 15 |

## 许可证

原工程 MIT；本移植沿用 MIT。
