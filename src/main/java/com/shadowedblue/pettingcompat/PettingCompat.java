package com.shadowedblue.pettingcompat;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@Mod(PettingCompat.MOD_ID)
public class PettingCompat {
    public static final String MOD_ID = "pettingcompat";

    public PettingCompat(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, PettingCompatConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, PettingCompat::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, PettingCompat::onEntityInteractSpecific);
    }

    // Right-clicking a part hitbox targets the part, not the mob, so mods listening for
    // interactions on the mob never see the click. Replay it on the parent instead.
    private static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Entity parent = parentOf(event.getTarget());
        if (parent == null) {
            return;
        }
        InteractionResult result = event.getEntity().interactOn(parent, event.getHand());
        event.setCanceled(true);
        event.setCancellationResult(result);
    }

    // interactAt on a part would otherwise run first and may consume the click.
    private static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (parentOf(event.getTarget()) != null) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.PASS);
        }
    }

    private static Entity parentOf(Entity target) {
        if (target instanceof PartEntity<?> part) {
            Entity parent = part.getParent();
            if (parent != null && parent != target && !(parent instanceof PartEntity<?>) && parent.isAlive()) {
                return parent;
            }
        }
        return null;
    }
}
