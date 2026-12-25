package dev.mimicry.mimic.goal;

import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.FuzzyTargeting;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;

import java.util.ArrayList;
import java.util.List;

public class LootPigGoal extends MimicGoal {
    private static final int RADIUS = 8;

    private enum Phase { APPROACH, OPEN, FLEE, DONE }

    private Phase phase = Phase.DONE;
    private BlockPos chestPos;
    private int timer;
    private long nextSearch;

    public LootPigGoal(PathAwareEntity mob) {
        super(mob);
    }

    @Override
    public boolean canStart() {
        if (now() < nextSearch) return false;
        nextSearch = now() + 40; // buscar cada 2 s, no cada tick
        if (!world().getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) return false;

        chestPos = BlockPos.findClosest(mob.getBlockPos(), RADIUS, 4, this::hasStealableArmor)
                .map(BlockPos::toImmutable)
                .orElse(null);
        return chestPos != null;
    }

    private boolean hasStealableArmor(BlockPos pos) {
        return world().getBlockEntity(pos) instanceof ChestBlockEntity chest
                && !stealableSlots(chest).isEmpty();
    }

    /** Casillas del cofre con armadura para un hueco que el cerdo tenga libre. */
    private List<Integer> stealableSlots(ChestBlockEntity chest) {
        List<Integer> slots = new ArrayList<>();
        // Un cofre de estructura sin abrir generaría su botín al mirarlo: se ignora.
        if (chest.getLootTable() != null) return slots;

        for (int i = 0; i < chest.size(); i++) {
            ItemStack stack = chest.getStack(i);
            if (stack.getItem() instanceof ArmorItem armor
                    && armor.getSlotType().getType() == EquipmentSlot.Type.HUMANOID_ARMOR
                    && mob.getEquippedStack(armor.getSlotType()).isEmpty()) {
                slots.add(i);
            }
        }
        return slots;
    }

    @Override
    public void start() {
        phase = Phase.APPROACH;
        timer = 200; // se rinde a los 10 s si no llega
    }

    @Override
    public boolean shouldContinue() {
        return phase != Phase.DONE;
    }

    @Override
    public void tick() {
        timer--;
        switch (phase) {
            case APPROACH -> approach();
            case OPEN -> open();
            case FLEE -> flee();
            default -> { }
        }
    }

    private void approach() {
        Vec3d center = Vec3d.ofCenter(chestPos);
        if (mob.squaredDistanceTo(center) <= 2.5 * 2.5) {
            mob.getNavigation().stop();
            setChestLid(true);
            mob.playSound(SoundEvents.BLOCK_CHEST_OPEN, 1.0f, 1.0f);
            phase = Phase.OPEN;
            timer = 20;
        } else if (timer <= 0) {
            phase = Phase.DONE;
        } else if (mob.getNavigation().isIdle()) {
            mob.getNavigation().startMovingTo(center.x, center.y, center.z, 1.2);
        }
    }

    private void open() {
        mob.getLookControl().lookAt(Vec3d.ofCenter(chestPos));
        if (timer > 0) return;

        boolean stole = steal();
        setChestLid(false);
        phase = stole ? Phase.FLEE : Phase.DONE;
        timer = 200;
    }

    private boolean steal() {
        if (!(world().getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) return false;
        List<Integer> slots = stealableSlots(chest);
        if (slots.isEmpty()) return false;

        ItemStack loot = chest.removeStack(slots.get(mob.getRandom().nextInt(slots.size())), 1);
        chest.markDirty();
        if (!(loot.getItem() instanceof ArmorItem armor)) return false;

        EquipmentSlot slot = armor.getSlotType();
        mob.equipStack(slot, loot);               // los atributos de defensa se aplican solos
        mob.setEquipmentDropChance(slot, 2.0f);   // al morir siempre la devuelve, intacta
        mob.setPersistent();
        return true;
    }

    private void flee() {
        if (timer <= 0) {
            phase = Phase.DONE;
            return;
        }
        if (!mob.getNavigation().isIdle()) return;

        PlayerEntity player = world().getClosestPlayer(mob.getX(), mob.getY(), mob.getZ(),
                16.0, EntityPredicates.EXCEPT_SPECTATOR);
        if (player == null) return;

        Vec3d away = FuzzyTargeting.findFrom(mob, 16, 7, player.getPos());
        if (away != null) {
            mob.getNavigation().startMovingTo(away.x, away.y, away.z, 1.6);
        }
    }

    private void setChestLid(boolean open) {
        world().addSyncedBlockEvent(chestPos, world().getBlockState(chestPos).getBlock(), 1, open ? 1 : 0);
    }

    @Override
    public void stop() {
        if (phase == Phase.OPEN) setChestLid(false);
        phase = Phase.DONE;
        mob.getNavigation().stop();
    }
}
