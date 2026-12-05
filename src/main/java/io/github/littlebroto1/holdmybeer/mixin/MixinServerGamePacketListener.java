package io.github.littlebroto1.holdmybeer.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListener {

    /** Der Server akzeptiert Slot-Indizes 0..9 statt 0..8. */
    @Redirect(
            method = "handleSetCarriedItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Inventory;getSelectionSize()I"))
    private int holdmybeer$changeSelectionSize() {
        return 10;
    }
}
