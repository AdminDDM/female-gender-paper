# Female Gender Paper

Female Gender Paper lets players using [Female Gender Mod](https://modrinth.com/mod/female-gender) see each other's model settings on a Paper server. The plugin saves profiles by UUID so other players can still see those settings after a reconnect or server restart. It works in online and offline mode as long as each player keeps the same UUID.

## Downloads

| Minecraft | Plugin | Tested Paper build |
| --- | --- | --- |
| 26.1.2 | [0.1.0](dist/female-gender-paper-0.1.0-paper-26.1.2.jar?raw=true) | 74 |
| 26.2 | [0.1.1](dist/female-gender-paper-0.1.1-paper-26.2.jar?raw=true) | 135 |

## Installation

1. Put the matching plugin JAR in the server's `plugins` folder and restart Paper. Both builds require Java 25.
2. Players who want to share or see model settings need Female Gender Mod on their Fabric clients. Version 5.0.0 was tested for both Minecraft versions. Players without the mod can still join.

## PatPatFGM support

The plugin also relays special gestures between clients running [PatPatFGM Support](https://github.com/AdminDDM/patpat-fgm). This is optional and is not required for profile sync. Install the separate [PatPat plugin](https://modrinth.com/plugin/patpat) if you also want normal PatPat gestures to sync.

## Saved profiles

Profiles are stored in `plugins/FemaleGenderPaper/profiles/`, one file per player UUID. If upgrading from PatPatFGMBridge, stop the server, remove the old JAR and copy `plugins/PatPatFGMBridge/profiles/` to the new data folder. The plugin does not share profiles across Paper servers.

## Build from source

Use JDK 25 and the exact Paper build listed above.

```sh
bash build.sh /path/to/paper-26.1.2-74.jar
bash ports/26.2/build.sh /path/to/paper-26.2-135.jar
```

Each script puts its JAR in the `dist` folder beside the script.

## License

[MIT](LICENSE)
