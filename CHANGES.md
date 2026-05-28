# Ghost Menu — Bug Reports

All bugs reproduced and fixed against `master` branch commit `464c647`.
Each section below is a standalone GitHub issue report ready to paste.

---

---

## Issue: Window invisible on startup (NVIDIA + Wayland / Hyprland)

**Labels:** `bug` `linux` `wayland`

### Description

On NVIDIA GPUs with a Wayland compositor (Hyprland, sway, etc.), the game window never
appears after launch. Audio plays and game logic runs normally, but nothing renders — the
window is completely invisible. The only fix is to kill the process.

### Environment

- OS: Linux (CachyOS / Arch), Wayland compositor (Hyprland)
- GPU: NVIDIA (proprietary driver)
- Java: OpenJDK 25
- Ghost Menu: nextgen `master` (commit `464c647`)

### Steps to Reproduce

1. Run Ghost Menu on any NVIDIA + Wayland setup without any extra JVM flags.
2. Observe that no window appears, but game audio plays.

### Expected Behavior

A game window appears normally.

### Actual Behavior

No window renders. The GLFW Wayland backend silently fails on NVIDIA drivers.

### Root Cause

`MixinGLX.isWaylandPreferred()` unconditionally sets
`SharedConstants.DEBUG_PREFER_WAYLAND = true` whenever the browser backend is active.
The native GLFW Wayland backend silently fails on NVIDIA + most Wayland compositors —
the window is created but never displayed.

**File:** `src/main/java/menu/ghost/ghostmenu/injection/mixins/blaze3d/MixinGLX.java`

### Fix

Make native Wayland opt-in. The mixin now returns `original` (the vanilla value) unless
the user explicitly sets one of:
- JVM property: `-Dmenu.ghost.ghostmenu.browser.nativeWayland=true`
- Environment variable: `LB_NATIVE_WAYLAND=true`

---

---

## Issue: AutoFish AutoCastRod casts indefinitely, never catches fish

**Labels:** `bug` `module` `autofish`

### Description

With **AutoFish → AutoCastRod** enabled, the module casts the rod but never reels in.
If the hook lands on land or gets stuck mid-air instead of bobbing in water, the module
sits idle indefinitely — or re-casts immediately — and never catches anything. No timeout
or recovery exists.

### Environment

- Any platform
- Ghost Menu nextgen `master` (commit `464c647`)
- Reproducible on both Paper and vanilla servers

### Steps to Reproduce

1. Enable AutoFish with AutoCastRod turned on.
2. Stand near land or an edge where the hook may not land in water.
3. Observe the module casts once and then does nothing, or keeps re-casting every few
   ticks without catching fish.

### Expected Behavior

If the hook does not land in water within a reasonable time, the module reels it in and
tries again.

### Actual Behavior

`activeFishingHook()` is non-null (hook exists) but never reaches `BOBBING` state.
No splash sound fires. The module waits forever on `tickUntil { activeFishingHook() == null }`.

### Root Cause

After casting, the tick handler called `tickUntil { activeFishingHook() == null }` with no
timeout. `FishingHook.currentState` is a private nested enum — the module had no way to
check whether the hook was actually bobbing vs. stuck in flight or on land.

**File:** `src/main/kotlin/menu/ghost/ghostmenu/features/module/modules/player/ModuleAutoFish.kt`

### Fix

After casting, wait up to 60 ticks (3 seconds) for `FishingHook.currentState == BOBBING`
using `tickConditional`. If the timeout expires without the hook bobbing, reel in
immediately so the next cycle starts clean.

`FishingHook.currentState` is read via lazy reflection because it is a private nested
enum and cannot be referenced directly from Kotlin (a Mixin `@Accessor` approach fails at
runtime with `InvalidAccessorException` — Mixin matches accessors by field name **and**
type descriptor, and returning `Object` instead of the actual enum type causes a mismatch):

```kotlin
private val fishHookStateField by lazy {
    net.minecraft.world.entity.projectile.FishingHook::class.java
        .getDeclaredField("currentState")
        .also { it.isAccessible = true }
}

private fun net.minecraft.world.entity.projectile.FishingHook.isBobbing() =
    fishHookStateField.get(this)?.toString() == "BOBBING"
```

```kotlin
val neverLandedInWater = tickConditional(60) {
    activeFishingHook()?.isBobbing() == true
}
if (neverLandedInWater) {
    if (findFishingRodHand() == hand) activeFishingHook()?.let { useItem(hand) }
}
```

---

---

## Issue: Random crash — SIGILL (ILL_ILLOPN) inside libcef.so on NVIDIA Linux

