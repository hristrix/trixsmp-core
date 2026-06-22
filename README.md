# TrixSMP-Menu

Native in-game menu system for TrixSMP, built on Paper's [`Dialog`](https://docs.papermc.io/paper/dev/dialogs) API. Provides a pause-menu-style hub for Homes, Friends, Stats, and Settings, plus a per-player sidebar scoreboard — all wired together through a small modular framework that other plugins can extend.

## Features

- **Main Menu** (`/menu`) — a native dialog hub linking to every feature below, with placeholder "Coming Soon" entries for planned features (Auctions, Quick Buy, Orders, Shard Shop, Sell, Pay, Teleport, Leaderboards).
- **Homes** — set, teleport to, rename, delete, and pick an icon for up to a configurable number of homes per player. Commands: `/sethome`, `/home`, `/delhome`, `/homes`.
- **Friends** — follow/unfollow players, with relationship-aware filtering (All / Friends / Following / Followers, where *Friends* means a mutual follow). Each friend has a profile dialog (player head, online status, kills/deaths/playtime, balance if Vault is present) and, for mutual friends, an editable set of per-friend permissions (See Activity, See Transactions, Can Message, Can Teleport Request, Auto Accept TPAs, Can Pay You).
- **Stats** — view your own or another player's stats (kills, deaths, mob kills, playtime, blocks placed/broken, balance if Vault is present), with a search dialog to look up any player by name.
- **Settings** — an accordion-style settings menu for chat visibility scopes, PvP opt-out, and scoreboard display toggles.
- **Scoreboard** — a minimal, icon-led sidebar (💲 balance, ⚔ kills, ☠ deaths, ⌚ playtime) that refreshes on an interval and respects each player's settings.

## Requirements

- Paper (or a Paper-based fork) **1.21.6+** (built against `26.1.2.build.72-stable`)
- Java 25
- [Vault](https://github.com/MilkBowl/VaultAPI) (optional) — enables balance display in Stats, Friends, and the Scoreboard

## Building

```bash
mvn clean package
```

The built jar is output as `target/TrixSMP-Menu.jar`.

## Architecture

The plugin is organized as a small set of self-contained **modules**, each owning its own manager, listeners, commands, and scheduled tasks:

| Module | Owns |
|---|---|
| `HomesModule` | `HomeManager`, `/sethome` `/home` `/delhome` `/homes` |
| `FriendsModule` | `FriendManager` |
| `SettingsModule` | `SettingsManager`, chat/PvP/message-scope listeners |
| `StatsModule` | `StatsManager`, block place/break listeners, periodic save |
| `ScoreboardModule` | `PlayerScoreboardManager`, periodic refresh |
| `MenuModule` | `/menu` command |

`TrixSMPPlugin` registers each module in `onEnable()`; adding a new feature means writing one new `Module` implementation and registering it — nothing else in the plugin needs to change.

### Extending TrixSMP from another plugin

TrixSMP exposes a public API service, `TrixSMPApi`, registered through Bukkit's `ServicesManager` (the same pattern Vault uses for `Economy`):

```java
TrixSMPApi api = Bukkit.getServicesManager().load(TrixSMPApi.class);

HomeManager homes = api.getHomeManager();
FriendManager friends = api.getFriendManager();

// Hook your own feature into TrixSMP's module lifecycle:
api.registerModule(new MyModule());
```

Declare a `softdepend` (or `depend`) on `TrixSMP-Menu` in your plugin's `plugin.yml` so it loads first.

## License

Copyright © Hristrix. All rights reserved.
