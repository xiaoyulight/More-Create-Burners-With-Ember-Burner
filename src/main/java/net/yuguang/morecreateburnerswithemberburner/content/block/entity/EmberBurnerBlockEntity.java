package net.yuguang.morecreateburnerswithemberburner.content.block.entity;

import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.rekindled.embers.api.power.IEmberCapability;
import com.rekindled.embers.api.tile.IExtraDialInformation;
import com.rekindled.embers.block.AtmosphericBellowsBlock;
import com.rekindled.embers.particle.GlowParticleOptions;
import com.rekindled.embers.power.DefaultEmberCapability;
import com.rekindled.embers.util.DecimalFormats;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import net.createmod.catnip.lang.Lang;
import net.createmod.catnip.lang.LangBuilder;
import net.createmod.catnip.lang.LangNumberFormat;
import net.dragonegg.moreburners.config.ClientConfig;
import net.yuguang.morecreateburnerswithemberburner.config.CommonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.yuguang.morecreateburnerswithemberburner.MoreCreateBurnersWithEmberBurner;
import net.yuguang.morecreateburnerswithemberburner.content.block.EmberBurnerBlock;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class EmberBurnerBlockEntity extends net.dragonegg.moreburners.content.block.entity.BaseBurnerBlockEntity implements IExtraDialInformation {

    public static final List<? extends String> BLOCK_COVERED = ClientConfig.EMBER_BURNER_BLOCK_COVERED.get();

    protected static Random random = new Random();

    public IEmberCapability capability = new DefaultEmberCapability() {
        public void onContentsChanged() {
            super.onContentsChanged();
            EmberBurnerBlockEntity.this.setChanged();
        }

    };

    public EmberBurnerBlockEntity(BlockPos pos, BlockState state) {
        super(MoreCreateBurnersWithEmberBurner.EMBER_BURNER_ENTITY.get(), pos, state);
        this.capability.setEmberCapacity(CommonConfig.EMBER_BURNER_MAX_CAPACITY.get());
        this.heat = 0.0;
        this.max_heat = CommonConfig.EMBER_BURNER_MAX_HEAT.get();
        this.ticksExisted = 0;
    }

    @Override
    public void loadAdditional(@NotNull CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        this.capability.deserializeNBT(nbt);
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        this.capability.writeToNBT(nbt);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag nbt = super.getUpdateTag(registries);
        this.capability.writeToNBT(nbt);
        return nbt;
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        ++this.ticksExisted;
        if (level.isClientSide) {
            spawnParticles(this.getHeatLevelFromBlock());
        }else {

            double heatingRate = CommonConfig.EMBER_BURNER_HEATING_RATE.get();
            double coolingRate = CommonConfig.EMBER_BURNER_COOLING_RATE.get();
            if(isBellowsAdjacent()) {
                this.max_heat = CommonConfig.EMBER_BURNER_MAX_HEAT_BELLOWS_1.get();
                heatingRate *= CommonConfig.EMBER_BURNER_RATE_BELLOWS_MULTIPLIER.get();
                coolingRate *= CommonConfig.EMBER_BURNER_RATE_BELLOWS_MULTIPLIER.get();
            }else if(isBellowsOneBlockAway()) {
                this.max_heat = CommonConfig.EMBER_BURNER_MAX_HEAT_BELLOWS_2.get();
            }else{
                this.max_heat = CommonConfig.EMBER_BURNER_MAX_HEAT.get();
            }

            super.tick(level,pos,state);

            double prevHeat = this.heat;
            if (this.ticksExisted % 20 == 0) {
                for(BlockPos burnerPos : getAdjacentEmberBurners()) {
                    EmberBurnerBlockEntity adjBurner = ((EmberBurnerBlockEntity) this.level.getBlockEntity(burnerPos));
                    double cap1 = this.capability.getEmber();
                    double cap2 = adjBurner.capability.getEmber();
                    double transmit = Math.abs(cap1-cap2)/2.0;
                    if(transmit<0.5){
                        continue;
                    }
                    if(cap1>cap2) {
                        this.capability.removeAmount(transmit,true);
                        adjBurner.capability.addAmount(transmit, true);
                    }else{
                        adjBurner.capability.removeAmount(transmit, true);
                        this.capability.addAmount(transmit, true);
                    }
                }
            }
            double emberCost = CommonConfig.EMBER_BURNER_EMBER_COST.get();
            if (this.capability.getEmber() >= emberCost) {
                this.capability.removeAmount(emberCost, true);
            } else {
                this.canWork = false;
            }
            if (this.ticksExisted % 20 == 0) {
                if (this.canWork) {
                    this.heat += heatingRate;
                } else {
                    this.heat -= coolingRate;
                }
                this.canWork = true;
            }
            this.heat = Mth.clamp(this.heat, 0.0, max_heat);
            if (this.heat != prevHeat) {
                this.setChanged();
                this.updateBlockState();
            }

        }

    }

    public List<BlockPos> getAdjacentEmberBurners() {
        if(this.level==null){
            return null;
        }
        List<BlockPos> poss = new ArrayList<>();
        for(Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos pos = this.worldPosition.relative(dir);
            if (this.level.getBlockState(pos).getBlock() instanceof EmberBurnerBlock) {
                poss.add(pos);
            }
        }
        return poss;
    }

    public boolean isBellowsOneBlockAway() {
        if(this.level==null){
            return false;
        }
        for(int x=-2;x<=2;x++){
            for(int z=-2;z<=2;z++){
                if(Math.abs(x)+Math.abs(z)==2){
                    BlockPos pos = this.worldPosition.offset(x,0,z);
                    BlockState state = this.level.getBlockState(pos);
                    if (state.getBlock() instanceof AtmosphericBellowsBlock) {
                        BlockPos facedPos = pos.relative(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
                        if(getAdjacentEmberBurners().contains(facedPos)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean isBellowsAdjacent() {
        if(this.level==null){
            return false;
        }
        for( Direction direction : Direction.Plane.HORIZONTAL ) {
            BlockPos pos = this.worldPosition.relative(direction);
            BlockState state = this.level.getBlockState(pos);
            if (state.getBlock() instanceof AtmosphericBellowsBlock) {
                if (state.getValue(BlockStateProperties.HORIZONTAL_FACING) == direction.getOpposite()) {
                    return true;
                }
            }
        }
        return false;
    }

    protected void spawnParticles(BlazeBurnerBlock.HeatLevel heatLevel) {
        if (this.level != null) {
            Block above = this.level.getBlockState(this.worldPosition.above()).getBlock();
            if(!isCovered(above)) {
                if (heatLevel.isAtLeast(BlazeBurnerBlock.HeatLevel.FADING)) {

                    Color color = new Color(255, 64, 16);
                    int particleCount = (int)(1.0F + (float)Math.sqrt(this.heat));
                    if (heatLevel.isAtLeast(BlazeBurnerBlock.HeatLevel.SEETHING)) {
                        color = new Color(color.getBlue(), color.getGreen(), color.getRed());
                    }

                    GlowParticleOptions options = new GlowParticleOptions(new Vector3f((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F),2.0f);
                    BlockPos pos = this.worldPosition;
                    for(int i = 0; i < particleCount; ++i) {
                        level.addParticle(options, pos.getX() + 0.2 + random.nextFloat()*0.6, pos.getY() + 1, pos.getZ() + 0.2 + random.nextFloat() * 0.6, (Math.random() * 2.0 - 1.0) * 0.2, 0.0, (Math.random() * 2.0 - 1.0) * 0.2);
                    }
                }
            }
        }
    }

    public static boolean isCovered(Block block) {
        Iterator var1 = ((List)BLOCK_COVERED).iterator();
        String pass;
        String[] ids = block.getDescriptionId().split("\\.");
        String id = ids[1] + ":" + ids[2];
        do {
            if (!var1.hasNext()) {
                return false;
            }
            pass = (String)var1.next();
        } while(!pass.equals(id));

        return true;
    }

    public void addDialInformation(Direction facing, List<Component> information, String dialType) {
        if(dialType == "ember") {
            DecimalFormat heatFormat = DecimalFormats.getDecimalFormat("embers.decimal_format.heat");
            information.add(Component.translatable("embers.tooltip.dial.heat", heatFormat.format(this.heat), heatFormat.format(this.max_heat)));
        }

    }

    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip,isPlayerSneaking);

        tooltip.add(Component.empty());
        forGoggles(tooltip, Lang.builder(MoreCreateBurnersWithEmberBurner.MODID).translate("burner.ember.title").style(ChatFormatting.GRAY), 0);
        LangBuilder builder = Lang.builder(MoreCreateBurnersWithEmberBurner.MODID).text(LangNumberFormat.format(CommonConfig.EMBER_BURNER_EMBER_COST.get()))
                .style(ChatFormatting.AQUA)
                .space()
                .add(Lang.builder(MoreCreateBurnersWithEmberBurner.MODID).translate("burner.per_tick").style(ChatFormatting.DARK_GRAY));
        forGoggles(tooltip, builder, 1);
        return added;
    }

}
