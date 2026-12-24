package com.sablednah.cityworldcompass.client;

import com.sablednah.cityworldcompass.CityWorldCompass;
import com.sablednah.cityworldcompass.Network;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;

/**
 * The client's side: its reaction to the server's message, and the needle. Fabric's client entrypoint; nothing
 * outside the client package may reference this class.
 */
public final class ClientHandlers implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Network.OpenMenu.TYPE, (payload, context) -> openMenu(payload));
        // The needle: vanilla's compass angle, aimed at the stack's lodestone target (none: it spins).
        ItemProperties.register(CityWorldCompass.URBAN_COMPASS.get(), ResourceLocation.withDefaultNamespace("angle"),
                new CompassItemPropertyFunction((level, stack, entity) -> {
                    var tracker = stack.get(DataComponents.LODESTONE_TRACKER);
                    return tracker == null ? null : tracker.target().orElse(null);
                }));
    }

    public static void openMenu(Network.OpenMenu menu) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new CompassScreen(menu));
    }
}
