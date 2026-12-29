package com.mobmoney.networking;

import com.mobmoney.MoneyData;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModPackets {
    public static final Identifier SYNC_MONEY_ID = new Identifier("mobmoney", "sync_money");
    public static final Identifier BUY_ITEM_ID = new Identifier("mobmoney", "buy_item");

    public static void syncMoneyToClient(ServerPlayerEntity player) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(MoneyData.getMoney(player));
        buf.writeInt(MoneyData.getMultiplierLevel(player));
        ServerPlayNetworking.send(player, SYNC_MONEY_ID, buf);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(BUY_ITEM_ID, (server, player, handler, buf, responseSender) -> {
            int itemId = buf.readInt();

            server.execute(() -> {
                switch (itemId) {
                    case 0:
                        int level = MoneyData.getMultiplierLevel(player);
                        if (level >= 100) {
                            player.sendMessage(Text.literal("MAX 100/100"), true);
                            return;
                        }
                        int price = MoneyData.getNextMultiplierPrice(level);
                        if (MoneyData.spendMoney(player, price)) {
                            MoneyData.incrementMultiplier(player);
                            player.sendMessage(Text.literal("+" + MoneyData.getRewardPerKill(player) + "$ per mob"), false);
                        } else {
                            player.sendMessage(Text.literal("Need " + price + "$"), true);
                        }
                        break;
                    case 1:
                        if (MoneyData.spendMoney(player, 500)) {
                            ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
                            sword.addEnchantment(Enchantments.SHARPNESS, 10);
                            sword.addEnchantment(Enchantments.LOOTING, 5);
                            sword.addEnchantment(Enchantments.UNBREAKING, 10);
                            player.getInventory().insertStack(sword);
                        } else {
                            player.sendMessage(Text.literal("Need 500$"), true);
                        }
                        break;
                    case 2:
                        if (MoneyData.spendMoney(player, 300)) {
                            player.getInventory().insertStack(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 16));
                        } else {
                            player.sendMessage(Text.literal("Need 300$"), true);
                        }
                        break;
                    case 3:
                        if (MoneyData.spendMoney(player, 1200)) {
                            ItemStack[] armorSet = {
                                new ItemStack(Items.NETHERITE_HELMET),
                                new ItemStack(Items.NETHERITE_CHESTPLATE),
                                new ItemStack(Items.NETHERITE_LEGGINGS),
                                new ItemStack(Items.NETHERITE_BOOTS)
                            };
                            for (ItemStack armor : armorSet) {
                                armor.addEnchantment(Enchantments.PROTECTION, 10);
                                armor.addEnchantment(Enchantments.UNBREAKING, 10);
                                player.getInventory().insertStack(armor);
                            }
                        } else {
                            player.sendMessage(Text.literal("Need 1200$"), true);
                        }
                        break;
                }
                syncMoneyToClient(player);
            });
        });
    }
}
