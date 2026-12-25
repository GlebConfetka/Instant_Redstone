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

- [x] Repeater updates are executed immediately.
- [x] Comparator recalculation is scheduled exactly 1 game tick later so its input state can settle before it reads it.
- [x] Observer activation is executed immediately; its normal release tick is retained so the pulse remains visible.
- [x] A FIFO trampoline processes chained diode updates without recursive Java calls.
- [x] Duplicate pending updates are coalesced.
- [x] A hard per-drain limit stops pathological infinite update chains from taking down the game.
- [ ] Compile against the exact 26.2 game artifacts and verify mixin application.
- [ ] Run in-game timing and circuit regression tests.
- [ ] Extend synchronous execution to other redstone components with different semantics.

## Important behavior and limitations

"0 ms" here means **no intentional game-tick wait** for intercepted repeater updates and observer activation. Comparators intentionally wait 1 game tick. It does not mean zero CPU time, zero client-render latency, or guaranteed zero latency over a network.

The synchronous path currently targets repeaters and observer activation. Comparators deliberately retain a 1-game-tick recalculation delay because immediate execution can read stale input state. Observer release timing is intentionally preserved so the output pulse remains visible. Button hold duration, observer pulse width, torch burnout cooldown, and piston block-event processing are behavior timers rather than propagation latency; they are not blindly forced to zero.

A huge circuit can consume a large amount of server-thread time. The update-chain guard is there to prevent an infinite circuit from freezing the server indefinitely; it is not a performance optimization.

## Build

With JDK 25 installed:

```bash
gradle --no-daemon build
```

The JAR is generated in `build/libs/`.

## License

MIT. Unofficial project; not affiliated with Mojang or Microsoft.
