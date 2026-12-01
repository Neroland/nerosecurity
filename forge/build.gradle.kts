import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import net.minecraftforge.gradle.ForgeGradleExtension
import net.minecraftforge.gradle.MinecraftExtensionForProject
import net.minecraftforge.gradle.SlimeLauncherOptions
import net.minecraftforge.jarjar.gradle.JarJarExtension
import net.minecraftforge.renamer.gradle.RenamerExtension

// forge: full MinecraftForge userdev via ForgeGradle 7. Shares the common module's
// source directly (single copy -> no drift).

plugins {
    id("net.minecraftforge.gradle")
    id("net.minecraftforge.jarjar")
    id("net.minecraftforge.renamer") apply false
    id("eclipse")
    id("maven-publish")
}

val stonecutter = extensions.getByType<StonecutterBuildExtension>()
val minecraft = extensions.getByType<MinecraftExtensionForProject>()
val fg = extensions.getByType<ForgeGradleExtension>()
fun rootProp(name: String): String = rootProject.property(name).toString()
fun prop(name: String): String? = findProperty(name)?.toString()?.takeIf { it.isNotEmpty() }
fun rootPropOrNull(name: String): String? = rootProject.findProperty(name)?.toString()?.takeIf { it.isNotEmpty() }

// MC version comes from the Stonecutter node (e.g. :forge:26.1.2), not a global property.
val mc: String = stonecutter.current.version
// A cell neroeconomy has no build for compiles against a neighbouring line (neroeconomy_mc_* in gradle.properties).
val neroeconomyMc = (findProperty("neroeconomy_mc_forge_$mc") ?: findProperty("neroeconomy_mc_$mc") ?: mc).toString()
val preComponents = stonecutter.eval(mc, "<1.20.5")
if (preComponents) {
    apply(plugin = "net.minecraftforge.renamer")
}
val forgeVersion = prop("forge_version_$mc")
        ?: throw GradleException("Missing forge_version_$mc in gradle.properties")
val jeiMc = if (mc == "1.20.5") "1.20.6" else mc
val jeiVersion = prop("jei_version_$jeiMc")
val emiFile = prop("emi_file_neoforge_$mc")
val nerolandcoreVersion = rootProp("nerolandcore_version")
val neroeconomyVersion = rootProp("neroeconomy_version")

// This node's projectDir is <loader>/versions/<v>; the authoritative loader source +
// templates live in the BRANCH root (forge/). Resolve branch-root paths via the parent.
val branchDir = project.parent!!.projectDir

// --- Optional siblings (compat facades) ---------------------------------------------------------------------
// NeroFactions, NeroColonies, Nerospace and Open Parties and Claims are compileOnly behind compat/<x>/<X>Compat:
// one bridge class per sibling imports it, found through a META-INF/services seam after isModLoaded. A
// `<x>_compat=false` property (gradle.properties or -P) drops the dependency, excludes that bridge class and its
// services line from the build, and leaves the optional manifest entry out, so the mod builds with no sibling
// artifact at all. Manifest floors are the compiled versions (ecosystem floor rule).
// A per-Minecraft-version flag (`<x>_compat_<mc>`) overrides the global one for this cell only.
fun compatOn(flag: String): Boolean = (rootPropOrNull("${flag}_$mc") ?: rootPropOrNull(flag) ?: "true").trim() == "true"
// Minecraft range: 1.21.x cells are bounded to their API line (gradle.properties); 26.x keep [mc,).
val mcCeiling = prop("mc_ceiling_$mc")
val mcFloor = prop("mc_floor_$mc") ?: mc
// A cell a sibling has no build for compiles against a neighbouring line of it (<sibling>_mc_*, siblings_mc_*).
fun siblingMc(sibling: String) = (findProperty("${sibling}_mc_forge_$mc") ?: findProperty("${sibling}_mc_$mc")
    ?: findProperty("siblings_mc_forge_$mc") ?: findProperty("siblings_mc_$mc") ?: mc).toString()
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
val forgeBuild = forgeVersion.split("-", limit = 2)[1]
val forgeMajor = forgeBuild.split('.')[0]

// Distinct, descriptive jar name per cell.
base { archivesName = "nerosecurity-forge-$mc" }

