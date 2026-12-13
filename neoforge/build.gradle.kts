import za.co.neroland.gradle.nerolandNode

// A NeoForge node (:neoforge:<mc>). Everything shared - ModDevGradle, common/ source, Maven publishing, Neroland
// Core, Sentry JarJar, JEI/EMI, unit tests, neoforge.mods.toml tokens, the wiki bundle, runs, ecjCheck - is
// za.co.neroland.neoforge; this file holds what NeroSecurity does differently.
//
// 26.2 note: until NeoForge 26.2 is on the public Maven, self-build the 26.2.x branch
// (`./gradlew :neoforge:publishToMavenLocal`) and set neo_version_26.2 to the version it prints.
plugins {
    id("za.co.neroland.neoforge")
}

val node = nerolandNode
val mc = node.mc
fun rootProp(name: String): String = rootProject.property(name).toString()
fun rootPropOrNull(name: String): String? = rootProject.findProperty(name)?.toString()?.takeIf { it.isNotEmpty() }

// A cell NeroEconomy has no build for compiles against a neighbouring line (neroeconomy_mc_* in gradle.properties).
val neroeconomyMc = (findProperty("neroeconomy_mc_neoforge_$mc") ?: findProperty("neroeconomy_mc_$mc") ?: mc).toString()
val neroeconomyVersion = rootProp("neroeconomy_version")

// --- Optional siblings (compat facades) ---------------------------------------------------------------------
// NeroFactions, NeroColonies, Nerospace and Open Parties and Claims are compileOnly behind compat/<x>/<X>Compat:
// one bridge class per sibling imports it, found through a META-INF/services seam after isModLoaded. A
// `<x>_compat=false` property (gradle.properties or -P) drops the dependency, excludes that bridge class and its
// services line from the build, and leaves the optional manifest entry out, so the mod builds with no sibling
// artifact at all. Manifest floors are the compiled versions (ecosystem floor rule).
// A per-Minecraft-version flag (`<x>_compat_<mc>`) overrides the global one for this cell only.
fun compatOn(flag: String): Boolean = (rootPropOrNull("${flag}_$mc") ?: rootPropOrNull(flag) ?: "true").trim() == "true"
// A cell a sibling has no build for compiles against a neighbouring line of it (<sibling>_mc_*, siblings_mc_*).
fun siblingMc(sibling: String) = (findProperty("${sibling}_mc_neoforge_$mc") ?: findProperty("${sibling}_mc_$mc")
    ?: findProperty("siblings_mc_neoforge_$mc") ?: findProperty("siblings_mc_$mc") ?: mc).toString()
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
    // NeroEconomy - OPTIONAL. compileOnly: never bundled, never a hard requirement. Only the economy bridge
    // class imports it, and only after isModLoaded("neroeconomy"), so NeroSecurity runs without it.
    compileOnly("za.co.neroland.neroeconomy:neroeconomy-neoforge-$neroeconomyMc:$neroeconomyVersion")
    // Dev clients load NeroEconomy only with -PwithNeroEconomy; the default run proves it stays optional.
    if (project.hasProperty("withNeroEconomy")) {
        runtimeOnly("za.co.neroland.neroeconomy:neroeconomy-neoforge-$neroeconomyMc:$neroeconomyVersion")
    }

    // Optional siblings - compileOnly, never bundled, never required (see the compat block above).
    siblingIds.forEach { id ->
        if (siblingOn.getValue(id)) {
            val coord = "za.co.neroland.$id:$id-neoforge-${siblingMc(id)}:${siblingVersion(id)}"
            compileOnly(coord)
            // Dev clients load a sibling only with -PwithNeroFactions / -PwithNeroColonies / -PwithNerospace.
            if (project.hasProperty(siblingRun.getValue(id))) {
                runtimeOnly(coord)
            }
        }
    }
    // Open Parties and Claims - compileOnly against the loader-neutral API jar (claims only ever deny).
    if (opacOn) {
        compileOnly("xaero.pac:open-parties-and-claims-common-$mc:$opacVersion") { isTransitive = false }
        // NeoForge dev runs only (-PwithOpac); Fabric would also need Forge Config API Port, which is not wired.
        if (project.hasProperty("withOpac")) {
            runtimeOnly("xaero.pac:open-parties-and-claims-neoforge-$mc:$opacVersion")
        }
    }

    // JEI has no 1.20.5 build: that cell compiles against the 1.20.6 API (jei_version_1.20.6), with no runtime jar.
    val jei1206 = rootPropOrNull("jei_version_1.20.6")
    if (mc == "1.20.5" && jei1206 != null) {
        compileOnly("mezz.jei:jei-1.20.6-common-api:$jei1206")
        compileOnly("mezz.jei:jei-1.20.6-neoforge-api:$jei1206")
    }
}

// The optional sibling entries of the generated manifest: a dependency block per enabled sibling, "" otherwise.
fun tomlDep(modId: String, floor: String): String =
    "\n[[dependencies.${rootProp("mod_id")}]]\nmodId = \"$modId\"\ntype = \"optional\"\nversionRange = \"[$floor,)\"\nordering = \"AFTER\"\nside = \"BOTH\"\n"
siblingIds.forEach { id ->
    node.tokens["${id}_dep"] = if (siblingOn.getValue(id)) tomlDep(id, siblingVersion(id)) else ""
}
node.tokens["opac_dep"] = if (opacOn) tomlDep("openpartiesandclaims", opacVersion.toString()) else ""

tasks.named<Test>("test") {
    // Minecraft 1.20.2's registries refuse to initialise without a game bootstrap, which these plain-JVM tests
    // do not run. The suites that build dimension keys at class load run on every other cell.
    if (mc == "1.20.2") {
        // One JVM per test class: a suite that reaches a registry key through guarded code leaves the registries
        // unusable for the rest of its JVM, which would break the suites that bootstrap the game themselves.
        forkEvery = 1
        filter {
            excludeTestsMatching("za.co.neroland.nerosecurity.link.SecurityMapAlertsTest")
            excludeTestsMatching("za.co.neroland.nerosecurity.link.SecurityMapLayersTest")
        }
    }
}

// A NeoForge beta changes its API between builds (26.4 gave the player events a ServerPlayer getEntity() in
// 26.4.0.16-beta), so on a beta line require at least the beta this jar compiles against: an older one gets the
// loader's "update NeoForge" screen instead of a crash. Stable lines accept any NeoForge.
val neoPin = node.prop("neo_version_$mc")
node.tokens["neoforge_version_range"] = if (neoPin != null && neoPin.endsWith("-beta")) "[$neoPin,)" else "[0,)"
