package net.galak.vohasar.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

public class ModFoodProperties{
    public static final FoodProperties GUARANA = new FoodProperties.Builder().nutrition(3).saturationModifier(0.5f)
            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 800), 0.75f)
            .build();

    public static final FoodProperties CHOCOLATED_MILK = new FoodProperties.Builder().nutrition(5).saturationModifier(0.9f)
            .effect(() -> new MobEffectInstance(MobEffects.HEALTH_BOOST, 200), 0.5f).build();

    /** 2 hunger and 4 saturation points: saturation is nutrition * modifier * 2. */
    public static final FoodProperties ACAI = new FoodProperties.Builder().nutrition(2).saturationModifier(1.0f).build();

    /**
     * Same numbers as the vanilla carrot: 3 hunger and 3.6 saturation points. A sweet potato is eaten
     * raw like the carrot and the beetroot, and unlike the potato it has no cooked version, so the low
     * raw-potato tier (1 / 0.3) would leave it useless.
     */
    public static final FoodProperties SWEET_POTATO = new FoodProperties.Builder().nutrition(3).saturationModifier(0.6f).build();

    /**
     * The poisonous-potato tier of the pair: 2 hunger, 1.2 saturation points and a 60% chance of Poison I
     * for 3 s (60 ticks). Raw cassava is toxic until it is cooked, so the poison is the price of eating it
     * uncooked, and baking removes it entirely.
     */
    public static final FoodProperties CASSAVA = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f)
            .effect(() -> new MobEffectInstance(MobEffects.POISON, 60, 0), 0.6f)
            .build();

    /**
     * The cooked sweet potato is the dessert half of the pair: same 5 hunger as the baked potato, but
     * 8.0 saturation points, so it pays back with saturation instead of bulk.
     */
    public static final FoodProperties BAKED_SWEET_POTATO = new FoodProperties.Builder().nutrition(5).saturationModifier(0.8f).build();

    /**
     * Cooking cassava removes the Poison and pays back with bulk: 7 hunger and 7.0 saturation points, more
     * filling than any bread-tier food and less saturation than the sweet potato. The pair never ties.
     */
    public static final FoodProperties BAKED_CASSAVA = new FoodProperties.Builder().nutrition(7).saturationModifier(0.5f).build();
}
