package xin.vanilla.stellera;

import com.mojang.logging.LogUtils;
import lombok.Getter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import xin.vanilla.stellera.config.CommonConfig;
import xin.vanilla.stellera.config.CustomConfig;
import xin.vanilla.stellera.config.ExampleConfig;
import xin.vanilla.stellera.config.ServerConfig;
import xin.vanilla.stellera.event.ClientModEventHandler;
import xin.vanilla.stellera.network.ModNetworkHandler;
import xin.vanilla.stellera.network.SplitPacket;
import xin.vanilla.stellera.util.StelleraScheduler;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mod(StelleraRaid.MODID)
public class StelleraRaid {

    public static final String DEFAULT_COMMAND_PREFIX = "stellera";

    public static final String MODID = "stellera_raid";
    public static final String ARTIFACT_ID = "xin.vanilla";

    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * 服务端实例
     */
    @Getter
    private static MinecraftServer serverInstance;

    /**
     * 分片网络包缓存
     */
    @Getter
    private static final Map<String, List<? extends SplitPacket>> packetCache = new ConcurrentHashMap<>();

    /**
     * 方块注册表
     */
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);

    /**
     * 物品注册表
     */
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    /**
     * 创造模式物品栏注册表
     */
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    /**
     * 例子方块
     */
    public static final RegistryObject<Block> EXAMPLE_BLOCK = BLOCKS.register("example_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)));

    /**
     * 例子方块物品
     */
    public static final RegistryObject<Item> EXAMPLE_BLOCK_ITEM = ITEMS.register("example_block", () -> new BlockItem(EXAMPLE_BLOCK.get(), new Item.Properties()));

    /**
     * 例子物品
     */
    public static final RegistryObject<Item> EXAMPLE_ITEM = ITEMS.register("example_item", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().nutrition(1).saturationMod(2f).build())));

    /**
     * 例子创造模式物品栏
     */
    public static final RegistryObject<CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder().withTabsBefore(CreativeModeTabs.COMBAT).icon(() -> EXAMPLE_ITEM.get().getDefaultInstance()).displayItems((parameters, output) -> {
        output.accept(EXAMPLE_ITEM.get());
    }).build());

    public StelleraRaid(FMLJavaModLoadingContext context) {

        // 注册网络通道
        ModNetworkHandler.registerPackets();

        // 注册服务器启动和关闭事件
        MinecraftForge.EVENT_BUS.addListener(this::onServerStarting);
        MinecraftForge.EVENT_BUS.addListener(this::onServerStarted);
        MinecraftForge.EVENT_BUS.addListener(this::onServerStopping);

        // 注册当前实例到事件总线
        MinecraftForge.EVENT_BUS.register(this);
        // 注册调度器
        MinecraftForge.EVENT_BUS.register(StelleraScheduler.class);

        // 注册方块
        BLOCKS.register(context.getModEventBus());
        // 注册物品
        ITEMS.register(context.getModEventBus());
        // 注册创造模式物品栏
        CREATIVE_MODE_TABS.register(context.getModEventBus());

        // 注册配置
        // context.registerConfig(ModConfig.Type.COMMON, ExampleConfig.EXAMPLE_CONFIG);
        context.registerConfig(ModConfig.Type.COMMON, CommonConfig.COMMON_CONFIG);
        context.registerConfig(ModConfig.Type.SERVER, ServerConfig.SERVER_CONFIG);

        // 注册公共设置事件
        context.getModEventBus().addListener(this::onCommonSetup);
        // 注册客户端设置事件
        context.getModEventBus().addListener(this::onClientSetup);
        // 注册创造模式物品栏事件
        context.getModEventBus().addListener(this::onCreativeTabBuild);
        // 注册配置文件重载事件
        context.getModEventBus().addListener(this::onConfigReload);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            // 注册按键绑定
            context.getModEventBus().addListener(ClientModEventHandler::registerKeyBindings);
        }

    }

    /**
     * 公共设置阶段事件
     */
    private void onCommonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM COMMON SETUP");
        LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        // if (ExampleConfig.logDirtBlock) LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        // LOGGER.info("{}{}", ExampleConfig.magicNumberIntroduction, ExampleConfig.magicNumber);

        // ExampleConfig.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
    }

    /**
     * 客户端设置阶段事件
     */
    private void onClientSetup(final FMLClientSetupEvent event) {
    }

    /**
     * 创造模式物品栏图标构造事件
     */
    private void onCreativeTabBuild(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) event.accept(EXAMPLE_BLOCK_ITEM);
    }

    /**
     * 配置文件重载事件
     */
    private void onConfigReload(final ModConfigEvent event) {
        IConfigSpec<?> spec = event.getConfig().getSpec();
        if (spec == ServerConfig.SERVER_CONFIG) {
            ServerConfig.bake();
        } else if (spec == CommonConfig.COMMON_CONFIG) {
            CommonConfig.bake();
        }
        // else if (event.getConfig().getSpec() == ExampleConfig.EXAMPLE_CONFIG) {
        //     ExampleConfig.bake();
        // }
    }

    private void onServerStarting(ServerStartingEvent event) {
    }

    private void onServerStarted(ServerStartedEvent event) {
    }

    private void onServerStopping(ServerStoppingEvent event) {
    }


    // region 资源ID

    public static ResourceLocation emptyResource() {
        return createResource("", "");
    }

    public static ResourceLocation createResource(String path) {
        return createResource(StelleraRaid.MODID, path);
    }

    public static ResourceLocation createResource(String namespace, String path) {
        return ResourceLocation.tryBuild(namespace, path);
    }

    public static ResourceLocation parseResource(String location) {
        return ResourceLocation.tryParse(location);
    }

    // endregion 资源ID


    // region 外部方法
    public void reloadCustomConfig() {
        CustomConfig.loadCustomConfig(false);
    }
    // endregion 外部方法
}
