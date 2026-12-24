import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.fabricmc.loom.api.fabricapi.FabricApiExtension
import za.co.neroland.gradle.nerolandNode

// A Fabric node (:fabric:<mc>). Everything shared - Loom (loom-remap on obfuscated lines), common/ source, Maven
// publishing, Neroland Core, Sentry, JEI/EMI, fabric.mod.json tokens, the wiki bundle, the access widener, runs,
// ecjCheck - is za.co.neroland.fabric; this file holds what NeroSecurity does differently.
plugins {
    id("za.co.neroland.fabric")
}

val node = nerolandNode
val mc = node.mc
val obfuscated = node.obfuscated
fun rootProp(name: String): String = rootProject.property(name).toString()
fun rootPropOrNull(name: String): String? = rootProject.findProperty(name)?.toString()?.takeIf { it.isNotEmpty() }

// A cell NeroEconomy has no build for compiles against a neighbouring line (neroeconomy_mc_* in gradle.properties).
val neroeconomyMc = (findProperty("neroeconomy_mc_fabric_$mc") ?: findProperty("neroeconomy_mc_$mc") ?: mc).toString()
val neroeconomyVersion = rootProp("neroeconomy_version")

// --- Optional siblings (compat facades) - see neoforge/build.gradle.kts for the contract. ---------------------
fun compatOn(flag: String): Boolean = (rootPropOrNull("${flag}_$mc") ?: rootPropOrNull(flag) ?: "true").trim() == "true"
fun siblingMc(sibling: String) = (findProperty("${sibling}_mc_fabric_$mc") ?: findProperty("${sibling}_mc_$mc")
    ?: findProperty("siblings_mc_fabric_$mc") ?: findProperty("siblings_mc_$mc") ?: mc).toString()
val siblingIds = listOf("nerofactions", "nerocolonies", "nerospace")
fun siblingVersion(id: String): String = rootProp("${id}_version")
val siblingPkg = mapOf("nerofactions" to "factions", "nerocolonies" to "colonies", "nerospace" to "nerospace")
val siblingCls = mapOf("nerofactions" to "Factions", "nerocolonies" to "Colonies", "nerospace" to "Nerospace")
val siblingRun = mapOf("nerofactions" to "withNeroFactions", "nerocolonies" to "withNeroColonies", "nerospace" to "withNerospace")
val siblingOn = siblingIds.associateWith { id -> compatOn("${id}_compat") }
val opacVersion = rootProject.findProperty("opac_version_$mc")?.toString()
val opacOn = compatOn("opac_compat") && opacVersion != null
siblingIds.forEach { id ->
    if (!siblingOn.getValue(id)) {
        sourceSets.main.get().java.exclude("za/co/neroland/nerosecurity/compat/${siblingPkg[id]}/Nero${siblingCls[id]}Bridge.java")
        sourceSets.main.get().resources.exclude("META-INF/services/za.co.neroland.nerosecurity.compat.${siblingPkg[id]}.${siblingCls[id]}Bridge")
    }
}
if (!opacOn) {
    sourceSets.main.get().java.exclude("za/co/neroland/nerosecurity/compat/claims/OpacClaimProvider.java")
    sourceSets.main.get().resources.exclude("META-INF/services/za.co.neroland.nerosecurity.compat.claims.ClaimProvider")
}

dependencies {
    // NeroEconomy - OPTIONAL, compileOnly (never bundled or required). On obfuscated lines the jar is
    // intermediary-named, so it goes through Loom's remap. Dev clients load it only with -PwithNeroEconomy.
    val neroEconomyCoord = "za.co.neroland.neroeconomy:neroeconomy-fabric-$neroeconomyMc:$neroeconomyVersion"
    if (obfuscated) {
        "modCompileOnly"(neroEconomyCoord)
    } else {
        compileOnly(neroEconomyCoord)
    }
    if (project.hasProperty("withNeroEconomy")) {
        if (obfuscated) {
            "modRuntimeOnly"(neroEconomyCoord)
        } else {
            runtimeOnly(neroEconomyCoord)
        }
    }

    // Optional siblings - compileOnly, never bundled, never required.
    siblingIds.forEach { id ->
        if (siblingOn.getValue(id)) {
            val coord = "za.co.neroland.$id:$id-fabric-${siblingMc(id)}:${siblingVersion(id)}"
            if (obfuscated) {
                "modCompileOnly"(coord)
            } else {
                compileOnly(coord)
            }
            if (project.hasProperty(siblingRun.getValue(id))) {
                if (obfuscated) {
                    "modRuntimeOnly"(coord)
                } else {
                    runtimeOnly(coord)
                }
            }
        }
    }
    // Open Parties and Claims - compileOnly against the loader-neutral API jar.
    if (opacOn) {
        compileOnly("xaero.pac:open-parties-and-claims-common-$mc:$opacVersion") { isTransitive = false }
    }

    // JEI has no 1.20.5 build: that cell compiles against the 1.20.6 common API (jei_version_1.20.6).
    val jei1206 = rootPropOrNull("jei_version_1.20.6")
    if (mc == "1.20.5" && jei1206 != null) {
        compileOnly("mezz.jei:jei-1.20.6-common-api:$jei1206")
    }
}

