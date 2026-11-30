package com.shadowedblue.pettingcompat.mixin;

import com.shadowedblue.pettingcompat.PettingCompatConfig;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Skip Petting's right-click handler for ignored mobs so the click reaches the mob's own mod.
@Pseudo
@Mixin(targets = "net.yigitguven.petting.event.PetTamingEvents", remap = false)
public abstract class PetTamingEventsMixin {

    @Inject(method = "onEntityInteract", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pettingcompat$skipIgnored(PlayerInteractEvent.EntityInteract event, CallbackInfo ci) {
        if (PettingCompatConfig.isPettingIgnored(event.getTarget())) {
            ci.cancel();
        }
    }
}
