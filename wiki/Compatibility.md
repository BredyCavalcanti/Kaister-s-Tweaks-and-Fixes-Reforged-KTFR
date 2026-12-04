# Compatibility

This page lists the targeted fixes and optional integrations currently implemented in KTFR.

## Status legend

- **In-game tested** — the behavior has been reproduced and confirmed in Minecraft.
- **Implemented** — a targeted patch is present in the source; in-game confirmation is not recorded here.
- **Optional integration** — the target mod is not a required dependency of KTFR; its patch activates only when that mod is installed.

A successful CI build verifies compilation and archive structure only. It does not automatically promote an entry to **In-game tested**.

## Minecraft and loader support

| Minecraft | Loader | KTFR support |
|---|---|---|
| 1.20.1 | Forge | Supported |
| 1.21.1 | NeoForge | Supported |

The project is built as one multiloader universal JAR. Forge and NeoForge implementations are kept separate inside the archive.

## Compatibility matrix

| Target mod(s) | Minecraft / loader | Supported behavior | Status |
|---|---|---|---|
| Simply Bows + Infinity | 1.20.1 Forge; 1.21.1 NeoForge | Treats Infinity as infinite ammunition for Simply Bows bows; fired arrows cannot be picked up. | Implemented |
| Simply Bows + Endless Quiver | 1.20.1 Forge; 1.21.1 NeoForge | Treats Apothic Enchanting/Apotheosis Endless Quiver as infinite ammunition for Simply Bows bows; fired arrows cannot be picked up. | Implemented |
| Simply Bows + Relics quivers | 1.20.1 Forge; 1.21.1 NeoForge | Relics supplies its equipped quiver through the loader's projectile lookup event, which Simply Bows already uses; no KTFR mixin is required for this path. | **In-game tested on NeoForge**; Forge source path confirmed, in-game test pending |
| Simply Bows + Supplementaries quivers | 1.20.1 Forge; 1.21.1 NeoForge | Makes Supplementaries quiver ammunition available to Simply Bows. Uses the selected live arrow stack so normal ammunition consumption updates the real quiver; Forge lookup supports both legacy and newer Supplementaries APIs. | **In-game tested on NeoForge**; Forge implementation awaits in-game test |
| Simply Bows — Homing Arrow | 1.20.1 Forge; 1.21.1 NeoForge | Preserves potion effects from the source arrow when a Homing Arrow is created. | Implemented |
| Simply Bows — multi-projectile bows | 1.21.1 NeoForge | Applies Endless Quiver's infinite-ammunition behavior to custom ammunition checks, including the Ice Bow's multi-arrow path. | Implemented |
| Simple Storage Network | 1.20.1 Forge; 1.21.1 NeoForge | Fixes shift-crafting with stackable ingredients and crafting remainders. Only the required ingredient amount is consumed; unused ingredients remain in the grid and container items are returned to the player or dropped if the inventory is full. | Implemented |
| Curios | 1.20.1 Forge; 1.21.1 NeoForge | Guards `DynamicStackHandler` against invalid or stale slot indices when reading or writing previous slot contents. | Implemented |
| Legendary Tooltips + Relics | 1.21.1 NeoForge | Prevents a client tooltip crash caused by Legendary Tooltips referencing a Relics API package removed in the 1.21 line. The affected optional Relics tooltip decoration hook is safely disabled. | Implemented |
| GTBC SpellLib | 1.21.1 NeoForge | Makes the summon-health helper safe to call more than once by ignoring an already-present identical attribute modifier. | Implemented |
| Epic Fight: Avalon | 1.20.1 Forge; 1.21.1 NeoForge | Forge uses Avalon's native `yesman.epicfight.api.client.forgeevent.PrepareModelEvent`; no KTFR bridge is needed there. NeoForge uses the KTFR bridge for the legacy event expected by Avalon 21.12.6.2. | Forge API source-verified; NeoForge bridge implemented |
| Nightfall + Epic Fight — Yamato Dodge | 1.21.1 NeoForge | Provides Yamato Dodge with a dedicated registered integer jump counter, redirecting its access away from the problematic Epic Fight jump-count holder. | Implemented |
| Spore:SRP! | 1.21.1 NeoForge | If `EnvironmentEffectsHandler.onClientTick` reads a config value before NeoForge has loaded it, returns that value's declared default for the early read instead of crashing. | Implemented; in-game test pending |
| Spore:SRP! + Torchmaster | 1.21.1 NeoForge | Stops Spore-namespace natural spawn checks from bypassing Torchmaster's configured blocking-light entity filter and radius when Spore:SRP! approves the spawn position. | Implemented; in-game test pending |
| Client Tweaks + Balm | 1.20.1 Forge; 1.21.1 NeoForge | Returns Client Tweaks' declared defaults if its active Balm config is queried before the config-loading event completes. | Implemented |
| Torchmaster | 1.20.1 Forge; 1.21.1 NeoForge | Makes vanilla fences and walls connect to the Feral Flare Lantern when its facing points toward the fence or wall. The Forge 1.20.1 port is implemented; in-game test pending on that loader. | Implemented; NeoForge behavior confirmed in-game |
| Wings | 1.21.1 NeoForge | Prevents a brewing-stand input check from crashing when a tested item does not contain the `POTION_CONTENTS` data component. Items without potion contents are rejected as invalid inputs. Also renders avian wings with a no-cull render type so feather faces remain visible with Sodium-family renderers. | Implemented; in-game test pending |
| Wings + Epic Fight | 1.20.1 Forge; 1.21.1 NeoForge | Integrates Wings flight state with Epic Fight's player animation system, registers a dedicated wing-flight motion and animation on Forge, and attaches the Wings layer to Epic Fight's original player model. | Implemented; Forge in-game test pending |

