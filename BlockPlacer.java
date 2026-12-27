package dev.smoothbridge;

import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;

/** Ставит блок обычным правым кликом по грани соседнего блока. */
public class BlockPlacer {

    public void place(Minecraft mc, BlockPos target, boolean autoSelect) {
        if (!isEmpty(mc, target)) return;
        if (tryPlace(mc, target, autoSelect)) return;

        // Диагональ: у цели нет соседей, сначала ставим угловой блок.
        for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
            BlockPos corner = target.offset(side);
            if (isEmpty(mc, corner) && tryPlace(mc, corner, autoSelect)) {
                tryPlace(mc, target, autoSelect);
                return;
            }
        }
    }

    private boolean isEmpty(Minecraft mc, BlockPos pos) {
        return mc.theWorld.getBlockState(pos).getBlock().isReplaceable(mc.theWorld, pos);
    }

    private boolean tryPlace(Minecraft mc, BlockPos target, boolean autoSelect) {
        EntityPlayerSP p = mc.thePlayer;
        for (EnumFacing toSupport : new EnumFacing[]{EnumFacing.DOWN, EnumFacing.NORTH,
                EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST}) {
            BlockPos support = target.offset(toSupport);
            if (!isSafeSupport(mc, support)) continue;

            EnumFacing face = toSupport.getOpposite();
            Vec3 hit = new Vec3(
                    support.getX() + 0.5D + face.getFrontOffsetX() * 0.5D,
                    support.getY() + 0.5D + face.getFrontOffsetY() * 0.5D,
                    support.getZ() + 0.5D + face.getFrontOffsetZ() * 0.5D);
            if (p.getPositionEyes(1.0F).distanceTo(hit) > mc.playerController.getBlockReachDistance()) continue;

            int slot = autoSelect ? BlockInventory.findSlot(p.inventory) : p.inventory.currentItem;
            if (slot < 0) return false;
            ItemStack stack = p.inventory.mainInventory[slot];
            if (!BlockInventory.isSuitable(stack)) return false;
            if (!((ItemBlock) stack.getItem()).canPlaceBlockOnSide(mc.theWorld, support, face, p, stack)) continue;

            p.inventory.currentItem = slot; // контроллер сам синхронизирует слот с сервером
            if (mc.playerController.onPlayerRightClick(p, mc.theWorld, stack, support, face, hit)) {
                p.swingItem();
                if (stack.stackSize == 0) p.inventory.mainInventory[slot] = null;
                return true;
            }
        }
        return false;
    }

    /** Опора должна быть твёрдой и не открываться по клику. */
    private boolean isSafeSupport(Minecraft mc, BlockPos pos) {
        IBlockState state = mc.theWorld.getBlockState(pos);
        Block b = state.getBlock();
        return b.getMaterial().isSolid() && !b.isReplaceable(mc.theWorld, pos) && !b.hasTileEntity(state)
                && !(b instanceof BlockWorkbench || b instanceof BlockAnvil || b instanceof BlockDoor
                || b instanceof BlockTrapDoor || b instanceof BlockFenceGate || b instanceof BlockButton
                || b instanceof BlockLever || b instanceof BlockBed || b instanceof BlockCake
                || b instanceof BlockRedstoneDiode);
    }
}
