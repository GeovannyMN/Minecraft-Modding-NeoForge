package net.galak.vohasar.gametest;

import net.galak.vohasar.Vohasar;
import net.galak.vohasar.block.ModBlocks;
import net.galak.vohasar.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Every mod block that calls {@code requiresCorrectToolForDrops()} needs a {@code mineable/*} entry,
 * otherwise no tool is the correct tool for it and it drops nothing at all. Both tests walk the block
 * registry instead of a hardcoded list, so a block added later is covered without touching the tests.
 *
 * <p>The second test does the real thing: a fake player in survival breaks the block with the tool in
 * hand and the drops are read back from the item entities.
 */
@GameTestHolder(Vohasar.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BlockMiningGameTests {

    private BlockMiningGameTests() {
    }

    /** Every mod block that demands a correct tool, taken from the registry. */
    private static List<Block> toolBlocks() {
        List<Block> blocks = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(Vohasar.MOD_ID)
                    && block.defaultBlockState().requiresCorrectToolForDrops()) {
                blocks.add(block);
            }
        }
        return blocks;
    }

    /** The tool vanilla says a block belongs to, or {@code null} when it is in no mineable tag. */
    private static Item toolFor(BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            return ModItems.VOHASSARYTE_PICKAXE.get();
        }
        if (state.is(BlockTags.MINEABLE_WITH_AXE)) {
            return ModItems.VOHASSARYTE_AXE.get();
        }
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return ModItems.VOHASSARYTE_SHOVEL.get();
        }
        if (state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return ModItems.VOHASSARYTE_HOE.get();
        }
        return null;
    }

    private static String id(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }

    @GameTest(template = "empty")
    public static void everyToolBlockHasAToolThatDropsIt(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();

        for (Block block : toolBlocks()) {
            BlockState state = block.defaultBlockState();
            Item tool = toolFor(state);

            if (tool == null) {
                problems.add(id(block) + " is in no mineable/* tag, so no tool is the correct tool for it");
            } else if (!new ItemStack(tool).isCorrectToolForDrops(state)) {
                problems.add(id(block) + " is not dropped by " + BuiltInRegistries.ITEM.getKey(tool));
            }
        }

        helper.assertTrue(problems.isEmpty(),
                "blocks that require a correct tool but no tool drops them: " + problems);
        helper.assertTrue(!toolBlocks().isEmpty(), "the registry walk must find the mod's tool blocks");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void everyToolBlockDropsWithItsTool(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FakePlayer player = FakePlayerFactory.getMinecraft(level);

        // A support block so pressure plates and buttons have something to stand on.
        BlockPos support = new BlockPos(1, 1, 1);
        BlockPos pos = new BlockPos(1, 2, 1);
        BlockPos absPos = helper.absolutePos(pos);
        helper.setBlock(support, Blocks.STONE);

        List<String> problems = new ArrayList<>();

        for (Block block : toolBlocks()) {
            Item tool = toolFor(block.defaultBlockState());
            String name = id(block);
            if (tool == null) {
                problems.add(name + " has no tool to break it with");
                continue;
            }

            // With the right tool: the block breaks and drops its own item.
            helper.setBlock(pos, block);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
            player.gameMode.destroyBlock(absPos);

            if (!level.getBlockState(absPos).isAir()) {
                problems.add(name + " did not break with " + BuiltInRegistries.ITEM.getKey(tool));
            }
            // Not compared against block.asItem(): the ores drop raw vohasarite, not themselves.
            List<ItemEntity> drops = drops(level, absPos);
            if (drops.isEmpty()) {
                problems.add(name + " dropped nothing with " + BuiltInRegistries.ITEM.getKey(tool));
            }
            drops.forEach(ItemEntity::discard);

            // By hand: it breaks, but a block that demands a proper tool gives nothing.
            helper.setBlock(pos, block);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.gameMode.destroyBlock(absPos);

            if (!level.getBlockState(absPos).isAir()) {
                problems.add(name + " did not break by hand");
            }
            List<ItemEntity> handDrops = drops(level, absPos);
            if (!handDrops.isEmpty()) {
                problems.add(name + " dropped by hand, it should need its tool: " + describe(handDrops));
            }
            handDrops.forEach(ItemEntity::discard);
        }

        // Leave nothing behind for the next test.
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertTrue(problems.isEmpty(), "block drop problems: " + problems);
        helper.succeed();
    }

    /**
     * The ore progression table, pinned. The vohasarite ore in stone is the way into the tier: a
     * diamond pickaxe drops it and the vohasarita comes from there. The deepslate, nether and end
     * ores are gated by {@code needs_vohassaryte_tool}, so nothing below the mod's own tier drops
     * them - not even netherite.
     */
    @GameTest(template = "empty")
    public static void oreProgressionIsPinned(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();

        Block stoneOre = ModBlocks.VOHASARITE_ORE.get();
        assertHarvest(problems, stoneOre, Items.IRON_PICKAXE, false);
        assertHarvest(problems, stoneOre, Items.DIAMOND_PICKAXE, true);
        assertHarvest(problems, stoneOre, Items.NETHERITE_PICKAXE, true);
        assertHarvest(problems, stoneOre, ModItems.VOHASSARYTE_PICKAXE.get(), true);

        for (Block ore : List.of(
                ModBlocks.VOHASARITE_DEEPSLATE_ORE.get(),
                ModBlocks.VOHASARITE_NETHER_ORE.get(),
                ModBlocks.VOHASARITE_END_ORE.get())) {
            assertHarvest(problems, ore, Items.IRON_PICKAXE, false);
            assertHarvest(problems, ore, Items.DIAMOND_PICKAXE, false);
            assertHarvest(problems, ore, Items.NETHERITE_PICKAXE, false);
            assertHarvest(problems, ore, ModItems.VOHASSARYTE_PICKAXE.get(), true);
        }

        helper.assertTrue(problems.isEmpty(), "ore progression problems: " + problems);
        helper.succeed();
    }

    private static void assertHarvest(List<String> problems, Block ore, Item pickaxe, boolean expected) {
        boolean actual = new ItemStack(pickaxe).isCorrectToolForDrops(ore.defaultBlockState());
        if (actual != expected) {
            problems.add(id(ore) + " with " + BuiltInRegistries.ITEM.getKey(pickaxe)
                    + ": expected " + expected + ", got " + actual);
        }
    }

    /** The vohasarite building set: pieces cut from the block, so they keep its tier. */
    private static List<Block> vohasaritePieces() {
        return List.of(
                ModBlocks.VOHASARITE_STAIR.get(),
                ModBlocks.VOHASARITE_SLAB.get(),
                ModBlocks.VOHASARITE_PRESSURE_PLATE.get(),
                ModBlocks.VOHASARITE_BUTTON.get(),
                ModBlocks.VOHASARITE_FENCE.get(),
                ModBlocks.VOHASARITE_FENCE_GATE.get(),
                ModBlocks.VOHASARITE_WALL.get(),
                ModBlocks.VOHASARITE_DOOR.get(),
                ModBlocks.VOHASARITE_TRAPDOOR.get(),
                ModBlocks.VOHASARITE_LAMP.get());
    }

    /**
     * The pieces are cut from the vohasarite block, so they have to answer the tool gate the same way
     * it does: a wooden pickaxe must not drop a stair of a block it cannot drop.
     */
    @GameTest(template = "empty")
    public static void vohasaritePiecesUseTheSameTierAsTheBlock(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();
        ItemStack wood = new ItemStack(Items.WOODEN_PICKAXE);
        ItemStack iron = new ItemStack(Items.IRON_PICKAXE);

        for (Block piece : vohasaritePieces()) {
            BlockState state = piece.defaultBlockState();
            String name = id(piece);

            if (!state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
                problems.add(name + " is not in #minecraft:mineable/pickaxe");
            }
            if (!state.is(BlockTags.NEEDS_IRON_TOOL)) {
                problems.add(name + " is not in #minecraft:needs_iron_tool, unlike vohasarite_block");
            }
            if (!iron.isCorrectToolForDrops(state)) {
                problems.add(name + " is not dropped by an iron pickaxe");
            }
            if (wood.isCorrectToolForDrops(state)) {
                problems.add(name + " is dropped by a wooden pickaxe, weaker than the block it comes from");
            }
        }

        // The reference the pieces are compared against.
        BlockState block = ModBlocks.VOHASARITE_BLOCK.get().defaultBlockState();
        if (!iron.isCorrectToolForDrops(block)) {
            problems.add("vohasarite_block is not dropped by an iron pickaxe");
        }
        if (wood.isCorrectToolForDrops(block)) {
            problems.add("vohasarite_block is dropped by a wooden pickaxe");
        }

        helper.assertTrue(problems.isEmpty(), "vohasarite piece tier problems: " + problems);
        helper.succeed();
    }

    private static List<ItemEntity> drops(ServerLevel level, BlockPos pos) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.0));
    }

    private static List<String> describe(List<ItemEntity> drops) {
        List<String> names = new ArrayList<>();
        for (ItemEntity drop : drops) {
            names.add(drop.getItem().getCount() + "x " + BuiltInRegistries.ITEM.getKey(drop.getItem().getItem()));
        }
        return names;
    }
}
