package net.trixsmp.menu.gui;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;

public abstract class BaseMenu {

    protected static final ClickCallback.Options REUSABLE = ClickCallback.Options.builder()
            .uses(ClickCallback.UNLIMITED_USES)
            .build();

    protected BaseMenu() {
    }

    protected static Dialog dialog(Component title, DialogType type) {
        return dialog(title, null, null, type);
    }

    protected static Dialog dialog(Component title, List<DialogBody> body, DialogType type) {
        return dialog(title, body, null, type);
    }

    protected static Dialog dialog(Component title, List<DialogBody> body, List<DialogInput> inputs, DialogType type) {
        return Dialog.create(factory -> {
            var base = DialogBase.builder(title);
            if (body != null) {
                base.body(body);
            }
            if (inputs != null) {
                base.inputs(inputs);
            }
            factory.empty().base(base.build()).type(type);
        });
    }

    protected static ItemStack skullItem(OfflinePlayer target) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();
        meta.setOwningPlayer(target);
        item.setItemMeta(meta);
        return item;
    }
}
