package com.shadowedblue.pettingcompat.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.client.settings.KeyMappingLookup;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Petting binds "Open Pet Inventory" to Shift + Right Click. NeoForge skips every
// unmodified binding on a key once a modifier binding matches, so with that default
// "Use Item" never fires while sneaking: no sneak-placing, no shift-clicking blocks.
// Unless the player is looking at a mob, hand the click to the unmodified bindings.
@Mixin(value = KeyMappingLookup.class, remap = false)
public abstract class KeyMappingLookupMixin {

    private static final String PET_INVENTORY_KEY = "key.petting.open_pet_inventory";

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
        if (mc.hitResult instanceof EntityHitResult hit && (hit.getEntity() instanceof LivingEntity || hit.getEntity() instanceof PartEntity<?>)) {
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
}
