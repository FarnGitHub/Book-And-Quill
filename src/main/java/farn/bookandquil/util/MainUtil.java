package farn.bookandquil.util;

import farn.bookandquil.BookAndQuill;
import farn.bookandquil.config.ConfigListener;
import farn.bookandquil.item.WrittenBookItem;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.resource.language.TranslationStorage;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public class MainUtil {
    public static final int IMAGE_WIDTH = 192;
    public static final int IMAGE_HEIGHT = 192;
    public static final int DOUBLE_IMAGE_WIDTH = 344;
    public static final int MAX_CONTENT_BOUND = 118;
    public static final int MAX_CHAR_PER_PAGE = 256;
    public static final int MAX_PAGE = 100;
    public static final int MAX_TITLE_LENGTH = 16;

    private static final boolean hasGcapi = FabricLoader.getInstance().isModLoaded("gcapi3");

    public static String translate(String string) {
        return TranslationStorage.getInstance().get("bookandquill." + string);
    }

    public static String translate(String string, Object... var1) {
        return TranslationStorage.getInstance().get("bookandquill." + string, var1);
    }

    public static boolean validBookAndQuill(ItemStack stack, NbtList list) {
        return stack != null && stack.itemId == BookAndQuill.BOOK_AND_QUILL.id
                && MainUtil.validContent(list);
    }

    @SuppressWarnings("unchecked")
    public static boolean validContent(NbtList listNbt) {
        if(listNbt == null || listNbt.size() > MAX_PAGE) return false;
        List<NbtElement> list = listNbt.value;

        for(NbtElement content : list)
            if(!(content instanceof NbtString str && str.value.length() <= MAX_CHAR_PER_PAGE))
                return false;

        return true;
    }

    public static boolean isCopiedBook(ItemStack stack) {
        return isWrittenBook(stack) && stack.getStationNbt().getBoolean("copy");
    }

    public static boolean isWrittenBook(ItemStack stack) {
        return stack != null && stack.getItem() instanceof WrittenBookItem;
    }

    public static boolean shouldPause() {
        return !hasGcapi || ConfigListener.get.pauseGame;
    }

    public static boolean classicBook() {
        return hasGcapi && ConfigListener.get.classicBook;
    }

    public static int writeNbtList(OutputStream out, NbtList list) {
        DataOutputStream outputStream = new DataOutputStream(out);
        list.write(outputStream);
        try {
            outputStream.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return outputStream.size();
    }

    public static int clamp(int value, int min, int max) {
        return Math.min(Math.max(value, min), max);
    }
}
