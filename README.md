# Constants Manager
A tiny library that gives every mod one object with its constants: mod id, logger, network protocol version, and helpers built on them (resource locations, registry lookups, translation keys).

The `net.liukrast.constants` package only uses Minecraft and slf4j classes, so it does not depend on a mod loader.

## Implementation
```groovy
repositories {
    maven { url = "https://maven.liukrast.net" }
}

dependencies {
    implementation(jarJar("net.liukrast:constants_manager-1.21.1:1.1.0"))
}
```

## Usage
```java
public static final Constants CONSTANTS = Constants.of("my_mod");

ResourceLocation id = CONSTANTS.id("my_block");             // my_mod:my_block
Component name = CONSTANTS.translatable("gui.title");       // translation key my_mod.gui.title
CONSTANTS.getLogger().info("Loaded");
CreativeModeTab.Builder tab = CONSTANTS.createMainTab(() -> new ItemStack(Items.APPLE)); // titled itemGroup.my_mod
```

### Language files (since 1.1.0)
`LanguageHelper` adds shortcuts for datagen language providers. Implement it on your provider; on NeoForge, `LanguageProvider.add(String, String)` already fulfils it:
```java
public class MyLanguageProvider extends LanguageProvider implements LanguageHelper {
    public MyLanguageProvider(PackOutput output) { super(output, "my_mod", "en_us"); }

    @Override
    public String getModId() { return "my_mod"; }

    @Override
    protected void addTranslations() {
        addPrefixed("gui.title", "My Title");                                // my_mod.gui.title
        add(MyItems.WIDGET.get(), autoName("shiny_widget"));                 // "Shiny Widget"
        addShiftSummary(MyItems.WIDGET.get(), "Does something useful")
                .addLine("When Wrenched", "Does something else");
        createPonder("widget", "Using the Widget", "First text", "Second text");
        addRepetitive("my_mod.tip.").add("", "First tip").add("", "Second tip"); // my_mod.tip.1, my_mod.tip.2
    }
}
```
