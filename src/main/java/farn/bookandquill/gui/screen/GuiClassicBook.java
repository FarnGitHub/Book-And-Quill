package farn.bookandquill.gui.screen;

import farn.bookandquill.BookAndQuill;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.ItemStack;

public class GuiClassicBook extends GuiBook {

    public GuiClassicBook(EntityPlayer player, ItemStack book, boolean writable) {
        super(player, book, writable);
    }

    @Override
    public void addTextBox() {
        this.addTextBox(0);
    }

    @Override
    public int pageDisplayInScreen() {
        return 1;
    }

    @Override
    public int contentX(int type) {
        return this.centerX + 36;
    }

    @Override
    public int contentY(int type) {
        return this.centerY + 34;
    }

    @Override
    public int contentWidth(int type) {
        return 116;
    }

    @Override
    public int contentHeight(int type) {
        return 118;
    }

    @Override
    public void renderBookCover() {
        this.bindBookTexture();
        int contentXStart = contentX(-1);
        int contentYStart = contentY(-1);
        int contentWidth = contentWidth(-1);
        String title = this.getBookData().getString("title");
        if(title.isEmpty())
            title = BookAndQuill.translate("book.no.title");

        String author = this.getBookData().getString("author");
        if(author.isEmpty())
            author = BookAndQuill.translate("book.unknown.author");

        int titleWidth = this.fontRenderer.getStringWidth(title);
        this.fontRenderer.drawString(title, contentXStart + (contentWidth - titleWidth) / 2, contentYStart + 16, 0);
        String authorFormat = BookAndQuill.translate("book.byAuthor", author);
        int authorWidth = this.fontRenderer.getStringWidth(authorFormat);
        this.fontRenderer.drawString(authorFormat, contentXStart + (contentWidth - authorWidth) / 2, contentYStart + 26, 0);
    }

    @Override
    public void renderSigning() {
        this.bindBookTexture();
        int contentXStart = contentX(-1);
        int contentYStart = contentY(-1);
        int contentWidth = contentWidth(-1);

        String editTitle = BookAndQuill.translate("book.editTitle");
        int newTitleWidth = this.fontRenderer.getStringWidth(editTitle);
        this.fontRenderer.drawString(editTitle, contentXStart + (contentWidth - newTitleWidth) / 2, contentYStart, 0);
        int titleWidth = this.fontRenderer.getStringWidth(this.title);
        int titleStartX = contentXStart + (contentWidth - titleWidth) / 2;
        if(this.cursorFlag) {
            int titleEndX = titleStartX + titleWidth;
            this.drawRect(titleEndX - 1, contentYStart + 24, titleEndX, contentYStart + 16, 0xFF808080);
        }
        this.fontRenderer.drawString(this.title, titleStartX, contentYStart + 16, 0);
        String author = String.format(BookAndQuill.translate("book.byAuthor"), this.player.username);
        int authorWidth = this.fontRenderer.getStringWidth(author);
        this.fontRenderer.drawString(author, contentXStart + (contentWidth - authorWidth) / 2, contentYStart + 26, 0);
        String warningFinal = BookAndQuill.translate("book.finalizeWarning");
        this.fontRenderer.func_27278_a(warningFinal, contentXStart, contentYStart + 48, contentWidth, 0);
    }

    @Override
    public void renderBook() {
        this.bindBookTexture();
        String pageIndicator = String.format(BookAndQuill.translate("book.pageIndicator"), this.getCurrentPage() + 1, this.totalPages);
        int pageIndiWidth = this.fontRenderer.getStringWidth(pageIndicator);
        this.fontRenderer.drawString(pageIndicator, this.centerX - pageIndiWidth + BookAndQuill.IMAGE_WIDTH - 44, this.centerY + 18, 0);
    }

    public void bindBookTexture() {
        this.mc.renderEngine.bindTexture(this.mc.renderEngine.getTexture("/assets/bookandquill/gui/legacy_book.png"));
        this.drawTexturedModalRect(this.centerX, this.centerY + 2, 0, 0, BookAndQuill.IMAGE_WIDTH, BookAndQuill.IMAGE_HEIGHT);
    }
}