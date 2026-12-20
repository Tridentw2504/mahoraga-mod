package com.example.mahoraga;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.*;

public class MahoragaMod implements ModInitializer {
    public static final String MOD_ID = "mahoraga";
    public static final int MAX_STACKS = 5; // Toi da giam 80% sat thuong (16% moi tang)

    private static final Set<UUID> ENABLED_PLAYERS = new HashSet<>();
    private static final Map<UUID, Map<String, Integer>> ADAPTATIONS = new HashMap<>();
    private int tickCounter = 0;

    @Override
    public void onInitialize() {
        // Lenh /mahoraga de bat/tat
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("mahoraga")
                .executes(ctx -> {
                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                    UUID id = player.getUuid();
                    if (ENABLED_PLAYERS.contains(id)) {
                        ENABLED_PLAYERS.remove(id);
                        ADAPTATIONS.remove(id);
                        player.sendMessage(Text.literal("§e[Mahoraga] §cDa tat vong thich nghi."), false);
                    } else {
                        ENABLED_PLAYERS.add(id);
                        player.sendMessage(Text.literal("§e[Mahoraga] §aDa kich hoat vong thich nghi!"), false);
                    }
                    return 1;
                })
            );
        });

        // Tu hoi mau cham moi 2 giay (40 ticks)
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter < 40) return;
            tickCounter = 0;

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (!isEnabled(player)) continue;
                if (player.isAlive() && player.getHealth() < player.getMaxHealth()) {
                    player.heal(1.0f);
                }
            }
        });
    }

    public static boolean isEnabled(PlayerEntity player) {
        return ENABLED_PLAYERS.contains(player.getUuid());
    }

    public static int getStacks(PlayerEntity player, String damageType) {
        Map<String, Integer> map = ADAPTATIONS.get(player.getUuid());
        if (map == null) return 0;
        return map.getOrDefault(damageType, 0);
    }

    public static int incrementAdaptation(PlayerEntity player, String damageType) {
        Map<String, Integer> map = ADAPTATIONS.computeIfAbsent(player.getUuid(), k -> new HashMap<>());
        int next = Math.min(MAX_STACKS, map.getOrDefault(damageType, 0) + 1);
        map.put(damageType, next);
        return next;
    }
}
