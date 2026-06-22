package net.trixsmp.menu.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.economy.EconomyService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class StatsMenu extends BaseMenu {

    private StatsMenu() {
    }

    public static Dialog build(TrixSMPPlugin plugin, Player searcher) {
        ActionButton myProfile = ActionButton.builder(Component.text("My Stats", NamedTextColor.AQUA))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(profileDialog(plugin, searcher, searcher)), REUSABLE))
                .build();

        ActionButton viewProfile = ActionButton.builder(Component.text("View Profile", NamedTextColor.GREEN))
                .action(DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof Player p)) {
                        return;
                    }
                    String name = view.getText("name");
                    if (name == null || name.isBlank()) {
                        audience.showDialog(build(plugin, searcher));
                        return;
                    }
                    OfflinePlayer target = Bukkit.getOfflinePlayer(name.trim());
                    if (!target.hasPlayedBefore() && !target.isOnline()) {
                        p.sendMessage(Component.text("That player has never played on this server.", NamedTextColor.RED));
                        audience.showDialog(build(plugin, searcher));
                        return;
                    }
                    audience.showDialog(profileDialog(plugin, searcher, target));
                }, REUSABLE))
                .build();

        ActionButton back = ActionButton.builder(Component.text("Back"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(MainMenu.build()), REUSABLE))
                .build();

        return dialog(Component.text("Player Stats"),
                List.of(DialogBody.item(new ItemStack(Material.SPYGLASS))
                        .showTooltip(false)
                        .build()),
                List.of(DialogInput.text("name", Component.text("Player Name"))
                        .build()),
                DialogType.multiAction(List.of(myProfile, viewProfile, back), null, 1));
    }

    private static Dialog profileDialog(TrixSMPPlugin plugin, Player searcher, OfflinePlayer target) {
        int kills = target.getStatistic(Statistic.PLAYER_KILLS);
        int deaths = target.getStatistic(Statistic.DEATHS);
        int mobKills = target.getStatistic(Statistic.MOB_KILLS);
        long playTicks = target.getStatistic(Statistic.PLAY_ONE_MINUTE);
        long blocksBroken = plugin.getStatsManager().getBlocksBroken(target.getUniqueId());
        long blocksPlaced = plugin.getStatsManager().getBlocksPlaced(target.getUniqueId());

        List<DialogBody> body = new ArrayList<>();
        body.add(DialogBody.item(skullItem(target))
                .showTooltip(false)
                .showDecorations(false)
                .width(16)
                .height(16)
                .build());
        body.add(DialogBody.plainMessage(Component.text(
                target.isOnline() ? "Online" : "Offline",
                target.isOnline() ? NamedTextColor.GREEN : NamedTextColor.RED)));
        if (EconomyService.isAvailable()) {
            body.add(DialogBody.plainMessage(
                    Component.text("Money: $" + MenuUtil.formatCompact(EconomyService.getBalance(target)), NamedTextColor.GRAY)));
        }
        body.add(DialogBody.plainMessage(Component.text("Kills: " + MenuUtil.formatCompact(kills), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Deaths: " + MenuUtil.formatCompact(deaths), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Playtime: " + MenuUtil.formatPlaytime(playTicks), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Blocks Placed: " + MenuUtil.formatCompact(blocksPlaced), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Blocks Broken: " + MenuUtil.formatCompact(blocksBroken), NamedTextColor.GRAY)));
        body.add(DialogBody.plainMessage(Component.text("Mob Kills: " + MenuUtil.formatCompact(mobKills), NamedTextColor.GRAY)));

        ActionButton search = ActionButton.builder(Component.text("Find Player"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(build(plugin, searcher)), REUSABLE))
                .build();

        ActionButton back = ActionButton.builder(Component.text("Main Menu"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(MainMenu.build()), REUSABLE))
                .build();

        return dialog(Component.text(target.getName() == null ? "Unknown" : target.getName()),
                body,
                DialogType.multiAction(List.of(search, back), null, 2));
    }

}
