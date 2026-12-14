package dev.illedrabomb.agrigenesis.createcompat.mixin;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import dev.illedrabomb.agrigenesis.content.CropSticksBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour", remap = false)
public abstract class HarvesterMixin {
    @Inject(method = "visitNewPosition", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void agrigenesis$harvest(MovementContext context, BlockPos pos, CallbackInfo ci) {
        if (!(context.world instanceof ServerLevel level) || !level.hasChunkAt(pos)) return;
        if (!(level.getBlockState(pos).getBlock() instanceof CropSticksBlock sticks)) return;
        // Never let Create's generic break-and-replace route destroy our block entity.
        ci.cancel();
        if (context.position == null) return;
        sticks.harvestForAutomation(level, pos,
                stack -> ((MovementBehaviour) (Object) this).collectOrDropItem(context, stack));
    }

    /** Create's normal active point can miss the four cells by a bearing axis. */
    public void tick(MovementContext context) {
        if (!(context.world instanceof ServerLevel level) || context.disabled || context.stall
                || context.position == null || context.motion == null
                || context.motion.lengthSqr() < 1.0e-12D
                || !(context.contraption instanceof com.simibubi.create.content.contraptions.bearing.BearingContraption)
                || !(context.contraption.entity instanceof com.simibubi.create.content.contraptions.ControlledContraptionEntity entity)
                || entity.getRotationAxis() != net.minecraft.core.Direction.Axis.Y) return;
        // Only harvesters physically near the bearing can fill its inner gap.
        if (Math.abs(context.localPos.getX()) > 2 || Math.abs(context.localPos.getZ()) > 2) return;
        var anchor = entity.getAnchorVec();
        int x = net.minecraft.util.Mth.floor(anchor.x + 0.5D);
        int z = net.minecraft.util.Mth.floor(anchor.z + 0.5D);
        int y = net.minecraft.util.Mth.floor(context.position.y);
        var current = BlockPos.containing(context.position);
        for (var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var target = new BlockPos(x + direction.getStepX(), y, z + direction.getStepZ());
            // The normal visit callback owns the cell containing the active point.
            if (target.equals(current) || !level.hasChunkAt(target)) continue;
            if (!dev.illedrabomb.agrigenesis.createcompat.InnerSweep.touches(
                    context.position.x - context.motion.x, context.position.z - context.motion.z,
                    context.position.x, context.position.z, target.getX() + 0.5D, target.getZ() + 0.5D)) continue;
            if (level.getBlockState(target).getBlock() instanceof CropSticksBlock sticks)
                sticks.harvestForAutomation(level, target,
                        stack -> ((MovementBehaviour) (Object) this).collectOrDropItem(context, stack));
        }
    }
}
