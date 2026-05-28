/*
 * This file is part of Ghost Menu (https://github.com/GluckGluckz/GhostMenu)
 *
 * Copyright (c) 2015 - 2026 Ghost Menu Team
 *
 * Ghost Menu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Ghost Menu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Ghost Menu. If not, see <https://www.gnu.org/licenses/>.
 */
package menu.ghost.ghostmenu.integration.backend.backends.cef

import menu.ghost.ghostmenu.api.core.HttpClient
import menu.ghost.ghostmenu.config.ConfigSystem
import menu.ghost.ghostmenu.event.EventListener
import menu.ghost.ghostmenu.integration.backend.BrowserAccelerationFlags
import menu.ghost.ghostmenu.integration.backend.BrowserBackend
import menu.ghost.ghostmenu.integration.backend.browser.BrowserSettings
import menu.ghost.ghostmenu.integration.backend.browser.BrowserState
import menu.ghost.ghostmenu.integration.backend.browser.BrowserViewport
import menu.ghost.ghostmenu.integration.backend.input.InputAcceptor
import menu.ghost.ghostmenu.integration.task.MCEFProgressForwarder
import menu.ghost.ghostmenu.integration.task.TaskManager
import net.ccbluex.liquidbounce.mcef.MCEF
import net.ccbluex.liquidbounce.mcef.MCEFAccelerationSupport
import menu.ghost.ghostmenu.utils.client.error.ErrorHandler
import menu.ghost.ghostmenu.utils.client.error.QuickFix
import menu.ghost.ghostmenu.utils.client.error.errors.JcefIsntCompatible
import menu.ghost.ghostmenu.utils.text.formatAsCapacity
import menu.ghost.ghostmenu.utils.client.logger
import menu.ghost.ghostmenu.utils.client.mc
import menu.ghost.ghostmenu.utils.kotlin.sortedInsert
import menu.ghost.ghostmenu.utils.validation.HashValidator
import org.cef.browser.CefFrame
import org.cef.handler.CefLifeSpanHandlerAdapter
import org.cef.handler.CefLoadHandler
import org.cef.handler.CefLoadHandlerAdapter
import org.cef.network.CefRequest

/**
 * The time threshold for cleaning up old cache directories.
 */
private const val CACHE_CLEANUP_THRESHOLD = 1000 * 60 * 60 * 24 * 7 // 7 days

/**
 * Uses a modified fork of the JCEF library browser backend made for Minecraft.
 * This browser backend is based on Chromium and is the most advanced browser backend.
 * JCEF is available through the MCEF library, which provides a Minecraft compatible version of JCEF.
 *
 * @see <a href="https://github.com/CCBlueX/java-cef/">JCEF</a>
 * @see <a href="https://github.com/CCBlueX/mcef/">MCEF</a>
 *
 * @author Izuna
 */
@Suppress("TooManyFunctions")
class CefBrowserBackend : BrowserBackend, EventListener {

    private val mcefFolder = ConfigSystem.rootFolder.resolve("mcef")
    private val librariesFolder = mcefFolder.resolve("libraries")
    private val cacheFolder = mcefFolder.resolve("cache")

    override val isInitialized: Boolean
        get() = MCEF.INSTANCE.isInitialized
    override var browsers = mutableListOf<CefBrowser>()
    override var accelerationFlags = BrowserAccelerationFlags.UNSUPPORTED

    // Kept alive to prevent the upcall stub from being freed while the SIGILL guard is active.
    private var sigillHandlerArena: java.lang.foreign.Arena? = null

