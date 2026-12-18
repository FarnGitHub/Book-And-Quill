package farn.bookandquil.gui.widget;

import farn.bookandquil.util.text.TextLine;
import farn.bookandquil.util.text.TextUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.Tessellator;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class TextBoxWidget extends DrawContext {
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private String text;
    private int maxLength;
    public boolean focused = false;
    public boolean editable = true;
    public boolean visible = true;
    private Consumer<TextBoxWidget> textChangeListener;
    private Supplier<String> textRefresher;

    private final List<TextLine> cachedLines = new ArrayList<>();
    private int selectionStartX = -1;
    private int selectionStartY = -1;
    private int selectionEndX = -1;
    private int selectionEndY = -1;
    private boolean selecting = false;
    public int cursorPos = 0;
    private boolean blinkFlag = false;

    public TextBoxWidget(int x, int y, int width, int height) {
        super();
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void keyPressed(char character, int keyCode) {
        if (this.visible && this.focused && this.editable) {
            if (hasSelection() && character == '\u0003') {
                this.copyFromSelected();
            } else if (character == '\u0016') {
                this.addText(Screen.getClipboard(), false);
            } else {
                switch(keyCode) {
                    case Keyboard.KEY_BACK:
                        this.backspace();
                        return;
                    case Keyboard.KEY_RETURN:
                        this.addText("\n", hasSelection());
                        return;
                    default:
                        if(TextUtils.charAllowed(character)) {
                            this.addText(Character.toString(character), hasSelection());
                        }
                }
            }
        }
    }

    public void mouseClicked(int mouseX, int mouseY, int button) {
        boolean mouseOver = this.visible && mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + this.height;
        this.setFocused(mouseOver);
        if(this.focused && button == 0) {
            this.selectionStartX = mouseX;
            this.selectionStartY = mouseY;
            this.selectionEndX = mouseX;
            this.selectionEndY = mouseY;
            this.selecting = true;
            this.cursorPos = getIndexAt(mouseX, mouseY);
        }
    }

    @SuppressWarnings("unused")
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (button == 0) {
            selecting = false;
        }
    }

    public void mouseDragged(int mouseX, int mouseY) {
        if(this.selecting && (Mouse.getEventDX() != 0 || Mouse.getEventDY() != 0)) {
            this.selectionEndX = mouseX;
            this.selectionEndY = mouseY;
            this.cursorPos = getIndexAt(mouseX, mouseY);
        }
    }

    public void render(int mouseX, int mouseY) {
        if(!visible) return;

        int cursorX = this.x;
        int cursorY = this.y;
        List<TextLine> lines = this.getCachedLines();
        for (int i = 0; i < lines.size(); i++) {
            TextLine line = lines.get(i);
            int lineY = this.y + i * TextUtils.heightOf(line.text());
            Minecraft.INSTANCE.textRenderer.draw(line.text(),x,lineY,0);
            if(this.focused) {
                this.mouseDragged(mouseX, mouseY);
                if (hasSelection() && getSelectionMax() >= line.start() && getSelectionMin() <= line.end()) {
                    int selectedStart = Math.max(getSelectionMin(), line.start());
                    int selectedEnd = Math.min(getSelectionMax(), line.end());
                    int startOffset = Math.max(0, Math.min(selectedStart - line.start(), line.text().length()));
                    int endOffset = Math.max(0, Math.min(selectedEnd - line.start(), line.text().length()));
                    String before = line.text().substring(0, startOffset);
                    String selected = line.text().substring(startOffset, endOffset);
                    int highlightX = this.x + TextUtils.widthOf(before);
                    int highlightWidth = TextUtils.widthOf(selected);
                    this.renderHighlight(highlightX, lineY, highlightX + highlightWidth, lineY + TextUtils.heightOf(line.text()));
                }

                int cursor = this.clampCursorPos(this.getText());
                if(cursor >= line.start() && cursor <= line.end()) {
                    int offset = cursor - line.start();
                    String beforeC = line.text().substring(0, offset);
                    cursorX = this.x + TextUtils.widthOf(beforeC);
                    cursorY = lineY;
                }
            }
        }

        if(this.blinkFlag && this.editable && this.focused)
            this.fill(cursorX - 1, cursorY + 8, cursorX, cursorY, 0xFF808080);

    }

    public void setTextChangeListener(Consumer<TextBoxWidget> listener) {
        this.textChangeListener = listener;
    }

    public void setTextRefresher(Supplier<String> textUpdater) {
        this.textRefresher = textUpdater;
    }

    public void refreshText() {
        if(this.textRefresher != null) {
            this.setTextRaw(this.textRefresher.get());
            this.cursorPos = this.text.length();
        }
    }

    public void setText(String text) {
        this.setTextRaw(text);
        if(this.textChangeListener != null) textChangeListener.accept(this);
    }

    private void setTextRaw(String text) {
        this.text = text;
        TextUtils.splitsToLines(this.text, this.width, this.getCachedLines());
    }

    private void addText(String text, boolean selection) {
        String prevContent = this.getText();
        if(selection) deleteSelection();
        this.clampCursorPos(prevContent);
        String newContent = prevContent.substring(0, cursorPos) + text + prevContent.substring(cursorPos);
        this.cursorPos += text.length();
        int contentHeight = TextUtils.splitsTotalHeight(newContent, this.width);
        if(contentHeight <= this.height && newContent.length() < this.maxLength)
            this.setText(newContent);
    }

    private void backspace() {
        if(hasSelection()) deleteSelection();
        else if(this.cursorPos > 0) {
            String prevContent = this.getText();
            this.clampCursorPos(prevContent);
            String newContent = prevContent.substring(0, cursorPos - 1) + prevContent.substring(cursorPos);
            this.cursorPos -= 1;
            int contentHeight = TextUtils.splitsTotalHeight(newContent, this.width);
            if(contentHeight <= this.height && newContent.length() < this.maxLength)
                this.setText(newContent);
        }
    }

    private void copyFromSelected() {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(this.getSelectedText()), null);
    }

    private void deleteSelection() {
        String message = this.getText();
        int lo = getSelectionMin();
        int hi = getSelectionMax();
        this.setText(message.substring(0, lo) + message.substring(hi));
        this.cursorPos = lo;
        this.unSelected();
    }

    public String getText() {
        return this.text;
    }

    public List<TextLine> getCachedLines() {
        return this.cachedLines;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
        if(!focused) this.unSelected();
    }

    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    protected boolean hasSelection() {
        return this.selectionStartX >= 0
                && this.selectionStartY >= 0
                && this.selectionEndX >= 0
                && this.selectionEndY >= 0
                && (this.selectionStartX != this.selectionEndX
                || this.selectionStartY != this.selectionEndY);
    }


    protected int getSelectionStart() {
        return this.getIndexAt(this.selectionStartX, this.selectionStartY);
    }

    protected int getSelectionEnd() {
        return this.getIndexAt(this.selectionEndX, this.selectionEndY);
    }

    protected int getSelectionMin() {
        return Math.min(this.getSelectionStart(), this.getSelectionEnd());
    }

    protected int getSelectionMax() {
        return Math.max(this.getSelectionStart(), this.getSelectionEnd());
    }

    protected String getSelectedText() {
        if (!hasSelection())
            return "";

        int start = getSelectionMin();
        int end = Math.min(getSelectionMax(), this.getText().length());

        if (start >= end)
            return "";

        return this.getText().substring(start, end);
    }

    protected void unSelected() {
        this.selecting = false;
        this.selectionStartX = -1;
        this.selectionStartY = -1;
        this.selectionEndX = -1;
        this.selectionEndY = -1;
    }

    public int getIndexAt(int mouseX, int mouseY) {
        List<TextLine> lines = this.getCachedLines();
        if (lines.isEmpty())
            return 0;

        int lineIndex = (mouseY - y) / 8;

        if (lineIndex < 0)
            return 0;

        if (lineIndex >= lines.size())
            return getText().length();

        TextLine line = lines.get(lineIndex);

        int relativeX = mouseX - x;

        if (relativeX <= 0)
            return line.start();

        for (int i = 0; i < line.text().length(); i++) {
            int previousWidth = i == 0 ? 0 : TextUtils.widthOf(line.text().substring(0, i));

            int characterWidth = TextUtils.widthOf(line.text().substring(0, i + 1));

            if (relativeX < (previousWidth + characterWidth) / 2) {
                return line.start() + i;
            }
        }

        return line.end();
    }

    public void toggleBlinkFlag() {
        this.blinkFlag = !this.blinkFlag;
    }

    private int clampCursorPos(String text) {
        return this.cursorPos = Math.min(Math.max(this.cursorPos, 0), text.length());
    }

    private void renderHighlight(int x1, int y1, int x2, int y2) {
        if (x1 < x2) {
            int ogX1 = x1;
            x1 = x2;
            x2 = ogX1;
        }

        if (y1 < y2) {
            int ogY1 = y1;
            y1 = y2;
            y2 = ogY1;
        }

        Tessellator tess = Tessellator.INSTANCE;
        GL11.glColor4f(0.0F, 0.5F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_COLOR_LOGIC_OP);
        GL11.glLogicOp(GL11.GL_OR_REVERSE);
        tess.startQuads();
        tess.vertex(x1, y2, zOffset);
        tess.vertex(x2, y2, zOffset);
        tess.vertex(x2, y1, zOffset);
        tess.vertex(x1, y1, zOffset);
        tess.draw();
        GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }
}
