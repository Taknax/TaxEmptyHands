package io.github.littlebroto1.holdmybeer.mixin;

import io.github.littlebroto1.holdmybeer.ClientModConfig;
import io.github.littlebroto1.holdmybeer.network.SConfigData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class MixinPlayer extends LivingEntity {

    @Shadow
    public abstract Inventory getInventory();

    @Shadow
    public abstract ItemEntity drop(ItemStack stack, boolean dropAround, boolean includeThrowerName);

    protected MixinPlayer(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    /**
     * Wird dem Spieler bei ausgewaehltem Slot 9 etwas "in die Hand" gesetzt,
     * landet der Gegenstand stattdessen im naechsten freien Inventar-Slot (oder wird fallengelassen).
     */
    @Inject(
            method = "setItemSlot(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true)
    public void holdmybeer$handleSetItemSlot(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
        this.verifyEquippedItem(stack);
        if (this.getInventory().selected == 9
                && (slot == EquipmentSlot.MAINHAND
                || (slot == EquipmentSlot.OFFHAND && ClientModConfig.emptyOffhand))) {
            int freeSlot = this.getInventory().getFreeSlot();
            if (freeSlot == -1) {
                this.drop(stack, false, false);
            } else {
                this.getInventory().items.set(freeSlot, stack);
            }
            ci.cancel();
        }
    }

    /** Ist Slot 9 gewaehlt und der Spieler wuenscht eine leere Off-Hand, wird sie als leer gemeldet. */
    @Inject(method = "getItemBySlot", at = @At("HEAD"), cancellable = true)
    public void holdmybeer$handleGetItemBySlot(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
        if (slot == EquipmentSlot.OFFHAND
                && this.getInventory().selected == 9
                && ClientModConfig.SERVER_CONFIG_DATA.containsKey(this.getUUID())) {
            SConfigData data = ClientModConfig.SERVER_CONFIG_DATA.get(this.getUUID());
            if (data != null && data.emptyOffhand()) {
                cir.setReturnValue(ItemStack.EMPTY);
                cir.cancel();
            }
        }
    }
}
