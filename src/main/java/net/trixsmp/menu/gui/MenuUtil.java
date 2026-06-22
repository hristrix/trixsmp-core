package net.trixsmp.menu.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.List;
import java.util.Locale;

public final class MenuUtil extends BaseMenu {

    private MenuUtil() {
    }

    public static Dialog comingSoon(String featureName) {
        return dialog(Component.text(featureName),
                List.of(DialogBody.plainMessage(
                        Component.text("This feature is still in development.", NamedTextColor.GRAY))),
                DialogType.notice());
    }

    public static ActionButton comingSoonButton(String label) {
        return ActionButton.builder(Component.text(label))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(comingSoon(label)), REUSABLE))
                .build();
    }

    public static String formatCompact(double value) {
        double absolute = Math.abs(value);
        if (absolute >= 1_000_000_000) {
            return String.format(Locale.ROOT, "%.1fB", value / 1_000_000_000);
        }
        if (absolute >= 1_000_000) {
            return String.format(Locale.ROOT, "%.1fM", value / 1_000_000);
        }
        if (absolute >= 1_000) {
            return String.format(Locale.ROOT, "%.1fK", value / 1_000);
        }
        return String.format(Locale.ROOT, "%.0f", value);
    }

    public static String formatPlaytime(long ticks) {
        long totalMinutes = ticks / 20 / 60;
        long days = totalMinutes / (24 * 60);
        long hours = totalMinutes / 60 % 24;
        long minutes = totalMinutes % 60;
        if (days > 0) {
            return days + "d " + hours + "h " + minutes + "m";
        }
        return hours + "h " + minutes + "m";
    }
}
