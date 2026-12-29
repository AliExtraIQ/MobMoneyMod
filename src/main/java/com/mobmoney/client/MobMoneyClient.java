package com.mobmoney.client;

import com.mobmoney.MoneyData;
import com.mobmoney.networking.ModPackets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MobMoneyClient implements ClientModInitializer {
    public static int clientMoney = 0;
    public static int clientMultiplier = 0;
    private static KeyBinding openShopKey;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ModPackets.SYNC_MONEY_ID, (client, handler, buf, responseSender) -> {
            int money = buf.readInt();
            int mult = buf.readInt();
            client.execute(() -> {
                clientMoney = money;
                clientMultiplier = mult;
            });
        });

        openShopKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mobmoney.open_shop",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.mobmoney"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openShopKey.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new ShopScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            int screenWidth = client.getWindow().getScaledWidth();
            int screenHeight = client.getWindow().getScaledHeight();

            String text = "$" + clientMoney;
            int textWidth = client.textRenderer.getWidth(text);

            int x = (screenWidth / 2) + 91 - textWidth;
            int y = screenHeight - 39 - 10;

            drawContext.drawTextWithShadow(client.textRenderer, text, x, y, 0x55FF55);
        });
    }
}
