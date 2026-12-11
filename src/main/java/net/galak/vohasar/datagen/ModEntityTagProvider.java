package net.galak.vohasar.datagen;

import java.util.concurrent.CompletableFuture;
import net.galak.vohasar.Vohasar;
import net.galak.vohasar.entity.ModEntities;
import net.galak.vohasar.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/**
 * Entity tags by branch (unified mob plan, §7.3). The branch is the class, so the tags follow the
 * mob list: a mob is tagged hostile or passive as it is added.
 */
public class ModEntityTagProvider extends EntityTypeTagsProvider {

    public ModEntityTagProvider(PackOutput output,
                                CompletableFuture<HolderLookup.Provider> lookupProvider,
                                @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Vohasar.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(ModTags.EntityTypes.HOSTILE_MOBS)
                .add(ModEntities.TUPA_RAIV.get())
                .add(ModEntities.CURUPIRA.get())
                .add(ModEntities.MAPINGUARI.get());
        this.tag(ModTags.EntityTypes.PASSIVE_MOBS)
                .add(ModEntities.CAPIVARA.get())
                .add(ModEntities.ARARA.get())
                .add(ModEntities.BOTO.get());
    }
}
