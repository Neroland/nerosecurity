// Stonecutter controller: the root project's build script (Stonecutter repoints rootProject.buildFileName here).
// The shared node configuration (Java release per line, repositories, common/ processing and renames, resource
// overlays, legacy datapack rewrites, Eclipse projects, syncModels/genAssets) is za.co.neroland.controller; this
// file holds what NeroSecurity does differently.
plugins {
    id("za.co.neroland.controller")
}

// The version checked out in the IDE / used by a plain `build`. Switch with the generated
// `stonecutterSwitchTo<v>` tasks (or the IDE button). A string LITERAL: Stonecutter rewrites it in place on switch.
stonecutter active "26.4.1"

neroland {
    dependsOnCore = true
    // Optional siblings (compileOnly, behind compat/<x> facades): mavenLocal() or their GitHub Packages repositories.
    siblings("neroeconomy", "nerofactions", "nerocolonies", "nerospace")
    wikiResources = true
    // NeoForge mods.toml uses `mandatory` below 1.20.5.
    legacyDependencyBelow = "1.20.5"
    fabricLegacyAccessWidener = { "legacy.accesswidener" }
    legacyItemModels = false
    legacyLootMatchTool = false
    legacyRecipes {
        unlocks = false
    }

    // Mechanical renames for older lines, applied after Neroland Core's baseline.
    // These run after Core's baseline, so Identifier is already ResourceLocation and fromNamespaceAndPath(..) is
    // already new ResourceLocation(..) here.
    rename("1.20.5", """(Type<(\w+)> TYPE = new Type<>\(\s*(?:id|new ResourceLocation)\([^;]+?\))\);""", "\$1, \$2.class);")
    rename("1.20.5", """ResourceLocation\.STREAM_CODEC\.encode\(buf, row\.block\(\)\)""", "buf.writeResourceLocation(row.block())")
    rename("1.20.5", """ResourceLocation\.STREAM_CODEC\.decode\(buf\)""", "buf.readResourceLocation()")
    rename("1.20.2", """mouseScrolled\(double x, double y, double scrollX, double scrollY\)""", "mouseScrolled(double x, double y, double scrollY)")
    rename("1.20.2", """super\.mouseScrolled\(x, y, scrollX, scrollY\)""", "super.mouseScrolled(x, y, scrollY)")
    rename("1.20.5", """void saveAdditional\(((?:net\.minecraft\.nbt\.)?CompoundTag \w+), (?:net\.minecraft\.core\.)?HolderLookup\.Provider registries\)""", "void saveAdditional(\$1)")
    rename("1.20.5", """protected void loadAdditional\(((?:net\.minecraft\.nbt\.)?CompoundTag \w+), (?:net\.minecraft\.core\.)?HolderLookup\.Provider registries\)""", "public void load(\$1)")
    rename("1.20.5", """super\.saveAdditional\((\w+), registries\)""", "super.saveAdditional(\$1)")
    rename("1.20.5", """super\.loadAdditional\((\w+), registries\)""", "super.load(\$1)")
    rename("1.20.3", """\breturn super\.playerWillDestroy\(""", "super.playerWillDestroy(")
    rename("1.20.3", """\bBlockState playerWillDestroy\(""", "void playerWillDestroy(")
    rename("1.20.5", """stack\.limitSize\(getMaxStackSize\(stack\)\);""", "stack.setCount(Math.min(stack.getCount(), Math.min(getMaxStackSize(), stack.getMaxStackSize())));")
    rename("1.20.5", """\bprotected ((?:[\w.]+ )?(?:getVisualShape|skipRendering|onProjectileHit|onExplosionHit|randomTick|attack|isPathfindable|getRenderShape|isSignalSource|getSignal|getDirectSignal|rotate|mirror|onRemove|updateShape|getShape|getCollisionShape|getDestroyProgress|neighborChanged|tick|entityInside|getAnalogOutputSignal|hasAnalogOutputSignal)\()""", "public \$1")
    rename("1.20.5", """\bgetUpdateTag\(HolderLookup\.Provider registries\)""", "getUpdateTag()")
    rename("1.20.5", """Value(Input|Output)\.of\(tag, registries\)""", "Value\$1.of(tag, null)")
    rename("1.20.5", """this\.registries\.createSerializationContext\(NbtOps\.INSTANCE\)""", "NbtOps.INSTANCE")
    rename("1.20.5", """ContainerHelper\.(saveAllItems|loadAllItems)\(((?:input|output)\.tag\(\), \w+), (?:input|output)\.registries\(\)\)""", "ContainerHelper.\$1(\$2)")
    rename("1.20.5", """\.lenientOptionalFieldOf\(""", ".optionalFieldOf(")
    rename("1.20.5", """getMaxStackSize\(stack\)""", "Math.min(getMaxStackSize(), stack.getMaxStackSize())")
    rename("1.20.5", """(\w+)\.limitSize\(([^;]+)\);""", "\$1.setCount(Math.min(\$1.getCount(), \$2));")
    rename("1.20.5", """Item\.TooltipContext context""", "@org.jetbrains.annotations.Nullable net.minecraft.world.level.Level context")
    rename("1.20.5", """\.withColor\(([^\n()]+)\)""", ".withStyle(style -> style.withColor(\$1))")
    rename("1.20.5", """\.getOrThrow\(\)""", ".result().orElseThrow()")
    rename("1.20.5", """new FriendlyByteBuf\(Unpooled\.buffer\(\), RegistryAccess\.EMPTY\)""", "new FriendlyByteBuf(Unpooled.buffer())")
    rename("1.21", """\bResourceLocation::parse\b""", "ResourceLocation::new")
    // --- NeroSecurity additions (pure renames; same rules as above) ---
    // 1.21.11 renamed ResourceLocationArgument -> IdentifierArgument (with ResourceLocation -> Identifier).
    rename("1.21.11", """\bIdentifierArgument\b""", "ResourceLocationArgument")
    // 1.21.2 made blocks/items carry their registry key in their Properties (mandatory .setId(key)), and a
    // block item's description prefix an explicit opt-in; before it neither call exists and both are implied.
    rename("1.21.2", """\.setId\(key\)""", "")
    rename("1.21.2", """\.useBlockDescriptionPrefix\(\)""", "")
    // 26.1 renamed Entity.getTags() -> entityTags(), and the GUI draw methods render* -> extract* (same
    // arguments). The centeredText rename is keyed on the graphics receiver names, like text() above.
    rename("26.1", """\.entityTags\(\)""", ".getTags()")
    rename("26.1", """\bextractWidgetRenderState\(""", "renderWidget(")
    rename("1.20.5", """protected void renderWidget\(""", "public void renderWidget(")
    rename("26.1", """\bextractLabels\(""", "renderLabels(")
    rename("26.1", """\b(g|graphics|guiGraphics)\.centeredText\(""", "\$1.drawCenteredString(")
    // 26.1 moved CameraRenderState into renderer.state.level; 1.21.11 moved RenderType into renderer.rendertype.
    rename("26.1", """import net\.minecraft\.client\.renderer\.state\.level\.CameraRenderState;""", "import net.minecraft.client.renderer.state.CameraRenderState;")
    rename("1.21.11", """import net\.minecraft\.client\.renderer\.rendertype\.RenderType;""", "import net.minecraft.client.renderer.RenderType;")
    // Before 1.21.9 there are no input-event records and no block-entity render states / submit collector.
    // NeroSecurity ships look-alikes in client.compat and client.render.compat; only the imports differ.
    rename("1.21.9", """import net\.minecraft\.client\.input\.(MouseButtonEvent|KeyEvent|CharacterEvent);""", "import za.co.neroland.nerosecurity.client.compat.\$1;")
    rename("1.21.9", """import net\.minecraft\.client\.renderer\.SubmitNodeCollector;""", "import za.co.neroland.nerosecurity.client.render.compat.SubmitNodeCollector;")
    rename("1.21.9", """import net\.minecraft\.client\.renderer\.blockentity\.(BlockEntityRenderer|BlockEntityRendererProvider);""", "import za.co.neroland.nerosecurity.client.render.compat.\$1;")
    rename("1.21.9", """import net\.minecraft\.client\.renderer\.blockentity\.state\.BlockEntityRenderState;""", "import za.co.neroland.nerosecurity.client.render.compat.BlockEntityRenderState;")
    rename("1.21.9", """import net\.minecraft\.client\.renderer\.feature\.ModelFeatureRenderer;""", "import za.co.neroland.nerosecurity.client.render.compat.ModelFeatureRenderer;")
    rename("1.21.9", """import net\.minecraft\.client\.renderer\.state\.CameraRenderState;""", "import za.co.neroland.nerosecurity.client.render.compat.CameraRenderState;")
    // NeroSecurity's block entities need a little more of the ValueInput/ValueOutput API than Core's look-alikes
    // carry (child stores, float/double values), so below 1.21.6 the imports Core's rules produced point at
    // NeroSecurity's own look-alikes in data.compat instead.
    rename("1.21.6", """import za\.co\.neroland\.nerolandcore\.data\.compat\.(ValueInput|ValueOutput);""", "import za.co.neroland.nerosecurity.data.compat.\$1;")
    // 1.21.11 moved Villager into entity.npc.villager; 1.21.5 renamed Entity.moveTo(..) -> snapTo(..).
    rename("1.21.11", """import net\.minecraft\.world\.entity\.npc\.villager\.Villager;""", "import net.minecraft.world.entity.npc.Villager;")
    rename("1.21.5", """\.snapTo\(""", ".moveTo(")
}

// Open Parties and Claims (optional claim compat, compileOnly). Restricted to its group so this maven can never
// serve anything else. Added after the convention's repositories.
afterEvaluate {
    subprojects {
        repositories {
            maven {
                name = "ChocolateMinecraft"
                url = uri("https://chocolateminecraft.com/maven")
                content { includeGroup("xaero.pac") }
            }
        }
    }
}
