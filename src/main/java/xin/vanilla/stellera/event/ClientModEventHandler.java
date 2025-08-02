package xin.vanilla.stellera.event;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;
import xin.vanilla.stellera.StelleraRaid;

/**
 * 客户端 Mod事件处理器
 */
@Mod.EventBusSubscriber(modid = StelleraRaid.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientModEventHandler {
    private static final Logger LOGGER = LogManager.getLogger();

    private static final String CATEGORIES = "key.aotake_sweep.categories";

    /**
     * 垃圾箱快捷键
     */
    public static KeyMapping DUSTBIN_KEY = new KeyMapping(String.format("key.%s.open_dustbin", StelleraRaid.MODID),
            GLFW.GLFW_KEY_UNKNOWN, CATEGORIES);

    /**
     * 注册按键绑定
     */
    public static void registerKeyBindings(RegisterKeyMappingsEvent event) {
        LOGGER.debug("Registering key bindings");
        event.register(DUSTBIN_KEY);
    }

    @SubscribeEvent
    public static void registerCaps(RegisterCapabilitiesEvent event) {
        EventHandlerProxy.registerCaps(event);
    }

}
