package io.github.littlebroto1.holdmybeer;

import com.mojang.logging.LogUtils;
import io.github.littlebroto1.holdmybeer.network.SConfigData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod(HoldMyBeer.MODID)
public class HoldMyBeer {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final String MODID = "holdmybeer";
    private static final String PROTOCOL_VERSION = "1";

    public HoldMyBeer(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientModConfig.SPEC);
        modEventBus.addListener(HoldMyBeer::registerPayloads);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(SConfigData.TYPE, SConfigData.STREAM_CODEC, SConfigData::handle);
    }

    @EventBusSubscriber(modid = MODID)
    public static class ServerForgeEvents {
        @SubscribeEvent
        public static void playerLeaveEvent(PlayerEvent.PlayerLoggedOutEvent event) {
            ClientModConfig.SERVER_CONFIG_DATA.remove(event.getEntity().getUUID());
        }
    }
}
