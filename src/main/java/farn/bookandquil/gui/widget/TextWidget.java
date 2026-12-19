package farn.bookandquil.gui.widget;

import net.minecraft.client.Minecraft;

public interface TextWidget {

    String getText();

    void keyPressed(char character, int keyCode);

    void mouseClicked(int mouseX, int mouseY, int button);

    void mouseReleased(int mouseX, int mouseY, int button);

    void mouseDragged(int mouseX, int mouseY);

    void render(Minecraft mc, int mouseX, int mouseY);
}
