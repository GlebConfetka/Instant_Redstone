# Instant Redstone 2.0

Fabric mod for **Minecraft Java Edition 26.2**.

## Current development status

Version 2.0 starts by removing the built-in scheduled delay from redstone repeaters and comparators. Their delay is reduced to the minimum supported game-tick delay (**1 game tick**). Minecraft's normal tick scheduler does not provide a safe general-purpose 0 ms block update.

This is the first implementation milestone, not yet the complete instant-redstone system. Other redstone components will be handled in subsequent milestones after their update paths are verified.

## Requirements

- Minecraft Java Edition 26.2
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.161.2+26.2

## Build

Use Gradle 9.9.4 and JDK 25:

```bash
gradle build
```

The mod JAR is written to `build/libs/`.

## Current scope

- [x] Repeater scheduled delay reduced to 1 game tick
- [x] Comparator scheduled delay reduced to 1 game tick
- [ ] Verify behavior in a real 26.2 client/server
- [ ] Accelerate remaining redstone components without breaking their logic
- [ ] Add configurable modes and safety controls

## Important

Reducing a component's scheduled delay does not make the entire redstone network update in zero real time. Minecraft still processes block updates on its game tick loop. Large circuits may still cause server/client lag.

This project is unofficial and is not affiliated with Mojang or Microsoft.
