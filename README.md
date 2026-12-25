# Instant Redstone 2.0

A Fabric mod for **Minecraft Java Edition 26.2** targeting synchronous redstone propagation.

## Goal: 0 ms redstone logic delay

The project goal is to remove game-tick scheduling delays from redstone logic. Affected updates are executed synchronously on the server thread in the same call chain that schedules them. This is not a claim that CPU execution takes literally zero wall-clock milliseconds: computation still takes time, and Minecraft still sends world changes to clients through its normal networking/rendering pipeline.

## Requirements

- Minecraft Java Edition 26.2
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.161.2+26.2
- Gradle 9.9.4

## Current implementation milestone

- [x] Repeater and comparator scheduled updates are intercepted.
- [x] Their scheduled block logic is executed immediately in the same server-thread call chain.
- [x] A FIFO trampoline processes chained diode updates without recursive Java calls.
- [x] Duplicate pending updates are coalesced.
- [x] A hard per-drain limit stops pathological infinite update chains from taking down the game.
- [ ] Compile against the exact 26.2 game artifacts and verify mixin application.
- [ ] Run in-game timing and circuit regression tests.
- [ ] Extend synchronous execution to other redstone components with different semantics.

## Important behavior and limitations

"0 ms" here means **no intentional game-tick wait** for the intercepted repeater/comparator update. It does not mean zero CPU time, zero client-render latency, or guaranteed zero latency over a network.

This first synchronous path intentionally targets diodes (repeaters and comparators). It does not yet force buttons to release instantly, bypass observer pulse timing, or alter piston block-event processing. Those components need separate implementations so their intended pulse/hold behavior is not accidentally destroyed.

A huge circuit can consume a large amount of server-thread time. The update-chain guard is there to prevent an infinite circuit from freezing the server indefinitely; it is not a performance optimization.

## Build

With JDK 25 installed:

```bash
gradle --no-daemon build
```

The JAR is generated in `build/libs/`.

## License

MIT. Unofficial project; not affiliated with Mojang or Microsoft.
