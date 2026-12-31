# Development status

Last updated 31 December 2026.

**Status:** Working. There is no config screen yet.

## Testing

- 4.0.0 loaded a world on 1.20.1
- The current code builds in Docker (checked 31 December 2026)
- "Loaded a world" means the game started with the mod and entered a world. Each feature was not retested one by one

## Next steps

1. Add a config screen with Mod Menu and Cloth Config, and save it to a file
2. Add a key to turn refilling on or off

## Building

You need JDK 21. To build without installing Java, use Docker:

```bash
docker run --rm -v "$PWD":/project -w /project eclipse-temurin:21-jdk sh gradlew build --no-daemon
```

The mod is written to `build/libs/`. Files ending in `-sources.jar` are not for the `mods` folder.

The Minecraft, loader, Fabric API and mod versions are set in `gradle.properties`. Keep `depends` in `src/main/resources/fabric.mod.json` in line with them.

Settings are constants in `AutoRefillConfig.java`.