// Publish this cell's jar as a Maven artifact so other Nero mods can declare NeroSecurity a dependency:
// `za.co.neroland.nerosecurity:nerosecurity-forge-<mc>:<version>`. Mirrors Neroland Core's publishing setup.
// `./gradlew publishToMavenLocal` installs all nine cells locally for dev. Dependency-free POM on purpose.
publishing {
    publications {
        register<MavenPublication>("mod") {
            groupId = rootProp("mod_group_id")
            artifactId = "nerosecurity-forge-$mc"
            version = rootProp("mod_version")
            artifact(tasks.named("jar"))
        }
    }
    // Remote target so a fresh CI runner / clone (empty ~/.m2) can resolve NeroSecurity — GitHub Packages
    // Maven for the NeroSecurity repo. `publishToMavenLocal` still works for local dev; `publish` (or
    // publishModPublicationToGitHubPackagesRepository) pushes here. Auth: gradle props gpr.user/gpr.key,
    // else env GITHUB_ACTOR/GITHUB_TOKEN (both present in GitHub Actions). Lazy getOrNull() means a
    // build that doesn't touch this repo (e.g. a contributor with no token) won't fail at configuration.
    // Privacy (POPIA/GDPR): publishes only build artifacts + version strings, no personal data.
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/Neroland/nerosecurity")
            credentials {
                username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
                password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
            }
        }
    }
}

// Enable Forge's Jar-in-Jar task for embedded Sentry, mirroring Fabric include and NeoForge JarJar.
extensions.getByType<JarJarExtension>().register()

// Pull in the shared common source + resources.
sourceSets.main.get().java.srcDir(rootProject.extra["commonJava"]!!)
sourceSets.main.get().resources.srcDir(rootProject.extra["commonResources"]!!)

// Forge 26's ModLauncher builds a JPMS layer from the dev runtime classpath. If classes and
// processed resources are separate entries, the mod's classes can be seen as module "main" while
// mods.toml names the resources entry "nerosecurity", producing split-package startup failures.
sourceSets.main.get().output.setResourcesDir(sourceSets.main.get().java.classesDirectory.get().asFile)

@Suppress("UNCHECKED_CAST")
val forgeRuns = minecraft.runs as NamedDomainObjectContainer<SlimeLauncherOptions>
forgeRuns.configureEach {
    workingDir.set(layout.projectDirectory.dir("runs/client"))
    systemProperty("eventbus.api.strictRuntimeChecks", "true")
    systemProperty("forge.enabledGameTestNamespaces", rootProp("mod_id"))

    if (project.hasProperty("nerosecurityDebug")) {
        jvmArgs("-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:5005")
    }
}

forgeRuns.register("client")

forgeRuns.register("server") {
    workingDir.set(layout.projectDirectory.dir("runs/server"))
    args("--nogui")
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
    maven { name = "BlameJared"; url = uri("https://maven.blamejared.com/") }
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:$forgeVersion"))
    if (stonecutter.eval(mc, "<1.20.3")) {
        annotationProcessor("org.spongepowered:mixin:0.8.7:processor")
    }
    if (stonecutter.eval(mc, ">=1.21.6")) {
        annotationProcessor("net.minecraftforge:eventbus-validator:7.0.6")
    }

    // Neroland Core — REQUIRED shared foundation (config schema). Core ships as its own mod and
    // loads BEFORE NeroSecurity (see mods.toml, ordering = AFTER); it is never bundled.
    implementation("za.co.neroland.nerolandcore:nerolandcore-forge-$mc:$nerolandcoreVersion")

    // NeroEconomy — OPTIONAL. compileOnly: never bundled, never a hard requirement. Only the economy bridge
    // class imports it, and only after isModLoaded("neroeconomy"), so NeroSecurity runs without it.
    compileOnly("za.co.neroland.neroeconomy:neroeconomy-forge-$neroeconomyMc:$neroeconomyVersion")

    // Optional siblings — compileOnly, never bundled, never required (see the compat block above).
    siblingIds.forEach { id ->
        if (siblingOn.getValue(id)) {
            val coord = "za.co.neroland.$id:$id-forge-${siblingMc(id)}:${siblingVersion(id)}"
            compileOnly(coord)
        }
    }
    // Open Parties and Claims — compileOnly against the loader-neutral API jar (claims only ever deny).
    if (opacOn) {
        compileOnly("xaero.pac:open-parties-and-claims-common-$mc:$opacVersion") { isTransitive = false }
    }

    implementation("io.sentry:sentry:8.64.0")
    "jarJar"(group = "io.sentry", name = "sentry", version = "8.45.0")

    // JEI common API only; Forge 26.x loader artifacts are not yet published on the pinned JEI lines.
    if (jeiVersion != null) {
        compileOnly("mezz.jei:jei-$jeiMc-common-api:$jeiVersion")
    }

    // EMI: compile-only, so any shared compat/emi plugin compiles in the Forge cells. The port publishes no
    // Forge build, so this borrows the NeoForge jar for its loader-agnostic dev.emi.emi.api classes; nothing
    // EMI-related is loaded on Forge.
    if (emiFile != null) {
        compileOnly("curse.maven:emi-unofficial-port-unstable-1544558:$emiFile")
    }
}

