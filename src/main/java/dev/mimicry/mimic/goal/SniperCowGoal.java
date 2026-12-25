package dev.mimicry.mimic.goal;

import dev.mimicry.config.MimicryConfig;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;

public class SniperCowGoal extends MimicGoal {
    private static final int DURATION = 200;      // 10 s
    private static final int COOLDOWN = 100;      // respiro tras cada ráfaga
    private static final double TRIGGER_RANGE = 4.0;

    private LivingEntity target;
    private int ticksLeft;
    private long readyAt;

    public SniperCowGoal(PathAwareEntity mob) {
        super(mob);
        // Si el chunk se descargó en pleno ataque, el arco quedó guardado.
        if (mob.getMainHandStack().isOf(Items.BOW)) {
            mob.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
    }

    @Override
    public void onDamaged(ServerPlayerEntity player) {
        target = player;
        readyAt = 0; // un golpe ignora el enfriamiento
    }

    @Override
    public boolean canStart() {
        if (target != null && !target.isAlive()) target = null; // murió o reapareció
        if (now() < readyAt) return false;
        if (target == null) {
            PlayerEntity near = world().getClosestPlayer(mob.getX(), mob.getY(), mob.getZ(),
                    TRIGGER_RANGE, EntityPredicates.EXCEPT_SPECTATOR);
            target = near;
        }
        return target != null && target.isAlive();
    }

    @Override
    public boolean shouldContinue() {
        return ticksLeft > 0 && target != null && target.isAlive()
                && target.getWorld() == mob.getWorld() && mob.squaredDistanceTo(target) < 32 * 32;
    }

    @Override
    public void start() {
        ticksLeft = DURATION;
        mob.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        mob.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f); // no farmeable
        mob.playSound(SoundEvents.ENTITY_SKELETON_AMBIENT, 1.0f, 1.0f);
    }

    @Override
    public void tick() {
        mob.getNavigation().stop();
        mob.getLookControl().lookAt(target, 30.0f, 30.0f);
        mob.setBodyYaw(mob.getHeadYaw());

        if (--ticksLeft % MimicryConfig.get().sniperShotIntervalTicks == 0 && mob.canSee(target)) {
            shoot();
        }
    }

    private void shoot() {
        ItemStack bow = mob.getMainHandStack();
        if (!bow.isOf(Items.BOW)) return;

        ArrowEntity arrow = new ArrowEntity(world(), mob, new ItemStack(Items.ARROW), bow);
        arrow.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;

        double dx = target.getX() - mob.getX();
        double dz = target.getZ() - mob.getZ();
        double dy = target.getBodyY(0.3333) - arrow.getY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        arrow.setVelocity(dx, dy + horizontal * 0.2, dz, 1.6f, 6.0f);

        world().spawnEntity(arrow);
        mob.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0f, 1.0f);
    }

    @Override
    public void stop() {
        mob.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        target = null;
        readyAt = now() + COOLDOWN;
    }
}
