package farn.bookandquil.packet;

import farn.bookandquil.BookAndQuill;
import farn.bookandquil.util.MainUtil;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.NetworkHandler;
import net.minecraft.network.packet.Packet;
import net.modificationstation.stationapi.api.entity.player.PlayerHelper;
import net.modificationstation.stationapi.api.network.packet.ManagedPacket;
import net.modificationstation.stationapi.api.network.packet.PacketType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jetbrains.annotations.NotNull;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class SigningBookC2SPacket extends Packet
        implements ManagedPacket<SigningBookC2SPacket> {

    public static final PacketType<SigningBookC2SPacket> TYPE =
            PacketType.builder(false, true, SigningBookC2SPacket::new).build();

    public int slot;
    public String title;
    public NbtList list;
    private int length;

    public SigningBookC2SPacket() {
    }

    public SigningBookC2SPacket(int slot, ItemStack stack) {
        this.slot = slot;
        this.title = stack.getStationNbt().getString("title");
        this.list = stack.getStationNbt().getList("pages");
    }

    @Override
    public void read(DataInputStream in) {
        try {
            slot = in.readInt();
            title = Packet.readString(in, MainUtil.MAX_TITLE_LENGTH);
            (list = new NbtList()).read(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void write(DataOutputStream out) {
        try {
            out.writeInt(this.slot);
            Packet.writeString(this.title, out);
            this.length = MainUtil.writeNbtList(out, list);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int size() {
        return 4 + this.title.length() + this.length;
    }

    @Override
    public void apply(NetworkHandler handler) {
        if(FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER)
            handleServer(handler);
    }

    @Environment(EnvType.SERVER)
    public void handleServer(NetworkHandler handler) {
        PlayerEntity player = PlayerHelper.getPlayerFromPacketHandler(handler);
        ItemStack stack = player.inventory.getStack(slot);
        if (MainUtil.validBookAndQuill(stack, list)) {
            stack.getStationNbt().putString("author", player.name);
            stack.getStationNbt().putString("title", title);
            stack.getStationNbt().put("pages", list);
            stack.itemId = BookAndQuill.WRITTEN_BOOK.id;
        }
    }

    @NotNull
    @Override
    public PacketType<SigningBookC2SPacket> getType() {
        return TYPE;
    }
}