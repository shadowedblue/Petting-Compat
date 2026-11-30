package com.shadowedblue.pettingcompat.mixin;

import com.shadowedblue.pettingcompat.PettingCompatConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.function.Supplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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

    @Unique
    private static Supplier<?> pettingcompat$petData;
    @Unique
    private static boolean pettingcompat$petDataResolved;

    // setSaddle only writes into pet data that already exists, so a saddle put on a pet
    // without it (a wolf tamed with bones and no collar) is deleted. Create the data first,
    // the way setCollar does.
    @Inject(method = "setSaddle(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"), require = 0)
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void pettingcompat$keepSaddle(LivingEntity entity, ItemStack saddle, CallbackInfo ci) {
        if (entity == null || saddle == null || saddle.isEmpty()) {
            return;
        }
        if (!pettingcompat$petDataResolved) {
            pettingcompat$petDataResolved = true;
            try {
                Object field = Class.forName("net.yigitguven.petting.init.PettingModAttachments").getField("PET_DATA").get(null);
                if (field instanceof Supplier<?> supplier) {
                    pettingcompat$petData = supplier;
                }
            } catch (ReflectiveOperationException | LinkageError e) {
                pettingcompat$petData = null;
            }
        }
        if (pettingcompat$petData == null) {
            return;
        }
        try {
            Supplier type = pettingcompat$petData;
            if (!entity.hasData(type)) {
                entity.getData(type);
            }
        } catch (RuntimeException e) {
            // Leave Petting's own behaviour in place.
        }
    }
}
