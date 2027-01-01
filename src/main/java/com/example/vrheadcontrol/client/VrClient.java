package com.example.vrheadcontrol.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

import com.example.vrheadcontrol.VrHeadControlMod;

public final class VrClient implements ClientModInitializer {
    private static final float LOOK_SPEED = 2.0f;
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("vrheadcontrol", "main"));

    private static KeyMapping toggleVr;
    private static KeyMapping lookUp;
    private static KeyMapping lookDown;
    private static KeyMapping lookLeft;
    private static KeyMapping lookRight;

    private boolean vrMode = false;

    @Override
    public void onInitializeClient() {
        toggleVr = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vrheadcontrol.toggle", GLFW.GLFW_KEY_V, CATEGORY));
        lookUp = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vrheadcontrol.look_up", GLFW.GLFW_KEY_UP, CATEGORY));
        lookDown = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vrheadcontrol.look_down", GLFW.GLFW_KEY_DOWN, CATEGORY));
        lookLeft = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vrheadcontrol.look_left", GLFW.GLFW_KEY_LEFT, CATEGORY));
        lookRight = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vrheadcontrol.look_right", GLFW.GLFW_KEY_RIGHT, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    }

    private void onEndClientTick(Minecraft client) {
        while (toggleVr.consumeClick()) {
            if (vrMode) {
                vrMode = false;
                message(client, "VR Head Control: OFF");
            } else if (hasHeadset(client)) {
                vrMode = true;
                message(client, "VR Head Control: ON - use the arrow keys to look with your head");
            } else {
                message(client, "You need a VR Headset in your inventory to enable head control");
            }
        }

        if (!vrMode || client.player == null || client.screen != null) {
            return;
        }

        double yaw = 0.0;
        double pitch = 0.0;
        if (lookLeft.isDown()) {
            yaw -= LOOK_SPEED;
        }
        if (lookRight.isDown()) {
            yaw += LOOK_SPEED;
        }
        if (lookUp.isDown()) {
            pitch -= LOOK_SPEED;
        }
        if (lookDown.isDown()) {
            pitch += LOOK_SPEED;
        }
        if (yaw != 0.0 || pitch != 0.0) {
            client.player.turn(yaw, pitch);
        }
    }

    private static boolean hasHeadset(Minecraft client) {
        if (client.player == null) {
            return false;
        }
        Inventory inventory = client.player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(VrHeadControlMod.VR_HEADSET)) {
                return true;
            }
        }
        return false;
    }

    private static void message(Minecraft client, String text) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(text), true);
        }
    }
}