    @Suppress("ThrowingExceptionsWithoutMessageOrCause")
    override fun makeDependenciesAvailable(taskManager: TaskManager, whenAvailable: () -> Unit) {
        // Clean up old cache directories
        cleanup()

        if (!MCEF.INSTANCE.isInitialized) {
            // Apply OS-level environment restrictions before any part of MCEF or libcef.so
            // loads. These must happen via native setenv() (not Java's System.getenv(), which
            // is read-only) so that C libraries see the updated process environment.
            // GLVND EGL and the Vulkan loader both read these variables lazily on first use,
            // so setting them here — before CefApp.startup() — is sufficient.
            if (System.getProperty("os.name").lowercase().contains("linux")) {
                applyLinuxNativeEnvRestrictions()
            }

            MCEF.INSTANCE.settings.apply {
                userAgent = HttpClient.DEFAULT_AGENT
                cacheDirectory = cacheFolder.resolve(System.currentTimeMillis().toString(16)).apply {
                    deleteOnExit()
                }
                librariesDirectory = librariesFolder

                // CEF Switches
                appendCefSwitches("--no-proxy-server")

                if (System.getProperty("os.name").lowercase().contains("linux")) {
                    // Force ANGLE as CEF's GL implementation so CEF's own compositor
                    // uses the bundled ANGLE libEGL.so rather than the system GLVND
                    // dispatcher. Combined with --use-angle=swiftshader this routes all
                    // CEF rendering through the bundled SwiftShader software renderer.
                    appendCefSwitches("--use-gl=angle")
                    appendCefSwitches("--use-angle=swiftshader")
                    appendCefSwitches("--disable-gpu")
                    appendCefSwitches("--disable-gpu-compositing")
                    appendCefSwitches("--disable-gpu-sandbox")
                    // Belt-and-suspenders: disable Vulkan compositor and WebGPU JS API at
                    // the Chromium feature flag level in addition to the ICD restrictions
                    // applied via the environment.
                    appendCefSwitches("--disable-features=Vulkan,WebGPU,DefaultANGLEVulkan,VulkanFromANGLE")
                    appendCefSwitches("--disable-webgpu")
                }
            }

            val resourceManager = MCEF.INSTANCE.newResourceManager()

            // Check if system is compatible with MCEF (JCEF)
            if (!resourceManager.isSystemCompatible) {
                throw JcefIsntCompatible()
            }

            HashValidator.validateFolder(resourceManager.commitDirectory)

            if (resourceManager.requiresDownload()) {
                taskManager.launch("MCEF") { task ->
                    resourceManager.registerProgressListener(MCEFProgressForwarder(task))

                    runCatching {
                        resourceManager.downloadJcef()
                        mc.execute(whenAvailable)
                    }.onFailure {
                        ErrorHandler.fatal(
                            error = it,
                            quickFix = QuickFix.DOWNLOAD_JCEF_FAILED,
                            additionalMessage = "Downloading jcef"
                        )
                    }
                }
            } else {
                whenAvailable()
            }
        }
    }

    /**
     * Cleans up old cache directories.
     *
     * TODO: Check if we have an active PID using the cache directory, if so, check if the GhostMenu
     *   process attached to the JCEF PID is still running or not. If not, we could kill the JCEF process
     *   and clean up the cache directory.
     */
    fun cleanup() {
        if (cacheFolder.exists()) {
            runCatching {
                cacheFolder.listFiles { file ->
                    file.isDirectory && System.currentTimeMillis() - file.lastModified() > CACHE_CLEANUP_THRESHOLD
                }?.sumOf { file ->
                    try {
                        val fileSize = file.walkTopDown().sumOf { uFile -> uFile.length() }
                        file.deleteRecursively()
                        fileSize
                    } catch (e: Exception) {
                        logger.error("Failed to clean up old cache directory", e)
                        0
                    }
                } ?: 0
            }.onFailure {
                // Not a big deal, not fatal.
                logger.error("Failed to clean up old JCEF cache directories", it)
            }.onSuccess { size ->
                if (size > 0) {
                    logger.info("Cleaned up ${size.formatAsCapacity()} JCEF cache directories")
                }
            }
        }
    }

