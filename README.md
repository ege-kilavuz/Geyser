<img src="https://geysermc.org/img/geyser-1760-860.png" alt="Geyser" width="600"/>

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Discord](https://img.shields.io/discord/613163671870242838.svg?color=%237289da&label=discord)](https://discord.gg/geysermc)
[![Crowdin](https://badges.crowdin.net/e/51361b7f8a01644a238d0fe8f3bddc62/localized.svg)](https://translate.geysermc.org/)

Geyser is a bridge between Minecraft: Bedrock Edition and Minecraft: Java Edition, closing the gap from those wanting to play true cross-platform.

> **Twilight fork (modified):** This repository is a modified fork of Geyser maintained by
> [ege-kilavuz](https://github.com/ege-kilavuz) for the [Twilight](https://github.com/siberanka/Twilight)
> project. It adds an optional `GeyserApi#refreshCustomContent()` API that lets Twilight publish new
> custom items, custom blocks, skulls, custom entity definitions and properties, and resource packs
> (including their sounds, textures, models and fonts) to new and reconnecting Bedrock sessions without
> restarting Geyser. Upstream Geyser behaviour is unchanged; plugins that do not call the new API are
> unaffected. See [Twilight fork changes](#twilight-fork-changes) below. This fork is not affiliated with
> or endorsed by GeyserMC.

Geyser is an [Open Collaboration](https://opencollaboration.dev/) project.

## What is Geyser?
Geyser is a proxy, bridging the gap between Minecraft: Bedrock Edition and Minecraft: Java Edition servers.
The ultimate goal of this project is to allow Minecraft: Bedrock Edition users to join Minecraft: Java Edition servers as seamlessly as possible. However, due to the nature of Geyser translating packets over the network of two different games, *do not expect everything to work perfectly!*

Special thanks to the DragonProxy project for being a trailblazer in protocol translation and for all the team members who have joined us here!

## Supported Versions

| Edition | Supported Versions                                                                                             |
|---------|----------------------------------------------------------------------------------------------------------------|
| Bedrock | 26.40 - 26.45, 26.50 - 26.52, 26.60 - 26.66, 26.70 - 26.71                                                     |
| Java    | 26.3 (For older versions, [see this guide](https://geysermc.org/wiki/geyser/supported-versions/))              |

## Setting Up
Take a look [here](https://geysermc.org/wiki/geyser/setup/) for how to set up Geyser.

## Links:
- Website: https://geysermc.org
- Docs: https://geysermc.org/wiki/geyser/
- Download: https://geysermc.org/download
- Discord: https://discord.gg/geysermc
- Donate: https://opencollective.com/geysermc
- Test Server: `test.geysermc.org` port `25565` for Java and `19132` for Bedrock

## What's Left to be Added/Fixed
- Near-perfect movement (to the point where anticheat on large servers is unlikely to ban you)
- Some Entity Flags

## What can't be fixed
There are a few things Geyser is unable to support due to various differences between Minecraft Bedrock and Java. For a list of these limitations, see the [Current Limitations](https://geysermc.org/wiki/geyser/current-limitations/) page.

## Compiling
1. Clone the repo to your computer
2. Navigate to the Geyser root directory and run `git submodule update --init --recursive`. This command downloads all the needed submodules for Geyser and is a crucial step in this process.
3. Run `gradlew build` and locate to `bootstrap/build` folder.


## Twilight fork changes

This fork adds a runtime custom-content refresh path used by Twilight:

- `GeyserApi#refreshCustomContent()` returns a `CompletableFuture<Void>` that rebuilds the
  Bedrock-facing custom content into a staged generation and, on success, publishes it atomically.
  Concurrent refresh requests are serialized; a failed build or validation leaves the active
  generation untouched and completes the future exceptionally.
- Every Bedrock session pins the generation it captured at login. Sessions joining or reconnecting
  afterwards receive the newly published content; connected sessions that are compatible with the
  new generation are migrated in place (see below), and only sessions whose client-visible content
  changed keep their pinned generation and need a reconnect.
- Refreshed catalogs: custom items and vanilla item overrides (all supported Bedrock protocol
  versions), custom blocks and block items, custom skulls, custom entity definitions and
  properties, and resource packs with their sounds, textures, models and fonts.
- Not supported by a refresh: non-vanilla Java item or block registry IDs and non-vanilla block
  state registrations. These fail the candidate build without replacing the active generation.
- `refreshCustomContent(Set<CustomContentScope>)` rebuilds only the requested scopes (`RESOURCE_PACKS`,
  `SKULLS`, `BLOCKS`, `ITEMS`, `ENTITIES`) with their dependencies and reuses the rest of the active
  generation, so a texture-only or entity-only change does not rebuild item mappings or pack snapshots.
- `refreshCustomContent()` and its scoped overload only publish for new and reconnecting sessions
  (`CustomContentUpdatePolicy.NEW_SESSIONS_ONLY`). Callers choose connected-session handling explicitly:
  `refreshCustomContent(Set<CustomContentScope>, CustomContentUpdatePolicy)` with
  `UPDATE_COMPATIBLE_SESSIONS` updates compatible sessions as part of publication, and
  `updateCustomContent(GeyserConnection)` updates one connection later.
- Connected sessions are compared only for their own Bedrock protocol: when the item/block mappings,
  tags, entity identifiers/properties and resource pack UUID+version for that protocol are unchanged,
  the session switches to the published generation on its event loop together with its pinned
  mappings (no reconnect and no chat notice). If only the resource pack changed for a connected,
  playing session, its generation is switched and the new pack is re-offered mid-session
  (`UpstreamPacketHandler.updateResourcePacks()`), so the client downloads and applies it without a
  reconnect. `customContentStale(GeyserConnection)` reports only the sessions that need a reconnect
  because their client-visible mappings or entity data changed.
- Staged pack snapshots are cleaned up after they are no longer pinned by any session or referenced by
  the active generation.

Build the Spigot plugin from this branch with:

```
git submodule update --init --recursive
gradlew :spigot:shadowJar
```

The output is `bootstrap/spigot/build/libs/Geyser-Spigot.jar`. On upstream Geyser, Twilight's
integration is absent and Twilight keeps its normal restart behaviour.

This fork remains licensed under the MIT License. Geyser is Copyright (c) 2019-2026 GeyserMC
and contributors; see [LICENSE](LICENSE). The original README and project links are kept below.

## Contributing
Any contributions are appreciated. Please feel free to reach out to us on [Discord](https://discord.gg/geysermc) if
you're interested in helping out with Geyser.

## Libraries Used:
- [Adventure Text Library](https://github.com/KyoriPowered/adventure)
- [CloudburstMC Bedrock Protocol Library](https://github.com/CloudburstMC/Protocol)
- [GeyserMC's Java Protocol Library](https://github.com/GeyserMC/MCProtocolLib)
- [TerminalConsoleAppender](https://github.com/Minecrell/TerminalConsoleAppender)
- [Simple Logging Facade for Java (slf4j)](https://github.com/qos-ch/slf4j)
