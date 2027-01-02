# Female Gender Paper

Female Gender Paper lets players using [Female Gender Mod](https://modrinth.com/mod/female-gender) see each other's model settings on a Paper or Folia server. The plugin saves profiles by UUID so other players can still see those settings after a reconnect or server restart. It works in online and offline mode as long as each player keeps the same UUID.

## Additional Paper and Leaf ports (0.1.5)

The new [Paper/Leaf ports](paper/) extend compatibility to older and previously missing Fabric FGM protocols. The separate 26.x build retains the existing configuration-stage handshake and adds tested Leaf support. Use only a build explicitly listed in the [QA matrix](docs/qa/paper-leaf-0.1.5.md); Leaf has no official builds for some Minecraft versions available on Paper. Older published Paper/Folia releases remain available.

## Folia support (0.1.5)

Download the two Folia builds on [Modrinth](https://modrinth.com/plugin/female-gender-paper/versions). Put only the JAR that matches your Minecraft server version in `plugins`.

| Folia Minecraft | Matching Female Gender Mod (Fabric) | JAR | Java |
| --- | --- | --- | --- |
| 1.19.4 | 3.0.1 | 1.19–1.21 | 17 |
| 1.20.1 | 3.0.1 | 1.19–1.21 | 17 |
| 1.20.2, 1.20.4 | 3.2.1 | 1.19–1.21 | 17 |
| 1.20.6 | 3.2.1 | 1.19–1.21 | 21 |
| 1.21.4 | 4.3.3 | 1.19–1.21 | 21 |
| 1.21.5, 1.21.6, 1.21.8 | 4.3.4 | 1.19–1.21 | 21 |
| 1.21.11 | 5.0.0-Beta.3 | 1.19–1.21 | 21 |
| 26.1.2, 26.2, 26.3 | 5.1.0 / 5.1.1 | 26.x | 25 |
| 26.4.1 | 5.1.1 | 26.x | 25 |

The plugin keeps the original profile formats and player UUID storage. On Folia, profile and gesture work runs only on the owning player tick region. Profiles are replayed when players begin tracking one another, including moving between regions; player visibility and targeted-pat consent are respected. PatPatFGM is optional and requires a matching add-on version. The original Paper, Purpur and Spigot downloads remain available; do not install both JARs. There is no official downloadable Folia build for 26.4; 26.4.1 is an upstream Alpha build. No official Folia builds were found for 1.18.2, 1.19.2, 1.21.1, 1.21.7, 1.21.9 or 1.21.10.

All fourteen Folia builds listed above passed 666 real dedicated-server assertions, including two separate regions and reconnect/restart persistence. The original published FGM 26.4.1 codec also passed three encode/decode checks. See [Folia 0.1.5 QA results](docs/qa/folia-0.1.5.md). The public Fabric client packages were inspected for the matching wire formats; these tests use TCP protocol clients, not the graphical game or a running Fabric mod.

## Downloads (Paper)

| Minecraft | Plugin | Tested Paper build | Java |
| --- | --- | --- | --- |
| 1.20.1 | [0.1.3 (source build)](ports/1.20.1/) | 196 | 17 |
| 1.21.4 | [0.1.2](https://github.com/AdminDDM/female-gender-paper/releases/download/v1.0/female-gender-paper-0.1.2-paper-1.21.4.jar) | 232 | 21 |
| 1.21.7 | [0.1.2](https://github.com/AdminDDM/female-gender-paper/releases/download/v1.0/female-gender-paper-0.1.2-paper-1.21.7.jar) | 32 | 21 |
| 1.21.11 | [0.1.2](https://github.com/AdminDDM/female-gender-paper/releases/download/v1.0/female-gender-paper-0.1.2-paper-1.21.11.jar) | 132 | 21 |
| 26.1.2 | [0.1.0](https://github.com/AdminDDM/female-gender-paper/releases/download/v1.0/female-gender-paper-0.1.0-paper-26.1.2.jar) | 74 | 25 |
| 26.2 | [0.1.1](https://github.com/AdminDDM/female-gender-paper/releases/download/v1.0/female-gender-paper-0.1.1-paper-26.2.jar) | 135 | 25 |
| 26.3 | [0.1.2](https://github.com/AdminDDM/female-gender-paper/releases/download/v1.0/female-gender-paper-0.1.2-paper-26.3.jar) | 273 | 25 |
| 26.4 / 26.4.1 | [0.1.3 (source build)](ports/26.4/) | 71 / 84 (alpha) | 25 |

The separate 1.20.1 build supports the legacy FGM Fabric 3.0.1 profile format. See [1.20.1 QA notes](docs/qa/1.20.1.md).

The 26.4 / 26.4.1 build is a single JAR for both versions, tested on the listed experimental Paper builds. See [QA notes](docs/qa/26.4-26.4.1.md).

## Installation

1. Put one plugin JAR in the server's `plugins` folder, matching your server version, and restart the server. Use the Java version listed above.
2. Players who want to share or see model settings need Female Gender Mod on their Fabric clients. Use the matching Fabric build from the [client compatibility table](https://github.com/AdminDDM/patpat-fgm#installation-and-compatible-versions). Players without the mod can still join.

## PatPatFGM support

The plugin also relays targeted pats between clients running [PatPatFGM Support](https://github.com/AdminDDM/patpat-fgm). Use the matching Fabric add-on: **0.1.7** on 1.20.1 with FGM 3.0.1 and PatPat 1.3.1, **0.1.7** on 26.4 and 26.4.1 with FGM 5.1.1 and PatPat 1.3.3, **0.1.5** on 26.1.2 and 26.2, or **0.1.4** on the older listed versions. The [client compatibility table](https://github.com/AdminDDM/patpat-fgm#installation-and-compatible-versions) links the matching Female Gender Mod and PatPat builds. PatPatFGM Support is optional for appearance sync.

On 1.20.1 and 26.4 / 26.4.1, open **PatPatFGM Support Settings** through Mod Menu or assign **Open PatPatFGM settings** in Options → Controls → Key Binds. Disable incoming targeted pats there; the hand animation and sound have independent client-side controls.

On 1.21.4 through 26.3, to stop other players using targeted pats on you, assign **Toggle Targeted Pats** in Minecraft's **Options → Controls → Key Binds → PatPatFGM Support**. On 1.21.11, look under **Gameplay** instead. When it's off, an attempted targeted pat falls back to a normal PatPat gesture. Turning it back on works without reconnecting. The toggle is kept on the client and the server records it per player, so it remains off when you reconnect with the same settings.

Install the separate [PatPat plugin](https://modrinth.com/plugin/patpat) matching your Minecraft version if you also want normal PatPat gestures to sync. The optional normal-gesture plugin is not supplied by Female Gender Paper; verify that its own build supports your server version. For 1.20.1, the [PatPat 1.2.5 plugin](https://modrinth.com/plugin/patpat/version/5GCMlK4e) declares Paper 1.20.1 support.

## Saved profiles

Profiles are stored in `plugins/FemaleGenderPaper/profiles/`, one file per player UUID. The targeted-pats preference is stored in the server's player data, not in the profile files. If upgrading from PatPatFGMBridge, stop the server, remove the old JAR and copy `plugins/PatPatFGMBridge/profiles/` to the new data folder. The plugin does not share profiles across servers. Back up profiles before upgrading Minecraft: older Female Gender Mod versions use a different profile format.

## Build from source

For Folia, expand official Folia 1.19.4 and 26.1.2 server JARs using their required JVMs and `-Dpaperclip.patchonly=true`. Set `JAVA_HOME` to JDK 25 and run `bash folia/build.sh /path/to/expanded-folia-1.19.4 /path/to/expanded-folia-26.1.2`. The two builds are placed in `folia/dist/`. The QA harness is under [`folia/qa`](folia/qa/).

For the existing Paper builds, use the JDK and exact Paper build listed above. Run the root build script for 26.1.2 or the script under `ports/<minecraft>/` for other versions. For example:

```sh
bash build.sh /path/to/paper-26.1.2-74.jar
bash ports/1.20.1/build.sh /path/to/paper-1.20.1-196.jar
bash ports/1.21.7/build.sh /path/to/paper-1.21.7-32.jar
bash ports/26.3/build.sh /path/to/paper-26.3-273.jar
bash ports/26.4/build.sh /path/to/paper-26.4-71.jar
# Alternatively: bash ports/26.4/build.sh /path/to/paper-26.4.1-84.jar
```

Each script puts its JAR in the `dist` folder beside the script.

## License

[MIT](LICENSE)
