package com.mobmoney.client;

import com.mobmoney.MoneyData;
import com.mobmoney.networking.ModPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

public class ShopScreen extends Screen {
    public ShopScreen() {
        super(Text.literal("OP Shop"));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.width / 2;
        int startY = this.height / 2 - 60;

        int level = MobMoneyClient.clientMultiplier;
        int nextPrice = MoneyData.getNextMultiplierPrice(level);
        String multText = level >= 100
                ? "Multiplier MAX (100/100)"
                : "+20$/mob (" + level + "/100) - " + nextPrice + "$";

        this.addDrawableChild(ButtonWidget.builder(Text.literal(multText), button -> {
            sendBuyPacket(0);
            this.close();
        }).dimensions(centerX - 120, startY, 240, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("OP Sword - 500$"), button -> sendBuyPacket(1))
                .dimensions(centerX - 120, startY + 28, 240, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("16x Enchanted Apple - 300$"), button -> sendBuyPacket(2))
                .dimensions(centerX - 120, startY + 56, 240, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("OP Armor Set - 1200$"), button -> sendBuyPacket(3))
                .dimensions(centerX - 120, startY + 84, 240, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> this.close())
                .dimensions(centerX - 50, startY + 120, 100, 20).build());
    }

    private void sendBuyPacket(int itemId) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(itemId);
        ClientPlayNetworking.send(ModPackets.BUY_ITEM_ID, buf);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 90, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Balance: $" + MobMoneyClient.clientMoney),
                this.width / 2, this.height / 2 - 75, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}
