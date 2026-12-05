package net.galak.vohasar.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public class AddLootModifier extends LootModifier {

    public static final MapCodec<AddLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            LootModifier.codecStart(inst).and(
                    BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(e -> e.item)).and(
                    NumberProviders.CODEC.optionalFieldOf("count", ConstantValue.exactly(1.0F))
                            .forGetter(e -> e.count)).apply(inst, AddLootModifier::new));

    private final Item item;
    private final NumberProvider count;


    public AddLootModifier(LootItemCondition[] conditionsIn, Item item) {
        this(conditionsIn, item, ConstantValue.exactly(1.0F));
    }

    public AddLootModifier(LootItemCondition[] conditionsIn, Item item, NumberProvider count) {
        super(conditionsIn);
        this.item = item;
        this.count = count;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext lootContext) {
        // LootModifier already tested the conditions before calling this, so they must not be tested
        // again: a random_chance condition would roll twice and halve the configured chance.
        generatedLoot.add(new ItemStack(this.item, this.count.getInt(lootContext)));
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
