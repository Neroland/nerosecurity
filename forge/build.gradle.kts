import za.co.neroland.gradle.nerolandNode

// A MinecraftForge node (:forge:<mc>). Everything shared - ForgeGradle, JarJar, the legacy renamer, common/ source,
// Maven publishing, Neroland Core, Sentry, JEI/EMI, mods.toml tokens, the wiki bundle, runs, ecjCheck - is
// za.co.neroland.forge; this file holds what NeroSecurity does differently.
plugins {
    id("za.co.neroland.forge")
}

val node = nerolandNode
val mc = node.mc
fun rootProp(name: String): String = rootProject.property(name).toString()
fun rootPropOrNull(name: String): String? = rootProject.findProperty(name)?.toString()?.takeIf { it.isNotEmpty() }

// A cell NeroEconomy has no build for compiles against a neighbouring line (neroeconomy_mc_* in gradle.properties).
val neroeconomyMc = (findProperty("neroeconomy_mc_forge_$mc") ?: findProperty("neroeconomy_mc_$mc") ?: mc).toString()
val neroeconomyVersion = rootProp("neroeconomy_version")

// --- Optional siblings (compat facades) - see neoforge/build.gradle.kts for the contract. ---------------------
fun compatOn(flag: String): Boolean = (rootPropOrNull("${flag}_$mc") ?: rootPropOrNull(flag) ?: "true").trim() == "true"
fun siblingMc(sibling: String) = (findProperty("${sibling}_mc_forge_$mc") ?: findProperty("${sibling}_mc_$mc")
    ?: findProperty("siblings_mc_forge_$mc") ?: findProperty("siblings_mc_$mc") ?: mc).toString()
val siblingIds = listOf("nerofactions", "nerocolonies", "nerospace")
fun siblingVersion(id: String): String = rootProp("${id}_version")
val siblingPkg = mapOf("nerofactions" to "factions", "nerocolonies" to "colonies", "nerospace" to "nerospace")
val siblingCls = mapOf("nerofactions" to "Factions", "nerocolonies" to "Colonies", "nerospace" to "Nerospace")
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
    // NeroEconomy - OPTIONAL, compileOnly (never bundled or required).
    compileOnly("za.co.neroland.neroeconomy:neroeconomy-forge-$neroeconomyMc:$neroeconomyVersion")
    // Optional siblings - compileOnly, never bundled, never required.
    siblingIds.forEach { id ->
        if (siblingOn.getValue(id)) {
            compileOnly("za.co.neroland.$id:$id-forge-${siblingMc(id)}:${siblingVersion(id)}")
        }
    }
    // Open Parties and Claims - compileOnly against the loader-neutral API jar.
    if (opacOn) {
        compileOnly("xaero.pac:open-parties-and-claims-common-$mc:$opacVersion") { isTransitive = false }
    }
}

// The optional sibling entries of the generated mods.toml: a dependency block per enabled sibling, "" otherwise.
fun tomlDep(modId: String, floor: String): String =
    "\n[[dependencies.${rootProp("mod_id")}]]\nmodId = \"$modId\"\nmandatory = false\nversionRange = \"[$floor,)\"\nordering = \"AFTER\"\nside = \"BOTH\"\n"
siblingIds.forEach { id ->
    node.tokens["${id}_dep"] = if (siblingOn.getValue(id)) tomlDep(id, siblingVersion(id)) else ""
}
node.tokens["opac_dep"] = if (opacOn) tomlDep("openpartiesandclaims", opacVersion.toString()) else ""
