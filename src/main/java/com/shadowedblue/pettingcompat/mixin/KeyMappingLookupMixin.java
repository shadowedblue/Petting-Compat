package com.shadowedblue.pettingcompat.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.client.settings.KeyMappingLookup;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Petting binds "Open Pet Inventory" to Shift + Right Click. NeoForge skips every
// unmodified binding on a key once a modifier binding matches, so with that default
// "Use Item" never fires while sneaking: no sneak-placing, no shift-clicking blocks or
// mobs (leads, backpack capture, ...). Petting only acts on the player's own tamed pet,
// so for anything else hand the click to the unmodified bindings.
@Mixin(value = KeyMappingLookup.class, remap = false)
public abstract class KeyMappingLookupMixin {

    @Unique
    private static final String PET_INVENTORY_KEY = "key.petting.open_pet_inventory";
    @Unique
    private static MethodHandle pettingcompat$isTamed;
    @Unique
    private static MethodHandle pettingcompat$isOwner;
    @Unique
    private static boolean pettingcompat$resolved;

    @Inject(method = "getAll(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)Ljava/util/List;", at = @At("RETURN"), cancellable = true, require = 0)
    private void pettingcompat$letSneakUseThrough(InputConstants.Key key, boolean releasing, CallbackInfoReturnable<List<KeyMapping>> cir) {
        if (releasing) {
            return;
        }
        List<KeyMapping> matches = cir.getReturnValue();
        if (matches == null || matches.stream().noneMatch(m -> PET_INVENTORY_KEY.equals(m.getName()))) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.hitResult instanceof EntityHitResult hit && pettingcompat$isOwnPet(hit.getEntity(), mc.player)) {
            return;
        }
        List<KeyMapping> plain = new ArrayList<>();
        for (KeyMapping mapping : mc.options.keyMappings) {
            if (mapping.getKey().equals(key) && mapping.getKeyModifier() == KeyModifier.NONE
                    && mapping.getKeyConflictContext().isActive()) {
                plain.add(mapping);
            }
        }
        if (!plain.isEmpty()) {
            cir.setReturnValue(plain);
        }
    }

    // Same test Petting applies before opening the pet inventory.
    @Unique
    private static boolean pettingcompat$isOwnPet(Entity target, Player player) {
        if (player == null) {
            return false;
        }
        if (target instanceof PartEntity<?> part) {
            target = part.getParent();
        }
        if (!(target instanceof LivingEntity living)) {
            return false;
        }
        if (!pettingcompat$resolved) {
            pettingcompat$resolved = true;
            try {
                Class<?> helper = Class.forName("net.yigitguven.petting.util.PetHelper");
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                pettingcompat$isTamed = lookup.findStatic(helper, "isTamed", MethodType.methodType(boolean.class, LivingEntity.class));
                pettingcompat$isOwner = lookup.findStatic(helper, "isOwner", MethodType.methodType(boolean.class, LivingEntity.class, Player.class));
            } catch (ReflectiveOperationException | LinkageError e) {
                pettingcompat$isTamed = null;
                pettingcompat$isOwner = null;
            }
        }
        if (pettingcompat$isTamed == null || pettingcompat$isOwner == null) {
            return true;
        }
        try {
            return (boolean) pettingcompat$isTamed.invokeExact(living) && (boolean) pettingcompat$isOwner.invokeExact(living, player);
        } catch (Throwable t) {
            return true;
        }
    }
}
