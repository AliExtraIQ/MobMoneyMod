package com.mobmoney;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import java.util.HashMap;
import java.util.UUID;

public class MoneyData {
    public static final HashMap<UUID, Integer> PLAYER_MONEY = new HashMap<>();
    public static final HashMap<UUID, Integer> MULTIPLIER_LEVEL = new HashMap<>();

    public static int getMoney(PlayerEntity player) {
        return PLAYER_MONEY.getOrDefault(player.getUuid(), 0);
    }

    public static void addMoney(PlayerEntity player, int amount) {
        PLAYER_MONEY.put(player.getUuid(), getMoney(player) + amount);
    }

    public static boolean spendMoney(PlayerEntity player, int amount) {
        int current = getMoney(player);
        if (current >= amount) {
            PLAYER_MONEY.put(player.getUuid(), current - amount);
            return true;
        }
        return false;
    }

    public static int getMultiplierLevel(PlayerEntity player) {
        return MULTIPLIER_LEVEL.getOrDefault(player.getUuid(), 0);
    }

    public static void incrementMultiplier(PlayerEntity player) {
        int level = getMultiplierLevel(player);
        if (level < 100) {
            MULTIPLIER_LEVEL.put(player.getUuid(), level + 1);
        }
    }

    public static int getRewardPerKill(PlayerEntity player) {
        return 20 + (20 * getMultiplierLevel(player));
    }

    public static int getNextMultiplierPrice(int currentLevel) {
        return 100 + (currentLevel * 150);
    }

    public static void saveToNbt(PlayerEntity player, NbtCompound nbt) {
        nbt.putInt("mobmoney_cash", getMoney(player));
        nbt.putInt("mobmoney_mult", getMultiplierLevel(player));
    }

    public static void readFromNbt(PlayerEntity player, NbtCompound nbt) {
        if (nbt.contains("mobmoney_cash")) {
            PLAYER_MONEY.put(player.getUuid(), nbt.getInt("mobmoney_cash"));
        }
        if (nbt.contains("mobmoney_mult")) {
            MULTIPLIER_LEVEL.put(player.getUuid(), nbt.getInt("mobmoney_mult"));
        }
    }
}
