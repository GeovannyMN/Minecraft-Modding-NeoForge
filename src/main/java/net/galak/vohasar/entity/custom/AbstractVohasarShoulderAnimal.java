package net.galak.vohasar.entity.custom;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.Level;

/**
 * Passive base of a mob that can ride the owner's shoulder (unified mob plan, §4.2, §8.2).
 *
 * <p>{@code ShoulderRidingEntity} is a class ({@code extends TamableAnimal}), not an interface, so the
 * parrot's behaviour cannot be inherited next to {@link AbstractVohasarAnimal}. This base copies only
 * the two pieces that matter: the owner stored as an {@link OwnableEntity} UUID and
 * {@link #setEntityOnShoulder(ServerPlayer)}, plus the 100-tick cooldown.</p>
 */
public abstract class AbstractVohasarShoulderAnimal extends AbstractVohasarAnimal
        implements OwnableEntity {

    /** Ticks a fresh mob needs before it may climb onto a shoulder (vanilla parrot value). */
    private static final int SHOULDER_COOLDOWN_TICKS = 100;

    private static final String OWNER_TAG = "Owner";

    @Nullable
    private UUID ownerUUID;

    protected AbstractVohasarShoulderAnimal(EntityType<? extends AbstractVohasarShoulderAnimal> entityType,
                                            Level level) {
        super(entityType, level);
    }

    public boolean isTame() {
        return this.ownerUUID != null;
    }

    @Override
    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    /** {@link OwnableEntity} only declares the getter, so the setter is this class' own contract. */
    public void setOwnerUUID(@Nullable UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    /** Vanilla rule: past the cooldown, so a freshly spawned bird cannot be stored at once. */
    public boolean canSitOnShoulder() {
        return this.tickCount > SHOULDER_COOLDOWN_TICKS;
    }

    /**
     * Copies the parrot: the shoulder stores the entity tag and the mob is discarded, so the player
     * carries NBT instead of a live entity. {@code Player#setEntityOnShoulder} refuses a full pair of
     * shoulders or a player who is not on the ground, which is why the tag is only built after it
     * accepts; the saved {@code Owner} survives the release, since the reset path does not touch it.
     */
    public boolean setEntityOnShoulder(ServerPlayer player) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", this.getEncodeId());
        this.saveWithoutId(tag);
        if (!player.setEntityOnShoulder(tag)) {
            return false;
        }
        this.discard();
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.ownerUUID != null) {
            tag.putUUID(OWNER_TAG, this.ownerUUID);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.ownerUUID = tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;
    }
}
