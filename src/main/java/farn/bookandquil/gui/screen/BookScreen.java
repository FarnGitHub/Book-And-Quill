package farn.bookandquil.gui.screen;

import farn.bookandquil.BookAndQuill;
import farn.bookandquil.gui.widget.PageButtonWidget;
import farn.bookandquil.gui.widget.TextBoxWidget;
import farn.bookandquil.packet.BookContentC2SPacket;
import farn.bookandquil.packet.SigningBookC2SPacket;
import farn.bookandquil.util.MainUtil;
import farn.bookandquil.util.text.TextUtils;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.TranslationStorage;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.modificationstation.stationapi.api.network.packet.PacketHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

public abstract class BookScreen extends Screen implements BookScreenImpl {
    protected int centerX = 0;
    protected int doubleCenterX = 0;
    protected int centerY = 0;

    protected final PlayerEntity player;
    protected final ItemStack book;
    protected final boolean writable;

    protected boolean modified;
    protected boolean signing;
    protected String title = "";
    protected NbtList pages;
    protected int totalPages;
    private int currentPage = 0;
    private int tick;
    protected boolean cursorFlag;
    public List<TextBoxWidget> textBoxWidgets = new ArrayList<>();

    protected PageButtonWidget nextButton;
    protected PageButtonWidget previousButton;
    protected ButtonWidget doneButton;
    protected ButtonWidget signButton;
    protected ButtonWidget finalizeButton;
    protected ButtonWidget cancelButton;

    protected BookScreen(PlayerEntity player, ItemStack book, boolean writable) {
        this.player = player;
        this.book = book;
        this.writable = writable;
        this.pages = this.getBookData().getList("pages").copy();
        int needToAdd = incrementBy(
                this.pages.size(),
                this.pages.size() >= this.pageDisplayInScreen()
        );
        if(needToAdd > 0)
            for (int i = 0; i < needToAdd; ++i)
                this.pages.add(new NbtString(""));
        this.totalPages = this.pages.size();
        this.updateAllTextBox();

        if(!writable) {
            this.setCurrentPage(-1);
        }

    }

    public static BookScreen get(PlayerEntity player, ItemStack book, boolean writable) {
         return MainUtil.classicBook() ?
                new ClassicBookScreen(player, book, writable):
                new DoubleBookScreen(player, book, writable);
    }

    protected NbtCompound getBookData() {
        return this.book.getStationNbt();
    }

    protected void updateBookData(boolean signingBook) {
        if(this.writable && this.modified) {
            if(this.pages != null) {
                while(this.pages.size() > 1) {
                    if(!(
                         this.pages.get(this.pages.size() - 1)
                         instanceof NbtString stringNbt)
                    ) break;

                    if(!stringNbt.value.isEmpty())
                        break;

                    this.pages.value.remove(this.pages.size() - 1);
                }

                this.getBookData().put("pages", this.pages);
                if(signingBook) {
                    this.getBookData().putString("author", this.player.name);
                    this.getBookData().putString("title", this.title.trim());
                    this.book.itemId = BookAndQuill.WRITTEN_BOOK.id;
                    PacketHelper.send(new SigningBookC2SPacket(player.inventory.selectedSlot, book));
                } else
                    PacketHelper.send(new BookContentC2SPacket(player.inventory.selectedSlot, book));
            }

        }
    }