## Integration details

### Simply Bows

KTFR extends Simply Bows' infinite-ammunition checks so enchanted bows can use Infinity-style ammunition behavior.

- **Infinity:** supported without changing vanilla Infinity's normal behavior.
- **Endless Quiver:** recognized as infinite ammunition. The enchantment registry ID differs by game line:
  - Forge 1.20.1: `apotheosis:endless_quiver`
  - NeoForge 1.21.1: `apothic_enchanting:endless_quiver`
- **Arrow pickup:** arrows fired with Infinity or Endless Quiver are marked as creative-only pickup.
- **Homing Arrows:** potion contents/effects are carried over from the source arrow.
- **Relics and Supplementaries quivers:** their arrow stacks are exposed to Simply Bows on NeoForge 1.21.1. Both integrations have been tested in-game.
- **Multi-projectile bows:** the NeoForge patch also covers the Ice Bow's custom infinite-ammunition check.

The quiver integrations do not make Relics or Supplementaries mandatory dependencies.

### Simple Storage Network

The shift-crafting patch addresses a stack-remainder bug: when a recipe consumes one item from a stack and returns a container, the entire ingredient stack must not be replaced by that container.

KTFR consumes one ingredient, keeps the remaining stack in the crafting grid, and returns the container item to the player's inventory. If it cannot fit, the container is dropped instead.

### Curios

The patch guards the previous-stack accessors in Curios' `DynamicStackHandler`. Invalid slot indices return an empty stack or skip the invalid write instead of throwing an index exception.

### Legendary Tooltips + Relics

On NeoForge 1.21.1, the optional Relics tooltip hook in the affected Legendary Tooltips integration refers to an outdated Relics API package. KTFR replaces that hook with a safe fallback to prevent the crash. This means that this specific Relics tooltip decoration is disabled while the patch is active.

### GTBC SpellLib

The summon-health helper can attempt to add an attribute modifier that is already present. KTFR checks for the modifier first and only adds it when missing.

### Epic Fight: Avalon

Avalon 21.12.6.2 was compiled against the older `yesman.epicfight.api.client.neoevent.PrepareModelEvent` package. KTFR supplies a compatibility class at that legacy name and forwards event data to Epic Fight's current `PREPARE_MODEL_TO_RENDER` hook. This is a compatibility bridge, not a bundled copy of Avalon or Epic Fight.

### Nightfall + Epic Fight — Yamato Dodge

KTFR includes a Nightfall-specific compatibility patch for Yamato Dodge on NeoForge 1.21.1.

- Registers a KTFR-owned skill-data key in Epic Fight's skill-data registry.
- Uses an integer codec and an initial value of `0`.
- Restricts the key to Nightfall's `YamatoDodge` skill.
- Redirects Yamato Dodge's accesses to Epic Fight's global `JUMP_COUNT` holder to the dedicated key.
- Does not replace or redirect Murasama Dodge's own Nightfall data key.

**Target versions:** Nightfall 3.4.0 and Epic Fight 21.17.3.1 on Minecraft 1.21.1 / NeoForge. Nightfall's required Avalon dependency must remain installed; KTFR does not replace it.

Nightfall's own metadata declares these requirements for the 3.4.0 build:

| Requirement | Declared version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.219 or newer |
| Epic Fight | 21.17 or newer |
| Invincible | 21.15 or newer |
| Epic Fight: Avalon | 21.12.6.2 or newer |
| GeckoLib | 4.9.1 or newer |
| VIX | 1.0.9 or newer |
| AAA Particles | Optional, 2.2 or newer |

The Nightfall patch is optional: KTFR does not require Nightfall or Epic Fight to launch.

### Spore:SRP!

The client tick handler can read a NeoForge config value before the config is loaded. KTFR catches only the specific early-read `IllegalStateException` and returns that config value's declared default for that call. Other exceptions are rethrown, and normal config reads continue using the configured value after loading.

