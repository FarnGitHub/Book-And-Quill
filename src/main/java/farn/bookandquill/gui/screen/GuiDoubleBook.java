package farn.bookandquill.gui.screen;

import farn.bookandquill.BookAndQuill;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Tessellator;

public class GuiDoubleBook extends GuiBook {

    public GuiDoubleBook(EntityPlayer player, ItemStack book, boolean writable) {
        super(player, book, writable);
    }

    @Override
    public void addTextBox() {
        this.addTextBox(0);
        this.addTextBox(1);
    }

    @Override
    public int pageDisplayInScreen() {
        return 2;
    }

    @Override
    public int contentX(int type) {
        switch (type) {
            case 0 : return this.doubleCenterX + 42;
            case 1 : return this.doubleCenterX + BookAndQuill.DOUBLE_IMAGE_WIDTH - 156;
        }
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
    public void updateButton() {
        super.updateButton();
        boolean isTitlePage = this.signing || this.getCurrentPage() < 0;
        this.nextButton.setAltTexture(isTitlePage);
        this.previousButton.setAltTexture(isTitlePage);
        this.nextButton.xPosition = isTitlePage ? this.centerX + 120 : this.doubleCenterX + 272;
        this.previousButton.xPosition = isTitlePage ? this.centerX + 38 : this.doubleCenterX + 48;
    }

    @Override
    public void renderBookCover() {
        this.bindBookCoverTexture();
        int contentXStart = contentX(-1);
        int contentYStart = contentY(-1);
        int contentWidth = contentWidth(-1);
        String title = this.getBookData().getString("title");
        if(title.isEmpty()) {
            title = BookAndQuill.translate("book.no.title");
        }
        String author = this.getBookData().getString("author");
        if(author.isEmpty()) {
            author = BookAndQuill.translate("book.unknown.author");
        }

        int titleWidth = this.fontRenderer.getStringWidth(title);
        this.fontRenderer.drawString(title, contentXStart + (contentWidth - titleWidth) / 2, contentYStart + 16, -1);
        String authorFormat = BookAndQuill.translate("book.byAuthor", author);
        int authorWidth = this.fontRenderer.getStringWidth(authorFormat);
        this.fontRenderer.drawString(authorFormat, contentXStart + (contentWidth - authorWidth) / 2, contentYStart + 26, -1);
    }

    @Override
    public void renderSigning() {
        this.bindBookCoverTexture();
        int contentXStart = contentX(-1);
        int contentYStart = contentY(-1);
        int contentWidth = contentWidth(-1);

        String editTitle = BookAndQuill.translate("book.editTitle");
        int newTitleWidth = this.fontRenderer.getStringWidth(editTitle);
        this.fontRenderer.drawString(editTitle, contentXStart + (contentWidth - newTitleWidth) / 2, contentYStart, -1);
        int titleWidth = this.fontRenderer.getStringWidth(this.title);
        int titleStartX = contentXStart + (contentWidth - titleWidth) / 2;
        if(this.cursorFlag) {
            int titleEndX = titleStartX + titleWidth;
            this.drawRect(titleEndX - 1, contentYStart + 24, titleEndX, contentYStart + 16, 0xFF808080);
        }
        this.fontRenderer.drawString(this.title, titleStartX, contentYStart + 16, -1);
        String author = String.format(BookAndQuill.translate("book.byAuthor"), this.player.username);
        int authorWidth = this.fontRenderer.getStringWidth(author);
        this.fontRenderer.drawString(author, contentXStart + (contentWidth - authorWidth) / 2, contentYStart + 26, -1);
        String warningFinal = BookAndQuill.translate("book.finalizeWarning");
        this.fontRenderer.func_27278_a(warningFinal, contentXStart, contentYStart + 48, contentWidth, -1);
    }

    @Override
    public void renderBook() {
        this.bindBookTexture();
        int total = getTotalDisplay();
        String pageIndicator1 = BookAndQuill.translate("book.pageIndicator", this.getCurrentPage() + 1, total);
        String pageIndicator2 = BookAndQuill.translate("book.pageIndicator", this.getCurrentPage() + 2, total);
        int indicatorWidth = this.fontRenderer.getStringWidth(pageIndicator2);
        this.fontRenderer.drawString(pageIndicator1, this.doubleCenterX + 44, this.centerY + 18, 0);
        this.fontRenderer.drawString(pageIndicator2, this.doubleCenterX - indicatorWidth + BookAndQuill.DOUBLE_IMAGE_WIDTH - 44, this.centerY + 18, 0);
    }

    public void bindBookCoverTexture() {
        this.mc.renderEngine.bindTexture(this.mc.renderEngine.getTexture("/assets/bookandquill/gui/title_book.png"));
        this.drawTexturedModalRect(this.centerX, this.centerY + 2, 0, 0, BookAndQuill.IMAGE_WIDTH, BookAndQuill.IMAGE_HEIGHT);
    }

    public void bindBookTexture() {
        final int x = this.doubleCenterX;
        final int y = this.centerY + 2;
        final int u = 0;
        final int v = 0;
        float xNormal = 1F / BookAndQuill.DOUBLE_IMAGE_WIDTH;
        float yNormal = 1F / BookAndQuill.IMAGE_HEIGHT;

        this.mc.renderEngine.bindTexture(this.mc.renderEngine.getTexture("/assets/bookandquill/gui/double_book.png"));
        Tessellator tess = Tessellator.instance;
        tess.startDrawingQuads();
        tess.addVertexWithUV(x, y + BookAndQuill.IMAGE_HEIGHT, this.zLevel, u * xNormal, v + BookAndQuill.IMAGE_HEIGHT * yNormal);
        tess.addVertexWithUV(x + BookAndQuill.DOUBLE_IMAGE_WIDTH, y + BookAndQuill.IMAGE_HEIGHT, this.zLevel, u + BookAndQuill.DOUBLE_IMAGE_WIDTH * xNormal, v + BookAndQuill.IMAGE_HEIGHT * yNormal);
        tess.addVertexWithUV(x + BookAndQuill.DOUBLE_IMAGE_WIDTH, y, this.zLevel, u + BookAndQuill.DOUBLE_IMAGE_WIDTH * xNormal, v * yNormal);
        tess.addVertexWithUV(x, y, this.zLevel, u * xNormal, v * yNormal);
        tess.draw();
    }
}