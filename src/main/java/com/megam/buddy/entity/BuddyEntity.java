package com.megam.buddy.entity;

import java.util.EnumSet;
import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class BuddyEntity extends PathfinderMob {
    @Nullable
    private UUID ownerUUID;
    private boolean following = true;

    public BuddyEntity(EntityType<? extends BuddyEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FollowPlayerGoal());
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.85D, 55));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public void setOwner(UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    @Nullable
    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    public boolean isFollowing() {
        return following;
    }

    public void setFollowing(boolean following) {
        this.following = following;
        if (!following) {
            getNavigation().stop();
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerUUID != null) {
            tag.putUUID("BuddyOwner", ownerUUID);
        }
        tag.putBoolean("BuddyFollowing", following);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("BuddyOwner")) {
            ownerUUID = tag.getUUID("BuddyOwner");
        }
        following = !tag.contains("BuddyFollowing") || tag.getBoolean("BuddyFollowing");
    }

    private class FollowPlayerGoal extends Goal {
        private ServerPlayer target;

        private FollowPlayerGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            target = findOwner();
            return following && target != null && distanceToSqr(target) > 9.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return following && target != null && target.isAlive()
                    && distanceToSqr(target) > 6.25D;
        }

        @Override
        public void start() {
            if (target != null) {
                getNavigation().moveTo(target, 1.15D);
            }
        }

        @Override
        public void tick() {
            if (target == null || !target.isAlive()) {
                target = findOwner();
            }
            if (target != null) {
                getLookControl().setLookAt(target, 30.0F, 30.0F);
                if (tickCount % 10 == 0) {
                    getNavigation().moveTo(target, 1.15D);
                }
            }
        }

        @Override
        public void stop() {
            target = null;
            getNavigation().stop();
        }

        @Nullable
        private ServerPlayer findOwner() {
            if (ownerUUID == null || !(level() instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
                return null;
            }
            return serverLevel.getServer().getPlayerList().getPlayer(ownerUUID);
        }
    }
}
