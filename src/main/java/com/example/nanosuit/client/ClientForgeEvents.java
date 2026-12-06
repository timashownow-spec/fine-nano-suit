package com.example.nanosuit.client;

import com.example.nanosuit.ClientState;
import com.example.nanosuit.NanoSuit;
import com.example.nanosuit.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = NanoSuit.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return;

        // наночастицы вокруг всех игроков, у которых идёт сборка/разборка костюма
        if (!mc.isPaused()) {
            for (AbstractClientPlayer pl : level.players()) {
                UUID id = pl.getUUID();
                if (ClientState.isAnimating(id)) {
                    NanoEffects.spawn(level, pl, ClientState.isActive(id), ClientState.progress(id));
                }
            }
        }

        if (mc.screen != null) return;
        while (KeyMappings.TOGGLE.consumeClick()) {
            NetworkHandler.CHANNEL.sendToServer(new NetworkHandler.ToggleMsg());
        }
        while (KeyMappings.OPEN.consumeClick()) {
            NetworkHandler.CHANNEL.sendToServer(new NetworkHandler.OpenMsg());
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
        ClientState.clear();
    }
}