**Labels:** `bug` `crash` `linux` `nvidia` `cef`

### Description

The game crashes with `SIGILL (ILL_ILLOPN)` in a native thread inside `libcef.so` after
5–30 minutes of play. The faulting instruction is `0f 0b` (`ud2`) — a deliberate abort
emitted by Chromium's `CHECK` macro. The crash is always at the same address
(`libcef.so+0x77d1c60`). Multiple crash logs all show the same pattern.

### Environment

- OS: Linux (CachyOS), Wayland (Hyprland)
- GPU: NVIDIA (proprietary driver)
- Java: OpenJDK 25 (Microsoft build, `java-runtime-epsilon`)
- Ghost Menu: nextgen `master` (commit `464c647`)
- MCEF: 3.3.1

### Steps to Reproduce

1. Run Ghost Menu on NVIDIA Linux with the browser backend active.
2. Play normally for 5–30 minutes.
3. Game crashes with the error below.

### Crash Signature

```
SIGILL (0x4) at pc=0x..., pid=...
# Problematic frame:
# C  [libcef.so+0x77d1c60]
```

Stack:
```
C  [libcef.so+0x77d1c60]   ← ud2 / CHECK failure
C  [libcef.so+0x77d3d7e]
C  [libcef.so+0x77d3aba]
C  [libcef.so+0x774ec25]
...
```

`DawnWebGPUCache` files and `libvulkan.so` are present in the process memory map in
early crash logs.

### Root Cause (five layers, same crash address throughout)

**Layer 1 — MCEF default injects `--use-angle=gl`:**
`CefHelper.init()` on Linux adds `--use-angle=gl` unless a `--use-angle=*` switch is
already present. This routes CEF rendering through the system hardware EGL driver. On
NVIDIA this triggers the assertion in CEF's Dawn/WebGPU stack.

**Layer 2 — CEF feature flags don't reach Dawn's Vulkan path:**
`--disable-features=Vulkan` only disables Chromium's Vulkan *compositor*.
`--disable-webgpu` / `--disable-features=WebGPU` only removes WebGPU from JavaScript.
Neither flag prevents Dawn from calling `vkCreateInstance` internally and probing the
system Vulkan loader — which then loads the hardware NVIDIA ICD and hits the same CHECK.
Confirmed by `DawnWebGPUCache` files still being written even with both flags set.

**Layer 3 — Vulkan loader loads NVIDIA ICD regardless of CEF switches:**
The Vulkan loader scans all available ICDs when `libvulkan.so` is initialized. CEF
command-line switches cannot prevent this OS-level probe. Setting `VK_ICD_FILENAMES`
via POSIX `setenv()` before `CefApp.startup()` restricts the loader to MCEF's bundled
SwiftShader ICD. Confirmed working: system `libvulkan.so` absent from crash maps after
this fix.

**Layer 4 — Dawn falls back from Vulkan to EGL; NVIDIA EGL ICD triggers the same CHECK:**
After Layer 3 blocks Vulkan, Dawn tries its next backend: EGL/OpenGL. `libcef.so` has
no `libEGL` in `DT_NEEDED` — it dlopen's EGL at runtime, finding the system GLVND
dispatcher (`libEGL.so.1.1.0`) rather than MCEF's bundled ANGLE `libEGL.so` (different
SONAME). GLVND then loads `libEGL_nvidia.so.0` alongside `libEGL_mesa.so.0`, and Dawn
uses the NVIDIA ICD, hitting the same `ud2` CHECK. Setting
`__EGL_VENDOR_LIBRARY_FILENAMES` (the correct GLVND 1.x variable name — *not*
`__EGL_VENDOR_LIBRARY_FILES`, which GLVND silently ignores) to point at Mesa's ICD JSON
prevents `libEGL_nvidia.so.0` from loading. Confirmed working: `libEGL_nvidia.so` absent
from crash maps after this fix.

**Layer 5 — mallinfo() int32 overflow: the crash fires regardless of which EGL ICD is loaded:**
Binary disassembly of `libcef.so` at offset `0x77d1afd` reveals the CHECK site:

```
call  da72e30  <mallinfo@plt>      ; glibc mallinfo() — returns legacy mallinfo struct
; returns: arena (int32), hblkhd (int32), uordblks (int32), ...

; Check 1: arena + hblkhd must be non-negative (total reserved heap)
add   eax, ecx                     ; mallinfo.arena + mallinfo.hblkhd
js    77d1c60                       ; ← SIGILL if result is negative (int32 overflow)

; Check 2: uordblks must be non-negative (bytes in use)
test  esi, esi
js    77d1c60                       ; ← SIGILL if negative (int32 overflow)
```

