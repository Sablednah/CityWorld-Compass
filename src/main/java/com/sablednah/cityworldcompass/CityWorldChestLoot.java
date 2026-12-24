package com.sablednah.cityworldcompass;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

/**
 * A compass, now and then, in a CityWorld chest. Every {@code cityworld:chests/...} table gets one more pool as it
 * loads, which rolls this mod's own table {@code cityworld_compass:chests/urban_compass}: one compass at its chance
 * (0.005). Matching CityWorld's namespace rather than listing tables keeps up with new ones, and it leaves CityWorld's
 * {@code _extra} hook tables alone (a pack owns those). The pool is the table's last, so the rest of a chest rolls as
 * it did without this mod.
 *
 * <p>Fabric has no loot modifiers, so this is where the line differs from NeoForge's: the chance is the compass
 * table's (a datapack changes it there, not in {@code loot_modifiers/cityworld_chests.json}), and a CityWorld chest
 * table rolled as part of another carries its pool too.</p>
 */
public final class CityWorldChestLoot {

    /** The table the added pool rolls. */
    public static final ResourceKey<LootTable> TABLE = ResourceKey.create(Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(CityWorldCompass.MODID, "chests/urban_compass"));

    private CityWorldChestLoot() {
    }

    static void register() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            Identifier id = key.identifier();
            if (id.getNamespace().equals("cityworld") && id.getPath().startsWith("chests/") && !id.getPath().endsWith("_extra"))
                // 26.3: a table reference is a holder, taken from the registries the tables are loading into
                table.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(registries.lookupOrThrow(Registries.LOOT_TABLE).getOrThrow(TABLE))));
        });
    }
}