    override fun start() {
        if (!MCEF.INSTANCE.isInitialized) {
            MCEF.INSTANCE.initialize()

            MCEF.INSTANCE.client.handle.addLifeSpanHandler(object : CefLifeSpanHandlerAdapter() {
                override fun onAfterCreated(cefBrowser: org.cef.browser.CefBrowser) {
                    markInitialized(cefBrowser)
                    super.onAfterCreated(cefBrowser)
                }
            })

            MCEF.INSTANCE.client.addLoadHandler(object : CefLoadHandlerAdapter() {

                override fun onLoadStart(
                    cefBrowser: org.cef.browser.CefBrowser, frame: CefFrame?,
                    transitionType: CefRequest.TransitionType?
                ) {
                    updateStateForBrowser(cefBrowser, BrowserState.Loading)
                    super.onLoadStart(cefBrowser, frame, transitionType)
                }

                override fun onLoadEnd(cefBrowser: org.cef.browser.CefBrowser, frame: CefFrame?, httpStatusCode: Int) {
                    updateStateForBrowser(cefBrowser, BrowserState.Success(httpStatusCode))
                    super.onLoadEnd(cefBrowser, frame, httpStatusCode)
                }

                override fun onLoadError(
                    cefBrowser: org.cef.browser.CefBrowser, frame: CefFrame?,
                    errorCode: CefLoadHandler.ErrorCode?, errorText: String?, failedUrl: String?
                ) {
                    updateStateForBrowser(
                        cefBrowser,
                        BrowserState.Failure(
                            errorCode?.code ?: -1,
                            errorText ?: "Unknown Error",
                            failedUrl ?: "Unknown URL"
                        )
                    )
                    super.onLoadError(cefBrowser, frame, errorCode, errorText, failedUrl)
                }

            })
        }

        val support = MCEFAccelerationSupport.getAccelerationSupport()
        accelerationFlags = if (support.isSupported) {
            BrowserAccelerationFlags(isSupported = true, isBeta = support.isBeta)
        } else {
            BrowserAccelerationFlags.UNSUPPORTED
        }

        // Install the SIGILL guard after MCEF.initialize() so that libcef.so is already
        // mapped into the process before we scan /proc/self/maps for its address range.
        // Only install once per backend lifetime (sigillHandlerArena == null guard).
        if (System.getProperty("os.name").lowercase().contains("linux") && sigillHandlerArena == null) {
            findLibcefRange()
            installCefSigillGuard()
        }
    }

    override fun stop() {
        MCEF.INSTANCE.shutdown()
        MCEF.INSTANCE.settings.cacheDirectory?.deleteRecursively()
        // Release the upcall stub arena and clear companion statics so that the signal
        // handler no longer intercepts SIGILL after the backend is torn down.
        sigillHandlerArena?.close()
        sigillHandlerArena = null
        libcefBase = 0L
        libcefTop = 0L
        sigillPthreadExitHandle = null
    }

    override fun update() {
        if (MCEF.INSTANCE.isInitialized) {
            try {
                MCEF.INSTANCE.app.handle.N_DoMessageLoopWork()
            } catch (e: Exception) {
                logger.error("Failed to draw browser globally", e)
            }
        }
    }

    override fun createBrowser(
        url: String,
        position: BrowserViewport,
        settings: BrowserSettings,
        priority: Short,
        inputAcceptor: InputAcceptor?
    ) = CefBrowser(this, url, position, settings, priority, inputAcceptor)
        .apply(::addBrowser)

    private fun addBrowser(browser: CefBrowser) {
        browsers.sortedInsert(browser, CefBrowser::priority)
    }

    internal fun removeBrowser(browser: CefBrowser) {
        browsers.remove(browser)
    }

    fun getBrowserByApi(apiInstance: org.cef.browser.CefBrowser) = browsers.find { it.browserApi == apiInstance }

    private fun markInitialized(apiInstance: org.cef.browser.CefBrowser) {
        val browser = getBrowserByApi(apiInstance)
        if (browser != null) {
            if (!browser.isInitialized) {
                browser.isInitialized = true
            }
        } else {
            logger.warn("[CefBrowser-${apiInstance.hashCode()}] Browser Instance not present in BrowserManager")
        }
    }

    private fun updateStateForBrowser(apiInstance: org.cef.browser.CefBrowser, state: BrowserState) {
        val browser = getBrowserByApi(apiInstance)
        if (browser != null) {
            browser.state = state
        } else {
            logger.warn("[CefBrowser-${apiInstance.hashCode()}] Browser Instance not present in BrowserManager")
        }
    }

    // Parses one line from /proc/self/maps and returns (base, top) if the line describes
    // a libcef.so mapping, or null otherwise.
    private fun parseLibcefMapLine(line: String): Pair<Long, Long>? {
        if (!line.contains("libcef.so")) return null
        val range = line.substringBefore(' ')
        val dash = range.indexOf('-')
        if (dash < 0) return null
        val base = range.substring(0, dash).toLongOrNull(16) ?: return null
        val top = range.substring(dash + 1).toLongOrNull(16) ?: return null
        return base to top
    }

