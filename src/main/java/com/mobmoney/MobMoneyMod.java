package com.mobmoney;

import com.mobmoney.networking.ModPackets;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class MobMoneyMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ModPackets.registerServerReceivers();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ModPackets.syncMoneyToClient(handler.getPlayer());
        });

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killedEntity) -> {
            if (entity instanceof ServerPlayerEntity player && killedEntity instanceof MobEntity) {
                int reward = MoneyData.getRewardPerKill(player);
                MoneyData.addMoney(player, reward);
                player.sendMessage(Text.literal("+" + reward + "$ (" + MoneyData.getMoney(player) + "$)"), true);
                ModPackets.syncMoneyToClient(player);
            }
        });
    }
}
