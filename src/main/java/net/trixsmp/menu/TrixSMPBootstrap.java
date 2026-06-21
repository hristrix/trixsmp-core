package net.trixsmp.menu;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.DialogKeys;
import io.papermc.paper.registry.keys.tags.DialogTagKeys;
import io.papermc.paper.tag.TagEntry;
import net.kyori.adventure.key.Key;
import net.trixsmp.menu.gui.MainMenu;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public final class TrixSMPBootstrap implements PluginBootstrap {

    public static final Key MAIN_DIALOG_KEY = Key.key("trixsmp", "trix_smp_menu");

    @Override
    public void bootstrap(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(RegistryEvents.DIALOG.compose().newHandler(event -> {
            event.registry().register(DialogKeys.create(MAIN_DIALOG_KEY), MainMenu::configure);
        }));

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.preFlatten(RegistryKey.DIALOG), event ->
                event.registrar().addToTag(
                        DialogTagKeys.PAUSE_SCREEN_ADDITIONS,
                        List.of(TagEntry.valueEntry(DialogKeys.create(MAIN_DIALOG_KEY)))
                ));
    }

    @Override
    public JavaPlugin createPlugin(PluginProviderContext context) {
        return new TrixSMPPlugin();
    }
}