    // Scans /proc/self/maps to find the full virtual address range of libcef.so and
    // stores it in the companion object so the signal handler can check fault addresses.
    // Must be called after MCEF.initialize() so libcef.so is already mapped.
    private fun findLibcefRange() {
        runCatching {
            var base = 0L
            var top = 0L
            java.io.File("/proc/self/maps").forEachLine { line ->
                val (lineBase, lineTop) = parseLibcefMapLine(line) ?: return@forEachLine
                if (base == 0L || lineBase < base) base = lineBase
                if (lineTop > top) top = lineTop
            }
            if (base != 0L) {
                libcefBase = base
                libcefTop = top
                logger.info("[CefSigillGuard] libcef.so mapped at 0x${base.toString(16)}..0x${top.toString(16)}")
            } else {
                logger.warn("[CefSigillGuard] libcef.so not found in /proc/self/maps — guard disabled")
            }
        }.onFailure { e ->
            logger.warn("[CefSigillGuard] Failed to read /proc/self/maps", e)
        }
    }

    // Builds a struct sigaction (152 bytes, Linux x86_64) pointing at upcallStub with SA_SIGINFO|SA_RESTART.
    // Layout: [0] sa_sigaction (8), [8] sa_mask (128, zeroed), [136] sa_flags (4), [144] sa_restorer (8, NULL).
    private fun buildSigactionStruct(
        arena: java.lang.foreign.Arena,
        upcallStub: java.lang.foreign.MemorySegment
    ): java.lang.foreign.MemorySegment {
        val s = arena.allocate(152L, 8L)
        s.set(java.lang.foreign.ValueLayout.ADDRESS, 0L, upcallStub)
        s.set(java.lang.foreign.ValueLayout.JAVA_INT, 136L, 4 or 0x10000000) // SA_SIGINFO | SA_RESTART
        return s
    }

    // Installs a SA_SIGINFO SIGILL handler via Panama FFM sigaction(). When SIGILL fires
    // in a libcef.so address range, the handler calls pthread_exit(NULL) to terminate
    // only that native CEF thread instead of crashing the whole JVM.
    //
    // Root cause: libcef.so's mallinfo() CHECK at offset 0x77d1c60 fires when
    // mallinfo.arena + mallinfo.hblkhd overflows int32 (heap > ~2 GB). This happens
    // immediately with Mesa/LLVMpipe (CPU framebuffers) and after 7-31 min with
    // NVIDIA EGL (GPU memory). The ICD restrictions in applyLinuxNativeEnvRestrictions()
    // delay the overflow but cannot prevent it; the signal handler is the final defence.
    private fun installCefSigillGuard() {
        runCatching {
            val linker = java.lang.foreign.Linker.nativeLinker()

            // pthread_exit(void* retval) — exits only the calling thread
            val pthreadExitSym = linker.defaultLookup().find("pthread_exit").orElse(null) ?: run {
                logger.warn("[CefSigillGuard] pthread_exit not found — guard not installed")
                return
            }
            sigillPthreadExitHandle = linker.downcallHandle(
                pthreadExitSym,
                java.lang.foreign.FunctionDescriptor.ofVoid(java.lang.foreign.ValueLayout.ADDRESS)
            )

            // int sigaction(int signum, const struct sigaction *act, struct sigaction *oldact)
            val sigactionSym = linker.defaultLookup().find("sigaction").orElse(null) ?: run {
                logger.warn("[CefSigillGuard] sigaction not found — guard not installed")
                return
            }
            val sigactionHandle = linker.downcallHandle(
                sigactionSym,
                java.lang.foreign.FunctionDescriptor.of(
                    java.lang.foreign.ValueLayout.JAVA_INT,
                    java.lang.foreign.ValueLayout.JAVA_INT,
                    java.lang.foreign.ValueLayout.ADDRESS,
                    java.lang.foreign.ValueLayout.ADDRESS
                )
            )

            // The @JvmStatic annotation generates a true static method on CefBrowserBackend,
            // so findStatic() resolves it even though it is authored inside the companion object.
            val handlerMH = java.lang.invoke.MethodHandles.lookup().findStatic(
                CefBrowserBackend::class.java,
                "onCefSigill",
                java.lang.invoke.MethodType.methodType(
                    Void.TYPE,
                    Int::class.java,
                    java.lang.foreign.MemorySegment::class.java,
                    java.lang.foreign.MemorySegment::class.java
                )
            )
            val upcallFd = java.lang.foreign.FunctionDescriptor.ofVoid(
                java.lang.foreign.ValueLayout.JAVA_INT,
                java.lang.foreign.ValueLayout.ADDRESS,
                java.lang.foreign.ValueLayout.ADDRESS
            )

            // Arena kept alive in sigillHandlerArena — freeing it would invalidate the upcall stub
            val arena = java.lang.foreign.Arena.ofShared()
            sigillHandlerArena = arena
            val upcallStub = linker.upcallStub(handlerMH, upcallFd, arena)
            val actionStruct = buildSigactionStruct(arena, upcallStub)

            val ret = sigactionHandle.invokeWithArguments(
                4, actionStruct, java.lang.foreign.MemorySegment.NULL  // SIGILL=4, no old action
            ) as Int
            if (ret == 0) {
                logger.info("[CefSigillGuard] SIGILL guard installed successfully")
            } else {
                logger.warn("[CefSigillGuard] sigaction() returned $ret — guard may not be active")
            }
        }.onFailure { e ->
            logger.warn("[CefSigillGuard] Failed to install SIGILL guard", e)
            sigillHandlerArena?.close()
            sigillHandlerArena = null
        }
    }

