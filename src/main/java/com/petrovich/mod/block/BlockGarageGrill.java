package com.petrovich.mod.block;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModBlocks;
import com.petrovich.mod.init.ModItems;
import com.petrovich.mod.tile.TileEntityGarageGrill;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BlockGarageGrill extends BlockContainer {

    public BlockGarageGrill() {
        super(Material.IRON);
        this.setTranslationKey(Reference.MOD_ID + ".garage_grill");
        this.setRegistryName("garage_grill");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setHardness(3.5F);
        this.setResistance(15.0F);
        ModBlocks.BLOCKS.add(this);
        ModItems.ITEMS.add(new ItemBlock(this).setRegistryName(this.getRegistryName()));
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityGarageGrill();
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            playerIn.openGui(UnclePetrovichMod.instance, Reference.GUI_GARAGE_GRILL, worldIn, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileEntityGarageGrill) {
            InventoryHelper.dropInventoryItems(worldIn, pos, (TileEntityGarageGrill) te);
        }
        super.breakBlock(worldIn, pos, state);
    }
}
