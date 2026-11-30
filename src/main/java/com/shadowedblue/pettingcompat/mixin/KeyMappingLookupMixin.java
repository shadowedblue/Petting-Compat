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
    private static MethodHandle pettingcompat$inventoryEnabled;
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
        if (pettingcompat$petInventoryWouldOpen(mc)) {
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

    // Mirrors Petting's own target choice: the entity under the crosshair (parts resolved
    // to their mob), otherwise the pet the player is riding.
    @Unique
    private static boolean pettingcompat$petInventoryWouldOpen(Minecraft mc) {
        Player player = mc.player;
        if (player == null || mc.level == null || mc.screen != null || !pettingcompat$resolve()) {
            return false;
        }
        try {
            if (!(boolean) pettingcompat$inventoryEnabled.invokeExact()) {
                return false;
            }
            Entity looked = mc.crosshairPickEntity;
            if (looked == null && mc.hitResult instanceof EntityHitResult hit) {
                looked = hit.getEntity();
            }
            if (looked instanceof PartEntity<?> part) {
                looked = part.getParent();
            }
            if (pettingcompat$isOwnPet(looked, player)) {
                return true;
            }
            return pettingcompat$isOwnPet(player.getVehicle(), player);
        } catch (Throwable t) {
            // Never trap sneak-clicks because Petting changed underneath us.
            return false;
        }
    }

    @Unique
    private static boolean pettingcompat$isOwnPet(Entity target, Player player) throws Throwable {
        return target instanceof LivingEntity living && living.isAlive()
                && (boolean) pettingcompat$isTamed.invokeExact(living)
                && (boolean) pettingcompat$isOwner.invokeExact(living, player);
    }

    @Unique
    private static boolean pettingcompat$resolve() {
        if (!pettingcompat$resolved) {
            pettingcompat$resolved = true;
            try {
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                Class<?> helper = Class.forName("net.yigitguven.petting.util.PetHelper");
                Class<?> config = Class.forName("net.yigitguven.petting.config.PettingServerConfig");
                pettingcompat$isTamed = lookup.findStatic(helper, "isTamed", MethodType.methodType(boolean.class, LivingEntity.class));
                pettingcompat$isOwner = lookup.findStatic(helper, "isOwner", MethodType.methodType(boolean.class, LivingEntity.class, Player.class));
                pettingcompat$inventoryEnabled = lookup.findStatic(config, "isPetInventoryEnabled", MethodType.methodType(boolean.class));
            } catch (ReflectiveOperationException | LinkageError e) {
                pettingcompat$isTamed = null;
            }
        }
        return pettingcompat$isTamed != null && pettingcompat$isOwner != null && pettingcompat$inventoryEnabled != null;
    }
}
