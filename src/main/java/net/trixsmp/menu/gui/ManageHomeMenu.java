package net.trixsmp.menu.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.homes.Home;
import net.trixsmp.menu.homes.HomeManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class ManageHomeMenu {

    private static final ClickCallback.Options REUSABLE = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .build();

    private ManageHomeMenu() {
    }

    public static Dialog build(TrixSMPPlugin plugin, Player player, String homeName) {
        HomeManager homeManager = plugin.getHomeManager();
        Home home = homeManager.getHomes(player.getUniqueId()).get(homeName);
        if (home == null) {
            return HomesMenu.build(plugin, player);
        }

        ActionButton teleport = ActionButton.builder(Component.text("Teleport"))
                .action(DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof Player p)) {
                        return;
                    }
                    Location location = home.toLocation();
                    if (location == null) {
                        p.sendMessage(Component.text("That home's world is not loaded.", NamedTextColor.RED));
                        return;
                    }
                    p.teleport(location);
                    p.sendMessage(Component.text("Teleported to '" + home.name() + "'.", NamedTextColor.GREEN));
                }, REUSABLE))
                .build();

        ActionButton changeIcon = ActionButton.builder(Component.text("Change Icon"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(ChooseIconMenu.build(plugin, player, homeName)), REUSABLE))
                .build();

        ActionButton rename = ActionButton.builder(Component.text("Rename"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(renameDialog(plugin, player, homeName)), REUSABLE))
                .build();

        ActionButton delete = ActionButton.builder(Component.text("Delete", NamedTextColor.RED))
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player p) {
                        homeManager.deleteHome(p.getUniqueId(), homeName);
                        p.sendMessage(Component.text("Deleted home '" + homeName + "'.", NamedTextColor.RED));
                    }
                    audience.showDialog(HomesMenu.build(plugin, player));
                }, REUSABLE))
                .build();

        ActionButton back = ActionButton.builder(Component.text("Back"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(HomesMenu.build(plugin, player)), REUSABLE))
                .build();

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text(home.name()))
                        .body(List.of(DialogBody.item(new ItemStack(home.icon()))
                                .showTooltip(false)
                                .build()))
                        .build())
                .type(DialogType.multiAction(List.of(teleport, changeIcon, rename, delete, back), null, 2)));
    }

    private static Dialog renameDialog(TrixSMPPlugin plugin, Player player, String homeName) {
        ActionButton submit = ActionButton.builder(Component.text("Rename"))
                .action(DialogAction.customClick((view, audience) -> {
                    String newName = view.getText("name");
                    if (!(audience instanceof Player p) || newName == null || newName.isBlank()) {
                        audience.showDialog(build(plugin, player, homeName));
                        return;
                    }
                    boolean renamed = plugin.getHomeManager().renameHome(p.getUniqueId(), homeName, newName.trim());
                    if (renamed) {
                        p.sendMessage(Component.text("Renamed home to '" + newName.trim() + "'.", NamedTextColor.GREEN));
                        audience.showDialog(build(plugin, player, newName.trim()));
                    } else {
                        p.sendMessage(Component.text("Could not rename: name already in use.", NamedTextColor.RED));
                        audience.showDialog(build(plugin, player, homeName));
                    }
                }, REUSABLE))
                .build();

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text("Rename Home"))
                        .inputs(List.of(DialogInput.text("name", Component.text("New name"))
                                .initial(homeName)
                                .build()))
                        .build())
                .type(DialogType.multiAction(List.of(submit), null, 1)));
    }
}