`mallinfo()` returns int32 fields. When total native heap allocations exceed ~2 GB the
fields wrap and become negative, firing the `js` (jump-if-signed) branch to the `ud2`.

- **With NVIDIA EGL**: GPU memory is not counted by `mallinfo()`. The overflow accumulates
  slowly over 7–31 minutes as CEF's process heap grows.
- **With Mesa/LLVMpipe**: Mesa allocates large CPU-side framebuffers that immediately push
  native heap past 2 GB — the crash fires within seconds of CEF initializing.
- **With any EGL ICD**: the overflow is inevitable. The ICD restrictions delay it but
  cannot prevent it.

**This is a bug in libcef.so** — `mallinfo()` is documented as unreliable for heaps
larger than 2 GB and `mallinfo2()` (which uses `size_t`) exists for this reason. The CHECK
should use `mallinfo2()`, but we cannot patch the shipped binary.

### Fix

**`CefBrowserBackend.kt`** — five defences applied in sequence:

**1. Force ANGLE to SwiftShader + use ANGLE as CEF's GL layer** (blocks Layer 1):
```kotlin
appendCefSwitches("--use-gl=angle")
appendCefSwitches("--use-angle=swiftshader")
appendCefSwitches("--disable-gpu")
appendCefSwitches("--disable-gpu-compositing")
appendCefSwitches("--disable-gpu-sandbox")
```

**2. Disable all Vulkan/WebGPU feature flags** (belt-and-suspenders for Layer 2):
```kotlin
appendCefSwitches("--disable-features=Vulkan,WebGPU,DefaultANGLEVulkan,VulkanFromANGLE")
appendCefSwitches("--disable-webgpu")
```

**3. Restrict the Vulkan loader to SwiftShader's bundled ICD** (fixes Layer 3):
```kotlin
// In applyLinuxNativeEnvRestrictions(), before MCEF.INSTANCE.settings.apply:
librariesFolder.walkTopDown()
    .find { it.name == "vk_swiftshader_icd.json" }
    ?.let { icd -> setNativeEnv("VK_ICD_FILENAMES", icd.absolutePath) }
```

**4. Restrict GLVND EGL to Mesa software renderer** (fixes Layer 4):

GLVND reads `__EGL_VENDOR_LIBRARY_FILENAMES` lazily at the first `eglGetDisplay()` call.
Setting it before `CefApp.startup()` via POSIX `setenv()` (Panama FFM — Java's
`System.getenv()` is read-only) is sufficient:

```kotlin
setNativeEnv("__EGL_VENDOR_LIBRARY_FILENAMES", findMesaEglIcd())
```

`findMesaEglIcd()` scans `/usr/share/glvnd/egl_vendor.d/` and similar GLVND directories
for a file matching `\d+_mesa\.json` (e.g. `50_mesa.json`). If none is found the env var
is set to `""` (empty string), which disables all EGL ICDs and prevents Dawn's EGL probe
entirely. In X11/GLX mode (the default after the Wayland opt-in fix) Minecraft never calls
any `egl*` function, so this restriction has zero effect on game rendering.

> **Pitfall:** The variable name is `__EGL_VENDOR_LIBRARY_FILENAMES` (with `S` at the end).
> `__EGL_VENDOR_LIBRARY_FILES` (without the trailing `S`) is silently ignored by GLVND 1.7.
> Confirmed via `strings /usr/lib/libEGL.so.1 | grep EGL_VENDOR`.

**5. SIGILL signal handler via Panama FFM** (final defence against Layer 5):

Even with all four restrictions above, the `mallinfo()` overflow will eventually fire as
the heap grows. The definitive fix is a `SA_SIGINFO` SIGILL handler that intercepts the
fault from libcef.so and calls `pthread_exit(NULL)` to terminate only the crashing CEF
thread — the JVM, game session, and all non-CEF threads continue running normally.

After `MCEF.initialize()`, `start()` calls:

1. **`findLibcefRange()`** — scans `/proc/self/maps` for all mappings named `libcef.so`
   and stores the full `[base, top)` virtual address range in companion-object `@Volatile`
   fields (`libcefBase`, `libcefTop`).

