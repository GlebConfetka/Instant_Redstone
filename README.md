# Instant Redstone 1.0.0

A Fabric mod for **Minecraft Java Edition 26.2** that makes repeater, comparator, and observer activation updates run synchronously on the server thread.

## First working release

Version **1.0.0** is the first working release of Instant Redstone. It is based on the build that was tested in-game and confirmed to work. Later experimental changes are not included in this release.

## Features

- Repeater updates are executed immediately instead of waiting for scheduled game ticks.
- Comparator updates are also executed immediately.
- Observer activation is executed immediately; its normal release tick is retained so the pulse remains visible.
- A FIFO trampoline processes chained diode updates iteratively rather than recursively.
- Duplicate pending updates are coalesced.
- A hard per-drain limit stops pathological infinite update chains from running indefinitely.

**Note:** "Instant" means no intentional game-tick scheduling delay for the supported updates. CPU execution still takes time. Very large feedback circuits can consume substantial server-thread time, and the update-chain guard may stop an excessive update chain.

## Requirements

- Minecraft Java Edition 26.2
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.161.2+26.2
- Gradle 9.9.4

## Source code

The complete source code, build scripts, and issue history are available here:

**[Instant Redstone — GitHub source repository](https://github.com/GlebConfetka/Instant_Redstone)**

## Build

With JDK 25 installed:

```bash
gradle --no-daemon build
```

The JAR is generated in `build/libs/`.

## License

MIT. Unofficial project; not affiliated with Mojang or Microsoft.