// fabric.mod.json: NeroEconomy and the optional siblings are "suggests", floored at the compiled versions.
node.tokens["neroeconomy_version"] = neroeconomyVersion
siblingIds.forEach { id ->
    node.tokens["${id}_suggest"] = if (siblingOn.getValue(id)) ", \"$id\": \">=${siblingVersion(id)}\"" else ""
}
node.tokens["opac_suggest"] = if (opacOn) ", \"openpartiesandclaims\": \">=$opacVersion\"" else ""

// ------------------------------------------------------------------------------------------------------------
// Gallery capture (DEV ONLY, LOCAL ONLY, Fabric 26.4.1 cell only). A Fabric client game test in its own `gametest`
// source set (fabric/src/gametest) opens the game, builds the gallery scene and writes 1920x1080 PNGs to art/gallery/.
//   ./gradlew :fabric:26.4.1:captureGallery        (see art/gallery/README.md)
// It opens a game window, so it is opt-in: nothing here is a dependency of build/check/assemble/publish, and the
// gametest source set is never packed into `jar`.
// ------------------------------------------------------------------------------------------------------------
if (nerolandNode.mc == "26.4.1") {
    val galleryBranchDir = project.parent!!.projectDir
    (project.extensions.getByName("fabricApi") as FabricApiExtension).configureTests {
        createSourceSet.set(true)
        modId.set("nerosecurity_gallery")
        enableGameTests.set(false)
        enableClientGameTests.set(true)
        eula.set(true)
        clearRunDirectory.set(false) // never let Loom delete a run dir; this one is runs/gallery (ignored)
    }
    sourceSets.maybeCreate("gametest").apply {
        java.setSrcDirs(listOf("$galleryBranchDir/src/gametest/java"))
        resources.setSrcDirs(listOf("$galleryBranchDir/src/gametest/resources"))
    }
    val galleryRunDir = "runs/gallery"
    extensions.getByType<LoomGradleExtensionAPI>().runs.matching { it.name == "clientGameTest" }.configureEach {
        runDir(galleryRunDir)
        property("neroland.gallery.outDir", rootProject.file("art/gallery").absolutePath)
    }
    // Capture runs must not report to Sentry: seed the run dir's mod configs with telemetry off.
    val prepareGalleryRun = tasks.register("prepareGalleryRun") {
        doLast {
            val cfgDir = file("$galleryRunDir/config")
            cfgDir.mkdirs()
            listOf("nerosecurity", "nerolandcore").forEach { id ->
                val f = File(cfgDir, "$id.properties")
                var text = if (f.exists()) f.readText(Charsets.UTF_8) else ""
                text = if (text.contains("telemetryEnabled="))
                    text.replace(Regex("""(?m)^telemetryEnabled=.*$"""), "telemetryEnabled=false")
                else
                    text + "telemetryEnabled=false\n"
                f.writeText(text, Charsets.UTF_8)
            }
            // OpenGL for the capture: the Vulkan backend loses the device on some drivers when a screen opens.
            val options = file("$galleryRunDir/options.txt")
            val backend = "preferredGraphicsBackend:\"opengl\""
            val lines = if (options.exists()) options.readLines(Charsets.UTF_8) else emptyList()
            options.writeText((lines.filterNot { it.startsWith("preferredGraphicsBackend:") } + backend)
                .joinToString("\n", postfix = "\n"), Charsets.UTF_8)
        }
    }
    tasks.matching { it.name == "runClientGameTest" }.configureEach { dependsOn(prepareGalleryRun) }
    tasks.register("captureGallery") {
        group = "gallery"
        description = "Opens the game (Fabric 26.4.1) and captures the gallery images into art/gallery/. Local only."
        dependsOn(prepareGalleryRun, "runClientGameTest")
    }
    val captureGalleryPath = "${project.path}:captureGallery"
    gradle.taskGraph.whenReady {
        if (hasTask(captureGalleryPath)) {
            tasks.named<JavaExec>("runClientGameTest").configure {
                systemProperty("neroland.gallery.capture", "true")
            }
        }
    }

    // The Nero Mods Demo exhibit, through the real world list, picker and demo world; same rules as captureGallery.
    //   ./gradlew :fabric:26.4.1:captureDemo          (shots go to build/demo-capture/, listed in demo_shots.json)
    val demoOutDir = layout.buildDirectory.dir("demo-capture")
    tasks.register("captureDemo") {
        group = "gallery"
        description = "Opens the game (Fabric 26.4.1), builds the Nero Mods Demo world and screenshots it. Local only."
        dependsOn(prepareGalleryRun, "runClientGameTest")
    }
    val captureDemoPath = "${project.path}:captureDemo"
    gradle.taskGraph.whenReady {
        if (hasTask(captureDemoPath)) {
            tasks.named<JavaExec>("runClientGameTest").configure {
                systemProperty("neroland.demo.capture", "true")
                systemProperty("neroland.demo.outDir", demoOutDir.get().asFile.absolutePath)
            }
        }
    }
}
