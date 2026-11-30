package com.shadowedblue.pettingcompat.mixin;

import com.shadowedblue.pettingcompat.PettingCompatConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.yigitguven.petting.util.PetEggHelper", remap = false)
public abstract class PetEggHelperMixin {

    @Inject(method = "canTame(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pettingcompat$canTame(LivingEntity entity, Item item, CallbackInfoReturnable<Boolean> cir) {
        if (PettingCompatConfig.isPettingIgnored(entity)) {
            cir.setReturnValue(false);
        }
    }
}
