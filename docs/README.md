# Joban-Client-Mod

到站屏、车站设备、紧急按钮和迪士尼线站台门。资源包还可以用脚本绘制到站屏、车辆和装饰模型。

## 1.21.1 维护版

按钮新增 unpowered 状态，客户端和服务端须一起更新。内置 1A 保留原生绘制。模型支持 OBJ/MTL，其他格式及第三方脚本包未验。旧版轨道遮挡优化没有移植，沿用 MTR 自身裁剪。

正式 Java 源集为 neoforge/src 下的 mod、runtime、shared。资源在 main/resources 和 mod/resources。勿用 Fabric 资源覆盖。旧版验收按需查 [PIDS](oxygen-pids.md) 或 [迁移记录](neoforge-migration-progress.md)。

## 构建

JDK 21，NeoForge 1.21.1，编译基线为官方 MTR 4.1.0-beta.2。后续 Beta 可加载，升级时需复核接口。

```sh
bash gradlew -Pminecraft_version=1.21.1 setupFiles :neoforge:assemble
```

## 2.2.3 Compat 1（2027-01-01）

- 补齐 9 种呼叫和紧急按钮的红石输出，按下后 20 tick 复位。
- 修复操作员按钮刷子菜单、饮水机取水、紧急停车标志换向及优惠机和蝴蝶灯同步。
- 修复到站屏预设加载、车辆重复线路站序和脚本加速度换算，补齐 OBJ 模型与动态纹理接口。

[上游 v2.2](https://github.com/DistrictOfJoban/Joban-Client-Mod/tree/a7e409c1) 对应 upstream/2.2。本次已编译打包，游戏内回归待做。
