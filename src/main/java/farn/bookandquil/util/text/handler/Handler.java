package farn.bookandquil.util.text.handler;

public interface Handler {

    int widthOf(String text);

    int heightOf(String text);

    boolean charAllowed(char c);

}
