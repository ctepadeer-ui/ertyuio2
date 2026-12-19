package com.petrovich.mod.gui;

import com.petrovich.mod.Reference;
import com.petrovich.mod.init.ModItems;
import com.petrovich.mod.tile.TileEntityGarageGrill;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == Reference.GUI_AVOSKA) {
            ItemStack stack = player.getHeldItemMainhand();
            if (stack.getItem() == ModItems.AVOSKA_BAG) {
                return new ContainerAvoska(player.inventory, stack);
            }
        } else if (ID == Reference.GUI_CARD_GAME) {
            return new ContainerCardGame(player.inventory);
        } else if (ID == Reference.GUI_GARAGE_GRILL) {
            TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
            if (te instanceof TileEntityGarageGrill) {
                return new ContainerGarageGrill(player.inventory, (TileEntityGarageGrill) te);
            }
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == Reference.GUI_AVOSKA) {
            ItemStack stack = player.getHeldItemMainhand();
            if (stack.getItem() == ModItems.AVOSKA_BAG) {
                return new GuiAvoska(player.inventory, stack);
            }
        } else if (ID == Reference.GUI_CARD_GAME) {
            return new GuiCardGame(player.inventory);
        } else if (ID == Reference.GUI_GARAGE_GRILL) {
            TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
            if (te instanceof TileEntityGarageGrill) {
                return new GuiGarageGrill(player.inventory, (TileEntityGarageGrill) te);
            }
        }
        return null;
    }
}
