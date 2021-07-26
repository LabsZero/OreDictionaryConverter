package exter.fodc;

import exter.fodc.network.MessageSetOreConverterPage;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.RegistryEvent.MissingMappings;
import net.minecraftforge.event.RegistryEvent.MissingMappings.Mapping;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.IForgeRegistry;

import org.apache.logging.log4j.Logger;

import exter.fodc.block.BlockAutomaticOreConverter;
import exter.fodc.block.BlockOreConversionTable;
import exter.fodc.item.ItemOreConverter;
import exter.fodc.network.MessageODC;
import exter.fodc.proxy.CommonODCProxy;
import exter.fodc.registry.OreNameRegistry;
import exter.fodc.tileentity.TileEntityAutomaticOreConverter;

@Mod(
    modid = ModOreDicConvert.MODID,
    name = ModOreDicConvert.MODNAME,
    version = ModOreDicConvert.MODVERSION,
    dependencies = "required-after:forge@[@FORGEVERSION@,)"
    )
@Mod.EventBusSubscriber
public class ModOreDicConvert
{
  public static final String MODID = "@MODID@";
  public static final String MODNAME = "@MODNAME@";
  public static final String MODVERSION = "@VERSION@";

  @Instance(MODID)
  public static ModOreDicConvert instance;

  // Says where the client and server 'proxy' code is loaded.
  @SidedProxy(clientSide = "exter.fodc.proxy.ClientODCProxy", serverSide = "exter.fodc.proxy.CommonODCProxy")
  public static CommonODCProxy proxy;
  public static final BlockOreConversionTable BLOCK_ORECONVTABLE = new BlockOreConversionTable();
  public static final BlockAutomaticOreConverter BLOCK_OREAUTOCONV = new BlockAutomaticOreConverter();
  public static final ItemOreConverter ITEM_ORECONV = new ItemOreConverter();

  public static Logger log;

  public static boolean log_orenames;

  public static SimpleNetworkWrapper network_channel;

  @EventHandler
  public void preInit(FMLPreInitializationEvent event)
  {
    log = event.getModLog();
    Configuration config = new Configuration(event.getSuggestedConfigurationFile());
    config.load();
    log_orenames = config.getBoolean("log_names", Configuration.CATEGORY_GENERAL, false, "Log registered ore names.");
    OreNameRegistry.preInit(config);
    config.save();


    NetworkRegistry.INSTANCE.registerGuiHandler(this, proxy);
    
    /*
    block_oreconvtable = new BlockOreConversionTable();
    block_oreautoconv = new BlockAutomaticOreConverter();
    item_oreconverter = new ItemOreConverter();
    
    GameRegistry.register(item_oreconverter);

    GameRegistry.register(block_oreconvtable);
    GameRegistry.register(block_oreautoconv);
    GameRegistry.register(new ItemBlock(block_oreconvtable).setRegistryName(block_oreconvtable.getRegistryName()));
    GameRegistry.register(new ItemBlock(block_oreautoconv).setRegistryName(block_oreautoconv.getRegistryName()));
    */


    network_channel = NetworkRegistry.INSTANCE.newSimpleChannel("EXTER.FODC");
    network_channel.registerMessage(MessageODC.Handler.class, MessageODC.class, 0, Side.SERVER);
    network_channel.registerMessage(MessageODC.Handler.class, MessageODC.class, 1, Side.CLIENT);
    network_channel.registerMessage(MessageSetOreConverterPage.Handler.class, MessageSetOreConverterPage.class, 2, Side.SERVER);
    network_channel.registerMessage(MessageSetOreConverterPage.Handler.class, MessageSetOreConverterPage.class, 3, Side.CLIENT);
  }

  @EventHandler
  public void init(FMLInitializationEvent event)
  {
    GameRegistry.registerTileEntity(TileEntityAutomaticOreConverter.class, new ResourceLocation(MODID, "AutoOreConverter"));
    proxy.init();

    /*
    ItemStack iron_stack = new ItemStack(Items.IRON_INGOT);
    ItemStack redstone_stack = new ItemStack(Items.REDSTONE);
    ItemStack workbench_stack = new ItemStack(Blocks.CRAFTING_TABLE);
    ItemStack wood_stack = new ItemStack(Blocks.PLANKS,1,OreDictionary.WILDCARD_VALUE);
    ItemStack cobble_stack = new ItemStack(Blocks.COBBLESTONE,1,OreDictionary.WILDCARD_VALUE);
    ItemStack oreconverter_stack = new ItemStack(item_oreconverter);
    
    GameRegistry.addRecipe(
        oreconverter_stack,
        "I",
        "C",
        "B",
        'I', iron_stack,
        'C', cobble_stack,
        'B', workbench_stack);
    GameRegistry.addRecipe(
        new ItemStack(block_oreconvtable),
        "O",
        "W",
        'O', oreconverter_stack,
        'W', wood_stack);
    GameRegistry.addRecipe(
        new ItemStack(block_oreautoconv),
        "IOI",
        "CRC",
        "ICI",
        'I', iron_stack,
        'O', oreconverter_stack,
        'R', redstone_stack,
        'C', cobble_stack);
    */
  }


  @EventHandler
  public void postInit(FMLPostInitializationEvent event)
  {
    //log.setParent(FMLLog.getLogger());
    String[] ore_names = OreDictionary.getOreNames();
    for (String name : ore_names)
    {
      if(name == null)
      {
        log.warn("null name in Ore Dictionary.");
      }
      else
      {
        OreNameRegistry.registerOreName(name);
      }
    }
    MinecraftForge.EVENT_BUS.register(this);
  }

  @SubscribeEvent
  public static void registerItems(RegistryEvent.Register<Item> event) {
    IForgeRegistry registry = event.getRegistry();
    registry.register(ITEM_ORECONV);
    registry.register((new ItemBlock(BLOCK_ORECONVTABLE)).setRegistryName(BLOCK_ORECONVTABLE.getRegistryName()));
    registry.register((new ItemBlock(BLOCK_OREAUTOCONV)).setRegistryName(BLOCK_OREAUTOCONV.getRegistryName()));
  }

  @SubscribeEvent
  public static void registerBlocks(RegistryEvent.Register<Block> event) {
    event.getRegistry().registerAll(BLOCK_ORECONVTABLE, BLOCK_OREAUTOCONV);
  }

  @SubscribeEvent
  public void remapBlocks(MissingMappings<Block> event)
  {
    for(Mapping<Block> mapping:event.getAllMappings())
    {
      String name = mapping.key.getPath();
      if(name.equals("oreconvtable"))
      {
        mapping.remap(BLOCK_ORECONVTABLE);
      } else if(name.equals("oreautoconverter"))
      {
        mapping.remap(BLOCK_OREAUTOCONV);
      } else
      {
        mapping.warn();
      }
    }
  }

  @SubscribeEvent
  public void remapItems(MissingMappings<Item> event)
  {
    for(Mapping<Item> map:event.getAllMappings())
    {
      String name = map.key.getPath();
      if (name.equals("oreconverter")) {
        map.remap(ITEM_ORECONV);
      } else if (name.equals("oreconvtable")) {
        map.remap(ItemBlock.getItemFromBlock(BLOCK_ORECONVTABLE));
      } else if (name.equals("oreautoconverter")) {
        map.remap(ItemBlock.getItemFromBlock(BLOCK_OREAUTOCONV));
      } else {
          map.warn();
      }
    }
  }

  @SubscribeEvent
  public void onOreDictionaryRegister(OreDictionary.OreRegisterEvent event)
  {
    OreNameRegistry.registerOreName(event.getName());
  }
}
