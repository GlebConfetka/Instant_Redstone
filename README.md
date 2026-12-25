# Instant Redstone 1.0.1

A Fabric mod for **Minecraft Java Edition 26.2** that executes selected redstone block scheduled updates synchronously on the server thread.

## Features

- Repeaters and comparators: scheduled updates are executed immediately.
- Observers: activation is immediate; the vanilla release tick is retained so the pulse remains visible.
- Redstone torches (including wall torches): scheduled state changes are executed immediately.
- Normal and sticky pistons: scheduled extension/retraction work is executed immediately.
- Redstone lamps: scheduled turn-off work is executed immediately.
- Copper bulbs: included in the instant-update scheduler for any scheduled block update.
- A FIFO trampoline processes chained updates iteratively rather than recursively.
- Duplicate pending updates are coalesced.
- A per-drain safety limit stops pathological infinite update chains.

## Important limitations

- Sculk sensor vibration travel is not yet made instantaneous. Its vanilla vibration listener and cooldown timing are intentionally left unchanged; forcing all sensor timers to zero would break pulse/cooldown behavior.
- Copper bulbs normally react through neighbor updates rather than a scheduled tick, so their state change is already handled by Minecraft's immediate neighbor-update path. The scheduler whitelist does not itself accelerate that path.
- “Instant” means the supported scheduled block update is run immediately when scheduled. CPU execution still takes time. Large feedback circuits can cause heavy server-thread load.

## Requirements

- Minecraft Java Edition 26.2
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.161.2+26.2
- Gradle 9.9.4

## Source code

[Instant Redstone — GitHub source repository](https://github.com/GlebConfetka/Instant_Redstone)

## Build

With JDK 25 installed:

```bash
gradle --no-daemon build
```

The JAR is generated in `build/libs/`.

## License

MIT. Unofficial project; not affiliated with Mojang or Microsoft.
