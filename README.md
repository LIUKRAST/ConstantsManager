# Constants Manager
A tiny library that gives every mod one object with its constants: mod id, logger, network protocol version, and helpers built on them (resource locations, registry lookups, translation keys).

The `net.liukrast.constants` package only uses Minecraft and slf4j classes, so it does not depend on a mod loader.

## Implementation
```groovy
repositories {
    maven { url = "https://maven.liukrast.net" }
}

dependencies {
    implementation(jarJar("net.liukrast:constants_manager-1.21.1:1.0.0"))
}
```

## Usage
```java
public static final Constants CONSTANTS = Constants.of("my_mod");

ResourceLocation id = CONSTANTS.id("my_block");             // my_mod:my_block
Component name = CONSTANTS.translatable("gui.title");       // translation key my_mod.gui.title
CONSTANTS.getLogger().info("Loaded");
```
