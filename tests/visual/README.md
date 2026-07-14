# NeoForge Visual Smoke

The visual smoke uses a disposable NeoForge single-player world and a load-time
datapack to place the four migrated addons at fixed coordinates. The source
save is never used as the write target. Screenshots are evidence for rendering
only; GameTest and server probes remain authoritative for block state and
interaction behavior.

Run `tests/visual/run-neoforge-visual-smoke.sh` after building the NeoForge
artifact. Set `VISUAL_WORLD` to the name of an isolated test save when the
default `New World` is not available.
