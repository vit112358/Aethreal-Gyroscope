# Balanced Flight Reimagined

A Minecraft Forge mod for 1.20.1 that adds the **Aetheric Gyroscope** — a block that connects to [Create](https://www.curseforge.com/minecraft/mc-mods/create)'s kinetic network and grants creative flight to nearby players.

> I'm experimenting with Java and Minecraft modding. This is a personal project to learn the Forge modding ecosystem.

---

## How it works

Place the Aetheric Gyroscope and connect it to a Create kinetic network. Players within range gain the ability to fly — the radius scales with RPM (1 RPM = 1 block, up to 256 blocks). When the block loses power or is broken, flight is revoked.

## Dependencies

| Mod | Version |
|-----|---------|
| Minecraft | 1.20.1 |
| Forge | 47.2.21 |
| Create | 0.5.1.f |

## Building

```bash
./gradlew build
```

Output: `build/libs/balancedflight-1.0.0.jar`

## Status

Work in progress. Gameplay is functional; visuals and balance are still being tweaked.