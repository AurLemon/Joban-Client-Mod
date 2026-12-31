# JCM

先读 docs/README.md。只在涉及旧行为时查历史记录。用简体中文。

- 主线 mtr-4.1.0/1.21.1，upstream/2.2 只镜像原作者，修复放主线。
- 保留方块 ID、状态、NBT 和既有资源。客户端类只进客户端入口。
- 功能或兼容性改变时更新同一页说明，历史细节留在 Git。区分编译通过和游戏实测。
- 正式 Java 源集是 neoforge/src/{mod,runtime,shared}/java。compat 只编译共享层。冒烟脚本放 tests/smoke/，保留独立的 NeoForge 资源。
