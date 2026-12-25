package dev.mimicry.mimic;

import dev.mimicry.MimicryMod;
import dev.mimicry.config.MimicryConfig;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.List;

public final class MimicManager {
    /**
     * isMimic + mimicType en un solo dato: si la entidad lo tiene, es mímico.
     * Se guarda en el NBT de la entidad y sobrevive a reinicios.
     * (Los Data Components de 1.21 son para ItemStacks, no para entidades.)
     */
    public static final AttachmentType<MimicType> MIMIC_TYPE =
            AttachmentRegistry.createPersistent(MimicryMod.id("mimic_type"), MimicType.CODEC);

    private static final Identifier CHICKEN_HEALTH = MimicryMod.id("tnt_chicken_health");

    private MimicManager() {}

    public static void init() {
        // Cargar la clase ya registra el attachment.
    }

    /** Sorteo al generarse la entidad. Solo afecta a las especies de la config. */
    public static void rollSpawn(PathAwareEntity mob) {
        if (mob.hasAttached(MIMIC_TYPE)) return;

        MimicryConfig config = MimicryConfig.get();
        String entityId = Registries.ENTITY_TYPE.getId(mob.getType()).toString();
        List<String> allowed = config.typesByEntity.get(entityId);
        if (allowed == null || allowed.isEmpty()) return;
        if (mob.getRandom().nextDouble() >= config.mimicChance) return;

        MimicType type = MimicType.byId(allowed.get(mob.getRandom().nextInt(allowed.size())));
        if (type != null) assign(mob, type);
    }

    /** Marca la entidad. La IA se instala al entrar en el mundo (ENTITY_LOAD). */
    public static void assign(PathAwareEntity mob, MimicType type) {
        mob.setAttached(MIMIC_TYPE, type);

        // Sin esto, un golpe de espada mata al pollo (4 PV) antes de que pueda huir.
        if (type == MimicType.TNT_CHICKEN) {
            EntityAttributeInstance health = mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
            if (health != null) {
                health.removeModifier(CHICKEN_HEALTH);
                health.addPersistentModifier(new EntityAttributeModifier(
                        CHICKEN_HEALTH, 16.0, EntityAttributeModifier.Operation.ADD_VALUE));
                mob.setHealth(mob.getMaxHealth());
            }
        }
    }

    public static void installGoal(PathAwareEntity mob) {
        MimicType type = mob.getAttached(MIMIC_TYPE);
        MimicHolder holder = (MimicHolder) mob;
        if (type != null && holder.mimicry$getGoal() == null) {
            holder.mimicry$setGoal(type.createGoal(mob));
        }
    }
}