    // Sets OS-level env vars that restrict which hardware ICDs the Vulkan loader and
    // GLVND EGL dispatcher will probe. Both loaders read these vars lazily on first
    // use (before the first vkCreateInstance / eglGetDisplay call), so calling this
    // before MCEF.initialize() is sufficient.
    //
    // Root cause summary: Dawn (inside libcef.so) probes Vulkan and EGL backends
    // independently of CEF command-line switches. On NVIDIA Linux both paths lead to
    // a ud2 CHECK abort at libcef.so+0x77d1c60. Blocking at the OS level (ICD file
    // lists) is the only reliable way to prevent the hardware ICDs from loading:
    //   • VK_ICD_FILENAMES  — Vulkan loader: use only MCEF's bundled SwiftShader ICD
    //   • __EGL_VENDOR_LIBRARY_FILENAMES — GLVND EGL: use only Mesa software EGL ICD
    //     (libEGL_mesa.so.0 / LLVMpipe), preventing libEGL_nvidia.so.0 from loading
    private fun applyLinuxNativeEnvRestrictions() {
        // Restrict the Vulkan loader to MCEF's bundled SwiftShader ICD
        librariesFolder.walkTopDown()
            .find { it.name == "vk_swiftshader_icd.json" }
            ?.let { icd ->
                setNativeEnv("VK_ICD_FILENAMES", icd.absolutePath)
            }
            ?: logger.warn("vk_swiftshader_icd.json not found — VK_ICD_FILENAMES not set")

        // Restrict GLVND EGL to Mesa software renderer only.
        // Dawn falls back from Vulkan to EGL/OpenGL; on NVIDIA the hardware EGL ICD
        // triggers the same ud2 CHECK abort. Pointing __EGL_VENDOR_LIBRARY_FILENAMES
        // (the correct GLVND 1.x variable name — not "FILES") at Mesa's ICD makes
        // GLVND load only libEGL_mesa.so.0 (LLVMpipe), preventing libEGL_nvidia.so.0
        // from loading. In X11/GLX mode (the default after the Wayland opt-in fix)
        // Minecraft never calls any egl* function, so this restriction has no effect
        // on game rendering.
        val mesaIcd = findMesaEglIcd()
        setNativeEnv("__EGL_VENDOR_LIBRARY_FILENAMES", mesaIcd)
        if (mesaIcd.isEmpty()) {
            logger.warn(
                "Mesa EGL ICD not found — __EGL_VENDOR_LIBRARY_FILENAMES set to empty; " +
                "Dawn EGL backend will be unavailable (prevents NVIDIA EGL crash)"
            )
        }
    }

