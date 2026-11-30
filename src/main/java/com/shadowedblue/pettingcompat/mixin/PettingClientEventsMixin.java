package com.shadowedblue.pettingcompat.mixin;

import com.shadowedblue.pettingcompat.PettingCompatConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Petting's keybinds (open inventory, sit, ride) resolve their target here and only
// unwrap Ender Dragon parts, so any other multi-part mob resolves to nothing.
@Pseudo
@Mixin(targets = "net.yigitguven.petting.client.PettingClientEvents", remap = false)
public abstract class PettingClientEventsMixin {

    @Inject(method = "getTargetLivingEntity", at = @At("RETURN"), cancellable = true, require = 0)
    private static void pettingcompat$unwrapPart(Minecraft mc, CallbackInfoReturnable<LivingEntity> cir) {
        if (PettingCompatConfig.isPettingIgnored(cir.getReturnValue())) {
            cir.setReturnValue(null);
            return;
        }
        if (cir.getReturnValue() != null || mc == null) {
            return;
        }
        Entity looked = mc.crosshairPickEntity;
        if (looked == null && mc.hitResult instanceof EntityHitResult hit) {
            looked = hit.getEntity();
        }
        if (looked instanceof PartEntity<?> part && part.getParent() instanceof LivingEntity parent && parent.isAlive()
                && !PettingCompatConfig.isPettingIgnored(parent)) {
            cir.setReturnValue(parent);
        }
    }
}
