package com.shadowedblue.pettingcompat.mixin;

import com.shadowedblue.pettingcompat.PettingCompatConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Almost every Petting feature is gated on these checks, so answering "no" for
// ignored mobs makes Petting treat them as plain, untamed mobs.
@Pseudo
@Mixin(targets = "net.yigitguven.petting.util.PetHelper", remap = false)
public abstract class PetHelperMixin {

    @Inject(method = "isTamed(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pettingcompat$isTamed(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (PettingCompatConfig.isPettingIgnored(entity)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isOwner(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/player/Player;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pettingcompat$isOwnerLiving(LivingEntity entity, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (PettingCompatConfig.isPettingIgnored(entity)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isOwner(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/player/Player;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pettingcompat$isOwnerEntity(Entity entity, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (PettingCompatConfig.isPettingIgnored(entity)) {
            cir.setReturnValue(false);
        }
    }
}
