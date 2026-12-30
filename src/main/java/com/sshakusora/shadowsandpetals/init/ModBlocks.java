package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.*;
import com.sshakusora.shadowsandpetals.common.block.bale.BaleSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.bale.BaleStairBlock;
import com.sshakusora.shadowsandpetals.common.block.bale.BaleVerticalSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.bonsai.BonsaiBlock;
import com.sshakusora.shadowsandpetals.common.block.casementwindow.CasementWindowBlock;
import com.sshakusora.shadowsandpetals.common.block.curtain.CurtainBlock;
import com.sshakusora.shadowsandpetals.common.block.curtain.LargeCurtainBlock;
import com.sshakusora.shadowsandpetals.common.block.curtain.LongCurtainBlock;
import com.sshakusora.shadowsandpetals.common.block.family.*;
import com.sshakusora.shadowsandpetals.common.block.hedge.HedgeBlock;
import com.sshakusora.shadowsandpetals.common.block.hedge.TallHedgeBlock;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriBlock;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillBlock;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillCopperTeapotBlock;
import com.sshakusora.shadowsandpetals.common.block.lamp.*;
import com.sshakusora.shadowsandpetals.common.block.plaster.*;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryBlock;
import com.sshakusora.shadowsandpetals.common.block.rooftile.RoofTileBlock;
import com.sshakusora.shadowsandpetals.common.block.rooftile.RoofTileSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.rooftile.RoofTileVerticalSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.seat.BenchBlock;
import com.sshakusora.shadowsandpetals.common.block.seat.CafeChairBlock;
import com.sshakusora.shadowsandpetals.common.block.seat.sofa.SofaBlock;
import com.sshakusora.shadowsandpetals.common.block.shishiodoshi.ShishiOdoshiBlock;
import com.sshakusora.shadowsandpetals.common.block.shishiodoshi.ShishiOdoshiPipeBlock;
import com.sshakusora.shadowsandpetals.common.block.teapot.CopperTeapotBlock;
import com.sshakusora.shadowsandpetals.common.block.vanity.VanityBlock;
import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeBlock;
import com.sshakusora.shadowsandpetals.common.item.*;
import com.sshakusora.shadowsandpetals.common.item.barrel.WoodenBarrelBlockItem;
import com.sshakusora.shadowsandpetals.worldgen.ModTreeGrowers;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public final class ModBlocks {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();
    public static final DeferredBlock<BedroomLampBlock> BEDROOM_LAMP = REGISTRIES
            .block("bedroom_lamp", BedroomLampBlock::new)
            .properties(p -> lampProperties().lightLevel(state -> state.getValue(BedroomLampBlock.LIT) ? 10 : 0))
            .withItem()
            .register();
    public static final DeferredBlock<DeskLampBlock> DESK_LAMP = REGISTRIES
            .block("desk_lamp", DeskLampBlock::new)
            .properties(p -> lampProperties().lightLevel(state -> state.getValue(DeskLampBlock.LIT) ? 10 : 0))
            .withItem()
            .register();
    public static final DeferredBlock<WallLampBlock> WALL_LAMP = REGISTRIES
            .block("wall_lamp", WallLampBlock::new)
            .properties(p -> lampProperties().lightLevel(state -> state.getValue(WallLampBlock.LIT) ? 10 : 0))
            .withItem()
            .register();
    public static final DeferredBlock<EmergencyLampBlock> EMERGENCY_LAMP = REGISTRIES
            .block("emergency_lamp", EmergencyLampBlock::new)
            .properties(p -> lampProperties().lightLevel(state -> state.getValue(EmergencyLampBlock.LIT) ? 10 : 0))
            .withItem()
            .register();
    public static final DeferredBlock<RecessedLampBlock> RECESSED_LAMP = REGISTRIES
            .block("recessed_lamp", RecessedLampBlock::new)
            .properties(p -> lampProperties().lightLevel(state -> state.getValue(RecessedLampBlock.LIT) ? 10 : 0))
            .withCustomItem(block -> new RecessedLampBlockItem(block, new Item.Properties()))
            .register();
    public static final List<DeferredBlock<? extends Block>> LAMPS = List.of(
            BEDROOM_LAMP, DESK_LAMP, WALL_LAMP, EMERGENCY_LAMP, RECESSED_LAMP);
    public static final DeferredBlock<TatamiSlabBlock> TATAMI = REGISTRIES
            .block("tatami", TatamiSlabBlock::new)
            .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB))
            .withItem()
            .register();
    public static final DeferredBlock<TatamiSlabBlock> SUN_DRIED_TATAMI = REGISTRIES
            .block("sun_dried_tatami", TatamiSlabBlock::new)
            .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB))
            .withItem()
            .register();
    public static final BaleFamily GRASS_BALE = registerBaleFamily("grass_bale", MapColor.GRASS);
    public static final BaleFamily STRAW_BALE = registerBaleFamily("straw_bale", MapColor.COLOR_YELLOW);
    public static final BaleFamily THATCH_BALE = registerBaleFamily("thatch_bale", MapColor.SAND);
    public static final List<BaleFamily> BALE_FAMILIES = List.of(GRASS_BALE, STRAW_BALE, THATCH_BALE);
    public static final DeferredBlock<RecessedLampCompositeBlock> RECESSED_LAMP_COMPOSITE = REGISTRIES
            .block("recessed_lamp_composite", RecessedLampCompositeBlock::new)
            .properties(p -> lampProperties().dynamicShape()
                    .lightLevel(state -> state.getValue(RecessedLampBlock.LIT) ? 10 : 0)).register();
    public static final DeferredBlock<RawConcreteBlock> RAW_CONCRETE =
            REGISTRIES.block("raw_concrete", RawConcreteBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                            .strength(2.5F, 6.0F).mapColor(MapColor.CLAY).requiresCorrectToolForDrops())
                    .withItem()
                    .register();
    public static final DeferredBlock<RawConcreteBlock> ISOLATED_RAW_CONCRETE =
            REGISTRIES.block("isolated_raw_concrete", RawConcreteBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                            .strength(2.5F, 6.0F).mapColor(MapColor.CLAY).requiresCorrectToolForDrops())
                    .withItem()
                    .register();
    public static final DeferredBlock<DropExperienceBlock> BAUXITE_ORE =
            REGISTRIES.block("bauxite_ore", p -> new DropExperienceBlock(UniformInt.of(1, 3), p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE)
                            .strength(3.0F, 3.0F).requiresCorrectToolForDrops())
                    .withItem()
                    .register();
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_BAUXITE_ORE =
            REGISTRIES.block("deepslate_bauxite_ore", p -> new DropExperienceBlock(UniformInt.of(1, 3), p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE)
                            .strength(4.5F, 3.0F).requiresCorrectToolForDrops())
                    .withItem()
                    .register();
    public static final DeferredBlock<Block> RAW_BAUXITE_BLOCK =
            REGISTRIES.block("raw_bauxite_block")
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.RAW_IRON_BLOCK)
                            .strength(5.0F, 6.0F).requiresCorrectToolForDrops())
                    .withItem()
                    .register();
    public static final DeferredBlock<Block> ALUMINUM_BLOCK =
            REGISTRIES.block("aluminum_block")
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
                            .strength(5.0F, 6.0F).requiresCorrectToolForDrops())
                    .withItem()
                    .register();
    public static final List<DeferredBlock<? extends Block>> METAL_BLOCKS = List.of(
            BAUXITE_ORE, DEEPSLATE_BAUXITE_ORE, RAW_BAUXITE_BLOCK, ALUMINUM_BLOCK);
    public static final DeferredBlock<IngotPileBlock> ALUMINUM_INGOT_PILE =
            ingotPile("aluminum", Blocks.IRON_BLOCK, 2.5F, 6.0F);
    public static final DeferredBlock<IngotPileBlock> IRON_INGOT_PILE =
            ingotPile("iron", Blocks.IRON_BLOCK, 2.5F, 6.0F);
    public static final DeferredBlock<IngotPileBlock> COPPER_INGOT_PILE =
            ingotPile("copper", Blocks.COPPER_BLOCK, 3.0F, 6.0F);
    public static final DeferredBlock<IngotPileBlock> GOLD_INGOT_PILE =
            ingotPile("gold", Blocks.GOLD_BLOCK, 3.0F, 6.0F);
    public static final DeferredBlock<IngotPileBlock> NETHERITE_INGOT_PILE =
            ingotPile("netherite", Blocks.NETHERITE_BLOCK, 50.0F, 1200.0F);
    public static final List<DeferredBlock<IngotPileBlock>> INGOT_PILES = List.of(
            ALUMINUM_INGOT_PILE, IRON_INGOT_PILE, COPPER_INGOT_PILE, GOLD_INGOT_PILE, NETHERITE_INGOT_PILE);

    public static final DeferredBlock<CopperTeapotBlock> COPPER_TEAPOT = REGISTRIES
            .block("copper_teapot", CopperTeapotBlock::new)
            .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.COPPER)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .withCustomItem(CopperTeapotBlockItem::new)
            .register();

    public static final DeferredBlock<WoodenBarrelBlock> WOODEN_BARREL = REGISTRIES
            .block("wooden_barrel", WoodenBarrelBlock::new)
            .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL)
                    .noOcclusion())
            .withCustomItem(WoodenBarrelBlockItem::new)
            .register();

    public static final DeferredBlock<IroriBlock> IRORI = REGISTRIES
            .block("irori", IroriBlock::new)
            .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .dynamicShape()
                    .lightLevel(state -> state.getValue(IroriBlock.LIT) && !state.getValue(IroriBlock.WATERLOGGED) ? 13 : 0))
            .withItem()
            .register();

    public static final DeferredBlock<IroriGrillBlock> IRORI_GRILL = REGISTRIES
            .block("irori_grill", IroriGrillBlock::new)
            .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK))
            .register();

    public static final DeferredBlock<IroriGrillCopperTeapotBlock> IRORI_GRILL_COPPER_TEAPOT = REGISTRIES
            .block("irori_grill_copper_teapot", IroriGrillCopperTeapotBlock::new)
            .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.COPPER)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .register();

    public static final DeferredBlock<OrangeTreeBlock> ORANGE_TREE = REGISTRIES
            .block("orange_tree", OrangeTreeBlock::new)
            .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(PushReaction.DESTROY))
            .register();

    public static final DeferredBlock<SaplingBlock> SAKURA_SAPLING =
            REGISTRIES.block("sakura_sapling", p -> new SaplingBlock(ModTreeGrowers.SAKURA, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_SAPLING))
                    .withItem()
                    .register();
    public static final DeferredBlock<LeavesBlock> SAKURA_LEAVES =
            REGISTRIES.<LeavesBlock>block("sakura_leaves",
                            p -> new FallingLeavesBlock(0.01F, p, ModParticles.SAKURA))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_LEAVES)
                            .mapColor(MapColor.COLOR_PINK))
                    .withItem()
                    .register();
    public static final DeferredBlock<CarpetBlock> SAKURA_LEAVES_CARPET =
            REGISTRIES.block("sakura_leaves_carpet", CarpetBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_PINK).strength(0.1F))
                    .withItem()
                    .register();
    public static final DeferredBlock<SlabBlock> SAKURA_LEAVES_SLAB =
            REGISTRIES.block("sakura_leaves_slab", SlabBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_PINK))
                    .withItem()
                    .register();
    public static final DeferredBlock<VerticalSlabBlock> SAKURA_LEAVES_VERTICAL_SLAB =
            REGISTRIES.block("sakura_leaves_vertical_slab", VerticalSlabBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_PINK))
                    .withItem()
                    .register();
    public static final DeferredBlock<StairBlock> SAKURA_LEAVES_STAIRS =
            REGISTRIES.block("sakura_leaves_stairs", p -> new StairBlock(SAKURA_LEAVES.get().defaultBlockState(), p))
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_PINK))
                    .withItem()
                    .register();
    public static final DeferredBlock<LeafWallBlock> SAKURA_LEAF_WALL =
            REGISTRIES.block("sakura_leaf_wall", LeafWallBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_PINK))
                    .withItem()
                    .register();
    public static final DeferredBlock<SaplingBlock> MAPLE_SAPLING =
            REGISTRIES.block("maple_sapling", p -> new SaplingBlock(ModTreeGrowers.MAPLE, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING))
                    .withItem()
                    .register();
    public static final DeferredBlock<LeavesBlock> MAPLE_LEAVES =
            REGISTRIES.<LeavesBlock>block("maple_leaves",
                            p -> new FallingLeavesBlock(0.01F, p, ModParticles.MAPLE))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                            .mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<CarpetBlock> MAPLE_LEAVES_CARPET =
            REGISTRIES.block("maple_leaves_carpet", CarpetBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_RED).strength(0.1F))
                    .withItem()
                    .register();
    public static final DeferredBlock<SlabBlock> MAPLE_LEAVES_SLAB =
            REGISTRIES.block("maple_leaves_slab", SlabBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<VerticalSlabBlock> MAPLE_LEAVES_VERTICAL_SLAB =
            REGISTRIES.block("maple_leaves_vertical_slab", VerticalSlabBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<StairBlock> MAPLE_LEAVES_STAIRS =
            REGISTRIES.block("maple_leaves_stairs", p -> new StairBlock(MAPLE_LEAVES.get().defaultBlockState(), p))
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<LeafWallBlock> MAPLE_LEAF_WALL =
            REGISTRIES.block("maple_leaf_wall", LeafWallBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<SaplingBlock> GINKGO_SAPLING =
            REGISTRIES.block("ginkgo_sapling", p -> new SaplingBlock(ModTreeGrowers.GINKGO, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING))
                    .withItem()
                    .register();
    public static final DeferredBlock<LeavesBlock> GINKGO_LEAVES =
            REGISTRIES.<LeavesBlock>block("ginkgo_leaves",
                            p -> new FallingLeavesBlock(0.01F, p, ModParticles.GINKGO))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<CarpetBlock> GINKGO_LEAVES_CARPET =
            REGISTRIES.block("ginkgo_leaves_carpet", CarpetBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_YELLOW).strength(0.1F))
                    .withItem()
                    .register();
    public static final DeferredBlock<SlabBlock> GINKGO_LEAVES_SLAB =
            REGISTRIES.block("ginkgo_leaves_slab", SlabBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<VerticalSlabBlock> GINKGO_LEAVES_VERTICAL_SLAB =
            REGISTRIES.block("ginkgo_leaves_vertical_slab", VerticalSlabBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<StairBlock> GINKGO_LEAVES_STAIRS =
            REGISTRIES.block("ginkgo_leaves_stairs", p -> new StairBlock(GINKGO_LEAVES.get().defaultBlockState(), p))
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<LeafWallBlock> GINKGO_LEAF_WALL =
            REGISTRIES.block("ginkgo_leaf_wall", LeafWallBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<SaplingBlock> CHESTNUT_SAPLING =
            REGISTRIES.block("chestnut_sapling", p -> new SaplingBlock(ModTreeGrowers.CHESTNUT, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING))
                    .withItem()
                    .register();
    public static final DeferredBlock<LeavesBlock> CHESTNUT_LEAVES =
            REGISTRIES.block("chestnut_leaves", LeavesBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)
                            .mapColor(MapColor.COLOR_ORANGE))
                    .withItem()
                    .register();
    public static final DeferredBlock<CarpetBlock> CHESTNUT_LEAVES_CARPET =
            REGISTRIES.block("chestnut_leaves_carpet", CarpetBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_ORANGE).strength(0.1F))
                    .withItem()
                    .register();
    public static final DeferredBlock<SlabBlock> CHESTNUT_LEAVES_SLAB =
            REGISTRIES.block("chestnut_leaves_slab", SlabBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_ORANGE))
                    .withItem()
                    .register();
    public static final DeferredBlock<VerticalSlabBlock> CHESTNUT_LEAVES_VERTICAL_SLAB =
            REGISTRIES.block("chestnut_leaves_vertical_slab", VerticalSlabBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_ORANGE))
                    .withItem()
                    .register();
    public static final DeferredBlock<StairBlock> CHESTNUT_LEAVES_STAIRS =
            REGISTRIES.block("chestnut_leaves_stairs", p -> new StairBlock(CHESTNUT_LEAVES.get().defaultBlockState(), p))
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_ORANGE))
                    .withItem()
                    .register();
    public static final DeferredBlock<LeafWallBlock> CHESTNUT_LEAF_WALL =
            REGISTRIES.block("chestnut_leaf_wall", LeafWallBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_ORANGE))
                    .withItem()
                    .register();
    public static final List<TreeFamily> TREE_FAMILIES = List.of(
            new TreeFamily("sakura", SAKURA_SAPLING, SAKURA_LEAVES,
                    SAKURA_LEAVES_CARPET, SAKURA_LEAVES_SLAB, SAKURA_LEAVES_VERTICAL_SLAB,
                    SAKURA_LEAVES_STAIRS, SAKURA_LEAF_WALL),
            new TreeFamily("maple", MAPLE_SAPLING, MAPLE_LEAVES,
                    MAPLE_LEAVES_CARPET, MAPLE_LEAVES_SLAB, MAPLE_LEAVES_VERTICAL_SLAB,
                    MAPLE_LEAVES_STAIRS, MAPLE_LEAF_WALL),
            new TreeFamily("ginkgo", GINKGO_SAPLING, GINKGO_LEAVES,
                    GINKGO_LEAVES_CARPET, GINKGO_LEAVES_SLAB, GINKGO_LEAVES_VERTICAL_SLAB,
                    GINKGO_LEAVES_STAIRS, GINKGO_LEAF_WALL),
            new TreeFamily("chestnut", CHESTNUT_SAPLING, CHESTNUT_LEAVES,
                    CHESTNUT_LEAVES_CARPET, CHESTNUT_LEAVES_SLAB, CHESTNUT_LEAVES_VERTICAL_SLAB,
                    CHESTNUT_LEAVES_STAIRS, CHESTNUT_LEAF_WALL));
    public static final DeferredBlock<HedgeBlock> HEDGE =
            REGISTRIES.block("hedge", HedgeBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_GREEN))
                    .withCustomItem(block -> new HedgeItem(block, new Item.Properties()))
                    .register();
    public static final DeferredBlock<TallHedgeBlock> TALL_HEDGE =
            REGISTRIES.block("tall_hedge", TallHedgeBlock::new)
                    .properties(p -> leafDecorationProperties(MapColor.COLOR_GREEN))
                    .withCustomItem(block -> new HedgeItem(block, new Item.Properties()))
                    .register();
    public static final DeferredBlock<BonsaiBlock> BONSAI =
            REGISTRIES.block("bonsai", BonsaiBlock::new)
                    .properties(p -> BlockBehaviour.Properties.of()
                            .strength(0.5F)
                            .sound(SoundType.STONE)
                            .mapColor(MapColor.STONE)
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY))
                    .withItem()
                    .register();
    public static final DeferredBlock<ShishiOdoshiBlock> SHISHI_ODOSHI =
            REGISTRIES.block("shishi_odoshi", ShishiOdoshiBlock::new)
                    .properties(p -> BlockBehaviour.Properties.of()
                            .strength(2.0F, 3.0F)
                            .sound(SoundType.BAMBOO)
                            .mapColor(MapColor.STONE)
                            .noOcclusion())
                    .withItem()
                    .register();
    public static final DeferredBlock<ShishiOdoshiPipeBlock> SHISHI_ODOSHI_PIPE =
            REGISTRIES.block("shishi_odoshi_pipe", ShishiOdoshiPipeBlock::new)
                    .properties(p -> BlockBehaviour.Properties.of()
                            .strength(1.0F, 1.5F)
                            .sound(SoundType.BAMBOO)
                            .mapColor(MapColor.PLANT)
                            .noOcclusion())
                    .withItem()
                    .register();
    public static final DeferredBlock<WindChimeBlock> WIND_CHIME =
            REGISTRIES.block("wind_chime", WindChimeBlock::new)
                    .properties(p -> BlockBehaviour.Properties.of()
                            .strength(1.0F)
                            .sound(SoundType.GLASS)
                            .mapColor(MapColor.NONE)
                            .noOcclusion())
                    .withCustomItem(block -> new WindChimeItem(block, new Item.Properties()))
                    .register();
    public static final DeferredBlock<RockeryBlock> ROCKERY =
            REGISTRIES.block("rockery", RockeryBlock::new)
                    .properties(p -> BlockBehaviour.Properties.of()
                            .strength(1.5F, 6.0F)
                            .sound(SoundType.STONE)
                            .mapColor(MapColor.STONE)
                            .noOcclusion()
                            .dynamicShape()
                            .requiresCorrectToolForDrops()
                            .pushReaction(PushReaction.BLOCK))
                    .withCustomItem(block -> new RockeryBlockItem(block, new Item.Properties()))
                    .register();
    public static final DeferredBlock<SamonBlock> SAMON = REGISTRIES
            .block("samon", SamonBlock::new)
            .properties(p -> BlockBehaviour.Properties.of()
                    .strength(0.7F)
                    .sound(SoundType.STONE)
                    .mapColor(MapColor.SAND))
            .withItem()
            .register();
    public static final DeferredBlock<SandExcavationBlock> SAND_EXCAVATION = REGISTRIES
            .block("sand_excavation", SandExcavationBlock::new)
            .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)
                    .strength(0.5F)
                    .sound(SoundType.SAND))
            .register();
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_SAKURA_LOG =
            REGISTRIES.block("stripped_sakura_log", RotatedPillarBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_CHERRY_LOG)
                            .mapColor(MapColor.TERRACOTTA_WHITE))
                    .withItem()
                    .register();
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_SAKURA_WOOD =
            REGISTRIES.block("stripped_sakura_wood", RotatedPillarBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_CHERRY_WOOD)
                            .mapColor(MapColor.TERRACOTTA_WHITE))
                    .withItem()
                    .register();
    public static final DeferredBlock<StrippableLogBlock> SAKURA_LOG =
            REGISTRIES.block("sakura_log", p -> new StrippableLogBlock(p, STRIPPED_SAKURA_LOG))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_LOG))
                    .withItem()
                    .register();
    public static final DeferredBlock<StrippableLogBlock> SAKURA_WOOD =
            REGISTRIES.block("sakura_wood", p -> new StrippableLogBlock(p, STRIPPED_SAKURA_WOOD))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_WOOD))
                    .withItem()
                    .register();
    public static final DeferredBlock<Block> SAKURA_PLANKS =
            REGISTRIES.block("sakura_planks")
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_PLANKS)
                            .mapColor(MapColor.TERRACOTTA_WHITE))
                    .withItem()
                    .register();
    public static final DeferredBlock<SlabBlock> SAKURA_SLAB =
            REGISTRIES.block("sakura_slab", SlabBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_SLAB)
                            .mapColor(MapColor.TERRACOTTA_WHITE))
                    .withItem()
                    .register();
    public static final DeferredBlock<StairBlock> SAKURA_STAIRS =
            REGISTRIES.block("sakura_stairs", p -> new StairBlock(SAKURA_PLANKS.get().defaultBlockState(), p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_STAIRS)
                            .mapColor(MapColor.TERRACOTTA_WHITE))
                    .withItem()
                    .register();
    public static final DeferredBlock<FenceBlock> SAKURA_FENCE =
            REGISTRIES.block("sakura_fence", FenceBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_FENCE)
                            .mapColor(MapColor.TERRACOTTA_WHITE))
                    .withItem()
                    .register();
    public static final DeferredBlock<FenceGateBlock> SAKURA_FENCE_GATE =
            REGISTRIES.block("sakura_fence_gate", p -> new FenceGateBlock(WoodType.CHERRY, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_FENCE_GATE)
                            .mapColor(MapColor.TERRACOTTA_WHITE))
                    .withItem()
                    .register();
    public static final DeferredBlock<PressurePlateBlock> SAKURA_PRESSURE_PLATE =
            REGISTRIES.block("sakura_pressure_plate", p -> new PressurePlateBlock(BlockSetType.CHERRY, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_PRESSURE_PLATE)
                            .mapColor(MapColor.TERRACOTTA_WHITE))
                    .withItem()
                    .register();
    public static final DeferredBlock<DoorBlock> SAKURA_DOOR =
            REGISTRIES.block("sakura_door", p -> new DoorBlock(BlockSetType.CHERRY, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_DOOR)
                            .mapColor(MapColor.TERRACOTTA_WHITE))
                    .withCustomItem((block, properties) -> new DoubleHighBlockItem(block, properties))
                    .register();
    public static final DeferredBlock<ButtonBlock> SAKURA_BUTTON =
            REGISTRIES.block("sakura_button", p -> new ButtonBlock(BlockSetType.CHERRY, 30, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_BUTTON))
                    .withItem()
                    .register();
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_MAPLE_LOG =
            REGISTRIES.block("stripped_maple_log", RotatedPillarBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)
                            .mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_MAPLE_WOOD =
            REGISTRIES.block("stripped_maple_wood", RotatedPillarBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD)
                            .mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<StrippableLogBlock> MAPLE_LOG =
            REGISTRIES.block("maple_log", p -> new StrippableLogBlock(p, STRIPPED_MAPLE_LOG))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG))
                    .withItem()
                    .register();
    public static final DeferredBlock<StrippableLogBlock> MAPLE_WOOD =
            REGISTRIES.block("maple_wood", p -> new StrippableLogBlock(p, STRIPPED_MAPLE_WOOD))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD))
                    .withItem()
                    .register();
    public static final DeferredBlock<Block> MAPLE_PLANKS =
            REGISTRIES.block("maple_planks")
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                            .mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<SlabBlock> MAPLE_SLAB =
            REGISTRIES.block("maple_slab", SlabBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                            .mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<StairBlock> MAPLE_STAIRS =
            REGISTRIES.block("maple_stairs", p -> new StairBlock(MAPLE_PLANKS.get().defaultBlockState(), p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
                            .mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<FenceBlock> MAPLE_FENCE =
            REGISTRIES.block("maple_fence", FenceBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)
                            .mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<FenceGateBlock> MAPLE_FENCE_GATE =
            REGISTRIES.block("maple_fence_gate", p -> new FenceGateBlock(WoodType.OAK, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)
                            .mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<PressurePlateBlock> MAPLE_PRESSURE_PLATE =
            REGISTRIES.block("maple_pressure_plate", p -> new PressurePlateBlock(BlockSetType.OAK, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE)
                            .mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();
    public static final DeferredBlock<DoorBlock> MAPLE_DOOR =
            REGISTRIES.block("maple_door", p -> new DoorBlock(BlockSetType.OAK, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)
                            .mapColor(MapColor.COLOR_RED))
                    .withCustomItem((block, properties) -> new DoubleHighBlockItem(block, properties))
                    .register();
    public static final DeferredBlock<ButtonBlock> MAPLE_BUTTON =
            REGISTRIES.block("maple_button", p -> new ButtonBlock(BlockSetType.OAK, 30, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON))
                    .withItem()
                    .register();
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_GINKGO_LOG =
            REGISTRIES.block("stripped_ginkgo_log", RotatedPillarBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_GINKGO_WOOD =
            REGISTRIES.block("stripped_ginkgo_wood", RotatedPillarBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<StrippableLogBlock> GINKGO_LOG =
            REGISTRIES.block("ginkgo_log", p -> new StrippableLogBlock(p, STRIPPED_GINKGO_LOG))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG))
                    .withItem()
                    .register();
    public static final DeferredBlock<StrippableLogBlock> GINKGO_WOOD =
            REGISTRIES.block("ginkgo_wood", p -> new StrippableLogBlock(p, STRIPPED_GINKGO_WOOD))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD))
                    .withItem()
                    .register();
    public static final DeferredBlock<Block> GINKGO_PLANKS =
            REGISTRIES.block("ginkgo_planks")
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final List<CasementWindowFamily> CASEMENT_WINDOW_FAMILIES = registerCasementWindows();
    public static final DeferredBlock<SlabBlock> GINKGO_SLAB =
            REGISTRIES.block("ginkgo_slab", SlabBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<StairBlock> GINKGO_STAIRS =
            REGISTRIES.block("ginkgo_stairs", p -> new StairBlock(GINKGO_PLANKS.get().defaultBlockState(), p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<FenceBlock> GINKGO_FENCE =
            REGISTRIES.block("ginkgo_fence", FenceBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<FenceGateBlock> GINKGO_FENCE_GATE =
            REGISTRIES.block("ginkgo_fence_gate", p -> new FenceGateBlock(WoodType.OAK, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<PressurePlateBlock> GINKGO_PRESSURE_PLATE =
            REGISTRIES.block("ginkgo_pressure_plate", p -> new PressurePlateBlock(BlockSetType.OAK, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withItem()
                    .register();
    public static final DeferredBlock<DoorBlock> GINKGO_DOOR =
            REGISTRIES.block("ginkgo_door", p -> new DoorBlock(BlockSetType.OAK, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)
                            .mapColor(MapColor.COLOR_YELLOW))
                    .withCustomItem((block, properties) -> new DoubleHighBlockItem(block, properties))
                    .register();
    public static final DeferredBlock<ButtonBlock> GINKGO_BUTTON =
            REGISTRIES.block("ginkgo_button", p -> new ButtonBlock(BlockSetType.OAK, 30, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON))
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> STRIPPED_SAKURA_POST =
            REGISTRIES.block("stripped_sakura_post", WoodPostBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(STRIPPED_SAKURA_LOG.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> STRIPPED_SAKURA_WOOD_POST =
            REGISTRIES.block("stripped_sakura_wood_post", WoodPostBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(STRIPPED_SAKURA_WOOD.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> SAKURA_POST =
            REGISTRIES.block("sakura_post", p -> new WoodPostBlock(p, STRIPPED_SAKURA_POST))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(SAKURA_LOG.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> SAKURA_WOOD_POST =
            REGISTRIES.block("sakura_wood_post", p -> new WoodPostBlock(p, STRIPPED_SAKURA_WOOD_POST))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(SAKURA_WOOD.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> STRIPPED_MAPLE_POST =
            REGISTRIES.block("stripped_maple_post", WoodPostBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(STRIPPED_MAPLE_LOG.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> STRIPPED_MAPLE_WOOD_POST =
            REGISTRIES.block("stripped_maple_wood_post", WoodPostBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(STRIPPED_MAPLE_WOOD.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> MAPLE_POST =
            REGISTRIES.block("maple_post", p -> new WoodPostBlock(p, STRIPPED_MAPLE_POST))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(MAPLE_LOG.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> MAPLE_WOOD_POST =
            REGISTRIES.block("maple_wood_post", p -> new WoodPostBlock(p, STRIPPED_MAPLE_WOOD_POST))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(MAPLE_WOOD.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> STRIPPED_GINKGO_POST =
            REGISTRIES.block("stripped_ginkgo_post", WoodPostBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(STRIPPED_GINKGO_LOG.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> STRIPPED_GINKGO_WOOD_POST =
            REGISTRIES.block("stripped_ginkgo_wood_post", WoodPostBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(STRIPPED_GINKGO_WOOD.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> GINKGO_POST =
            REGISTRIES.block("ginkgo_post", p -> new WoodPostBlock(p, STRIPPED_GINKGO_POST))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(GINKGO_LOG.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final DeferredBlock<WoodPostBlock> GINKGO_WOOD_POST =
            REGISTRIES.block("ginkgo_wood_post", p -> new WoodPostBlock(p, STRIPPED_GINKGO_WOOD_POST))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(GINKGO_WOOD.get())
                            .strength(2.0F).noOcclusion().dynamicShape())
                    .withItem()
                    .register();
    public static final List<WoodFamily> WOOD_FAMILIES = List.of(
            new WoodFamily("sakura",
                    SAKURA_LOG, STRIPPED_SAKURA_LOG, SAKURA_WOOD, STRIPPED_SAKURA_WOOD,
                    SAKURA_PLANKS, SAKURA_SLAB, SAKURA_STAIRS, SAKURA_FENCE, SAKURA_FENCE_GATE,
                    SAKURA_PRESSURE_PLATE, SAKURA_BUTTON, SAKURA_DOOR,
                    SAKURA_POST, STRIPPED_SAKURA_POST, SAKURA_WOOD_POST, STRIPPED_SAKURA_WOOD_POST),
            new WoodFamily("maple",
                    MAPLE_LOG, STRIPPED_MAPLE_LOG, MAPLE_WOOD, STRIPPED_MAPLE_WOOD,
                    MAPLE_PLANKS, MAPLE_SLAB, MAPLE_STAIRS, MAPLE_FENCE, MAPLE_FENCE_GATE,
                    MAPLE_PRESSURE_PLATE, MAPLE_BUTTON, MAPLE_DOOR,
                    MAPLE_POST, STRIPPED_MAPLE_POST, MAPLE_WOOD_POST, STRIPPED_MAPLE_WOOD_POST),
            new WoodFamily("ginkgo",
                    GINKGO_LOG, STRIPPED_GINKGO_LOG, GINKGO_WOOD, STRIPPED_GINKGO_WOOD,
                    GINKGO_PLANKS, GINKGO_SLAB, GINKGO_STAIRS, GINKGO_FENCE, GINKGO_FENCE_GATE,
                    GINKGO_PRESSURE_PLATE, GINKGO_BUTTON, GINKGO_DOOR,
                    GINKGO_POST, STRIPPED_GINKGO_POST, GINKGO_WOOD_POST, STRIPPED_GINKGO_WOOD_POST));
    public static final List<WindowPaneFamily> WINDOW_PANE_FAMILIES = registerWindowPanes();
    public static final List<VanityFamily> VANITY_FAMILIES = registerVanities();
    public static final List<WoodPillarFamily> WOOD_PILLAR_FAMILIES = registerWoodPillars();
    public static final DeferredBlock<WindowPaneBlock> RED_LACQUERED_WINDOW_PANE =
            REGISTRIES.block("red_lacquered_window_pane", WindowPaneBlock::new)
                    .properties(p -> windowPaneProperties(Blocks.OAK_PLANKS).mapColor(MapColor.COLOR_RED))
                    .withItem().register();
    public static final DeferredBlock<BenchBlock> BENCH =
            REGISTRIES.block("bench", BenchBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                            .strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion())
                    .withItem()
                    .register();
    public static final Map<DyeColor, DeferredBlock<CafeChairBlock>> CAFE_CHAIRS = registerCafeChairs();
    public static final Map<DyeColor, DeferredBlock<SofaBlock>> SOFAS = registerSofas();
    public static final Map<DyeColor, DeferredBlock<CurtainBlock>> CURTAINS = registerCurtains();
    public static final Map<DyeColor, DeferredBlock<LongCurtainBlock>> LONG_CURTAINS = registerLongCurtains();
    public static final Map<DyeColor, DeferredBlock<LargeCurtainBlock>> LARGE_CURTAINS = registerLargeCurtains();
    public static final Map<DyeColor, DeferredBlock<PlasterBlock>> PLASTER_BLOCKS = registerPlasterBlocks();
    public static final List<PlasterFamily> PLASTER_FAMILIES = registerPlasterFamilies();
    public static final Map<DyeColor, DeferredBlock<RoofTileBlock>> ROOF_TILES = registerRoofTiles();
    public static final List<RoofTileFamily> ROOF_TILE_FAMILIES = registerRoofTileFamilies();
    public static final DeferredBlock<WoodPillarBlock> RED_LACQUERED_WOOD_PILLAR =
            REGISTRIES.block("red_lacquered_wood_pillar", WoodPillarBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                            .strength(2.0F, 3.0F).sound(SoundType.WOOD).mapColor(MapColor.COLOR_RED))
                    .withItem()
                    .register();

    private ModBlocks() {
    }

    private static DeferredBlock<IngotPileBlock> ingotPile(String metal, Block base, float hardness, float resistance) {
        return REGISTRIES.block(metal + "_ingot_pile", IngotPileBlock::new)
                .properties(p -> BlockBehaviour.Properties.ofFullCopy(base)
                        .strength(hardness, resistance).noOcclusion().requiresCorrectToolForDrops())
                .withItem()
                .register();
    }

    private static BlockBehaviour.Properties lampProperties() {
        return BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.METAL)
                .mapColor(MapColor.METAL).noOcclusion();
    }

    private static List<WindowPaneFamily> registerWindowPanes() {
        List<WindowPaneFamily> families = new ArrayList<>();
        families.add(registerWindowPane("oak", () -> Blocks.OAK_PLANKS, true));
        families.add(registerWindowPane("spruce", () -> Blocks.SPRUCE_PLANKS, true));
        families.add(registerWindowPane("birch", () -> Blocks.BIRCH_PLANKS, true));
        families.add(registerWindowPane("jungle", () -> Blocks.JUNGLE_PLANKS, true));
        families.add(registerWindowPane("acacia", () -> Blocks.ACACIA_PLANKS, true));
        families.add(registerWindowPane("dark_oak", () -> Blocks.DARK_OAK_PLANKS, true));
        families.add(registerWindowPane("mangrove", () -> Blocks.MANGROVE_PLANKS, true));
        families.add(registerWindowPane("cherry", () -> Blocks.CHERRY_PLANKS, true));
        families.add(registerWindowPane("bamboo", () -> Blocks.BAMBOO_PLANKS, true));
        families.add(registerWindowPane("crimson", () -> Blocks.CRIMSON_PLANKS, false));
        families.add(registerWindowPane("warped", () -> Blocks.WARPED_PLANKS, false));
        for (WoodFamily family : WOOD_FAMILIES) {
            families.add(registerWindowPane(family.name(), family.planks(), true));
        }
        return List.copyOf(families);
    }

    private static WindowPaneFamily registerWindowPane(String name, Supplier<? extends Block> planks,
                                                       boolean flammable) {
        var pane = REGISTRIES.block(name + "_window_pane", WindowPaneBlock::new)
                .properties(p -> windowPaneProperties(planks.get()))
                .withItem().register();
        return new WindowPaneFamily(name, planks, pane, flammable);
    }

    private static BlockBehaviour.Properties windowPaneProperties(Block planks) {
        return BlockBehaviour.Properties.ofFullCopy(planks).sound(SoundType.WOOD).noOcclusion()
                .isValidSpawn((state, level, pos, type) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false);
    }

    private static List<CasementWindowFamily> registerCasementWindows() {
        List<CasementWindowFamily> families = new ArrayList<>();
        families.add(registerCasementWindow("oak", () -> Blocks.OAK_PLANKS, BlockSetType.OAK, true));
        families.add(registerCasementWindow("spruce", () -> Blocks.SPRUCE_PLANKS, BlockSetType.SPRUCE, true));
        families.add(registerCasementWindow("birch", () -> Blocks.BIRCH_PLANKS, BlockSetType.BIRCH, true));
        families.add(registerCasementWindow("jungle", () -> Blocks.JUNGLE_PLANKS, BlockSetType.JUNGLE, true));
        families.add(registerCasementWindow("acacia", () -> Blocks.ACACIA_PLANKS, BlockSetType.ACACIA, true));
        families.add(registerCasementWindow("dark_oak", () -> Blocks.DARK_OAK_PLANKS, BlockSetType.DARK_OAK, true));
        families.add(registerCasementWindow("mangrove", () -> Blocks.MANGROVE_PLANKS, BlockSetType.MANGROVE, true));
        families.add(registerCasementWindow("cherry", () -> Blocks.CHERRY_PLANKS, BlockSetType.CHERRY, true));
        families.add(registerCasementWindow("bamboo", () -> Blocks.BAMBOO_PLANKS, BlockSetType.BAMBOO, true));
        families.add(registerCasementWindow("crimson", () -> Blocks.CRIMSON_PLANKS, BlockSetType.CRIMSON, false));
        families.add(registerCasementWindow("warped", () -> Blocks.WARPED_PLANKS, BlockSetType.WARPED, false));
        families.add(registerCasementWindow("sakura", SAKURA_PLANKS, BlockSetType.CHERRY, true));
        families.add(registerCasementWindow("maple", MAPLE_PLANKS, BlockSetType.OAK, true));
        families.add(registerCasementWindow("ginkgo", GINKGO_PLANKS, BlockSetType.OAK, true));
        return List.copyOf(families);
    }

    private static CasementWindowFamily registerCasementWindow(String name,
                                                               Supplier<? extends Block> planks,
                                                               BlockSetType blockSetType, boolean flammable) {
        var window = REGISTRIES.block(name + "_casement_window", p -> new CasementWindowBlock(blockSetType, p))
                .properties(p -> BlockBehaviour.Properties.ofFullCopy(planks.get()).noOcclusion()
                        .isValidSpawn((state, level, pos, type) -> false)
                        .isRedstoneConductor((state, level, pos) -> false)
                        .isSuffocating((state, level, pos) -> false)
                        .isViewBlocking((state, level, pos) -> false))
                .withItem().register();
        return new CasementWindowFamily(name, planks, window, flammable);
    }

    private static List<VanityFamily> registerVanities() {
        List<VanityFamily> families = new ArrayList<>();
        families.add(registerVanity("oak", () -> Blocks.OAK_PLANKS, () -> Blocks.OAK_SLAB, true));
        families.add(registerVanity("spruce", () -> Blocks.SPRUCE_PLANKS, () -> Blocks.SPRUCE_SLAB, true));
        families.add(registerVanity("birch", () -> Blocks.BIRCH_PLANKS, () -> Blocks.BIRCH_SLAB, true));
        families.add(registerVanity("jungle", () -> Blocks.JUNGLE_PLANKS, () -> Blocks.JUNGLE_SLAB, true));
        families.add(registerVanity("acacia", () -> Blocks.ACACIA_PLANKS, () -> Blocks.ACACIA_SLAB, true));
        families.add(registerVanity("dark_oak", () -> Blocks.DARK_OAK_PLANKS, () -> Blocks.DARK_OAK_SLAB, true));
        families.add(registerVanity("mangrove", () -> Blocks.MANGROVE_PLANKS, () -> Blocks.MANGROVE_SLAB, true));
        families.add(registerVanity("cherry", () -> Blocks.CHERRY_PLANKS, () -> Blocks.CHERRY_SLAB, true));
        families.add(registerVanity("bamboo", () -> Blocks.BAMBOO_PLANKS, () -> Blocks.BAMBOO_SLAB, true));
        families.add(registerVanity("crimson", () -> Blocks.CRIMSON_PLANKS, () -> Blocks.CRIMSON_SLAB, false));
        families.add(registerVanity("warped", () -> Blocks.WARPED_PLANKS, () -> Blocks.WARPED_SLAB, false));
        for (WoodFamily family : WOOD_FAMILIES) {
            families.add(registerVanity(family.name(), family.planks(), family.slab(), true));
        }
        return List.copyOf(families);
    }

    private static VanityFamily registerVanity(String name, Supplier<? extends Block> planks,
                                               Supplier<? extends Block> slab, boolean flammable) {
        var vanity = REGISTRIES.block(name + "_vanity", VanityBlock::new)
                .properties(p -> BlockBehaviour.Properties.ofFullCopy(planks.get())
                        .strength(2.5F, 3.0F).sound(SoundType.WOOD).noOcclusion())
                .withItem().register();
        return new VanityFamily(name, planks, slab, vanity, flammable);
    }

    public static void init() {
    }

    private static Map<DyeColor, DeferredBlock<CafeChairBlock>> registerCafeChairs() {
        Map<DyeColor, DeferredBlock<CafeChairBlock>> blocks = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            blocks.put(color, REGISTRIES.block(color.getName() + "_cafe_chair", p -> new CafeChairBlock(color, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                            .strength(2.0F, 3.0F).sound(SoundType.WOOD)
                            .mapColor(color.getMapColor()).noOcclusion())
                    .withItem().register());
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static Map<DyeColor, DeferredBlock<SofaBlock>> registerSofas() {
        Map<DyeColor, DeferredBlock<SofaBlock>> blocks = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            blocks.put(color, REGISTRIES.block(color.getName() + "_sofa", p -> new SofaBlock(color, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL)
                            .strength(1.0F).sound(SoundType.WOOL)
                            .mapColor(color.getMapColor()).noOcclusion())
                    .withItem().register());
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static Map<DyeColor, DeferredBlock<CurtainBlock>> registerCurtains() {
        return registerCurtainFamily("curtain", CurtainBlock::new);
    }

    private static Map<DyeColor, DeferredBlock<LongCurtainBlock>> registerLongCurtains() {
        return registerCurtainFamily("long_curtain", LongCurtainBlock::new);
    }

    private static Map<DyeColor, DeferredBlock<LargeCurtainBlock>> registerLargeCurtains() {
        return registerCurtainFamily("large_curtain", LargeCurtainBlock::new);
    }

    private static <T extends Block> Map<DyeColor, DeferredBlock<T>> registerCurtainFamily(
            String suffix, BiFunction<DyeColor, BlockBehaviour.Properties, T> factory
    ) {
        Map<DyeColor, DeferredBlock<T>> blocks = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            blocks.put(color, REGISTRIES.block(color.getName() + "_" + suffix, p -> factory.apply(color, p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL)
                            .strength(1.0F).sound(SoundType.WOOL)
                            .mapColor(color.getMapColor()).noOcclusion())
                    .withItem().register());
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static Map<DyeColor, DeferredBlock<RoofTileBlock>> registerRoofTiles() {
        Map<DyeColor, DeferredBlock<RoofTileBlock>> blocks = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            blocks.put(color, REGISTRIES.block(color.getName() + "_roof_tile", RoofTileBlock::new)
                    .properties(p -> roofTileProperties(Blocks.STONE_BRICKS, color))
                    .withItem().register());
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static List<RoofTileFamily> registerRoofTileFamilies() {
        return ROOF_TILES.entrySet().stream().map(entry -> {
            DyeColor color = entry.getKey();
            DeferredBlock<RoofTileBlock> block = entry.getValue();
            String name = color.getName() + "_roof_tile";
            DeferredBlock<StairBlock> stairs = REGISTRIES.block(name + "_stairs",
                            p -> new StairBlock(block.get().defaultBlockState(), p))
                    .properties(p -> roofTileProperties(Blocks.STONE_BRICK_STAIRS, color))
                    .withItem().register();
            DeferredBlock<RoofTileSlabBlock> slab = REGISTRIES.block(name + "_slab", RoofTileSlabBlock::new)
                    .properties(p -> roofTileProperties(Blocks.STONE_BRICK_SLAB, color))
                    .withItem().register();
            DeferredBlock<RoofTileVerticalSlabBlock> verticalSlab = REGISTRIES
                    .block(name + "_vertical_slab", RoofTileVerticalSlabBlock::new)
                    .properties(p -> roofTileProperties(Blocks.STONE_BRICK_SLAB, color))
                    .withItem().register();
            return new RoofTileFamily(color, block, stairs, slab, verticalSlab);
        }).toList();
    }

    private static BaleFamily registerBaleFamily(String name, MapColor mapColor) {
        DeferredBlock<HayBlock> block = REGISTRIES.block(name, HayBlock::new)
                .properties(p -> baleProperties(mapColor))
                .withItem()
                .register();
        DeferredBlock<BaleStairBlock> stairs = REGISTRIES.block(name + "_stairs",
                        p -> new BaleStairBlock(block.get().defaultBlockState(), p))
                .properties(p -> baleProperties(mapColor))
                .withItem()
                .register();
        DeferredBlock<BaleSlabBlock> slab = REGISTRIES.block(name + "_slab", BaleSlabBlock::new)
                .properties(p -> baleProperties(mapColor))
                .withItem()
                .register();
        DeferredBlock<BaleVerticalSlabBlock> verticalSlab = REGISTRIES
                .block(name + "_vertical_slab", BaleVerticalSlabBlock::new)
                .properties(p -> baleProperties(mapColor))
                .withItem()
                .register();
        return new BaleFamily(name, block, stairs, slab, verticalSlab);
    }

    private static BlockBehaviour.Properties baleProperties(MapColor mapColor) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK).mapColor(mapColor);
    }

    private static BlockBehaviour.Properties roofTileProperties(Block base, DyeColor color) {
        return BlockBehaviour.Properties.ofFullCopy(base).strength(1.5F, 6.0F)
                .sound(SoundType.DEEPSLATE_TILES).mapColor(color.getMapColor()).requiresCorrectToolForDrops();
    }

    private static List<PlasterFamily> registerPlasterFamilies() {
        return PLASTER_BLOCKS.entrySet().stream().map(entry -> {
            DyeColor color = entry.getKey();
            DeferredBlock<PlasterBlock> block = entry.getValue();
            String name = color.getName() + "_plaster";
            DeferredBlock<PlasterStairBlock> stairs = REGISTRIES.block(name + "_stairs",
                            p -> new PlasterStairBlock(block.get().defaultBlockState(), p))
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(block.get()))
                    .withItem()
                    .register();
            DeferredBlock<PlasterSlabBlock> slab = REGISTRIES.block(name + "_slab", PlasterSlabBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(block.get()))
                    .withItem()
                    .register();
            DeferredBlock<PlasterWallBlock> wall = REGISTRIES.block(name + "_wall", PlasterWallBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(block.get()))
                    .withItem()
                    .register();
            DeferredBlock<PlasterLoopholeBlock> loophole = REGISTRIES.block(name + "_loophole", PlasterLoopholeBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(block.get()).noOcclusion())
                    .withItem()
                    .register();
            return new PlasterFamily(color, block, stairs, slab, wall, loophole);
        }).toList();
    }

    private static Map<DyeColor, DeferredBlock<PlasterBlock>> registerPlasterBlocks() {
        Map<DyeColor, DeferredBlock<PlasterBlock>> blocks = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            blocks.put(color, REGISTRIES.block(color.getName() + "_plaster", PlasterBlock::new)
                    .properties(p -> BlockBehaviour.Properties.ofFullCopy(Blocks.TERRACOTTA)
                            .mapColor(color.getMapColor()))
                    .withItem()
                    .register());
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static BlockBehaviour.Properties leafDecorationProperties(MapColor color) {
        return BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.GRASS).mapColor(color)
                .noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)
                .isValidSpawn((state, level, pos, type) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false);
    }

    private static List<WoodPillarFamily> registerWoodPillars() {
        List<WoodPillarFamily> families = new ArrayList<>();
        families.add(registerWoodPillar("oak", () -> Blocks.STRIPPED_OAK_LOG, true));
        families.add(registerWoodPillar("spruce", () -> Blocks.STRIPPED_SPRUCE_LOG, true));
        families.add(registerWoodPillar("birch", () -> Blocks.STRIPPED_BIRCH_LOG, true));
        families.add(registerWoodPillar("jungle", () -> Blocks.STRIPPED_JUNGLE_LOG, true));
        families.add(registerWoodPillar("acacia", () -> Blocks.STRIPPED_ACACIA_LOG, true));
        families.add(registerWoodPillar("dark_oak", () -> Blocks.STRIPPED_DARK_OAK_LOG, true));
        families.add(registerWoodPillar("mangrove", () -> Blocks.STRIPPED_MANGROVE_LOG, true));
        families.add(registerWoodPillar("cherry", () -> Blocks.STRIPPED_CHERRY_LOG, true));
        families.add(registerWoodPillar("bamboo", () -> Blocks.STRIPPED_BAMBOO_BLOCK, true));
        families.add(registerWoodPillar("crimson", () -> Blocks.STRIPPED_CRIMSON_STEM, false));
        families.add(registerWoodPillar("warped", () -> Blocks.STRIPPED_WARPED_STEM, false));
        for (WoodFamily family : WOOD_FAMILIES) {
            families.add(registerWoodPillar(family.name(), family.strippedLog(), true));
        }
        return List.copyOf(families);
    }

    private static WoodPillarFamily registerWoodPillar(String name,
                                                       Supplier<? extends Block> strippedLog, boolean flammable) {
        DeferredBlock<WoodPillarBlock> pillar = REGISTRIES.block("stripped_" + name + "_wood_pillar", WoodPillarBlock::new)
                .properties(p -> BlockBehaviour.Properties.ofFullCopy(strippedLog.get())
                        .strength(2.0F, 3.0F).sound(SoundType.WOOD))
                .withItem()
                .register();
        return new WoodPillarFamily(name, strippedLog, pillar, flammable);
    }
}
