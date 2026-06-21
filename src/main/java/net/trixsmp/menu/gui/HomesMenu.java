package net.trixsmp.menu.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.homes.Home;
import net.trixsmp.menu.homes.HomeManager;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class HomesMenu {

    private static final ClickCallback.Options REUSABLE = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .build();

    private static final int PAGE_SIZE = 6;

    private HomesMenu() {
    }

    public static Dialog build(TrixSMPPlugin plugin, Player player) {
        return build(plugin, player, PAGE_SIZE);
    }

    private static Dialog build(TrixSMPPlugin plugin, Player player, int revealed) {
        HomeManager homeManager = plugin.getHomeManager();
        Map<String, Home> homeMap = homeManager.getHomes(player.getUniqueId());
        int unlocked = homeManager.unlockedSlots(player);

        List<Home> existing = new ArrayList<>(homeMap.values());
        int visibleSlots = Math.min(HomeManager.MAX_HOMES, Math.max(revealed, existing.size()));

        List<ActionButton> actions = new ArrayList<>();
        for (int slot = 0; slot < visibleSlots; slot++) {
            if (slot < existing.size()) {
                actions.add(homeButton(plugin, player, existing.get(slot)));
            } else if (slot < unlocked) {
                actions.add(newHomeButton(plugin, player, revealed));
            } else {
                actions.add(lockedButton());
            }
        }

        if (visibleSlots < HomeManager.MAX_HOMES) {
            int nextReveal = Math.min(HomeManager.MAX_HOMES, visibleSlots + PAGE_SIZE);
            actions.add(showMoreButton(plugin, player, nextReveal));
        }

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text("Homes")).build())
                .type(DialogType.multiAction(actions, null, 3)));
    }

    private static ActionButton showMoreButton(TrixSMPPlugin plugin, Player player, int nextReveal) {
        return ActionButton.builder(Component.text("Show More"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(build(plugin, player, nextReveal)), REUSABLE))
                .build();
    }

    private static ActionButton homeButton(TrixSMPPlugin plugin, Player player, Home home) {
        return ActionButton.builder(Component.text(home.name()))
                .tooltip(Component.text("Manage this home"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(ManageHomeMenu.build(plugin, player, home.name())), REUSABLE))
                .build();
    }

    private static ActionButton newHomeButton(TrixSMPPlugin plugin, Player player, int revealed) {
        return ActionButton.builder(Component.text("New Home", NamedTextColor.GREEN))
                .action(DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof Player p)) {
                        return;
                    }
                    HomeManager homeManager = plugin.getHomeManager();
                    String name = nextHomeName(homeManager.getHomes(p.getUniqueId()));
                    boolean created = homeManager.setHome(p.getUniqueId(), Home.fromLocation(name, p.getLocation()));
                    if (created) {
                        p.sendMessage(Component.text("Saved home '" + name + "'.", NamedTextColor.GREEN));
                    } else {
                        p.sendMessage(Component.text("You have reached the maximum number of homes.", NamedTextColor.RED));
                    }
                    audience.showDialog(build(plugin, player, revealed));
                }, REUSABLE))
                .build();
    }

    private static ActionButton lockedButton() {
        return ActionButton.builder(Component.text("Locked", NamedTextColor.RED))
                .tooltip(Component.text("Unlock more home slots by ranking up"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.sendMessage(Component.text("This home slot is locked.", NamedTextColor.RED)), REUSABLE))
                .build();
    }

    private static String nextHomeName(Map<String, Home> existing) {
        int n = 1;
        while (existing.containsKey("Home " + n)) {
            n++;
        }
        return "Home " + n;
    }
}
