<div align="center">

# EcoBits

**As many custom currencies as you want, next to your main economy.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoBits?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecobits)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoBits/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoBits/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/16908?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoBits/16908)
[![Players](https://img.shields.io/bstats/players/16908?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoBits/16908)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecobits) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Unlimited currencies.** Each has its own ID, symbol and number format.
- **Its own commands.** Players run `/crystals pay`, not a long admin command.
- **Spend it anywhere.** Works as a price in every eco plugin, and one currency can be registered with Vault.
- **Leaderboards and placeholders.** Built in for every currency.

## Buy

| | |
| --- | --- |
| **EcoBits** | [EcoHub](https://ecohub.wiki/resources/ecobits), [SpigotMC](https://www.spigotmc.org/resources/109967/), [BuiltByBit](https://builtbybit.com/resources/28875/) or [VoxelShop](https://polymart.org/resource/4125) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoBits and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecobits) covers everything. Good places to start:

- [How to Make a Currency](ecohub/ecobits/how-to-make-a-currency.md)
- [PlaceholderAPI](ecohub/ecobits/placeholderapi.md)
- [Commands and Permissions](ecohub/ecobits/commands-and-permissions.md)
- [Plugin Config](ecohub/ecobits/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoBits
cd EcoBits
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoBits:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoBits is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
