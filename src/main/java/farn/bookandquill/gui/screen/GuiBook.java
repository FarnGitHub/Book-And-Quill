package farn.bookandquill.gui.screen;

import farn.bookandquill.BookAndQuill;
import farn.bookandquill.util.TextUtils;
import net.minecraft.src.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import farn.bookandquill.gui.widget.GuiTextBox;
import farn.bookandquill.gui.widget.GuiButtonPage;

import java.util.ArrayList;
import java.util.List;

public abstract class GuiBook extends GuiScreen {
    protected final EntityPlayer player;
    protected final ItemStack book;
    protected final boolean writable;

    protected boolean modified;
    protected boolean signing;
    protected String title = "";
    protected NBTTagList pages;
    protected int totalPages;
    private int currentPage = 0;
    private int tick;
    protected boolean cursorFlag;

    protected int centerX = 0;
    protected int doubleCenterX = 0;
    protected int centerY = 0;

    public List<GuiTextBox> textBoxs = new ArrayList<>();
    protected GuiButtonPage nextButton;
    protected GuiButtonPage previousButton;
    protected GuiButton doneButton;
    protected GuiButton signButton;
    protected GuiButton finalizeButton;
    protected GuiButton cancelButton;

    protected GuiBook(EntityPlayer player, ItemStack book, boolean writable) {
        this.player = player;
        this.book = book;
        this.writable = writable;
        this.pages = BookAndQuill.copyNbtStringList(this.getBookData().getTagList("pages"));
        int needToAdd = neededIncrement(
                this.pages.tagCount(),
                this.pages.tagCount() >= this.pageDisplayInScreen()
        );
        if(needToAdd > 0)
            for (int i = 0; i < needToAdd; ++i)
                this.pages.setTag(new NBTTagString(""));
        this.totalPages = this.pages.tagCount();

        if(!writable) this.setCurrentPage(-1);
    }

    public abstract int pageDisplayInScreen();
    public abstract void renderBookCover();
    public abstract void renderSigning();
    public abstract void renderBook();
    public abstract int contentX(int type);
    public abstract int contentY(int type);
    public abstract int contentWidth(int type);
    public abstract int contentHeight(int type);
    public abstract void addTextBox();

    public static GuiBook get(EntityPlayer player, ItemStack book, boolean writable) {
         return BookAndQuill.isClassicScreen() ?
                new GuiClassicBook(player, book, writable):
                new GuiDoubleBook(player, book, writable);
    }

    protected NBTTagCompound getBookData() {
        return this.book.getItemData();
    }

    protected void updateBookData(boolean signingBook) {
        if(this.writable && this.modified) {
            if(this.pages != null) {
                while(this.pages.tagCount() > 1) {
                    NBTBase tag = this.pages.tagAt(this.pages.tagCount() - 1);
                    if(!(tag instanceof NBTTagString)) break;

                    if(!((NBTTagString)tag).stringValue.isEmpty())
                        break;

                    BookAndQuill.remove(this.pages, this.pages.tagCount() - 1);
                }

                this.getBookData().setTag("pages", this.pages);
                if(signingBook) {
                    this.getBookData().setString("author", this.player.username);
                    this.getBookData().setString("title", this.title.trim());
                    this.book.itemID = BookAndQuill.writtenBook.shiftedIndex;
                }
            }

        }
    }

    protected void newPage() {
        if(this.pages != null && this.pages.tagCount() < BookAndQuill.MAX_PAGE) {
            int increment = neededIncrement(this.totalPages);
            for(int i = 0; i < increment; ++i)
                this.pages.setTag(new NBTTagString(""));
            this.totalPages += increment;
            this.modified = true;
        }
    }

    protected int getCurrentPage() {
        return this.currentPage;
    }

    @SuppressWarnings("SameParameterValue")
    protected void setCurrentPage(int page) {
        this.currentPage = page;
        this.updateAllTextBox();
    }

