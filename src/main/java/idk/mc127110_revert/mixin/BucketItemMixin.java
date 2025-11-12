package idk.mc127110_revert.mixin;

import idk.mc127110_revert.Mc127110_revert;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidFillable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BucketItem;
import net.minecraft.state.property.Properties;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BucketItem.class)
public abstract class BucketItemMixin {

    @Shadow private Fluid fluid;


    private Block getBuggyBlock(BlockState state) {
        Block block = state.getBlock();


        if (this.fluid != Fluids.WATER) {
            return block;
        }


        if (block instanceof FluidFillable && state.contains(Properties.WATERLOGGED) && state.get(Properties.WATERLOGGED)) {

            return Blocks.DIRT;
        }


        return block;
    }


    @Redirect(
            method = "placeFluid(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/hit/BlockHitResult;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/BlockState;getBlock()Lnet/minecraft/block/Block;"
            )
    )
    private Block redirectGetBlock_PlacementBug(BlockState state) {

        if (Mc127110_revert.CONFIG == null || !Mc127110_revert.CONFIG.revertPlayerBucketInteraction) {
            return state.getBlock();
        }

        if (!Mc127110_revert.CONFIG.revertDispenserInteraction) {
            return state.getBlock();
        }

        return this.getBuggyBlock(state);
    }
}