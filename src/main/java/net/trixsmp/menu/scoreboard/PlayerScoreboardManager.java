package net.trixsmp.menu.scoreboard;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.trixsmp.menu.TrixSMPPlugin;
import net.trixsmp.menu.economy.EconomyService;
import net.trixsmp.menu.gui.MenuUtil;
import net.trixsmp.menu.settings.PlayerSettings;

/**
 * Each online player with the scoreboard enabled keeps one cached {@link Scoreboard}/
 * {@link Objective} pair for as long as they stay online. Periodic refreshes only update the
 * score values and custom names on that existing objective rather than recreating it - rebuilding
 * the whole sidebar every tick is what causes it to visibly flicker on the client.
 *
 * <p>Lines are deliberately icon-led ("💲 1.2K" rather than "Money: 1.2K") and framed by a thin
 * divider, keeping the sidebar compact instead of a wall of labelled text.
 */
public final class PlayerScoreboardManager {

    private static final String OBJECTIVE_NAME = "trixsmp_sidebar";

    private static final Component DIVIDER = Component.text("▬▬▬▬▬▬▬▬▬▬", NamedTextColor.DARK_GRAY);

    private final TrixSMPPlugin plugin;
    private final Map<UUID, Scoreboard> boards = new ConcurrentHashMap<>();

    public PlayerScoreboardManager(TrixSMPPlugin plugin) {
        this.plugin = plugin;
    }

    public void refresh(Player player) {
        PlayerSettings settings = plugin.getSettingsManager().get(player.getUniqueId());
        if (!settings.isScoreboardEnabled()) {
            clear(player);
            return;
        }

        Objective objective = objectiveFor(player);

        boolean anyStat = (settings.isScoreboardShowMoney() && EconomyService.isAvailable())
                || settings.isScoreboardShowKills()
                || settings.isScoreboardShowDeaths()
                || settings.isScoreboardShowPlaytime();

        setLine(objective, "top", 5, anyStat, () -> DIVIDER);
        setLine(objective, "money", 4, settings.isScoreboardShowMoney() && EconomyService.isAvailable(), () ->
                Component.text("💲 " + MenuUtil.formatCompact(EconomyService.getBalance(player)), NamedTextColor.GREEN));
        setLine(objective, "kills", 3, settings.isScoreboardShowKills(), () ->
                Component.text("⚔ " + MenuUtil.formatCompact(player.getStatistic(Statistic.PLAYER_KILLS)), NamedTextColor.YELLOW));
        setLine(objective, "deaths", 2, settings.isScoreboardShowDeaths(), () ->
                Component.text("☠ " + MenuUtil.formatCompact(player.getStatistic(Statistic.DEATHS)), NamedTextColor.RED));
        setLine(objective, "playtime", 1, settings.isScoreboardShowPlaytime(), () ->
                Component.text("⌚ " + MenuUtil.formatPlaytime(player.getStatistic(Statistic.PLAY_ONE_MINUTE)), NamedTextColor.AQUA));
        setLine(objective, "bottom", 0, anyStat, () -> DIVIDER);
    }

    public void refreshOnline() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            refresh(player);
        }
    }

    public void clear(Player player) {
        Scoreboard removed = boards.remove(player.getUniqueId());
        if (removed != null) {
            player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        }
    }

    private Objective objectiveFor(Player player) {
        Scoreboard scoreboard = boards.computeIfAbsent(player.getUniqueId(), id -> {
            Scoreboard created = Bukkit.getScoreboardManager().getNewScoreboard();
            Objective objective = created.registerNewObjective(OBJECTIVE_NAME, Criteria.DUMMY,
                    Component.text(player.getName(), NamedTextColor.GOLD));
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            player.setScoreboard(created);
            return created;
        });
        Objective objective = scoreboard.getObjective(OBJECTIVE_NAME);
        objective.displayName(Component.text(player.getName(), NamedTextColor.GOLD));
        return objective;
    }

    private static void setLine(Objective objective, String key, int score, boolean visible, Supplier<Component> text) {
        if (!visible) {
            objective.getScoreboard().resetScores(key);
            return;
        }
        Score entry = objective.getScore(key);
        entry.setScore(score);
        entry.customName(text.get());
        entry.numberFormat(NumberFormat.blank());
    }
}