    protected void pageForward() {
        this.currentPage += this.neededIncrement(this.currentPage);
        this.updateAllTextBox();
    }

    protected void pageBack() {
        this.currentPage -= this.neededIncrement(this.currentPage);
        this.updateAllTextBox();
    }

    protected void typeInSigning(char character, int keyCode) {
        switch(keyCode) {
            case Keyboard.KEY_BACK:
                if(!this.title.isEmpty()) {
                    this.title = this.title.substring(0, this.title.length() - 1);
                    this.updateButton();
                }

                return;
            case Keyboard.KEY_RETURN:
                if(!this.title.isEmpty()) {
                    this.updateBookData(true);
                    this.mc.displayGuiScreen(null);
                }

                return;
            default:
                if(this.title.length() < BookAndQuill.MAX_TITLE_LENGTH && TextUtils.charAllowed(character)) {
                    this.title = this.title + character;
                    this.updateButton();
                    this.modified = true;
                }
        }
    }

    protected void addTextBox(int type) {
        GuiTextBox widget = new GuiTextBox(
                this.contentX(type),
                this.contentY(type),
                this.contentWidth(type),
                this.contentHeight(type)
        );
        widget.setMaxLength(BookAndQuill.MAX_CHAR_PER_PAGE);
        widget.setTextRefresher(() -> this.getContent(type));
        widget.refreshText();
        widget.setTextChangeListener(textBox -> this.setContent(type, textBox.getText()));
        this.textBoxs.add(widget);
    }

    protected String getContent(int type) {
        int page = this.getCurrentPage() + type;
        if(page >= 0 && page < this.pages.tagCount())
            return ((NBTTagString)this.pages.tagAt(page)).stringValue;

        return "";
    }

    protected void setContent(int type, String content) {
        int currentPage = this.getCurrentPage() + type;
        if(currentPage >= 0 && currentPage < this.pages.tagCount()) {
            ((NBTTagString)this.pages.tagAt(currentPage)).stringValue = content;
            this.modified = true;
        }
    }

    protected int neededIncrement(int integer) {
        return neededIncrement(integer, false);
    }

    protected int neededIncrement(int integer, boolean accept0) {
        int displayed = this.pageDisplayInScreen();
        int calculated = ((displayed - integer % displayed) % displayed);
        return calculated == 0 && !accept0 ? displayed : calculated;
    }

    protected int getTotalDisplay() {
         return this.totalPages + this.neededIncrement(this.totalPages, true);
    }

    private void updateAllTextBox() {
        for(GuiTextBox textBoxWidget : textBoxs) {
            textBoxWidget.refreshText();
        }
    }

    private void setTextboxEditable(boolean editable) {
        for(GuiTextBox textBoxWidget : this.textBoxs) {
            if(!editable) textBoxWidget.setFocused(false);
            textBoxWidget.editable = editable;
        }
    }

    private void setTextboxVisible(boolean visible) {
        for(GuiTextBox textBoxWidget : this.textBoxs) {
            textBoxWidget.visible = visible;
        }
    }

