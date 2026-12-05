package io.github.littlebroto1.holdmybeer.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.littlebroto1.holdmybeer.ClientModConfig;
import io.github.littlebroto1.holdmybeer.HoldMyBeer;
import io.github.littlebroto1.holdmybeer.client.HoldMyBeerClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

public class HotbarRenderer {
    // Seit 1.20.2 gibt es widgets.png nicht mehr; Vanilla nutzt GUI-Sprites.
    private static final ResourceLocation OFFHAND_LEFT_SPRITE =
            ResourceLocation.withDefaultNamespace("hud/hotbar_offhand_left");
    private static final ResourceLocation OFFHAND_RIGHT_SPRITE =
            ResourceLocation.withDefaultNamespace("hud/hotbar_offhand_right");
    private static final ResourceLocation SELECTION_SPRITE =
            ResourceLocation.withDefaultNamespace("hud/hotbar_selection");

    public static final ResourceLocation HANDS =
            ResourceLocation.fromNamespaceAndPath(HoldMyBeer.MODID, "textures/hands.png");

    /** Y-Position der Hotbar; wird von MixinGui beim Zeichnen der Vanilla-Hotbar gesetzt. */
    public static int HOTBAR_HEIGHT = 0;

    public static void renderEmptyHandGui(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!ClientModConfig.showIcon) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;

        Player player = mc.player;
        boolean left = player.getMainArm() == HumanoidArm.LEFT;
        int center = graphics.guiWidth() / 2;
        int selected = player.getInventory().selected;
        int iconOffset = left ? center - 91 - 29 : center + 91;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, -90.0F);

        if (left) {
            graphics.blitSprite(OFFHAND_LEFT_SPRITE, iconOffset, HOTBAR_HEIGHT - 1, 29, 24);
        } else {
            graphics.blitSprite(OFFHAND_RIGHT_SPRITE, iconOffset, HOTBAR_HEIGHT - 1, 29, 24);
        }

        if (selected == HoldMyBeerClient.EXTRA_SLOT) {
            int x = left ? iconOffset - 1 : iconOffset + 6;
            graphics.blitSprite(SELECTION_SPRITE, x, HOTBAR_HEIGHT - 1, 24, 23);
        }

        graphics.pose().popPose();

        if (left) {
            graphics.blit(HANDS, iconOffset + 3, HOTBAR_HEIGHT + 3, 0.0F, 0.0F, 16, 16, 256, 256);
        } else {
            graphics.blit(HANDS, iconOffset + 10, HOTBAR_HEIGHT + 3, 16.0F, 0.0F, 16, 16, 256, 256);
        }

        RenderSystem.disableBlend();
    }
}
