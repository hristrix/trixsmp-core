# TrixSMP-Menu

This is the plugin behind TrixSMP's in-game menu — the thing that pops up when you hit escape (well, a custom version of it) instead of the vanilla pause screen. It's built entirely on Paper's native `Dialog` API, so there's no inventory-GUI hacks or resource pack required to get it running.

Right now it covers Homes, Friends, Stats, and Settings, plus a sidebar scoreboard. A few menu entries (Auctions, Quick Buy, Shard Shop, etc.) are still just "Coming Soon" placeholders — they're on the roadmap but not built yet.

## What's actually in here

**Main Menu** — `/menu` opens the hub, everything else hangs off it.

**Homes** — `/sethome`, `/home`, `/delhome`, `/homes`. You get a limited number of home slots (more unlock as you rank up), and each home can be renamed and given a custom icon from the menu.

**Friends** — follow people, and if they follow you back you're "friends" (mutual follow). The friends list can be filtered by All / Friends / Following / Followers. Clicking someone shows their head, online status, and stats, and if you're mutual friends you can also edit a handful of permissions for them specifically — whether they can message you, send teleport requests, see your activity, etc.

**Stats** — your own stats or anyone else's: kills, deaths, mob kills, playtime, blocks placed/broken, and balance if Vault is installed.

**Settings** — chat visibility, PvP opt-out, and what shows up on your scoreboard.

**Scoreboard** — kept deliberately minimal, just icons + numbers (💲 balance, ⚔ kills, ☠ deaths, ⌚ playtime), refreshing on a timer.

## Running it

You need Paper 1.21.6+ (developed against `26.1.2.build.72-stable`) and Java 25. Vault is optional — if it's installed, balances show up in Stats/Friends/Scoreboard, otherwise that line just doesn't render.

To build:

```bash
mvn clean package
```

Jar comes out as `target/TrixSMP-Menu.jar`.

## How it's put together

Each feature lives in its own `Module` (`HomesModule`, `FriendsModule`, `SettingsModule`, `StatsModule`, `ScoreboardModule`, `MenuModule`), and each module owns everything it needs — its manager, its listeners, its commands, its scheduled tasks. `TrixSMPPlugin` just registers them in `onEnable()` and that's it. Wanted to avoid the classic plugin-class-that-does-everything problem, so if a new feature gets added later it should just be a new module, not edits scattered across the existing ones.

If you're writing a separate plugin and want to hook into this one, there's a `TrixSMPApi` service registered through Bukkit's `ServicesManager`, same pattern Vault uses for `Economy`:

```java
TrixSMPApi api = Bukkit.getServicesManager().load(TrixSMPApi.class);

HomeManager homes = api.getHomeManager();
FriendManager friends = api.getFriendManager();

// or register your own module so TrixSMP manages its lifecycle too
api.registerModule(new MyModule());
```

Just remember to softdepend (or depend) on `TrixSMP-Menu` in your `plugin.yml` so it's loaded before your plugin tries to grab the service.

---

Copyright © Hristrix. All rights reserved.
