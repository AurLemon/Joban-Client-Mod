# NeoForge 1.21.1 迁移说明

这份文档记录的是 `Joban Client Mod` 在 `NeoForge 1.21.1 + MTR 4.1.0-beta.2` 这条线上目前到底做到了什么、是怎么做到的、现在哪些部分已经可以拿来上线、哪些部分仍然没有补齐。它不是给脚本看的，也不是给自动化流程打勾用的检查表，而是给后续维护者、服务器管理者和项目协作者看的现状说明。

先把结论放在前面。这个项目现在已经不是单纯“能编译”的状态，也不是那种只能在开发环境里看一眼启动日志就算迁移成功的状态。当前仓库可以稳定构建 NeoForge 1.21.1 的产物，已经补上了 headless client、sandbox 同步、真实 `server.jar` runtime smoke、结构放置验证和一部分 GameTest，因此可以证明一批和 MTR 强耦合的 Joban 功能已经真的跑起来了。现在最主要的短板已经不在“基础 API 到底能不能接上”，而在“真实内容面还不够宽”。换句话说，兼容链路已经打通，但真正迁进来的车辆脚本、映射、object script 和 MTR4 自定义资源仍然太少。

这轮迁移在仓库结构上做了几个刻意的收束。首先，NeoForge 代码已经独立在 `neoforge/` 子项目内维护，并且构建入口固定为 `:neoforge:build -Pminecraft_version=1.21.1`。其次，之前用于表示“过渡实现”的 `mvp` 目录名已经移除。现在 `neoforge/src` 里的主要实现面叫 `src/mod`，运行时脚本与 MTR scripting patch 仍然放在 `src/runtime`，共享帮助逻辑仍然放在 `src/shared`。这样做的原因很直接：`mvp` 这个名字已经不再符合仓库现状，它会让后来接手的人误以为这还是一次临时试验，而不是已经具备上线价值的实现。与此同时，原来脚本里那个叫 `main` 的窄面兼容测试模式也改成了 `compat`。这个模式现在只用来编译 `src/shared` 这一层共享逻辑，作用是做小范围回归，不再冒充“主实现”。

这次整理还顺手把测试脚本从 `scripts/` 里藏到了 `tests/smoke/`。现在 `scripts/` 不再承担 smoke、runtime、同步这类对外可见的测试职责，只保留杂项和本地 `server.jar` 暂存用途。测试脚本迁走以后，脚本之间的相互调用路径、sandbox 内部路径、`ROOT_DIR` 的相对层级都已经按 `tests/smoke` 新位置重新接过一次。这样做不是表面清洁，而是为了把“项目正式结构”和“本地杂项目录”彻底分开，避免后面再出现把临时脚本误当项目主入口的情况。

构建和发版链路目前已经收敛到单线。GitHub Actions 只保留 NeoForge 1.21.1 这条构建和 release 流程，旧的 Fabric、Forge 矩阵已经从这个分支的 workflow 中拿掉。`build.yml` 和 `release.yml` 现在都围绕 NeoForge 产物工作，并且已经补上 `permissions`、`concurrency` 和 `timeout` 这些基础控制项。release workflow 也处理过多任务竞争同一个 GitHub Release 的问题，不再沿用多 loader 并发发布的旧思路。

在真正的运行证据上，目前至少有三条链已经成立。第一条是 headless client。仓库里有 `tests/smoke/run-neoforge-client-headless.sh`，它会在 WSL 和 sandbox 环境下拉起 NeoForge client，验证资源重载、车辆脚本加载、车辆映射加载和 PIDS 运行时文本解析是否正常。最近一次稳定日志里，可以看到 `vehicleScripts=1`、`vehicleMappings=3` 这样的统计，也能看到 PIDS runtime 解析结果已经给出明确文本，而不是停留在占位状态。这个结果说明 MTR4 自定义资源入口已经被读到，Joban 自己补上的兼容解析逻辑也真的在工作。

第二条是 dedicated server runtime。仓库里有 `tests/smoke/run-youer-server-runtime-smoke.sh`，它会接真实 `server.jar`、真实 MTR NeoForge 4.1.0-beta.2 和当前构建出来的 JCM jar，在 sandbox 里跑一个最小可用世界。这个 smoke 不只是启动一下服务器，它会直接做 `setblock`、`data merge block`、`data get block`，等待日志里出现明确的成功标记。最近已经确认过的标记包括 `RUNTIME_OK_SIGNAL_LIGHT_POWERED`、`RUNTIME_OK_FIRE_ALARM_TRIGGERED`、`RUNTIME_OK_AUTO_IRON_DOOR_VERIFIED_BY_GAMETEST`、`RUNTIME_OK_PIDS_1A_BLOCK_ENTITY_DATA`、`RUNTIME_OK_RV_PIDS_POLE_TOP_SLAB` 和 `RUNTIME_OK_PIDS_PROJECTOR_DATA`。这意味着至少有一批关键方块在真实 server runtime 下不是“能注册”，而是“能放、能写、能读、能协作”。

第三条是结构放置和 GameTest。`tests/smoke/run-youer-server-structure-smoke.sh` 会覆盖一批和方块放置、结构协作有关的真实用例，`tests/smoke/check-youer-structure-smoke-coverage.sh` 则会检查当前 NeoForge 注册的方块是否都被结构 smoke 提到。与此同时，`neoforge/src/mod/java/com/lx862/jcm/mod/gametest/` 下已经有 `PidsPlacementGameTests`、`AutoIronDoorGameTests`、`DirectPlacementGameTests`、`UtilityBlockGameTests` 等一批测试。现在已经有证据的协作面包括 `pids_1a`、`rv_pids`、`lcd_pids`、`pids_projector`、`rv_pids_pole`、`kcr_name_sign`、`station_name_standing`、多种 `signal_light_*` 以及一批告示牌和禁止类方块。也就是说，告示牌、PIDS 和一部分代表性方块现在确实已经能和 MTR 配合工作，这个结论不是猜出来的。

