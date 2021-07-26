package exter.fodc.proxy;

import exter.fodc.container.ContainerOreConverter;
import exter.fodc.network.MessageSetOreConverterPage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import exter.fodc.ModOreDicConvert;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ClientODCProxy extends CommonODCProxy
{

  @Override
  public void init()
  {
    RenderItem renderItem = Minecraft.getMinecraft().getRenderItem();    
    renderItem.getItemModelMesher().register(ModOreDicConvert.ITEM_ORECONV, 0, new ModelResourceLocation(ModOreDicConvert.MODID + ":" + "ore_converter", "inventory"));
    renderItem.getItemModelMesher().register(Item.getItemFromBlock(ModOreDicConvert.BLOCK_ORECONVTABLE), 0, new ModelResourceLocation(ModOreDicConvert.MODID + ":" + "ore_conv_table", "inventory"));
    renderItem.getItemModelMesher().register(Item.getItemFromBlock(ModOreDicConvert.BLOCK_OREAUTOCONV), 0, new ModelResourceLocation(ModOreDicConvert.MODID + ":" + "ore_autoconverter", "inventory"));
  }

  public void handleClientMessage(MessageSetOreConverterPage message, MessageContext ctx) {
    EntityPlayer player = FMLClientHandler.instance().getClientPlayerEntity();
    ContainerOreConverter container = (ContainerOreConverter)player.openContainer;
    container.setPage(message.getPage(), false);
  }
}
