package com.sablednah.cityworldcompass;

import java.util.function.Supplier;

import com.mojang.logging.LogUtils;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import org.slf4j.Logger;

/**
 * CityWorld Compass: Nature's Compass for CityWorld's cities. Right-click, pick a kind of place, and the needle
 * points to the nearest one. The search is CityWorld's ({@code CityWorldAPI.findables} / {@code find}): it reads the
 * city plan, so nothing is generated to answer it.
 */
public final class CityWorldCompass implements ModInitializer {

    public static final String MODID = "cityworld_compass";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static UrbanCompassItem urbanCompass;
    /** The item, registered as the mod starts. A supplier, as the NeoForge lines' holder is, so its callers match. */
    public static final Supplier<UrbanCompassItem> URBAN_COMPASS = () -> urbanCompass;

    @Override
    public void onInitialize() {
        Config.load();
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "urban_compass"));
        urbanCompass = Registry.register(BuiltInRegistries.ITEM, key, new UrbanCompassItem(new Item.Properties().setId(key).stacksTo(1)));
        CityWorldChestLoot.register();
        Network.register();
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(urbanCompass));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Search.forget(handler.getPlayer().getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Search.forget(null));
        ServerLifecycleEvents.SERVER_STARTED.register(SelfTest::onStarted);
        LOGGER.info("CityWorld Compass {} initialising", FabricLoader.getInstance().getModContainer(MODID)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("?"));
    }
}
