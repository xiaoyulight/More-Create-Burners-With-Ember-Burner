package net.yuguang.morecreateburnerswithemberburner;

import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.rekindled.embers.datagen.EmbersSounds;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.yuguang.morecreateburnerswithemberburner.content.block.EmberBurnerBlock;
import net.yuguang.morecreateburnerswithemberburner.content.block.entity.EmberBurnerBlockEntity;
import net.yuguang.morecreateburnerswithemberburner.config.CommonConfig;
import net.dragonegg.moreburners.registry.TabRegistry;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.Registries;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(MoreCreateBurnersWithEmberBurner.MODID)
public class MoreCreateBurnersWithEmberBurner {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "morecreateburnerswithemberburner";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // Create a Deferred Register to hold Blocks which will all be registered under the "morecreateburnerswithemberburner" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "morecreateburnerswithemberburner" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // Create a Deferred Register to hold BlockEntityTypes which will all be registered under the "morecreateburnerswithemberburner" namespace
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final DeferredBlock<EmberBurnerBlock> EMBER_BURNER = BLOCKS.register("ember_burner",
            () -> new EmberBurnerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(EmbersSounds.CAMINITE)
                    .requiresCorrectToolForDrops().strength(1.6F))
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EmberBurnerBlockEntity>> EMBER_BURNER_ENTITY = BLOCK_ENTITY_TYPES.register("ember_burner",
            () -> BlockEntityType.Builder.of(EmberBurnerBlockEntity::new, EMBER_BURNER.get()).build(null)
    );

    public static final DeferredItem<BlockItem> EMBER_BURNER_ITEM = ITEMS.register("ember_burner",
            () -> new BlockItem(EMBER_BURNER.get(), new Item.Properties())
    );

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public MoreCreateBurnersWithEmberBurner(IEventBus modEventBus, ModContainer modContainer) {
        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);

        // Register the common config file
        modContainer.registerConfig(ModConfig.Type.COMMON, CommonConfig.COMMON_CONFIG);

        // Register the item to the MoreBurners creative tab
        modEventBus.addListener(this::addCreative);

        // Expose the ember capability of the Ember Burner block entity
        modEventBus.addListener(MoreCreateBurnersWithEmberBurner::registerCapabilities);

        // Register the ember burner as a Create boiler heat source
        modEventBus.addListener(MoreCreateBurnersWithEmberBurner::commonSetup);
    }

    // Add the ember burner item to the MoreBurners creative tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == TabRegistry.MOREBURNERS_TAB.get()) {
            event.accept(EMBER_BURNER_ITEM);
        }
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(EmbersCapabilities.EMBER_BLOCK_CAPABILITY, EMBER_BURNER_ENTITY.get(),
                (be, side) -> be.capability);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        BoilerHeater.REGISTRY.register(EMBER_BURNER.get(), (level, pos, state) ->
                switch (state.getValue(BlazeBurnerBlock.HEAT_LEVEL)) {
                    case NONE -> -1f;
                    case SMOULDERING -> 0f;
                    case FADING, KINDLED -> 1f;
                    case SEETHING -> 2f;
                });
    }
}
