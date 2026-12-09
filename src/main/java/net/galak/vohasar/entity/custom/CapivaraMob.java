package net.galak.vohasar.entity.custom;

import net.galak.vohasar.entity.AttributeProfile;
import net.galak.vohasar.entity.BarteringMob;
import net.galak.vohasar.entity.MobSpec;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.entity.ai.FollowHerdLeaderGoal;
import net.galak.vohasar.entity.ai.RestWhenAloneGoal;
import net.galak.vohasar.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Capybara (unified mob plan, §4.2): herd animal that rests when alone, breeds with sweet potato or
 * cassava and trades raw vohasarite for a chance of the smelted item.
 */
public class CapivaraMob extends AbstractVohasarAnimal implements BarteringMob {

    public static final MobSpec SPEC = new MobSpec(
            new AttributeProfile(16, 0, 0, 0, 16, 250, 0, 0),
            2,
            0.9F, 0.9F,
            MobCategory.CREATURE,
            0x6B4F35, 0x2E2119);

    private static final int BARTER_COOLDOWN_TICKS = 2400;
    private static final double REST_PLAYER_RANGE = 8.0;
    private static final double HERD_RANGE = 16.0;
    private static final double HERD_SPEED = 1.1;

    private boolean resting;
    private long nextBarterTick;

    public CapivaraMob(EntityType<? extends CapivaraMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public MobSpec spec() {
        return SPEC;
    }

    // --- resting ---

    /**
     * Both extras sit at priority 4, with the herd goal first. {@code TemptGoal} is also 4 and was
     * added earlier, so a player with food still leads the capybara; goals of equal priority cannot
     * replace each other, so between the two extras the one added first wins while they overlap, and
     * both beat the random stroll (5).
     */
    @Override
    protected void addExtraGoals(GoalSelector goalSelector) {
        goalSelector.addGoal(4, new FollowHerdLeaderGoal(this, HERD_RANGE, HERD_SPEED));
        goalSelector.addGoal(4, new RestWhenAloneGoal(this, REST_PLAYER_RANGE));
    }

    public boolean isResting() {
        return this.resting;
    }

    public void setResting(boolean resting) {
        if (this.resting == resting) {
            return;
        }
        this.resting = resting;
        this.setPose(resting ? Pose.SITTING : Pose.STANDING);
        if (resting) {
            this.getNavigation().stop();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && this.resting) {
            this.setResting(false);
        }
        return hurt;
    }

    // --- breeding ---

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.SWEET_POTATO.get()) || stack.is(ModItems.CASSAVA.get());
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.CAPIVARA.get().create(level);
    }

    // --- bartering ---

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isFood(player.getItemInHand(hand))) {
            return super.mobInteract(player, hand);
        }
        return this.barter(player, hand);
    }

    @Override
    public InteractionResult barter(Player player, InteractionHand hand) {
        ItemStack offer = player.getItemInHand(hand);
        if (!offer.is(offerItem())) {
            return InteractionResult.PASS;
        }
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (this.level().getGameTime() < this.nextBarterTick) {
            return InteractionResult.FAIL;
        }

        this.nextBarterTick = this.level().getGameTime() + BARTER_COOLDOWN_TICKS;
        if (!player.getAbilities().instabuild) {
            offer.shrink(1);
        }

        if (this.rollBarter(this.getRandom())) {
            ItemStack reward = new ItemStack(rewardItem());
            if (!player.getInventory().add(reward)) {
                player.drop(reward, false);
            }
            this.level().playSound(null, this.blockPosition(), SoundEvents.VILLAGER_YES,
                    SoundSource.NEUTRAL, 0.8F, 1.0F);
        } else {
            this.level().playSound(null, this.blockPosition(), SoundEvents.VILLAGER_NO,
                    SoundSource.NEUTRAL, 0.8F, 1.0F);
        }
        return InteractionResult.CONSUME;
    }

    /** Phase 1 decision (§4.3): raw vohasarite in, the smelted item out on 30% of the offers. */
    private static Item offerItem() {
        return ModItems.RAW_VOHASARITE.get();
    }

    private static Item rewardItem() {
        return ModItems.VOHASARITE.get();
    }
}
