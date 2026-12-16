package farn.bookandquil.packet;

import farn.bookandquil.BookAndQuill;
import farn.bookandquil.util.MainUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.NetworkHandler;
import net.minecraft.network.packet.Packet;
import net.modificationstation.stationapi.api.entity.player.PlayerHelper;
import net.modificationstation.stationapi.api.network.packet.ManagedPacket;
import net.modificationstation.stationapi.api.network.packet.PacketType;
import net.modificationstation.stationapi.api.util.SideUtil;
import org.jetbrains.annotations.NotNull;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class BookContentC2SPacket extends Packet
        implements ManagedPacket<BookContentC2SPacket> {

    public static final PacketType<BookContentC2SPacket> TYPE =
            PacketType.builder(false, true, BookContentC2SPacket::new).build();

    public int slot;
    public NbtList list;
    private int length;

    public BookContentC2SPacket() {
    }

    public BookContentC2SPacket(int slot, ItemStack stack) {
        this.slot = slot;
        this.list = stack.getStationNbt().getList("pages");
    }

    @Override
    public void read(DataInputStream in) {
        try {
            slot = in.readInt();
            list = new NbtList();
            list.read(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void write(DataOutputStream out) {
        try {
            out.writeInt(slot);
            length = MainUtil.writeNbtList(out, list);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int size() {
        return 4 + length;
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
        if (MainUtil.validBookAndQuill(stack, list))
            stack.getStationNbt().put("pages", list);
    }

    @NotNull
    @Override
    public PacketType<BookContentC2SPacket> getType() {
        return TYPE;
    }
}