package farn.bookandquill.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.src.GuiButton;
import org.lwjgl.opengl.GL11;

public class GuiButtonPage extends GuiButton {
	private final boolean nextButton;
	private boolean altTexture;

	public GuiButtonPage(int id, int x, int y, boolean next) {
		super(id, x, y, 23, 13, "");
		this.nextButton = next;
	}

	@Override
	public void drawButton(Minecraft mc, int mouseX, int mouseY) {
		if(this.enabled2) {
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			mc.renderEngine.bindTexture(mc.renderEngine.getTexture("/assets/bookandquill/gui/title_book.png"));
			int u = 0;
			int v = 192;
			if(mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height) {
				u += 23;
			} else if(this.altTexture) {
				u += 46;
			}

			if(!this.nextButton) {
				v += 13;
			}

			this.drawTexturedModalRect(this.xPosition, this.yPosition, u, v, 23, 13);
		}
	}

	@Override
	public boolean mousePressed(Minecraft minecraft, int mouseX, int mouseY) {
		return this.enabled2 && super.mousePressed(minecraft, mouseX, mouseY);
	}

	public void setAltTexture(boolean altTexture) {
		this.altTexture = altTexture;
	}
}
