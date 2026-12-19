package farn.bookandquill;

import farn.bookandquill.mod.forge.BookAndQuillCraftingHandler;
import farn.bookandquill.mod.forge.ClonedBookRecipe;
import farn.bookandquill.item.ItemWritableBook;
import farn.bookandquill.item.ItemWrittenBook;
import farn.bookandquill.mod.guiapi.Config;
import net.minecraft.src.*;

import java.io.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class BookAndQuill {
    public static Item writableBook;
    public static Item writtenBook;

    public static final int IMAGE_WIDTH = 192;
    public static final int IMAGE_HEIGHT = 192;
    public static final int DOUBLE_IMAGE_WIDTH = 344;
    public static final int MAX_CHAR_PER_PAGE = 256;
    public static final int MAX_PAGE = 100;
    public static final int MAX_TITLE_LENGTH = 16;

    public static final String VERSION = "1.1";
    public static final String NAME = "Book And Quill";
    public static final String DESCRIPTION = "Add Book And Quill to b1.7.3";
    public static final String ICON_PATH = "/assets/bookandquill/icon.png";
    public static boolean hasGuiApi = false;


    private BookAndQuill() {
        throw new AssertionError();
    }

    public static void init() {
        if(!hasClass("mod_ItemNBT")) {
            System.out.println("BookAndQuill: ItemNBT Mod not found, this mod require it");
        }

        addLocalization();

        writableBook = new ItemWritableBook(mod_BookAndQuill.bookAndQuilID).setItemName("bookandquill.writablebook");
        writableBook.setIconIndex(ModLoader.addOverride("/gui/items.png", "/assets/bookandquill/textures/item/writingBook.png"));

        //Written Book Item
        writtenBook = new ItemWrittenBook(mod_BookAndQuill.writtenBookID).setItemName("bookandquill.writtenbook");
        writtenBook.setIconIndex(ModLoader.addOverride("/gui/items.png", "/assets/bookandquill/textures/item/writtenBook.png"));

        //Book And Quill Recipe
        ModLoader.AddShapelessRecipe(new ItemStack(writableBook, 1), Item.book, new ItemStack(Item.dyePowder, 1, 0), Item.feather);

        if(hasClass("forge.ICraftingHandler")) {
            System.out.println("BookAndQuill: forge found, add book cloning recipe");
            //noinspection unchecked
            CraftingManager.getInstance().getRecipeList().add(new ClonedBookRecipe());
            BookAndQuillCraftingHandler.init();
        }

        hasGuiApi = hasClass("GuiApiHelper");
        if(hasGuiApi) {
            Config.INSTANCE.initScreen();
        }
    }

    public static void remove(NBTTagList list, int index) {
        try {
            Field tagListField = list.getClass().getDeclaredField("a");
            tagListField.setAccessible(true);
            ((List<?>)tagListField.get(list)).remove(index);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    public static NBTTagList copyNbtStringList(NBTTagList original) {
        NBTTagList copy = new NBTTagList();
        for(int i = 0; i < original.tagCount(); i++) {
            NBTBase tag = original.tagAt(i);
            if(tag instanceof NBTTagString)
                copy.setTag(new NBTTagString(tag.toString()));
        }
        return copy;
    }

    public static boolean hasClass(String className) {
        try {
            //noinspection ConstantValue
            return Class.forName(className) != null;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static boolean isClassicScreen() {
        return hasGuiApi && Config.INSTANCE.classicScreen.get("");
    }

    public static boolean pauseGame() {
        return hasGuiApi && Config.INSTANCE.pauseGame.get("");
    }

    private static void addLocalization() {
        Properties localization = new Properties();
        try {
            InputStream in = BookAndQuill.class.getResourceAsStream("/assets/bookandquill/lang/en_US.lang");
            localization.load(in);
            for(Map.Entry<Object, Object> set : localization.entrySet()) {
                ModLoader.AddLocalization((String)set.getKey(), (String)set.getValue());
            }
        } catch (IOException e) {
            //noinspection CallToPrintStackTrace
            e.printStackTrace();
        }
    }

    public static String translate(String string) {
        return StringTranslate.getInstance().translateKey("bookandquill." + string);
    }

    public static String translate(String string, Object... var1) {
        return StringTranslate.getInstance().translateKeyFormat("bookandquill." + string, var1);
    }

}