PIDS 相关能力是当前迁移里最接近“可实际使用”的部分之一。现在已经确认能工作的包括 `pids_1a`、`rv_pids`、`lcd_pids`、`pids_projector` 和 `rv_pids_pole`。除了方块本体能放置，它们的数据也能在 runtime 中写入和读回，包括默认 preset 初始化、行文本写入、平台编号写入，以及 projector 的 preset、scale 和 transform。更重要的是，动态占位符文本已经参与到运行时解析里，说明它不再是纯静态贴图式的“看起来像可用”。但这里仍然要把边界说清楚：目前确认的是主链路和一批代表性 preset，不是所有历史 preset、所有复杂脚本模板和所有 client render 表现都已经一项项回归完。

车辆和 MTR4 资源兼容方面，现在的情况比“完全不能用”要好得多，但也明显没有到“内容齐全”的程度。当前 MTR4 pending migration 入口可以被读取，至少已经接入了 `sp1900_cab_1`、`sp1900_cab_2`、`sp1900_trailer` 和 runtime smoke 用的车辆脚本。之前有一个关键兼容 bug 已经修掉了，那就是 `vehicles[].id` 不再被错误扩展成伪变体 id，类似 `sp1900_cab_1_cab_2` 这种假映射现在不会再出现。修完以后，headless client 日志里的 `vehicleMappings` 已经回到一个可信范围，server runtime 里也能验证 `expectedCarId=sp1900_cab_1` 的 readiness。这个结果说明车辆兼容链已经活了，但真实接入的车仍然太少，所以还不能把它描述成“车辆系统已完整迁移”。

如果要解释为什么 Joban 现在会比你记忆里的 MTR3 时代显得复杂，核心原因不在于“项目平白无故膨胀了”，而在于职责表面变多了。早期你感受到的主要是方块、告示牌和 PIDS，本质上是“功能对象”。现在迁移到 MTR4 后，除了这些功能对象本身，还必须补齐资源扫描、脚本入口、车辆映射、client runtime、server runtime、MTR 内部数据桥接和一部分渲染 patch，这些都是以前不必显式面对、现在却必须落到代码里的系统层责任。尤其是 JOBAN 这条线不是做一个孤立方块包，它里面有一部分功能天然依赖 MTR 的动态数据，所以一旦 MTRAPI、资源格式或者 runtime 链路变动，复杂度就会集中暴露出来。换个角度说，当前麻烦的地方不是“PIDS 为什么会显示字”，而是“这些字背后的车辆、站点、停靠、资源和脚本数据从哪里来、在 client 和 server 各自由谁负责、用什么格式穿过去”。

现阶段最需要警惕的误判，是把“基础兼容已打通”误说成“资源功能只差一点点”或者“只剩资源没迁”。这两个说法都不准确。准确的表述应该是，资源兼容系统本身已经在用，方块协作链也已经有运行证据，但真正迁入的内容面还太薄。当前真正缺的主要是更多真实 vehicle script、更多 vehicle mapping、更多 eyecandy 或 object script，以及更多 MTR4 custom resource 内容。如果这些真实内容不补，版本可以上线，但可用范围会明显受限，很多你在旧服里已经习惯存在的展示和车辆效果不会自己凭空恢复。

为了把这个状态维持在一个可持续推进的位置，当前仓库已经有一套比较明确的回归顺序。平时做日常验证时，先看 `tests/smoke/check-neoforge-resource-coverage.sh` 和 `tests/smoke/check-youer-structure-smoke-coverage.sh`，它们可以尽快发现方块注册面和资源覆盖面的缺口。随后用 `tests/smoke/sync-sandbox.sh` 同步 sandbox，再根据要验证的是 client、server 还是 GameTest，分别跑 `run-neoforge-client-headless.sh`、`run-youer-server-runtime-smoke.sh`、`run-youer-server-structure-smoke.sh` 或 `run-neoforge-gametest.sh`。如果只是验证共享帮助逻辑，就用 `run-neoforge-tests.sh compat` 跑窄面兼容测试；如果要验证当前 NeoForge 实现主线，就直接跑默认的 `run-neoforge-tests.sh`。这几条脚本的职责已经尽量拆开，目的是让后面补内容的人不要在一个超大的“一键脚本”里失去定位。

最后说当前可上线程度。以“服务器急着先上一个能用版本”为标准，这个仓库现在已经达到可以继续产包和做有限上线的程度。PIDS、projector、一批信号和告示牌方块、自动门、火警、车辆 readiness 这几类关键功能，都已经有真实运行证据，所以不是纸面迁移。但是如果目标改成“和旧项目一样内容齐全、所有资源都完整迁回、所有历史功能都能 1:1 对照恢复”，那还远没有结束。后续时间主要会花在内容面扩充，而不是继续证明 API 能不能接。对后续维护者来说，最现实的推进顺序仍然是先补最影响上线体验的车辆脚本和 MTR4 资源，再补 object 和 eyecandy，最后再考虑是否进一步把 NeoForge 目录结构收成和原项目更接近的 1:1 形式。
