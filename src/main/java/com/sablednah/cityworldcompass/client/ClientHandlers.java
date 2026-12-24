package com.sablednah.cityworldcompass.client;

import com.sablednah.cityworldcompass.Network;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

/**
 * The client's side: its reaction to the server's message. Fabric's client entrypoint; nothing outside the client
 * package may reference this class. (The needle is the item model's own {@code range_dispatch} on this line.)
 */
public final class ClientHandlers implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Network.OpenMenu.TYPE, (payload, context) -> openMenu(payload));
    }

    public static void openMenu(Network.OpenMenu menu) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.setScreen(new CompassScreen(menu));
    }
}
