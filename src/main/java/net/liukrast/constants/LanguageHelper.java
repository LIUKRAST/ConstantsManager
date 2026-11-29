package net.liukrast.constants;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Helpers for writing a mod's English (or any) language file from datagen.
 * <p>
 * Only Minecraft classes are used, so it works with the language provider of any mod loader:
 * implement it on your provider and route {@link #add(String, String)} to the loader's own method.
 * On NeoForge, {@code LanguageProvider.add(String, String)} already implements it:
 * <pre>{@code
 * public class MyLanguageProvider extends LanguageProvider implements LanguageHelper {
 *     public MyLanguageProvider(PackOutput output) { super(output, "my_mod", "en_us"); }
 *     public String getModId() { return "my_mod"; }
 *     protected void addTranslations() {
 *         addPrefixed("gui.title", "My Title");
 *     }
 * }
 * }</pre>
 * In keys passed to {@link #addReplaced}, {@code %s} is replaced with the mod id.
 */
public interface LanguageHelper {

    String getModId();

    /**
     * Adds one translation.
     */
    void add(String key, String value);

    /**
     * Adds {@code key} after replacing every {@code %s} with the mod id.
     */
    default void addReplaced(String key, String value) {
        add(String.format(key, getModId()), value);
    }

    /**
     * Adds {@code modid.key}.
     */
    default void addPrefixed(String key, String value) {
        addReplaced("%s." + key, value);
    }

    /**
     * @return {@code id} with each word capitalized and underscores replaced by spaces, e.g. {@code "linked_lever"} to {@code "Linked Lever"}
     */
    default String autoName(String id) {
        String[] words = id.split("_");
        for (int i = 0; i < words.length; i++) {
            if (!words[i].isEmpty())
                words[i] = words[i].substring(0, 1).toUpperCase() + words[i].substring(1);
        }
        return String.join(" ", words);
    }

    /**
     * Adds the header and texts of a ponder scene, keyed by the item's registry path.
     */
    default void createPonder(Item item, String header, String... tooltips) {
        createPonder(BuiltInRegistries.ITEM.getKey(item).getPath(), header, tooltips);
    }

    /**
     * Adds {@code modid.ponder.id.header} and {@code modid.ponder.id.text_N} for each text, starting from 1.
     */
    default void createPonder(String id, String header, String... tooltips) {
        addReplaced("%s.ponder." + id + ".header", header);
        for (int i = 0; i < tooltips.length; i++) {
            addReplaced("%s.ponder." + id + ".text_" + (i + 1), tooltips[i]);
        }
    }

    /**
     * Adds the summary of a shift tooltip, {@code <description id>.tooltip.summary}; add conditions with {@link ShiftBuilder#addLine}.
     */
    default ShiftBuilder addShiftSummary(ItemLike item, String summary) {
        return new ShiftBuilder(item, summary, this::add);
    }

    /**
     * Starts a list of keys {@code repetitiveKey + N} (or {@code repetitiveKey + key}), see {@link RepetitiveBuilder#add}.
     */
    default RepetitiveBuilder addRepetitive(String repetitiveKey) {
        return new RepetitiveBuilder(repetitiveKey, this::add);
    }

    /**
     * Like {@link #addRepetitive(String)}, and also adds {@code repetitiveKey + additionalKey}.
     */
    default RepetitiveBuilder addRepetitiveDefault(String repetitiveKey, String additionalKey, String value) {
        return new RepetitiveBuilder(repetitiveKey, this::add, additionalKey, value);
    }

    class ShiftBuilder {
        private final String key;
        private final BiConsumer<String, String> adder;
        protected int counter = 1;

        protected ShiftBuilder(ItemLike item, String summary, BiConsumer<String, String> adder) {
            this.key = item.asItem().getDescriptionId();
            this.adder = adder;
            adder.accept(this.key + ".tooltip.summary", summary);
        }

        /**
         * Adds {@code tooltip.conditionN} and {@code tooltip.behaviourN}, N starting from 1.
         */
        public void addLine(String condition, String behaviour) {
            adder.accept(key + ".tooltip.condition" + counter, condition);
            adder.accept(key + ".tooltip.behaviour" + counter, behaviour);
            counter++;
        }
    }

    class RepetitiveBuilder {
        private final String repetitiveKey;
        private final BiConsumer<String, String> adder;
        protected int counter = 1;

        protected RepetitiveBuilder(String repetitiveKey, BiConsumer<String, String> adder) {
            this.repetitiveKey = repetitiveKey;
            this.adder = adder;
        }

        protected RepetitiveBuilder(String repetitiveKey, BiConsumer<String, String> adder, String additionalKey, String value) {
            this(repetitiveKey, adder);
            adder.accept(repetitiveKey + additionalKey, value);
        }

        /**
         * Adds {@code repetitiveKey + key}, or {@code repetitiveKey + counter} when {@code key} is blank, then increments the counter.
         */
        public RepetitiveBuilder add(String key, String value) {
            adder.accept(repetitiveKey + (key.isBlank() ? counter : key), value);
            counter++;
            return this;
        }

        /**
         * Like {@link #add(String, String)}, with the key computed from the current counter.
         */
        public RepetitiveBuilder add(Function<String, String> keyFunc, String value) {
            return add(keyFunc.apply(Integer.toString(counter)), value);
        }

        public RepetitiveBuilder setCounter(int count) {
            this.counter = count;
            return this;
        }
    }
}
