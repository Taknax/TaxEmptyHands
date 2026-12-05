package io.github.littlebroto1.holdmybeer.mixin;

import io.github.littlebroto1.holdmybeer.client.HoldMyBeerClient;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class MixinClientPacketListener {

    @Inject(method = "handleSetCarriedItem", at = @At("HEAD"))
    private void holdmybeer$handleSetCarriedItem(ClientboundSetCarriedItemPacket packet, CallbackInfo ci) {
        HoldMyBeerClient.oldSlot = packet.getSlot();
    }

    /** Slot 9 (der zusaetzliche Slot) gilt ebenfalls als gueltiger Hotbar-Slot. */
    @Redirect(
            method = "handleSetCarriedItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Inventory;isHotbarSlot(I)Z"))
    private boolean holdmybeer$isHotbarSlot(int index) {
        return index >= 0 && index < 10;
    }
}
