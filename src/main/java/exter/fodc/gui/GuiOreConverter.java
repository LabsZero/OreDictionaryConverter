package exter.fodc.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.fml.relauncher.Side;

import org.lwjgl.opengl.GL11;

import exter.fodc.container.ContainerOreConverter;

import java.io.IOException;

@SideOnly(Side.CLIENT)
public class GuiOreConverter extends GuiContainer
{
  private static final ResourceLocation GUI_TEXTURE = new ResourceLocation("fodc:textures/gui/oc_gui.png");

  public GuiOreConverter(Container cont)
  {
    super(cont);
  }

  public GuiOreConverter(InventoryPlayer player, World world)
  {
    super(new ContainerOreConverter(player, world));
    ySize = 180;
  }

  public GuiOreConverter(InventoryPlayer player, World world, int x, int y, int z)
  {
    super(new ContainerOreConverter(player, world, new BlockPos(x, y, z)));
    ySize = 180;
  }

  public void initGui() {
    buttonList.clear();
    super.initGui();
    buttonList.add(new GuiArrowButton(0, guiLeft + 90, guiTop + 87, 0, 0));
    buttonList.add(new GuiArrowButton(1, guiLeft + 150, guiTop + 87, 0, 10));
    updateButtonsState();
  }

  /**
   * Draw the foreground layer for the GuiContainer (everything in front of the
   * items)
   */
  protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
  {
    updateButtonsState();
    fontRenderer.drawString("Ore Converter", 23, 6, 4210752);
    fontRenderer.drawString("Inventory", 8, ySize - 96 + 2, 4210752);

    int window_x = (this.width - this.xSize) / 2;
    int window_y = (this.height - this.ySize) / 2;

    for(int i1 = 0; i1 < this.inventorySlots.inventorySlots.size(); ++i1) {
      Slot slot = this.inventorySlots.inventorySlots.get(i1);
      if (isMouseOverSlot(slot, mouseX, mouseY) && slot.isEnabled() && !slot.getStack().isEmpty()) {
        this.renderToolTip(slot.getStack(), mouseX - window_x, mouseY - window_y);
      }
    }
  }

  private boolean isMouseOverSlot(Slot slotIn, int mouseX, int mouseY) {
    return isPointInRegion(slotIn.xPos, slotIn.yPos, 16, 16, mouseX, mouseY);
  }

  /**
   * Draw the background layer for the GuiContainer (everything behind the
   * items)
   */
  protected void drawGuiContainerBackgroundLayer(float par1, int par2, int par3)
  {
    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

    mc.getTextureManager().bindTexture(GUI_TEXTURE);
    int center_x = (width - xSize) / 2;
    int center_y = (height - ySize) / 2;
    drawTexturedModalRect(center_x, center_y, 0, 0, xSize, ySize);
  }

  protected void actionPerformed(GuiButton button) {
    if (button.id == 0) {
      ((ContainerOreConverter) inventorySlots).setPage(((ContainerOreConverter) inventorySlots).getPage() - 1, true);
    }

    if (button.id == 1) {
      ((ContainerOreConverter) inventorySlots).setPage(((ContainerOreConverter) inventorySlots).getPage() + 1, true);
    }

  }

  private void updateButtonsState() {
    buttonList.get(0).visible = ((ContainerOreConverter) inventorySlots).getPage() > 0;
    buttonList.get(1).visible = ((ContainerOreConverter) inventorySlots).getPage() < ((ContainerOreConverter) inventorySlots).getResults().size() / 16;
  }
}
