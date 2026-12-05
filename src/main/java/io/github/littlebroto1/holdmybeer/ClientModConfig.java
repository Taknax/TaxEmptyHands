package io.github.littlebroto1.holdmybeer;

import io.github.littlebroto1.holdmybeer.network.SConfigData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = HoldMyBeer.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ClientModConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue EMPTY_OFFHAND = BUILDER
            .comment("If true then the offhand is empty as well.", "Default: true")
            .define("empty_offhand", true);

    public static final ModConfigSpec.BooleanValue PRESS_AND_HOLD = BUILDER
            .comment("Button is press and hold", "Default: false")
            .define("press_and_hold", false);

    public static final ModConfigSpec.BooleanValue SHOW_ICON = BUILDER
            .comment("Show empty hand icon by the hotbar", "Default: true")
            .define("show_icon", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    /** Pro Spieler (UUID) die Config-Daten des Clients. */
    public static final Map<UUID, SConfigData> SERVER_CONFIG_DATA = new ConcurrentHashMap<>();

    public static boolean emptyOffhand;
    public static boolean pressAndHold;
    public static boolean showIcon;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        emptyOffhand = EMPTY_OFFHAND.get();
        pressAndHold = PRESS_AND_HOLD.get();
        showIcon = SHOW_ICON.get();
    }
}
