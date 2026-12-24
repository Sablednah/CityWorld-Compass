package com.sablednah.cityworldcompass;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

/** The two messages: the server's menu for the screen, and the player's pick back (Fabric 1.20.1: typed packets). */
public final class Network {

    private Network() {
    }

    /** One line of the menu: what CityWorld calls a {@code Findable}. */
    public record Entry(String id, String group, String title) {
    }

    /** Server → client: open the screen with this menu, for the compass in this hand, now seeking {@code current}. */
    public record OpenMenu(List<Entry> entries, boolean mainHand, String current) implements FabricPacket {
        public static final PacketType<OpenMenu> TYPE = PacketType.create(
                new ResourceLocation(CityWorldCompass.MODID, "open_menu"), OpenMenu::decode);

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(entries.size());
            for (Entry e : entries) {
                buf.writeUtf(e.id());
                buf.writeUtf(e.group());
                buf.writeUtf(e.title());
            }
            buf.writeBoolean(mainHand);
            buf.writeUtf(current);
        }

        static OpenMenu decode(FriendlyByteBuf buf) {
            int n = buf.readVarInt();
            List<Entry> entries = new ArrayList<>(n);
            for (int i = 0; i < n; i++)
                entries.add(new Entry(buf.readUtf(), buf.readUtf(), buf.readUtf()));
            return new OpenMenu(entries, buf.readBoolean(), buf.readUtf());
        }

        @Override
        public PacketType<?> getType() {
            return TYPE;
        }
    }

    /** Client → server: point the compass in this hand at the nearest {@code id}. */
    public record Seek(String id, boolean mainHand) implements FabricPacket {
        public static final PacketType<Seek> TYPE = PacketType.create(
                new ResourceLocation(CityWorldCompass.MODID, "seek"), Seek::decode);

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(id);
            buf.writeBoolean(mainHand);
        }

        static Seek decode(FriendlyByteBuf buf) {
            return new Seek(buf.readUtf(), buf.readBoolean());
        }

        @Override
        public PacketType<?> getType() {
            return TYPE;
        }
    }

    /** The server's side. A typed packet's handler runs on the server thread. */
    static void register() {
        ServerPlayNetworking.registerGlobalReceiver(Seek.TYPE, (payload, player, sender) -> Search.seek(player,
                payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, payload.id()));
    }

    static void sendToPlayer(ServerPlayer player, FabricPacket message) {
        ServerPlayNetworking.send(player, message);
    }
}
