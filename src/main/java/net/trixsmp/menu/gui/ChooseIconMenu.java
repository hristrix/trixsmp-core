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
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ChooseIconMenu {

    private static final ClickCallback.Options REUSABLE = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .build();

    private static final int MAX_RESULTS = 21;

    private static final Material[] DEFAULT_ICONS = {
            Material.OAK_DOOR, Material.RED_BED, Material.GRASS_BLOCK, Material.CHEST,
            Material.DIAMOND, Material.EMERALD, Material.NETHER_STAR, Material.ENDER_PEARL, Material.BEACON,
            Material.COMPASS, Material.MAP, Material.BOOK, Material.ANVIL, Material.FURNACE,
            Material.CRAFTING_TABLE, Material.ENCHANTING_TABLE, Material.BREWING_STAND, Material.LANTERN,
            Material.TORCH, Material.CAMPFIRE, Material.BELL,
    };

    private ChooseIconMenu() {
    }

    public static Dialog build(TrixSMPPlugin plugin, Player player, String homeName) {
        return build(plugin, player, homeName, "");
    }

    private static Dialog build(TrixSMPPlugin plugin, Player player, String homeName, String query) {
        List<Material> matches = matchingIcons(query);

        List<ActionButton> actions = new ArrayList<>();
        actions.add(searchButton(plugin, player, homeName, query));
        for (Material material : matches) {
            actions.add(iconButton(plugin, player, homeName, material));
        }

        String resultsLabel = matches.size() >= MAX_RESULTS
                ? "Showing first " + MAX_RESULTS + " results"
                : matches.size() + " result(s)";

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text("Choose Icon"))
                        .body(List.of(DialogBody.plainMessage(Component.text(resultsLabel, NamedTextColor.GRAY))))
                        .build())
                .type(DialogType.multiAction(actions, null, 3)));
    }

    private static List<Material> matchingIcons(String query) {
        if (query.isEmpty()) {
            return List.of(DEFAULT_ICONS);
        }
        String needle = query.toLowerCase(Locale.ROOT).replace(' ', '_');
        List<Material> matches = new ArrayList<>();
        for (Material material : Material.values()) {
            if (!material.isItem() || material.isAir() || material.isLegacy()) {
                continue;
            }
            if (material.name().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(material);
                if (matches.size() >= MAX_RESULTS) {
                    break;
                }
            }
        }
        return matches;
    }

    private static ActionButton searchButton(TrixSMPPlugin plugin, Player player, String homeName, String query) {
        return ActionButton.builder(Component.text(query.isEmpty() ? "Search" : "Search: " + query))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(searchDialog(plugin, player, homeName, query)), REUSABLE))
                .build();
    }

    private static Dialog searchDialog(TrixSMPPlugin plugin, Player player, String homeName, String currentQuery) {
        ActionButton apply = ActionButton.builder(Component.text("Search"))
                .action(DialogAction.customClick((view, audience) -> {
                    String query = view.getText("query");
                    audience.showDialog(build(plugin, player, homeName, query == null ? "" : query.trim()));
                }, REUSABLE))
                .build();
        ActionButton clear = ActionButton.builder(Component.text("Clear"))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(build(plugin, player, homeName, "")), REUSABLE))
                .build();

        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text("Search Icons"))
                        .inputs(List.of(DialogInput.text("query", Component.text("Item name"))
                                .initial(currentQuery)
                                .build()))
                        .build())
                .type(DialogType.multiAction(List.of(apply, clear), null, 2)));
    }

    private static ActionButton iconButton(TrixSMPPlugin plugin, Player player, String homeName, Material material) {
        return ActionButton.builder(Component.text(prettyName(material)))
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player p) {
                        plugin.getHomeManager().changeIcon(p.getUniqueId(), homeName, material);
                    }
                    audience.showDialog(ManageHomeMenu.build(plugin, player, homeName));
                }, REUSABLE))
                .build();
    }

    private static String prettyName(Material material) {
        String[] parts = material.name().split("_");
        StringBuilder name = new StringBuilder();
        for (String part : parts) {
            name.append(part.charAt(0)).append(part.substring(1).toLowerCase(Locale.ROOT)).append(' ');
        }
        return name.toString().trim();
    }
}
