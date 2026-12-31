## Repo Notes

- 使用简体中文回复。
- 当前工作目录：`/home/aurlemon/code/Joban-Client-Mod`
- 当前迁移重点：`NeoForge 1.21.1 + MTR 4.1.0-beta.2`

## Branch / Upstream

- `origin`：
  - `git@github.com:AurLemon/Joban-Client-Mod.git`
- `upstream`：
  - `git@github.com:DistrictOfJoban/Joban-Client-Mod.git`

当前分支关系：

- 当前工作分支：`mtr-4.1.0/1.21.1`
- 当前 HEAD：
  - `1ca3648a4da4618f092f4406ae834fc8b33d08c4`
  - `PIDS Scripting: Add naturalLight()`
- 当前分支与 `upstream/2.2` 指向同一提交：
  - `1ca3648a4da4618f092f4406ae834fc8b33d08c4`
- `upstream/main` 当前在：
  - `e0a02600`
  - `Merge v2.2`
- 当前分支与 `upstream/main` 的 merge-base：
  - `c49bd08c5f5661bab85f7e30cb9d6e8ab50923b6`
  - `Fix Forge Mixins not working`

## What This Migration Is Based On

- NeoForge 迁移当前是基于 `upstream/2.2` 这一线继续改的。
- 可以直接理解为：
  - 代码语义基线主要来自 `1ca3648a4da4618f092f4406ae834fc8b33d08c4`
  - 然后在本地工作树上继续追加 `NeoForge 1.21.1` 迁移改动
- 不要把 `upstream/main` 当成当前迁移线的直接代码基线。

## Current NeoForge Layout

当前 `neoforge/src` 现在采用下面这套结构：

- `src/main`
- `src/mod`
- `src/runtime`
- `src/shared`
- `src/test`

注意：

- `src/mod` 是当前 NeoForge 1.21.1 的主要实现面，里面放方块、渲染、网络、GameTest、Mixin 和迁移中的资源。
- `src/shared` 是窄面兼容测试使用的共享逻辑。
- `src/runtime` 是 MTR scripting runtime 和运行时 patch。
- Gradle 默认编译 `src/mod + src/runtime + src/shared`。
- 如需只跑共享兼容面，使用 `-Pneoforge_source_set=compat`；这个模式只编译 `src/shared`，不要把它误认成真正的主实现结构。

## Testing / Smoke Scripts

测试与回归脚本已移动到：

- `tests/smoke/`

主要入口：

- `tests/smoke/run-all-smoke.sh`
- `tests/smoke/run-neoforge-client-headless.sh`
- `tests/smoke/run-youer-server-smoke.sh`
- `tests/smoke/run-youer-server-structure-smoke.sh`
- `tests/smoke/run-youer-server-runtime-smoke.sh`
- `tests/smoke/run-neoforge-tests.sh`
- `tests/smoke/run-neoforge-gametest.sh`
- `tests/smoke/sync-sandbox.sh`

`scripts/` 现在视为：

- 杂项目录
- 本地文件目录
- server jar 暂存目录

不要再把 smoke、runtime、同步脚本放回 `scripts/`。

当前 server jar fallback 路径：

- 优先：`/home/aurlemon/code/Joban-Client-Mod/youer-1.21.1-cb6ddeab-server.jar`
- fallback：`/home/aurlemon/code/Joban-Client-Mod/scripts/youer-1.21.1-cb6ddeab-server.jar`

## Runtime Truths Already Verified

以下不是推测，是已经在 sandbox 跑通过的事实：

- headless NeoForge client 可跑
- real server.jar runtime smoke 可跑
- vehicle runtime readiness 可跑
- `PIDS 1A` block entity 数据可写入 / 读回
- `PIDS projector` 数据可写入 / 读回
- 一批 Joban 方块在真实 server runtime 下可放置、可读取状态

最近一次关键证据包括：

- client:
  - `vehicleMappings=3`
  - `JCM client smoke pids runtime check: resolved=Central|12|Express`
- server:
  - `expectedCarId=sp1900_cab_1, loaded=true`
  - `RUNTIME_OK_PIDS_1A_BLOCK_ENTITY_DATA`
  - `RUNTIME_OK_PIDS_PROJECTOR_DATA`

## Current Biggest Gap

当前最大问题不是基础 API 兼容，而是：

- 真实内容迁移面仍然太薄

尤其是：

- 更多真实 vehicle scripts
- 更多真实 vehicle mappings
- object / eyecandy script
- 更大范围的 MTR4 custom resource 内容

换句话说：

- 基础兼容链已经打通
- 内容广度还不够

## Important Cautions For Future Agents

1. 不要把“能编译”“能注册”“smoke 通过”“真实内容完整可用”混成一回事。
2. 当前这条线可以先发“可用版”，但不能乱报“完全迁移完成”。
3. `mod` 和 `compat` 是两套不同目的的编译面。前者是当前可发包实现，后者只是共享兼容回归入口。
4. headless client / sandbox server / smoke 进程跑完后，要检查残留进程：
   - `forgeclientdev`
   - `runGameTestServer`
   - `Xvfb`
   - sandbox `server.jar`
5. 当前很多改动仍然在未提交工作树里，做任何进一步整理前先读 `git status`。
6. `docs/neoforge-migration-progress.md` 是面向人类的状态说明；这份 `AGENTS.md` 是给后来接手的人快速建立上下文。
7. 如果继续补内容，优先补 `vehicle script / mapping`、`eyecandy/object script`、`MTR4 custom resource`，这些才是当前真正的薄弱面。

## Recommended Next Steps

1. 继续以 `tests/smoke/` 为回归入口推进 NeoForge 迁移。
2. 继续补真实 MTR4 vehicle / object / script 内容。
3. 在内容面足够宽之后，再决定是否做更彻底的 NeoForge 目录结构 1:1 收敛。

## Misc

1. 如有更新，需要时刻更新项目内的 docs/ 和 AGENTS.md，避免过时。 

## Oxygen 2027-01-01

- 1.21.1 使用独立维护的 NeoForge 模型、字体与数据，setupFiles 跳过此版本。不要用 Fabric 资源覆盖。见 [PIDS 与方块验收](docs/oxygen-pids.md)。
- 非 PIDS 的定向装饰形状位于 JCMShapes 与各专用方块。修改时分开核对轮廓和实体碰撞。三段式立柱使用 lower、middle、upper，放置检查上方两格。

## Oxygen Phase 1（2027-01-01）

1.21.1 用 data/jsblock/recipe 与 loot_table/blocks、tags/item 与 tags/block。组合结构的掉落由主段条件控制，不能从 getDrops 返回不可修改的空列表。见 docs/oxygen-pids.md。
