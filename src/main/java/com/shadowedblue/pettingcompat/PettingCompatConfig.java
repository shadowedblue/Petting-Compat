package com.shadowedblue.pettingcompat;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.entity.PartEntity;

public final class PettingCompatConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PETTING_IGNORED;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        PETTING_IGNORED = b
                .comment("Entities the Petting mod should completely ignore: no taming, no pet inventory,",
                        "no sit/ride keybinds, no right-click handling. Clicks go to the mob's own mod instead.",
                        "Use full IDs (\"modid:mob\") or a whole mod (\"modid:*\").")
                .defineListAllowEmpty("pettingIgnoredEntities", List.of("modern_companions:*"),
                        () -> "modid:*", o -> o instanceof String s && s.contains(":"));
        SPEC = b.build();
    }

    private PettingCompatConfig() {}

    public static boolean isPettingIgnored(Entity entity) {
        if (entity == null) {
            return false;
        }
        if (entity instanceof PartEntity<?> part && part.getParent() != null) {
            entity = part.getParent();
        }
        List<? extends String> list;
        try {
            list = PETTING_IGNORED.get();
        } catch (IllegalStateException notLoadedYet) {
            return false;
        }
        if (list.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        String full = id.toString();
        String wholeMod = id.getNamespace() + ":*";
        for (String entry : list) {
            if (entry.equals(full) || entry.equals(wholeMod)) {
                return true;
            }
        }
        return false;
    }
}