2. **`installCefSigillGuard()`** — uses Panama FFM to:
   - Obtain a downcall `MethodHandle` for `pthread_exit(void*)`.
   - Wrap the `@JvmStatic` companion method `onCefSigill` as a native upcall stub via
     `Linker.upcallStub()`, backed by a `Arena.ofShared()` kept in `sigillHandlerArena`
     (freeing it would invalidate the stub).
   - Call `sigaction(SIGILL=4, &action, NULL)` with the stub as `sa_sigaction` and flags
     `SA_SIGINFO(4) | SA_RESTART(0x10000000)`.

The struct layout on Linux x86_64:
```
[0]   sa_sigaction  (8 bytes)  ← upcall stub pointer
[8]   sa_mask       (128 bytes, zeroed = empty signal mask)
[136] sa_flags      (4 bytes)  = SA_SIGINFO | SA_RESTART
[144] sa_restorer   (8 bytes, NULL — kernel fills in on x86_64)
```

The handler itself:
```kotlin
@JvmStatic
fun onCefSigill(signum: Int, siginfo: MemorySegment, ucontext: MemorySegment) {
    try {
        // siginfo_t.si_addr is at offset 16 on Linux x86_64
        val faultAddr = siginfo.get(ValueLayout.JAVA_LONG, 16L)
        if (libcefBase != 0L && faultAddr >= libcefBase && faultAddr < libcefTop) {
            // Terminate only this native CEF thread; pthread_exit() does not return.
            sigillPthreadExitHandle?.invokeWithArguments(MemorySegment.NULL)
        }
        // If not in libcef.so, return — ud2 re-fires, default action terminates.
    } catch (_: Throwable) {}
}
```

For faults outside `[libcefBase, libcefTop)` the handler returns without acting; the
`ud2` re-fires under the original signal disposition (process termination), so non-CEF
SIGILL faults are unaffected.

`stop()` closes `sigillHandlerArena` and zeroes `libcefBase`/`libcefTop` so the handler
stops intercepting after the backend is torn down.

> **Note on JVM crash reports:** The `Environment Variables` section of `hs_err_pid*.log`
> reads `/proc/self/environ` (immutable snapshot from process start), NOT the live C
> `environ` array that `setenv()` modifies. Variables set by Panama FFM will NOT appear
> in the JVM crash report even though they ARE effective. Confirm via absence of
> `libvulkan.so` / `libEGL_nvidia.so` in the process memory map, not the env section.

> **Note for Java < 25:** The Panama FFM API requires
> `--enable-native-access=ALL-UNNAMED` in JVM args. On Java 25 it works without this
> flag.

---

---

## Issue: Log spam — hundreds of identical serialization ERRORs per minute

**Labels:** `bug` `logging` `performance`

### Description

The game logs thousands of identical ERROR lines per minute:

```
Failed to serialize event ClientPlayerDataEvent
```

This makes logs completely unreadable and adds measurable overhead to every tick.

### Environment

- Any platform
- Ghost Menu nextgen `master` (commit `464c647`)
- Minecraft 1.21.x

### Steps to Reproduce

1. Launch Ghost Menu with the browser backend active.
2. Open the log file or console.
3. Observe hundreds of identical `ClientPlayerDataEvent` serialization errors per minute.

### Expected Behavior

A serialization failure is logged once (with a clear message), then suppressed.

### Actual Behavior

`ClientPlayerDataEvent` fires every tick. Each tick triggers a serialization exception
because `ComponentSerialization.CODEC` does not handle the `PlayerSprite` font type
introduced in 1.21.x. The exception is caught and logged in full every single time.

**File:** `src/main/kotlin/menu/ghost/ghostmenu/integration/interop/protocol/event/SocketEventListener.kt`

### Root Cause

`ComponentSerialization.CODEC` does not support the `PlayerSprite` font (added in
1.21.x). The error path in `serializeAndBroadcast` logs unconditionally on every
invocation with no deduplication.

### Fix

Added a per-class deduplication set. The first failure for a given event class logs at
ERROR with `"(further errors suppressed)"`; all subsequent failures for that class are
silently dropped:

```kotlin
private val suppressedSerializationErrors = Collections.newSetFromMap(
    java.util.concurrent.ConcurrentHashMap<Class<*>, Boolean>()
)

// in serializeAndBroadcast:
} catch (e: Exception) {
    if (suppressedSerializationErrors.add(event.javaClass)) {
        logger.error(
            "Failed to serialize event ${event.javaClass.eventName} (further errors suppressed)", e
        )
    }
    return
}
```

The underlying cause (`PlayerSprite` not handled by `ComponentSerialization.CODEC`) should
be fixed separately so `ClientPlayerDataEvent` serializes correctly.

---

---

## Issue: SmartEat + AutoFish: food permanently stuck in hand, hotbar scroll does nothing

