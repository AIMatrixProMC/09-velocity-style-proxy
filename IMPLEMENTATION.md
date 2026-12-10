# Implementation Notes

## What works now

- Maven project targeting Java 21 and the Velocity API `3.4.0-SNAPSHOT` (`provided`).
- `@Plugin` entry point (`ProxyPlugin`) subscribes to `ProxyInitializeEvent` and logs when the proxy is ready.
- `/lobby` connects the executing player to a backend named in the plugin's `config.properties`
  (`lobby-server=lobby` by default). It reports missing servers, already-connected players, and failed connects.
- `/proxyinfo` lists every server registered in `velocity.toml`, including player count, address, and which one is the lobby.
- On first start the plugin writes `plugins/portfoliolobby/config.properties` in the proxy data directory.
- `velocity-plugin.json` is packaged in the jar, so the plugin loads with no extra build plugin.

## What is intentionally not here yet

- No custom Netty listener: Velocity already implements the handshake/login/config/play state machine.
- No `player_info` forwarding implementation of our own; this starter relies on Velocity's modern forwarding.
- No Redis bus, queue, health checker, or metrics endpoint yet.

## Next 5 steps (from the README)

1. Add a `ServerPreConnectEvent` listener that denies or redirects connections based on a configurable allow-list.
2. Add `/server <name>` and `/hub` aliases with a drain-then-connect flow, reusing `LobbyCommand`'s connection code.
3. Implement a `portfolio:session` plugin-message channel to carry UUID/username/skin context to backends.
4. Add a Redis pub/sub bus (`proxy:bus`) for join/leave/staff-alert events, with an in-memory fallback for local runs.
5. Add a backend health checker plus a priority queue that admits waiting players when capacity is reported.

## Build

```bash
mvn package
```

Copy `target/velocity-lobby-plugin.jar` into the proxy's `plugins/` directory.

## Run

1. Start Velocity with a `velocity.toml` that contains at least one `[servers]` entry named `lobby`.
2. Drop the jar in `plugins/` and restart the proxy.
3. Connect a client and run `/proxyinfo`, then `/lobby`.
