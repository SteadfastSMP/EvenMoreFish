package com.oheers.fish.commands.main.subcommand;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.oheers.fish.FishUtils;
import com.oheers.fish.api.economy.Economy;
import com.oheers.fish.commands.BrigCommandUtils;
import com.oheers.fish.fishing.items.Fish;
import com.oheers.fish.messages.ConfigMessage;
import com.oheers.fish.messages.abstracted.EMFMessage;
import com.oheers.fish.permissions.UserPerms;
import com.oheers.fish.selling.WorthNBT;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public class WorthSubcommand {

    private final String name;

    public WorthSubcommand(@NotNull String name) {
        this.name = name;
    }

    public ArgumentBuilder<CommandSourceStack, ?> get() {
        return Commands.literal(name)
            .requires(stack -> stack.getSender().hasPermission(UserPerms.WORTH))
            .executes(ctx -> {
                Player player = BrigCommandUtils.requirePlayer(ctx);
                ItemStack heldItem = player.getInventory().getItemInMainHand();

                Fish fish = FishUtils.getFish(heldItem);
                if (fish == null) {
                    ConfigMessage.FISH_WORTH_NOT_HOLDING.getMessage().send(player);
                    return 1;
                }

                Optional<Double> worth = WorthNBT.getValue(fish);
                if (worth.isEmpty()) {
                    ConfigMessage.FISH_WORTH_NOT_HOLDING.getMessage().send(player);
                    return 1;
                }

                EMFMessage message = ConfigMessage.FISH_WORTH.getMessage();
                message.setFishCaught(fish.getName());
                message.setRarity(fish.getRarity().getId());
                message.setLength(fish.getLength());
                message.setSellPrice(Economy.getInstance().getWorthFormat(worth.get(), true));
                message.send(player);
                return 1;
            });
    }

}
