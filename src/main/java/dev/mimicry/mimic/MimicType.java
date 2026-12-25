package dev.mimicry.mimic;

import com.mojang.serialization.Codec;
import dev.mimicry.mimic.goal.*;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.StringIdentifiable;

import java.util.function.Function;
import java.util.function.Supplier;

public enum MimicType implements StringIdentifiable {
    SNIPER_COW("sniper_cow", () -> EntityType.COW, SniperCowGoal::new),
    BOOM_VILLAGER("boom_villager", () -> EntityType.VILLAGER, BoomVillagerGoal::new),
    LOOT_PIG("loot_pig", () -> EntityType.PIG, LootPigGoal::new),
    TNT_CHICKEN("tnt_chicken", () -> EntityType.CHICKEN, TntChickenGoal::new);

    public static final Codec<MimicType> CODEC = StringIdentifiable.createCodec(MimicType::values);

    private final String id;
    private final Supplier<EntityType<? extends PathAwareEntity>> baseType;
    private final Function<PathAwareEntity, MimicGoal> goalFactory;

    MimicType(String id, Supplier<EntityType<? extends PathAwareEntity>> baseType,
              Function<PathAwareEntity, MimicGoal> goalFactory) {
        this.id = id;
        this.baseType = baseType;
        this.goalFactory = goalFactory;
    }

    @Override
    public String asString() {
        return id;
    }

    /** Especie que usa /summonmimic. */
    public EntityType<? extends PathAwareEntity> baseType() {
        return baseType.get();
    }

    public MimicGoal createGoal(PathAwareEntity mob) {
        return goalFactory.apply(mob);
    }

    public static MimicType byId(String id) {
        for (MimicType type : values()) {
            if (type.id.equals(id)) return type;
        }
        return null;
    }
}
