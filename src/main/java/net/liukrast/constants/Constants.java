package net.liukrast.constants;

import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Constants of a mod: its id, a logger, a network protocol version and helpers built on them.
 * <p>
 * Only Minecraft and slf4j classes are used here, so the same code can be built for any mod loader.
 * Create one instance per mod and keep it in a static field:
 * <pre>{@code
 * public static final Constants CONSTANTS = Constants.of("my_mod");
 * }</pre>
 */
public interface Constants {

    /**
     * @param modId the mod id, used as namespace and logger name
     * @return constants with protocol version {@code "1.0.0"}
     */
    static Constants of(String modId) {
        return of(modId, "1.0.0");
    }

    /**
     * @param modId    the mod id, used as namespace and logger name
     * @param protocol the network protocol version of the mod
     */
    static Constants of(String modId, String protocol) {
        Logger logger = LoggerFactory.getLogger(modId);
        return new Constants() {
            @Override
            public String getModId() {
                return modId;
            }

            @Override
            public Logger getLogger() {
                return logger;
            }

            @Override
            public String getProtocol() {
                return protocol;
            }
        };
    }

    String getModId();

    Logger getLogger();

    String getProtocol();

    /**
     * @param path the path, formatted with {@link String#format(String, Object...)} when arguments are given
     * @return {@code modid:path}
     */
    default ResourceLocation id(String path, Object... args) {
        return ResourceLocation.fromNamespaceAndPath(getModId(), args.length == 0 ? path : String.format(path, args));
    }

    /**
     * @return the values of {@code registry} registered under this mod's namespace
     */
    default <T> Stream<T> getElements(Registry<T> registry) {
        return getElementEntries(registry).map(Map.Entry::getValue);
    }

    /**
     * @return the entries of {@code registry} registered under this mod's namespace, keyed by path
     */
    default <T> Stream<Map.Entry<String, T>> getElementEntries(Registry<T> registry) {
        return registry.entrySet().stream()
                .filter(t -> t.getKey().location().getNamespace().equals(getModId()))
                .map(e -> Map.entry(e.getKey().location().getPath(), e.getValue()));
    }

    /**
     * @return a resource key in {@code registry} with id {@code modid:name}
     */
    default <T> ResourceKey<T> registerKey(ResourceKey<? extends Registry<T>> registry, String name) {
        return ResourceKey.create(registry, id(name));
    }

    /**
     * @return {@code modid.key}, the translation key convention used by {@link #translatable}
     */
    default String translationKey(String key) {
        return getModId() + "." + key;
    }

    /**
     * @return a translatable component for {@code modid.key}
     */
    default MutableComponent translatable(String key, Object... args) {
        return Component.translatable(translationKey(key), args);
    }

    /**
     * @return a literal component
     */
    default MutableComponent literal(String text) {
        return Component.literal(text);
    }

    /**
     * @return a creative tab builder titled {@code itemGroup.modid} with the given icon; add the items and build it
     */
    default CreativeModeTab.Builder createMainTab(Supplier<ItemStack> icon) {
        return CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup." + getModId()))
                .icon(icon);
    }
}
