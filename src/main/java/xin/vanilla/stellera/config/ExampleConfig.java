package xin.vanilla.stellera.config;

import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;
import xin.vanilla.stellera.StelleraRaid;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Deprecated
public class ExampleConfig {

    public static final ForgeConfigSpec EXAMPLE_CONFIG;

    private static final ForgeConfigSpec.BooleanValue LOG_DIRT_BLOCK;

    private static final ForgeConfigSpec.IntValue MAGIC_NUMBER;

    public static final ForgeConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION;

    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS;

    static {
        ForgeConfigSpec.Builder EXAMPLE_BUILDER = new ForgeConfigSpec.Builder();

        LOG_DIRT_BLOCK = EXAMPLE_BUILDER.comment("Whether to log the dirt block on common setup").define("logDirtBlock", true);

        MAGIC_NUMBER = EXAMPLE_BUILDER.comment("A magic number").defineInRange("magicNumber", 42, 0, Integer.MAX_VALUE);

        MAGIC_NUMBER_INTRODUCTION = EXAMPLE_BUILDER.comment("What you want the introduction message to be for the magic number").define("magicNumberIntroduction", "The magic number is... ");

        ITEM_STRINGS = EXAMPLE_BUILDER.comment("A list of items to log on common setup.").defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), ExampleConfig::validateItemName);

        EXAMPLE_CONFIG = EXAMPLE_BUILDER.build();
    }

    private static boolean validateItemName(final Object obj) {
        return obj instanceof final String itemName && ForgeRegistries.ITEMS.containsKey(StelleraRaid.parseResource(itemName));
    }


    public static boolean logDirtBlock;
    public static int magicNumber;
    public static String magicNumberIntroduction;
    public static Set<Item> items;

    public static void bake() {
        logDirtBlock = LOG_DIRT_BLOCK.get();
        magicNumber = MAGIC_NUMBER.get();
        magicNumberIntroduction = MAGIC_NUMBER_INTRODUCTION.get();

        items = ITEM_STRINGS.get().stream().map(itemName -> ForgeRegistries.ITEMS.getValue(StelleraRaid.parseResource(itemName))).collect(Collectors.toSet());
    }
}