// The optional sibling entries of the generated manifest: a dependency block per enabled sibling, "" otherwise.
fun tomlDep(modId: String, floor: String, reqKey: String, reqVal: String): String =
    "\n[[dependencies.${rootProp("mod_id")}]]\nmodId = \"$modId\"\n$reqKey = $reqVal\nversionRange = \"[$floor,)\"\nordering = \"AFTER\"\nside = \"BOTH\"\n"
// Expand mods.toml from src/main/templates into generated resources.
if (preComponents) {
    val renamer = extensions.getByType<RenamerExtension>()
    renamer.mappings.from(minecraft.dependency.toSrgFile)
    if (stonecutter.eval(mc, "<1.20.3")) {
        renamer.enableMixinRefmaps {
            config("nerosecurity-common.mixins.json")
            refMap.set("nerosecurity.refmap.json")
        }
        tasks.named<ProcessResources>("processResources") {
            filesMatching("nerosecurity-common.mixins.json") {
                filter { line: String -> line.replace("\"minVersion\": \"0.8\",", "\"minVersion\": \"0.8\", \"refmap\": \"nerosecurity.refmap.json\",") }
            }
        }
        tasks.named<Jar>("jar") {
            manifest.attributes(mapOf("MixinConfigs" to "nerosecurity-common.mixins.json"))
        }
    }
    val bundled = tasks.named<Jar>("jarJar") {
        archiveClassifier.set("dev-all")
    }
    renamer.classes("renameReleaseJar", bundled) {
        if (stonecutter.eval(mc, "<1.20.3")) {
            mappings(renamer.mixin.generatedMappings)
        }
        archiveClassifier.set("all")
    }
    tasks.named("assemble") { dependsOn("renameReleaseJar") }
}


