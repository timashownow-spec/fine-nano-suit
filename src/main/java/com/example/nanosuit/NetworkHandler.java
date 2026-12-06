package com.example.nanosuit;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.UUID;
import java.util.function.Supplier;

public final class NetworkHandler {
    private static final String VERSION = "2";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(NanoSuit.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private NetworkHandler() {}

    public static void init() {
        int id = 0;
        CHANNEL.registerMessage(id++, ToggleMsg.class, (m, b) -> {}, b -> new ToggleMsg(), ToggleMsg::handle);
        CHANNEL.registerMessage(id++, OpenMsg.class, (m, b) -> {}, b -> new OpenMsg(), OpenMsg::handle);
        CHANNEL.registerMessage(id++, SyncMsg.class, SyncMsg::encode, SyncMsg::decode, SyncMsg::handle);
    }

    /** Сообщить самому игроку и всем, кто его видит, - мгновенно, без анимации. */
    public static void sync(ServerPlayer p) {
        send(p, false);
    }

    /** То же, но с анимацией сборки/разборки (нажатие G). */
    public static void syncAnimated(ServerPlayer p) {
        send(p, true);
    }

    private static void send(ServerPlayer p, boolean animate) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p),
                new SyncMsg(p.getUUID(), NanoData.isActive(p), animate));
    }

    /** Сообщить одному зрителю о состоянии костюма цели (когда цель попала в зону видимости). */
    public static void syncTo(ServerPlayer viewer, ServerPlayer target) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                new SyncMsg(target.getUUID(), NanoData.isActive(target), false));
    }

    /** Клиент -> сервер: включить/выключить костюм (клавиша G). */
    public static class ToggleMsg {
        public static void handle(ToggleMsg m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context ctx = s.get();
            ctx.enqueueWork(() -> {
                ServerPlayer p = ctx.getSender();
                if (p == null) return;
                if (NanoData.isActive(p)) {
                    NanoData.setActive(p, false);
                    p.displayClientMessage(Component.translatable("msg.nanosuit.off"), true);
                    p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE,
                            SoundSource.PLAYERS, 0.8f, 1.2f);
                } else if (NanoData.hasSuit(p)) {
                    NanoData.setActive(p, true);
                    p.displayClientMessage(Component.translatable("msg.nanosuit.on"), true);
                    p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                            SoundSource.PLAYERS, 0.8f, 1.5f);
                } else {
                    p.displayClientMessage(Component.translatable("msg.nanosuit.no_suit"), true);
                    return;
                }
                SuitEffects.apply(p, NanoData.isActive(p));
                syncAnimated(p);
            });
            ctx.setPacketHandled(true);
        }
    }

    /** Клиент -> сервер: открыть окно отдельного слота (клавиша N). */
    public static class OpenMsg {
        public static void handle(OpenMsg m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context ctx = s.get();
            ctx.enqueueWork(() -> {
                ServerPlayer p = ctx.getSender();
                if (p == null) return;
                NetworkHooks.openScreen(p, new SimpleMenuProvider(
                        (id, inv, pl) -> new NanoSuitMenu(id, inv),
                        Component.translatable("gui.nanosuit.title")));
            });
            ctx.setPacketHandled(true);
        }
    }

    /** Сервер -> клиент: состояние костюма для HUD. */
    public static class SyncMsg {
        public final UUID player;
        public final boolean active;
        public final boolean animate;

        public SyncMsg(UUID player, boolean active, boolean animate) {
            this.player = player;
            this.active = active;
            this.animate = animate;
        }

        public static void encode(SyncMsg m, FriendlyByteBuf b) {
            b.writeUUID(m.player);
            b.writeBoolean(m.active);
            b.writeBoolean(m.animate);
        }

        public static SyncMsg decode(FriendlyByteBuf b) {
            UUID id = b.readUUID();
            boolean active = b.readBoolean();
            boolean animate = b.readBoolean();
            return new SyncMsg(id, active, animate);
        }

        public static void handle(SyncMsg m, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context ctx = s.get();
            ctx.enqueueWork(() -> ClientState.set(m.player, m.active, m.animate));
            ctx.setPacketHandled(true);
        }
    }
}
