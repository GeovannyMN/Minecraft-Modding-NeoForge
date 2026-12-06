package net.galak.vohasar.entity.custom;

import net.galak.vohasar.entity.AttributeProfile;
import net.galak.vohasar.entity.MobSpec;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.entity.ai.FollowTamedOwnerGoal;
import net.galak.vohasar.entity.ai.PerchOnLogGoal;
import net.galak.vohasar.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Arara (unified mob plan, §4.2): the flying passive of the jungle. It perches on mod wood, takes off
 * when a player sprints past and, tamed with guarana, follows its owner and rides the shoulder.
 */
public class AraraMob extends AbstractVohasarShoulderAnimal {

    public static final MobSpec SPEC = new MobSpec(
            new AttributeProfile(8, 0, 0, 0, 24, 300, 0, 0),
            2,
            0.5F, 0.9F,
            MobCategory.CREATURE,
            0x2E6BB8, 0xF0C419);

    private boolean perched;

    public AraraMob(EntityType<? extends AraraMob> entityType, Level level) {
        super(entityType, level);
        // Flight comes from the move control; the path navigation stays the vanilla one.
        this.moveControl = new FlyingMoveControl(this, 10, false);
    }

    @Override
    public MobSpec spec() {
        return SPEC;
    }

    public boolean isPerched() {
        return this.perched;
    }

    public void setPerched(boolean perched) {
        if (this.perched == perched) {
            return;
        }
        this.perched = perched;
        if (perched) {
            this.getNavigation().stop();
        }
    }

    @Override
    protected void addExtraGoals(GoalSelector goalSelector) {
        // The 4.0 is the take-off distance: a sprinting player closer than that ends the perch.
        goalSelector.addGoal(2, new PerchOnLogGoal(this, 10.0, 4.0));
        goalSelector.addGoal(4, new FollowTamedOwnerGoal(this, 1.0, 10.0, 3.0));
        goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 1.0));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.GUARANA.get());
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.ARARA.get().create(level);
    }

    /**
     * Guarana tames a wild bird; on a tamed one the same item goes to breeding through
     * {@code super.mobInteract}. An empty hand on the owner's bird asks for the shoulder, and the
     * server decides whether the player and the bird can take it.
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);

        if (!this.isTame() && held.is(ModItems.GUARANA.get())) {
            if (!this.level().isClientSide) {
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                this.setOwnerUUID(player.getUUID());
                this.level().playSound(null, this.blockPosition(), SoundEvents.PARROT_EAT,
                        SoundSource.NEUTRAL, 1.0F, 1.0F);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HEART, this.getX(),
                            this.getY() + this.getBbHeight() * 0.75, this.getZ(),
                            7, 0.3, 0.3, 0.3, 0.0);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (this.isTame() && player.getUUID().equals(this.getOwnerUUID()) && held.isEmpty()) {
            if (!(this.level() instanceof ServerLevel serverLevel)
                    || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.SUCCESS;
            }
            return this.canSitOnShoulder() && this.setEntityOnShoulder(serverPlayer)
                    ? InteractionResult.SUCCESS
                    : InteractionResult.PASS;
        }

        return super.mobInteract(player, hand);
    }
}
