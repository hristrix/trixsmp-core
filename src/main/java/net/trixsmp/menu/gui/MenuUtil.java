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

import java.util.List;

public final class MenuUtil {

    private static final ClickCallback.Options REUSABLE = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .build();

    private MenuUtil() {
    }

    public static Dialog comingSoon(String featureName) {
        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(Component.text(featureName))
                        .body(List.of(DialogBody.plainMessage(
                                Component.text("This feature is still in development.", NamedTextColor.GRAY))))
                        .build())
                .type(DialogType.notice()));
    }

    public static ActionButton comingSoonButton(String label) {
        return ActionButton.builder(Component.text(label))
                .action(DialogAction.customClick((view, audience) ->
                        audience.showDialog(comingSoon(label)), REUSABLE))
                .build();
    }
}
