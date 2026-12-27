package dev.smoothbridge;

import net.minecraft.block.*;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

/** Отбор блоков из хотбара. */
public final class BlockInventory {
    private BlockInventory() {}

    public static boolean isSuitable(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || !(stack.getItem() instanceof ItemBlock)) return false;
        Block block = ((ItemBlock) stack.getItem()).getBlock();
        boolean shape = block.isFullCube() || block instanceof BlockGlass || block instanceof BlockStainedGlass;
        return shape && block.getMaterial().isSolid()
                && !(block instanceof BlockFalling)   // песок и гравий упадут
                && !(block instanceof BlockTNT)
                && !(block instanceof BlockWorkbench)
                && !block.hasTileEntity(block.getDefaultState());
    }

    /** Текущий слот, иначе следующий по кругу; -1, если блоков нет. */
    public static int findSlot(InventoryPlayer inventory) {
        for (int i = 0; i < 9; i++) {
            int slot = (inventory.currentItem + i) % 9;
            if (isSuitable(inventory.mainInventory[slot])) return slot;
        }
        return -1;
    }

    public static int count(InventoryPlayer inventory) {
        int total = 0;
        for (int i = 0; i < 9; i++) {
            if (isSuitable(inventory.mainInventory[i])) total += inventory.mainInventory[i].stackSize;
        }
        return total;
    }
}