    protected void newPage() {
        if(this.pages != null && this.pages.size() < MainUtil.MAX_PAGE) {
            int increment = incrementBy(this.totalPages);
            for(int i = 0; i < increment; ++i)
                this.pages.add(new NbtString(""));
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
        this.currentPage += this.incrementBy(this.currentPage);
        this.updateAllTextBox();
    }

    protected void pageBack() {
        this.currentPage -= this.incrementBy(this.currentPage);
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
                    this.minecraft.setScreen(null);
                }

                return;
            default:
                if(this.title.length() < MainUtil.MAX_TITLE_LENGTH && TextUtils.charAllowed(character)) {
                    this.title = this.title + character;
                    this.updateButton();
                    this.modified = true;
                }
        }
    }

    protected void addTextBox(int type) {
        TextBoxWidget widget = new TextBoxWidget(
                this.contentMinX(type),
                this.contentMinY(type),
                this.contentWidth(type),
                this.contentHeight(type)
        );
        widget.setMaxLength(MainUtil.MAX_CHAR_PER_PAGE);
        widget.setTextRefresher(() -> this.getContent(type));
        widget.refreshText();
        widget.setTextChangeListener(textBox -> this.setContent(type, textBox.getText()));
        this.textBoxWidgets.add(widget);
    }

    protected String getContent(int type) {
        int page = this.getCurrentPage() + type;
        if(page >= 0 && page < this.pages.size())
            return ((NbtString)this.pages.get(page)).value;

        return "";
    }

    protected void setContent(int type, String content) {
        int currentPage = this.getCurrentPage() + type;
        if(currentPage >= 0 && currentPage < this.pages.size()) {
            ((NbtString)this.pages.get(currentPage)).value = content;
            this.modified = true;
        }
    }

    protected int incrementBy(int integer) {
        return incrementBy(integer, false);
    }

    protected int incrementBy(int integer, boolean accept0) {
        int displayed = this.pageDisplayInScreen();
        int calculated = ((displayed - integer % displayed) % displayed);
        return calculated == 0 && !accept0 ? displayed : calculated;
    }

    protected int getTotalDisplay() {
         return this.totalPages + incrementBy(this.totalPages, true);
    }

    private void updateAllTextBox() {
        for(TextBoxWidget textBoxWidget : textBoxWidgets) {
            textBoxWidget.refreshText();
        }
    }

    private void setTextboxEditable(boolean editable) {
        for(TextBoxWidget textBoxWidget : this.textBoxWidgets) {
            if(!editable) textBoxWidget.setFocused(false);
            textBoxWidget.editable = editable;
        }
    }

    private void setTextboxVisible(boolean visible) {
        for(TextBoxWidget textBoxWidget : this.textBoxWidgets) {
            textBoxWidget.visible = visible;
        }
    }

    @Override
    public void updateButton() {
        this.nextButton.visible = !this.signing && (this.getCurrentPage() < this.totalPages - 1 || this.writable);
        this.previousButton.visible =  !this.signing && (this.getCurrentPage() > 0 || this.getCurrentPage() > -1 && !writable);
        this.doneButton.visible = !this.writable || !this.signing;
        this.setTextboxEditable(!this.signing && this.writable);
        this.setTextboxVisible(!this.signing && this.getCurrentPage() > -1);
        if(this.writable) {
            this.signButton.visible = !this.signing;
            this.cancelButton.visible = this.signing;
            this.finalizeButton.visible = this.signing;
            this.finalizeButton.active = !this.title.trim().isEmpty();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void init() {
        this.buttons.clear();
        Keyboard.enableRepeatEvents(true);
        this.centerX = (this.width - MainUtil.IMAGE_WIDTH) / 2;
        this.doubleCenterX = (this.width - MainUtil.DOUBLE_IMAGE_WIDTH) / 2;
        this.centerY = (this.height - MainUtil.IMAGE_HEIGHT) / 2 - 10;
        int buttonY = this.centerY + MainUtil.IMAGE_HEIGHT - 4;
        int pageButtonY = this.centerY + 156;
        if(this.writable) {
            this.buttons.add(this.signButton = new ButtonWidget(3, this.width / 2 - 100, buttonY, 98, 20, MainUtil.translate("book.signButton")));
            this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 + 2, buttonY, 98, 20, TranslationStorage.getInstance().get("gui.done")));
            this.buttons.add(this.finalizeButton = new ButtonWidget(5, this.width / 2 - 100, buttonY, 98, 20, MainUtil.translate("book.finalizeButton")));
            this.buttons.add(this.cancelButton = new ButtonWidget(4, this.width / 2 + 2, buttonY, 98, 20, TranslationStorage.getInstance().get("gui.cancel")));
        } else
            this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 - 100, buttonY, 200, 20, TranslationStorage.getInstance().get("gui.done")));

        this.buttons.add(this.nextButton = new PageButtonWidget(1, this.centerX + 120, pageButtonY, true));
        this.buttons.add(this.previousButton = new PageButtonWidget(2, this.centerX + 38, pageButtonY, false));
        this.textBoxWidgets.clear();
        this.addTextBox();
        this.updateButton();
    }

    @Override
    public void render(int mouseX, int mouseY, float tick) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if(this.getCurrentPage() <= -1 && !writable && !this.signing)
            renderBookCover();
        else if(this.signing)
            renderSigning();
        else
            renderBook();

        for(TextBoxWidget textBoxWidget : this.textBoxWidgets)
            textBoxWidget.render(mouseX, mouseY);

        super.render(mouseX, mouseY, tick);
    }

    @Override
    public void tick() {
        super.tick();
        if(++this.tick % 5 == 0) {
            for(TextBoxWidget textBoxWidget : this.textBoxWidgets)
                textBoxWidget.toggleBlinkFlag();
            this.cursorFlag = !this.cursorFlag;
        }
    }

    @Override
    public boolean shouldPause() {
        return MainUtil.shouldPause();
    }

    @Override
    protected void keyPressed(char character, int keyCode) {
        super.keyPressed(character, keyCode);
        if(this.writable && this.signing)
            this.typeInSigning(character, keyCode);
        for(TextBoxWidget textBoxWidget : this.textBoxWidgets)
            textBoxWidget.keyPressed(character, keyCode);
    }

    @Override
    protected void buttonClicked(ButtonWidget button) {
        if(button.visible && button.active) {
            if(button.id == 0) {
                this.minecraft.setScreen(null);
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
                this.minecraft.setScreen(null);
            } else if(button.id == 5 && this.signing) {
                this.updateBookData(true);
                this.minecraft.setScreen(null);
            } else if(button.id == 4 && this.signing) {
                this.signing = false;
            }

            this.updateButton();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        for(TextBoxWidget textBoxWidget : this.textBoxWidgets) {
            textBoxWidget.mouseClicked(mouseX, mouseY, button);
        }

        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int button) {
        for(TextBoxWidget textBoxWidget : this.textBoxWidgets) {
            textBoxWidget.mouseReleased(mouseX, mouseY, button);
        }

        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }
}