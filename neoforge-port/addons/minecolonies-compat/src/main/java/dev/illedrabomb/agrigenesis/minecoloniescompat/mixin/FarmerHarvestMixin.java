package dev.illedrabomb.agrigenesis.minecoloniescompat.mixin;

import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.core.colony.buildingextensions.FarmField;
import dev.illedrabomb.agrigenesis.CropGeneticsMod;
import dev.illedrabomb.agrigenesis.content.CropSticksBlock;
import dev.illedrabomb.agrigenesis.content.CropSticksBlockEntity;
import dev.illedrabomb.agrigenesis.data.HarvestMode;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Harvest only: a farmer must never break Crop Sticks to collect produce. */
@Mixin(targets = "com.minecolonies.core.entity.ai.workers.production.agriculture.EntityAIWorkFarmer", remap = false)
public abstract class FarmerHarvestMixin {
    @Shadow(remap = false) private boolean didWork;
    @Shadow(remap = false) private BlockPos getSurfacePos(BlockPos position) { throw new AssertionError(); }
    @Shadow(remap = false) public abstract AbstractEntityCitizen getCitizen();

    @Unique
    private boolean agrigenesis$ready(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos) || !(level.getBlockState(pos).getBlock() instanceof CropSticksBlock)
                || !(level.getBlockEntity(pos) instanceof CropSticksBlockEntity crop) || crop.genome() == null) return false;
        var plant = CropGeneticsMod.plants().plants().get(crop.genome().plantId());
        if (plant == null) return false;
        if (crop.readyForHarvest(plant)) return true;
        return plant.harvestMode() == HarvestMode.GOURD && crop.isMature(plant) && crop.fruitReady()
                && crop.fruitDirection() == null && crop.fruitToken() == null;
    }

    /** MineColonies otherwise treats the sticks as free space and may replace them. */
    @Unique
    private boolean agrigenesis$hasSticks(BlockPos position) {
        if (!(getCitizen().level() instanceof ServerLevel level)) return false;
        BlockPos ground = getSurfacePos(position);
        return ground != null && level.hasChunkAt(ground)
                && (level.getBlockState(ground).getBlock() instanceof CropSticksBlock
                || level.getBlockState(ground.above()).getBlock() instanceof CropSticksBlock);
    }

    @Inject(method = "findHoeableSurface", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void agrigenesis$protectFromHoe(BlockPos position, FarmField field, CallbackInfoReturnable<BlockPos> callback) {
        if (agrigenesis$hasSticks(position)) callback.setReturnValue(null);
    }

    @Inject(method = "findPlantableSurface", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void agrigenesis$protectFromPlanting(BlockPos position, FarmField field, CallbackInfoReturnable<BlockPos> callback) {
        if (agrigenesis$hasSticks(position)) callback.setReturnValue(null);
    }

    @Inject(method = "findHarvestableSurface", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void agrigenesis$findCrop(BlockPos position, CallbackInfoReturnable<BlockPos> callback) {
        if (!(getCitizen().level() instanceof ServerLevel level)) return;
        BlockPos ground = getSurfacePos(position);
        if (ground != null && agrigenesis$ready(level, ground.above())) callback.setReturnValue(ground);
    }

    @Inject(method = "harvestIfAble", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void agrigenesis$harvest(BlockPos position, CallbackInfoReturnable<Boolean> callback) {
        if (!(getCitizen().level() instanceof ServerLevel level)) return;
        BlockPos ground = getSurfacePos(position);
        if (ground == null || !agrigenesis$ready(level, ground.above())) return;
        BlockPos pos = ground.above();
        var sticks = (CropSticksBlock) level.getBlockState(pos).getBlock();
        var result = sticks.harvestForAutomation(level, pos, stack -> {
            var remainder = ItemHandlerHelper.insertItemStacked(getCitizen().getInventoryCitizen(), stack, false);
            if (!remainder.isEmpty()) Block.popResource(level, pos, remainder);
        });
        if (result.consumesAction()) {
            didWork = true;
            getCitizen().getCitizenExperienceHandler().addExperience(0.5D);
        }
        // Never fall through to MineColonies' block-breaking route for these sticks.
        callback.setReturnValue(true);
    }
}
