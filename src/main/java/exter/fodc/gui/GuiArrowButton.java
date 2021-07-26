package exter.fodc.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nonnull;

public class GuiArrowButton extends GuiButton {
   private static final ResourceLocation TEXTURE = new ResourceLocation("fodc", "textures/gui/buttons.png");
   private int textureX;
   private int textureY;

   public GuiArrowButton(int id, int x, int y, int textureX, int textureY) {
      super(id, x, y, 18, 10, "");
      this.textureX = textureX;
      this.textureY = textureY;
   }

   public void drawButton(@Nonnull Minecraft mc, int mouseX, int mouseY, float partialTicks) {
      if (this.visible) {
         mc.getTextureManager().bindTexture(TEXTURE);
         RenderHelper.disableStandardItemLighting();
         if (this.x <= mouseX && mouseX <= this.x + this.width && this.y <= mouseY && mouseY <= this.y + this.height) {
            this.drawTexturedModalRect(this.x, this.y, this.textureX + this.width, this.textureY, this.width, this.height);
         } else {
            this.drawTexturedModalRect(this.x, this.y, this.textureX, this.textureY, this.width, this.height);
         }
      }

   }
}