    // Searches standard GLVND ICD directories for Mesa's EGL vendor JSON file.
    // Returns the absolute path if found, or an empty string to disable all EGL ICDs.
    private fun findMesaEglIcd(): String {
        val searchDirs = listOf(
            "/usr/share/glvnd/egl_vendor.d",
            "/usr/local/share/glvnd/egl_vendor.d",
            "/etc/glvnd/egl_vendor.d",
            "/run/glvnd/egl_vendor.d"
        )
        // Match filenames like "50_mesa.json" — the GLVND naming convention
        val mesaPattern = Regex("""^\d+_mesa\.json$""", RegexOption.IGNORE_CASE)
        for (dirPath in searchDirs) {
            val icd = java.io.File(dirPath).listFiles()
                ?.find { it.isFile && mesaPattern.matches(it.name) }
            if (icd != null) {
                logger.info("Using Mesa EGL ICD for CEF: ${icd.absolutePath}")
                return icd.absolutePath
            }
        }
        return ""
    }

    // Calls POSIX setenv() via Panama FFM so that native code (the Vulkan loader)
    // sees the updated environment. Java's System.getenv() map is read-only and
    // does not affect glibc's environ array that C libraries read via getenv().
    private fun setNativeEnv(name: String, value: String) {
        runCatching {
            val linker = java.lang.foreign.Linker.nativeLinker()
            val setenvSym = linker.defaultLookup().find("setenv").orElse(null) ?: run {
                logger.warn("setenv not found in default native lookup — VK_ICD_FILENAMES not set")
                return
            }
            val fd = java.lang.foreign.FunctionDescriptor.of(
                java.lang.foreign.ValueLayout.JAVA_INT,
                java.lang.foreign.ValueLayout.ADDRESS,
                java.lang.foreign.ValueLayout.ADDRESS,
                java.lang.foreign.ValueLayout.JAVA_INT
            )
            val handle = linker.downcallHandle(setenvSym, fd)
            java.lang.foreign.Arena.ofConfined().use { arena ->
                val namePtr = arena.allocateFrom(name)
                val valuePtr = arena.allocateFrom(value)
                handle.invokeWithArguments(namePtr, valuePtr, 1)
            }
            logger.info("Set native env $name=$value")
        }.onFailure { e ->
            logger.warn("Failed to set $name via Panama FFM", e)
        }
    }

    companion object {
        // Virtual address range of libcef.so in this process, populated by findLibcefRange().
        // Volatile so the signal handler (called on any native thread) sees the written values.
        @JvmField @Volatile var libcefBase: Long = 0L
        @JvmField @Volatile var libcefTop: Long = 0L

        // Downcall handle for pthread_exit(void*), stored here so the signal handler
        // (which is a static method) can reach it without any object reference.
        @JvmField @Volatile var sigillPthreadExitHandle: java.lang.invoke.MethodHandle? = null

        // Called by the OS on any thread that receives SIGILL.
        // If the faulting address is inside libcef.so we call pthread_exit(NULL) to
        // terminate only this native CEF thread — the JVM and the game keep running.
        // For faults outside libcef.so we return immediately; the signal will re-fire
        // and the default disposition (process termination) takes effect.
        @JvmStatic
        fun onCefSigill(
            @Suppress("UNUSED_PARAMETER") signum: Int,
            siginfo: java.lang.foreign.MemorySegment,
            @Suppress("UNUSED_PARAMETER") ucontext: java.lang.foreign.MemorySegment
        ) {
            try {
                // siginfo_t.si_addr is at offset 16 on Linux x86_64
                val faultAddr = siginfo.get(java.lang.foreign.ValueLayout.JAVA_LONG, 16L)
                val base = libcefBase
                val top = libcefTop
                if (base != 0L && faultAddr >= base && faultAddr < top) {
                    // Terminate only this CEF thread; pthread_exit() does not return.
                    sigillPthreadExitHandle?.invokeWithArguments(java.lang.foreign.MemorySegment.NULL)
                }
                // Not in libcef.so — return from handler; ud2 re-fires, default action terminates.
            } catch (_: Throwable) {
                // Signal handler — swallow all exceptions to avoid re-entrancy.
            }
        }
    }

}
