package farn.bookandquil.gui.screen;

public interface BookScreenImpl {

    int pageDisplayInScreen();

    void renderBookCover();

    void renderSigning();

    void renderBook();

    int contentMinX(int type);

    int contentMinY(int type);

    int contentWidth(int type);

    int contentHeight(int type);

    void addTextBox();

    void updateButton();
}
