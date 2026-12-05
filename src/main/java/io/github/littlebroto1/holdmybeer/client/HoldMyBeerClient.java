package io.github.littlebroto1.holdmybeer.client;

import io.github.littlebroto1.holdmybeer.ClientModConfig;
import io.github.littlebroto1.holdmybeer.HoldMyBeer;
import io.github.littlebroto1.holdmybeer.gui.HotbarRenderer;
import io.github.littlebroto1.holdmybeer.network.SConfigData;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class HoldMyBeerClient {
    /** Index des zusaetzlichen (immer leeren) Slots. */
    public static final int EXTRA_SLOT = 9;

    /** Slot, der vor dem Wechsel auf den leeren Slot ausgewaehlt war. */
    public static int oldSlot = 0;

    public static final KeyMapping EXTRA_SLOT_KEYBIND =
            new KeyMapping("key.empty.slot", GLFW.GLFW_KEY_0, "key.categories.inventory");

    private HoldMyBeerClient() {}

    public static void handleExtraSlotInput(int keyOrButton, int action) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Inventory inventory = mc.player.getInventory();

        if (ClientModConfig.pressAndHold) {
            if (keyOrButton == EXTRA_SLOT_KEYBIND.getKey().getValue()) {
                if (action == GLFW.GLFW_PRESS && EXTRA_SLOT_KEYBIND.consumeClick()) {
                    oldSlot = inventory.selected;
                    inventory.selected = EXTRA_SLOT;
                } else if (action == GLFW.GLFW_RELEASE) {
                    inventory.selected = oldSlot;
                }
            }
            if (EXTRA_SLOT_KEYBIND.isDown()) {
                // solange die Taste gehalten wird, alle anderen Tastendruecke verwerfen
                for (KeyMapping mapping : mc.options.keyMappings) {
                    while (mapping.consumeClick()) {
                        // verwerfen
                    }
                }
            }
        } else {
            while (EXTRA_SLOT_KEYBIND.consumeClick()) {
                inventory.selected = EXTRA_SLOT;
            }
        }
    }

    @EventBusSubscriber(modid = HoldMyBeer.MODID, value = Dist.CLIENT)
    public static class GameEvents {
        @SubscribeEvent
        public static void onKeyPress(InputEvent.Key event) {
            handleExtraSlotInput(event.getKey(), event.getAction());
        }

        // Post: erst nach der Vanilla-Verarbeitung ist der Klick im KeyMapping registriert
        @SubscribeEvent
        public static void onMouseInput(InputEvent.MouseButton.Post event) {
            handleExtraSlotInput(event.getButton(), event.getAction());
        }

        @SubscribeEvent
        public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            if (ClientModConfig.pressAndHold && mc.player.getInventory().selected == EXTRA_SLOT) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onClientLogin(ClientPlayerNetworkEvent.LoggingIn event) {
            SConfigData data = new SConfigData(ClientModConfig.emptyOffhand);
            ClientModConfig.SERVER_CONFIG_DATA.putIfAbsent(event.getPlayer().getUUID(), data);
            PacketDistributor.sendToServer(data);
        }
    }

    @EventBusSubscriber(modid = HoldMyBeer.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModEvents {
        @SubscribeEvent
        public static void registerLayers(RegisterGuiLayersEvent event) {
            event.registerAbove(
                    VanillaGuiLayers.HOTBAR,
                    ResourceLocation.fromNamespaceAndPath(HoldMyBeer.MODID, "empty_slot_indicator"),
                    HotbarRenderer::renderEmptyHandGui);
        }

        @SubscribeEvent
        public static void registerKeyBinds(RegisterKeyMappingsEvent event) {
            event.register(EXTRA_SLOT_KEYBIND);
        }
    }
}