val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val props = mapOf(
        "mod_id" to rootProp("mod_id"),
        "mod_version" to rootProp("mod_version"),
        "mod_name" to rootProp("mod_name"),
        "mod_authors" to rootProp("mod_authors"),
        "mod_license" to rootProp("mod_license"),
        "forge_loader_version_range" to "[$forgeMajor,)",
        "minecraft_version_range" to (if (mcCeiling != null) "[$mcFloor,$mcCeiling)" else "[$mc,)"),
        // Floor at the compiled Core version — see the NeoForge build script for the reasoning.
        "nerolandcore_version_range" to "[$nerolandcoreVersion,2.0)",
        "nerofactions_dep" to (if (siblingOn.getValue("nerofactions")) tomlDep("nerofactions", siblingVersion("nerofactions"), "mandatory", "false") else ""),
        "nerocolonies_dep" to (if (siblingOn.getValue("nerocolonies")) tomlDep("nerocolonies", siblingVersion("nerocolonies"), "mandatory", "false") else ""),
        "nerospace_dep" to (if (siblingOn.getValue("nerospace")) tomlDep("nerospace", siblingVersion("nerospace"), "mandatory", "false") else ""),
        "opac_dep" to (if (opacOn) tomlDep("openpartiesandclaims", opacVersion.toString(), "mandatory", "false") else ""),
    )
    inputs.properties(props)
    expand(props)
    from("$branchDir/src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}
sourceSets.main.get().resources.srcDir(generateModMetadata)

// Bundle the public wiki/*.md pages (plus a generated index.json) under assets/nerosecurity/wiki so the
// link module's wiki section can serve them (WIKI CONTRACT v1).
val generateWikiResources = tasks.register<Copy>("generateWikiResources") {
    val wikiSrcDir = file("${rootProject.projectDir}/wiki")
    from(wikiSrcDir) {
        include("*.md")
        into("assets/nerosecurity/wiki")
    }
    into(layout.buildDirectory.dir("generated/sources/wiki"))
    doLast {
        val outDir = layout.buildDirectory.dir("generated/sources/wiki/assets/nerosecurity/wiki").get().asFile
        outDir.mkdirs()
        val entries = mutableListOf<Pair<String, String>>()
        wikiSrcDir.listFiles()?.filter { it.isFile && it.name.endsWith(".md") }?.sortedBy { it.name }?.forEach { f ->
            val slug = f.name.substring(0, f.name.length - 3)
            var title = slug.replace("-", " ")
            for (line in f.readLines(Charsets.UTF_8)) {
                val t = line.trim()
                if (t.startsWith("# ")) { title = t.substring(2).trim(); break }
                if (t.isNotEmpty()) break
            }
            entries.add(slug to title)
        }
        val sb = StringBuilder("{\n  \"pages\": [\n")
        entries.forEachIndexed { i, e ->
            sb.append("    {\"slug\": ").append(groovy.json.JsonOutput.toJson(e.first))
              .append(", \"title\": ").append(groovy.json.JsonOutput.toJson(e.second)).append("}")
              .append(if (i < entries.size - 1) "," else "").append("\n")
        }
        sb.append("  ]\n}\n")
        File(outDir, "index.json").writeText(sb.toString(), Charsets.UTF_8)
    }
}
sourceSets.main.get().resources.srcDir(generateWikiResources)

// Pre-create run directories so VS Code debug-terminal cwd exists before first launch.
val createForgeRunDirs = tasks.register("createForgeRunDirs") {
    description = "Pre-create Forge run directories so the IDE debug-terminal cwd exists before first launch."
    doLast {
        file("runs/client").mkdirs()
        file("runs/server").mkdirs()
    }
}
tasks.matching { it.name == "configureLaunch" }.configureEach { dependsOn(createForgeRunDirs) }

// ecjCheck: run the Eclipse compiler over common + forge main sources, with the same prefs as VS Code.
val ecj by configurations.creating
dependencies {
    ecj("org.eclipse.jdt:ecj:+")
}
tasks.register<JavaExec>("ecjCheck") {
    group = "verification"
    description = "Run the Eclipse (IDE) analyzer over common + forge main sources and report its diagnostics."
    notCompatibleWithConfigurationCache("assembles the analysis classpath at execution time")
    dependsOn(tasks.named("compileJava"))
    classpath = ecj
    mainClass = "org.eclipse.jdt.internal.compiler.batch.Main"
    val exec = this
    doFirst {
        val main = sourceSets.main.get()
        val analysisCp = (main.compileClasspath.files + main.output.files)
                .filter { it.exists() }
                .joinToString(File.pathSeparator)
        // The source FILES, not the source dirs, so the `<x>_compat=false` excludes apply here exactly as in
        // compileJava. Passed through an @argfile (forward slashes) to keep the Windows command line short.
        val ecjSources = project.layout.buildDirectory.file("tmp/ecjCheck/sources.txt").get().asFile
        ecjSources.parentFile.mkdirs()
        ecjSources.writeText(main.java.files.joinToString("\n") { it.absolutePath.replace('\\', '/') } + "\n")
        val srcDirs = listOf("@" + ecjSources.absolutePath.replace('\\', '/'))
        exec.args = listOf(
                "--release", "${project.extra["javaRelease"]}",
                "-proc:none",
                "-d", "none",
                "-properties", rootProject.file("tools/ecj.prefs").absolutePath,
                // No '-warn:' override — tools/ecj.prefs is the single source of truth for severities.
                // A CLI -warn:+token forces a category ON regardless of the prefs `ignore`, so the
                // framework-interop nullness categories would re-appear. nullanalysis=enabled in the
                // prefs already turns annotation-based analysis on for the genuine categories.
                "-annotationpath", "CLASSPATH",
                "-classpath", analysisCp,
        ) + srcDirs
    }
}