**Labels:** `bug` `module` `smarteat` `autofish` `interaction`

### Description

With both SmartEat and AutoFish enabled simultaneously, food becomes permanently stuck in
the player's hand. Scrolling the hotbar has no visible effect. The only fix is disabling
SmartEat entirely. After that, the correct item appears and hotbar scrolling works again.

### Environment

- Any platform
- Ghost Menu nextgen `master` (commit `464c647`)
- Hotbar must contain at least two food items (especially two of equal nutrition)

### Steps to Reproduce

1. Enable **SmartEat** (with SilentOffhand or AutoEat active).
2. Enable **AutoFish** (with AutoCastRod and/or RecastRod).
3. Have two or more food items in the hotbar.
4. Fish for a while.
5. Observe: food becomes visually stuck in the player's hand; scrolling the hotbar does
   nothing; eating never completes.

### Expected Behavior

AutoFish reels in and recasts normally. SmartEat eats food when hunger is low and returns
control to the held item afterward.

### Actual Behavior

`SilentHotbar` is permanently locked to a food slot. `MixinInventory.hookOverrideOriginalSlot`
returns the food slot for every call to `getSelectedItem()`, making hotbar scroll visually
inert. Food never gets consumed.

### Root Cause (two separate bugs, both required to fully fix)

**Bug A — AutoFish calls `useItem()` while SilentHotbar is pointing at food**
(`ModuleAutoFish.kt`):

AutoFish's coroutine captures `hand` (e.g. `MAIN_HAND`) at startup. When it calls
`useItem(hand)` to reel in or recast, SilentHotbar may have already replaced the
effective slot with a food item. The sequence:

1. `useItem(MAIN_HAND)` hits food instead of rod → server starts eating animation
2. `player.useItem.useAnimation == EAT` → `SilentOffhand.tickHandler` resets the
   SilentHotbar timer every tick → timer never expires
3. `MixinInventory` permanently overrides `getSelectedItem()` with the food slot

**Bug B — `Estimator.findBestFood()` alternates between food slots every tick**
(`ModuleSmartEat.kt`):

`Estimator.comparator` uses `HotbarItemSlot.PREFER_NEARBY` with `maxWithOrNull`.
`PREFER_NEARBY` assigns `Int.MIN_VALUE` to the currently-selected slot (designed for
`minWithOrNull`). With `maxWithOrNull`, the current slot always has the *lowest* value
and is therefore always the *least* preferred. With two equal-nutrition foods, the winner
alternates every tick.

When the selected food alternates every tick, `LivingEntity.tick()` calls
`ItemStack.isSameItemSameComponents(player.useItem, player.getItemInHand())` — this
fails because the item type changed — and calls `stopUsingItem()`. Eating is perpetually
interrupted before completion. `foodLevel` never increases. `tickUntil { foodLevel > min }`
never exits. `forceUseKey` stays `true`. SilentHotbar is re-armed every tick.

The final tiebreak `compareBy { SilentHotbar.serversideSlot }` was also broken: it
captures the value of `serversideSlot` once at lambda construction (a constant) rather
than comparing by `it`, so all candidates compare equal and ties are never broken.

### Fix

**For Bug A** — guard every `useItem(hand)` call in AutoFish with a re-check of
`findFishingRodHand()`. If SilentHotbar is still active (rod not yet the effective item),
wait up to 10 ticks for it to clear before proceeding. If it does not clear, return early:

```kotlin
tickConditional(10) { findFishingRodHand() == hand }
if (findFishingRodHand() != hand) return@tickHandler
useItem(hand)
```

**For Bug B** — reverse the `PREFER_NEARBY` comparator so `maxWithOrNull` correctly
prefers the current slot, and replace the broken tiebreak with a stable slot-index sort:

```kotlin
// Before
Comparator.comparing({ it.first }, HotbarItemSlot.PREFER_NEARBY),
compareBy { SilentHotbar.serversideSlot }

// After
Comparator.comparing({ it.first }, HotbarItemSlot.PREFER_NEARBY.reversed()),
compareByDescending { it.first.hotbarIndex ?: Int.MAX_VALUE }
```

`PREFER_NEARBY.reversed()` makes the current slot the *highest* value, so `maxWithOrNull`
picks it consistently over equally-nutritious alternatives. `findBestFood()` now returns
the same slot on consecutive ticks and eating completes normally.

---

---

## Build

```bash
JAVA_HOME=/usr/lib/jvm/java-25-openjdk ./gradlew build -x test
```

Output jar: `build/libs/ghostmenu-0.38.1.jar`
