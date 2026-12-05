package io.github.littlebroto1.holdmybeer.mixin;

import io.github.littlebroto1.holdmybeer.client.HoldMyBeerClient;
import io.github.littlebroto1.holdmybeer.gui.HotbarRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Gui.class)
public class MixinGui {

    /** 1. blitSprite in renderItemHotbar = Hotbar-Hintergrund: Y-Position merken. */
    @Redirect(
            method = "renderItemHotbar",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V",
                    ordinal = 0))
    private void hotbarBlit(GuiGraphics instance, ResourceLocation sprite, int x, int y, int width, int height) {
        HotbarRenderer.HOTBAR_HEIGHT = y;
        instance.blitSprite(sprite, x, y, width, height);
    }

    /** 2. blitSprite = Auswahlrahmen: beim leeren Slot nicht an der Vanilla-Position zeichnen. */
    @Redirect(
            method = "renderItemHotbar",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V",
                    ordinal = 1))
    private void selectionBlit(GuiGraphics instance, ResourceLocation sprite, int x, int y, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.getInventory().selected != HoldMyBeerClient.EXTRA_SLOT) {
            instance.blitSprite(sprite, x, y, width, height);
        }
    }
}
