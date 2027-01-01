package com.example.vrheadcontrol;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class VrHeadControlMod implements ModInitializer {
    public static final String MOD_ID = "vrheadcontrol";

    /** The VR Headset item: keeping it in the inventory enables VR head control (no remote needed). */
    public static Item VR_HEADSET;

    @Override
    public void onInitialize() {
        VR_HEADSET = register("vr_headset", new Item.Properties().stacksTo(1));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(VR_HEADSET));
    }

    private static Item register(String name, Item.Properties properties) {
        ResourceKey<Item> key =
                ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.setId(key)));
    }
}