**Target:** Spore:SRP! 1.11.1-NEO on Minecraft 1.21.1 / NeoForge. In-game verification is still pending.

### Spore:SRP! + Torchmaster

Spore:SRP! 1.11.1 can explicitly approve a mob's spawn-placement check by setting its result to `SUCCEED`. Torchmaster 21.1.13 normally yields when another mod has already approved a spawn and `aggressiveSpawnChecks` is disabled. That interaction can let Spore mobs bypass the Mega Torch even when their entity types are in its block list.

KTFR injects at the beginning of Spore:SRP!'s `PhaseSpawnGateHandler.onPositionCheck`. For Spore-namespace mobs using natural, chunk-generation, or patrol spawn types, it asks Torchmaster's own `IBlockingLightManager.shouldBlockEntityType` whether a registered blocking light covers that entity type and position. If so, the spawn-placement result is set to `FAIL` before Spore:SRP! can approve it.

The patch reuses Torchmaster's configured entity filters and light radii. Torchmaster remains optional; its API is accessed reflectively. This hook covers the spawn-placement checks handled by Spore:SRP!, not direct entity insertion paths used by unrelated custom spawners.

**Target:** Spore:SRP! 1.11.1-NEO and Torchmaster 21.1.13 on Minecraft 1.21.1 / NeoForge. In-game verification is still pending.

### Torchmaster — Feral Flare Lantern connections

Torchmaster's Feral Flare Lantern is a directional block that can be mounted against a supporting block. Vanilla walls and fences do not treat it as a valid connection by default, leaving a visual gap even when the lantern is mounted directly beside them.

KTFR extends the connection checks in `FenceBlock` and `WallBlock`. A wall or fence connects only when the neighboring block is Torchmaster's Feral Flare Lantern and the lantern's `FACING` property points back toward that wall or fence. Existing vanilla connection rules remain unchanged for every other neighboring block.

The integration is optional and only loads when Torchmaster is installed.

**Targets:** Torchmaster on Minecraft 1.20.1 / Forge and Torchmaster 21.1.13 on Minecraft 1.21.1 / NeoForge. The NeoForge behavior has been confirmed in-game; the Forge port still needs an in-game check.

### Wings + Epic Fight

The optional integration connects Wings flight state to Epic Fight while keeping the loader-specific animation systems separate.

- **Forge 1.20.1:** KTFR registers a dedicated `WING` living motion and a custom `biped/living/wing` animation. It selects that motion while Wings reports active flight and Epic Fight is not playing an action.
- **NeoForge 1.21.1:** KTFR uses Epic Fight's native `CREATIVE_FLY` motion while moving and `CREATIVE_IDLE` while hovering. The action/inaction guard prevents flight motion from replacing attacks.
- **Both loaders:** Epic Fight's original player model is used so Wings can render its own `LayerWings` layer at the `Chest` joint.

The compatibility hooks activate only when both Wings and Epic Fight are installed. Neither mod becomes a hard dependency of KTFR.

**Targets:** Wings 2.1.4 + Epic Fight 20.14.17 on Forge 1.20.1, and Wings 2.1.6 + Epic Fight 21.17.3.1 on NeoForge 1.21.1. The Forge port compiles but still needs an in-game check; NeoForge wing rendering and Epic Fight attack animations have been confirmed on the tested setup.

### Wings

Wings 2.1.6 checks whether a candidate brewing-stand input matches one of its potion recipes. Its `PotionMix.isInput` implementation assumes the candidate stack always has `DataComponents.POTION_CONTENTS`, but the brewing stand can test arbitrary modded items.

KTFR injects at the start of `PotionMix.isInput` and returns `false` when the stack is empty or lacks `POTION_CONTENTS`. Stacks with potion contents continue through Wings' original recipe check unchanged.

For the Sodium-family feather-rendering issue, KTFR redirects the render-type lookup in `LayerWings` from `entityCutout` to `entityCutoutNoCull`. This preserves the original Wings rendering flow and changes only face culling for the wing layer; it does not replace the whole renderer or require Sodium as a dependency.

**Target:** Wings 2.1.6 on Minecraft 1.21.1 / NeoForge. In-game verification is still pending.

## Optional integrations and dependencies

KTFR's compatibility mixins are gated by the presence of their target mods. The target mods listed above are not global hard dependencies of KTFR. The Minecraft loader itself remains required.

## Version scope

A compatibility entry applies only to the Minecraft version and loader shown in its row. Do not assume that a Forge patch automatically applies to NeoForge, or that a patch for one Minecraft release works on another release.

For a current build, check the repository's [Actions page](https://github.com/BredyCavalcanti/Kaister-s-Tweaks-and-Fixes-Reforged-KTFR/actions) and use the generated universal JAR.
