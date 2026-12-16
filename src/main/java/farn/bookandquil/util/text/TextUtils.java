package farn.bookandquil.util.text;
import farn.bookandquil.util.text.handler.Handler;
import farn.bookandquil.util.text.handler.TranslatedLegacyHandler;
import farn.bookandquil.util.text.handler.VanillaHandler;
import net.fabricmc.loader.api.FabricLoader;

import java.util.List;

public final class TextUtils {

    private static final Handler handler =
            FabricLoader.getInstance().isModLoaded("translated-legacy") ?
                    new TranslatedLegacyHandler() : new VanillaHandler();

    private TextUtils() {
    }

    public static void splitsToLines(String text, int width, List<TextLine> lines) {
        lines.clear();
        splits(text,width,(t,start,end) ->
            addLine(lines, text, start, end)
        );
    }

    public static int splitsTotalHeight(String text, int width) {
        int total = splits(text,width,(t,start,end) ->
            t+heightOf(text.substring(start, end))
        );
        return Math.max(total, 8);
    }

    public static int splits(String text, int width, LineInsert insert) {
        if(text.isEmpty()) return 0;
        if(width < 1) width = 1;

        int result = 0;
        int length = text.length();
        int lStart = 0;
        int lEnd = -1;

        while(lEnd < length) {
            if(lEnd >= 0) {
                char c = text.charAt(lEnd);
                lStart = (c == '\n' || c == ' ') ? lEnd + 1 : lEnd;
            }

            int lineWidth = 0;
            int index = lStart;
            int breakAt = -1;
            boolean overflow = false;

            indexer: while (index < length) {
                char c = text.charAt(index);
                switch (c) {
                    case '\n':
                        break indexer;
                    case '§':
                        index = Math.min(index + 2, length);
                        continue;
                    case ' ':
                        if(lineWidth > 0) breakAt = index;
                    default:
                        int charWidth = widthOf(String.valueOf(c));
                        if (lineWidth > 0 && lineWidth + charWidth > width) {
                            overflow = true;
                            break indexer;
                        }
                        lineWidth += charWidth;
                        index++;
                }
            }

            lEnd = overflow && breakAt != -1 ? breakAt : index;
            result = insert.apply(result, lStart, lEnd);
        }
        return result;
    }

    public static int widthOf(String text) {
        return handler.widthOf(text);
    }

    public static int heightOf(String text) {
        return handler.heightOf(text);
    }

    public static boolean charAllowed(char c) {
        return handler.charAllowed(c);
    }

    private static int addLine(List<TextLine> lines, String text, int start, int end) {
        lines.add(new TextLine(text.substring(start, end), start, end));
        return 0;
    }

    public interface LineInsert {
        int apply(int value, int start, int end);
    }
}
