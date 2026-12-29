package com.don.devilfruits.server;

import com.don.devilfruits.content.FruitRegistry;
import com.don.devilfruits.core.FruitProgress;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public final class Commands {
    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(
                literal("devilfruit").requires(s -> s.hasPermission(2))
                .then(literal("give").then(argument("player", EntityArgument.player())
                        .then(argument("fruit", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(FruitRegistry.all().keySet(), b))
                                .executes(c -> {
                                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                    String fruit = StringArgumentType.getString(c, "fruit");
                                    if (FruitRegistry.get(fruit) == null) {
                                        c.getSource().sendFailure(Component.literal("Không có trái: " + fruit));
                                        return 0;
                                    }
                                    PlayerData.get(p).setFruit(fruit);
                                    PlayerData.sync(p);
                                    return 1;
                                }))))
                .then(literal("mastery").then(argument("player", EntityArgument.player())
                        .then(argument("level", IntegerArgumentType.integer(1, FruitProgress.MAX_MASTERY))
                                .executes(c -> {
                                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                    FruitProgress d = PlayerData.get(p);
                                    if (!d.hasFruit()) return 0;
                                    d.setMastery(d.fruit(), IntegerArgumentType.getInteger(c, "level"));
                                    PlayerData.sync(p);
                                    return 1;
                                }))))
                .then(literal("energy").then(argument("player", EntityArgument.player())
                        .then(argument("amount", IntegerArgumentType.integer(0))
                                .executes(c -> {
                                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                    PlayerData.get(p).setEnergy(IntegerArgumentType.getInteger(c, "amount"), ModConfig.get().maxEnergy);
                                    PlayerData.sync(p);
                                    return 1;
                                }))))
                .then(literal("awaken").then(argument("player", EntityArgument.player())
                        .executes(c -> {
                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                            FruitProgress d = PlayerData.get(p);
                            if (!d.hasFruit()) return 0;
                            d.awakened().put(d.fruit(), 31);
                            PlayerData.sync(p);
                            return 1;
                        })))
                .then(literal("reset").then(argument("player", EntityArgument.player())
                        .executes(c -> {
                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                            FruitProgress d = PlayerData.get(p);
                            d.setFruit("");
                            d.masteryXp().clear();
                            d.cooldownEnd().clear();
                            d.awakened().clear();
                            PlayerData.sync(p);
                            return 1;
                        })))));
    }
}
