package com.epicrealms.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ShadowWraithBossEntity extends HostileEntity {

    private int attackTicker = 0;

    public ShadowWraithBossEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 120.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.ATTACK_DAMAGE, 10.0)
                .add(EntityAttributes.FOLLOW_RANGE, 32.0)
                .add(EntityAttributes.ARMOR, 6.0)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!getEntityWorld().isClient() && getTarget() instanceof PlayerEntity target) {
            attackTicker++;
            if (attackTicker >= 60) {
                attackTicker = 0;
                fireWraithBolt(target);
            }
        }
    }

    private void fireWraithBolt(LivingEntity target) {
        World world = getEntityWorld();
        if (!(world instanceof ServerWorld serverWorld)) return;
        Vec3d toTarget = target.getPos().subtract(getPos()).normalize();
        FireballEntity fireball = new FireballEntity(serverWorld, this, toTarget, 2);
        fireball.setPosition(getEyePos().x, getEyePos().y, getEyePos().z);
        serverWorld.spawnEntity(fireball);
    }

    @Override
    public boolean isPushable() { return false; }
}