package com.shadowedblue.pettingcompat.mixin;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Adds a Ride button to Petting's pet inventory, so riding doesn't depend on the Ride key
// (R by default, which shader and spell mods also use). It sends the same request as the
// key; the server still checks ownership, saddle and distance.
@Pseudo
@Mixin(targets = "net.yigitguven.petting.client.gui.PetInventoryScreen", remap = false)
public abstract class PetInventoryScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> {

    @Unique
    private static MethodHandle pettingcompat$getPet;
    @Unique
    private static MethodHandle pettingcompat$ridingEnabled;
    @Unique
    private static MethodHandle pettingcompat$mountPayload;
    @Unique
    private static boolean pettingcompat$resolved;

    private PetInventoryScreenMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"), require = 0)
    private void pettingcompat$addRideButton(CallbackInfo ci) {
        if (!pettingcompat$resolve()) {
            return;
        }
        LivingEntity pet;
        try {
            pet = (LivingEntity) pettingcompat$getPet.invoke(this.menu);
            if (pet == null || (pettingcompat$ridingEnabled != null && !(boolean) pettingcompat$ridingEnabled.invokeExact(pet))) {
                return;
            }
        } catch (Throwable t) {
            return;
        }
        int id = pet.getId();
        int width = 60;
        int x = this.leftPos + (this.imageWidth - width) / 2;
        int y = this.topPos + this.imageHeight + 4;
        if (y + 20 > this.height) {
            y = Math.max(0, this.topPos - 24);
        }
        this.addRenderableWidget(Button.builder(Component.translatable("pettingcompat.gui.ride"), button -> {
                    try {
                        PacketDistributor.sendToServer((CustomPacketPayload) pettingcompat$mountPayload.invoke(id));
                    } catch (Throwable ignored) {
                        return;
                    }
                    this.onClose();
                })
                .bounds(x, y, width, 20)
                .tooltip(Tooltip.create(Component.translatable("pettingcompat.gui.ride.tooltip")))
                .build());
    }

    @Unique
    private static boolean pettingcompat$resolve() {
        if (!pettingcompat$resolved) {
            pettingcompat$resolved = true;
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            try {
                Class<?> menu = Class.forName("net.yigitguven.petting.inventory.PetInventoryMenu");
                Class<?> payload = Class.forName("net.yigitguven.petting.network.MountPetPayload");
                pettingcompat$getPet = lookup.findVirtual(menu, "getPet", MethodType.methodType(LivingEntity.class));
                pettingcompat$mountPayload = lookup.findConstructor(payload, MethodType.methodType(void.class, int.class));
            } catch (ReflectiveOperationException | LinkageError e) {
                pettingcompat$getPet = null;
            }
            try {
                Class<?> helper = Class.forName("net.yigitguven.petting.util.PetHelper");
                pettingcompat$ridingEnabled = lookup.findStatic(helper, "isPetRidingEnabledFor", MethodType.methodType(boolean.class, LivingEntity.class));
            } catch (ReflectiveOperationException | LinkageError e) {
                pettingcompat$ridingEnabled = null;
            }
        }
        return pettingcompat$getPet != null && pettingcompat$mountPayload != null;
    }
}