    public void updateButton() {
        this.nextButton.enabled2 = !this.signing && (this.getCurrentPage() < this.totalPages - 1 || this.writable);
        this.previousButton.enabled2 =  !this.signing && (this.getCurrentPage() > 0 || this.getCurrentPage() > -1 && !writable);
        this.doneButton.enabled2 = !this.writable || !this.signing;
        this.setTextboxEditable(!this.signing && this.writable);
        this.setTextboxVisible(!this.signing && this.getCurrentPage() > -1);
        if(this.writable) {
            this.signButton.enabled2 = !this.signing;
            this.cancelButton.enabled2 = this.signing;
            this.finalizeButton.enabled2 = this.signing;
            this.finalizeButton.enabled = !this.title.trim().isEmpty();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        this.controlList.clear();
        Keyboard.enableRepeatEvents(true);
        this.centerX = (this.width - BookAndQuill.IMAGE_WIDTH) / 2;
        this.doubleCenterX = (this.width - BookAndQuill.DOUBLE_IMAGE_WIDTH) / 2;
        this.centerY = (this.height - BookAndQuill.IMAGE_HEIGHT) / 2 - 10;
        int buttonY = this.centerY + BookAndQuill.IMAGE_HEIGHT - 4;
        int pageButtonY = this.centerY + 156;
        StringTranslate lang = StringTranslate.getInstance();
        if(this.writable) {
            this.controlList.add(this.signButton = new GuiButton(3, this.width / 2 - 100, buttonY, 98, 20, BookAndQuill.translate("book.signButton")));
            this.controlList.add(this.doneButton = new GuiButton(0, this.width / 2 + 2, buttonY, 98, 20, lang.translateKey("gui.done")));
            this.controlList.add(this.finalizeButton = new GuiButton(5, this.width / 2 - 100, buttonY, 98, 20, BookAndQuill.translate("book.finalizeButton")));
            this.controlList.add(this.cancelButton = new GuiButton(4, this.width / 2 + 2, buttonY, 98, 20, lang.translateKey("gui.cancel")));
        } else
            this.controlList.add(this.doneButton = new GuiButton(0, this.width / 2 - 100, buttonY, 200, 20, lang.translateKey("gui.done")));

        this.controlList.add(this.nextButton = new GuiButtonPage(1, this.centerX + 120, pageButtonY, true));
        this.controlList.add(this.previousButton = new GuiButtonPage(2, this.centerX + 38, pageButtonY, false));
        this.textBoxs.clear();
        this.addTextBox();
        this.updateButton();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float tick) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if(this.getCurrentPage() <= -1 && !writable && !this.signing)
            renderBookCover();
        else if(this.signing)
            renderSigning();
        else
            renderBook();

        for(GuiTextBox textBoxWidget : this.textBoxs)
            textBoxWidget.render(this.mc, mouseX, mouseY);

        super.drawScreen(mouseX, mouseY, tick);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if(++this.tick % 5 == 0) {
            for(GuiTextBox textBoxWidget : this.textBoxs)
                textBoxWidget.toggleBlinkFlag();
            this.cursorFlag = !this.cursorFlag;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return BookAndQuill.pauseGame();
    }

    @Override
    public void keyTyped(char character, int keyCode) {
        super.keyTyped(character, keyCode);
        if(this.writable && this.signing)
            this.typeInSigning(character, keyCode);
        for(GuiTextBox textBoxWidget : this.textBoxs)
            textBoxWidget.keyPressed(character, keyCode);
    }

    @Override
    public void actionPerformed(GuiButton button) {
        if(button.enabled2 && button.enabled) {
            if(button.id == 0) {
                this.mc.displayGuiScreen(null);
                this.updateBookData(false);
            } else if(button.id == 3 && this.writable) {
                this.signing = true;
            } else if(button.id == 1) {
                int nextPage = this.getCurrentPage() + pageDisplayInScreen();

                if(this.writable && nextPage >= this.totalPages)
                    this.newPage();

                if (nextPage < this.totalPages)
                    this.pageForward();
            } else if(button.id == 2) {
                if (this.getCurrentPage() > -1) {
                    this.pageBack();
                    if (this.getCurrentPage() < -1) {
                        this.setCurrentPage(-1);
                    }
                }
            } else if(button.id == 6) {
                this.mc.displayGuiScreen(null);
            } else if(button.id == 5 && this.signing) {
                this.updateBookData(true);
                this.mc.displayGuiScreen(null);
            } else if(button.id == 4 && this.signing) {
                this.signing = false;
            }

            this.updateButton();
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        for(GuiTextBox textBoxWidget : this.textBoxs) {
            textBoxWidget.mouseClicked(mouseX, mouseY, button);
        }

        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        for(GuiTextBox textBoxWidget : this.textBoxs) {
            textBoxWidget.mouseReleased(mouseX, mouseY, button);
        }

        super.mouseMovedOrUp(mouseX, mouseY, button);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }
}