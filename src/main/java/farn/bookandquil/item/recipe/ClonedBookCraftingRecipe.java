package farn.bookandquil.item.recipe;

import farn.bookandquil.BookAndQuill;
import farn.bookandquil.item.WritableBookItem;
import farn.bookandquil.item.WrittenBookItem;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.ShapelessRecipe;
import net.modificationstation.stationapi.impl.item.StationNBTSetter;

import java.util.Arrays;
import java.util.List;

public class ClonedBookCraftingRecipe extends ShapelessRecipe {
    public ClonedBookCraftingRecipe() {
        super(outputRecipe(),inputRecipe());
    }

    @Override
    public boolean matches(CraftingInventory inv) {
        return findNeededInput(inv) != null;
    }

    @Override
    public ItemStack craft(CraftingInventory inv) {
        ItemStack theBook = findNeededInput(inv);

        if (theBook != null) {
            ItemStack stack = new ItemStack(BookAndQuill.WRITTEN_BOOK, 1);
            StationNBTSetter.cast(stack).setStationNbt(theBook.getStationNbt().copy());
            stack.getStationNbt().putBoolean("copy", true);
            return stack;
        } else {
            return null;
        }
    }

    public static ItemStack findNeededInput(CraftingInventory inv) {
        boolean hasWritableBook = false;
        ItemStack theBook = null;

        for (int index = 0; index < inv.size(); ++index) {
            ItemStack curStack = inv.getStack(index);

            if (curStack != null) {
                if (curStack.getItem() instanceof WrittenBookItem) {
                    if (theBook != null)
                        return null;

                    theBook = curStack;
                } else if(curStack.getItem() instanceof WritableBookItem) {
                    if(hasWritableBook)
                        return null;

                    hasWritableBook = true;
                }
            }
        }

        return hasWritableBook ? theBook : null;
    }

    private static ItemStack outputRecipe() {
        ItemStack stack = new ItemStack(BookAndQuill.WRITTEN_BOOK, 1);
        stack.getStationNbt().putBoolean("copy", true);
        return stack;
    }

    private static List<ItemStack> inputRecipe() {
        return Arrays.asList(
                new ItemStack(BookAndQuill.WRITTEN_BOOK),
                new ItemStack(BookAndQuill.BOOK_AND_QUILL)
        );
    }
}
