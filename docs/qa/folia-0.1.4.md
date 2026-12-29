# Female Gender Paper 0.1.4 – Folia verification

**794/794 assertions on 17 real dedicated server builds**: all 12 available compatible Folia builds (565/565) and 5 Paper regression builds (229/229). Each run includes a fresh synthetic world, actual TCP connections, independent player groups, full server shutdown, and restart using the persisted data. Exact server and plugin hashes are recorded in [tested-builds.json](../../folia/qa/tested-builds.json).

| Platform | Minecraft | Official build/channel | Java | Assertions |
| --- | --- | --- | --- | --- |
| Folia | 1.20.1 | 17 (ALPHA) | 17 | 45/45 |
| Folia | 1.20.2 | 20 (ALPHA) | 17 | 45/45 |
| Folia | 1.20.4 | 31 (ALPHA) | 17 | 45/45 |
| Folia | 1.20.6 | 6 (ALPHA) | 21 | 45/45 |
| Folia | 1.21.4 | 6 (ALPHA) | 21 | 45/45 |
| Folia | 1.21.5 | 12 (ALPHA) | 21 | 45/45 |
| Folia | 1.21.6 | 6 (STABLE) | 21 | 45/45 |
| Folia | 1.21.8 | 6 (STABLE) | 21 | 45/45 |
| Folia | 1.21.11 | 14 (STABLE) | 21 | 52/52 |
| Folia | 26.1.2 | 8 (STABLE) | 25 | 51/51 |
| Folia | 26.2 | 7 (BETA) | 25 | 51/51 |
| Folia | 26.3 | 31 (STABLE) | 25 | 51/51 |
| Paper | 1.20.1 | 196 (STABLE) | 17 | 42/42 |
| Paper | 1.21.4 | 232 (STABLE) | 21 | 42/42 |
| Paper | 1.21.11 | 133 (STABLE) | 21 | 49/49 |
| Paper | 26.1.2 | 74 (STABLE) | 25 | 48/48 |
| Paper | 26.4.1 | 94 (BETA) | 25 | 48/48 |

## Exact tested JARs

- `female-gender-paper-0.1.4-folia-1.20-1.21.jar`: 14,223 bytes, SHA-256 `3b0733e4d1165078dd0646d49baa6ce2e29c890f3d9f3e224d3b35bd020b191d`.
- `female-gender-paper-0.1.4-folia-26.x.jar`: 17,278 bytes, SHA-256 `9590eebc368a620ef54801ffde5974ae6242b3b52d04fb9e9ce2cd93d4c95688`.

The legacy JAR has Java 17 class files; each server was run on its required Java version. The 26.x JAR uses Java 25. The two JARs must not be installed together.

## Network tests

Five protocol clients join through a real network login: an actor and target in each of two distant groups, plus a vanilla client. The test-only FgmQA helper teleports them to actual synthetic test blocks and checks region ownership using Folia's region API. It does not construct synthetic plugin-message events. Both pairs send profile and gesture packets independently; the test verifies the exact received bytes.

Assertions include profile decoding and owner UUID validation; unmodded clients do not receive model/gesture packets; targeted pats reach only valid visible in-range recipients; malformed, unregistered, blocked-by-wall and foreign-region requests are rejected; hidden profiles are not leaked; the latest profile is replayed on reveal and migration, including travelling from another region; opt-out produces reduced fallback, survives reconnect and restart, and can be re-enabled without reconnecting. The final rapid update is sent, allowed to arrive before disconnect, and persisted even if coalesced. The restart test checks both saved profile bytes and the targeted-pat preference.

The 1.21.11 test also verifies the play-stage HELLO response, and 26.x verifies the configuration-stage HELLO exchange. The actual graphical Fabric client was not launched. Profiles are tested with raw authenticated-by-session payloads over an isolated offline-mode server; online-mode UUID authentication, visual rendering, PatPat integration and third-party protection plugins were not tested.

## Matching public client releases examined

- 1.20.1: [FGM 3.0.1](https://modrinth.com/mod/female-gender/version/nYZ0oktX)
- 1.20.2 / 1.20.4 / 1.20.6: [3.2.1 (1.20.2)](https://modrinth.com/mod/female-gender/version/boFXbHzM), [3.2.1 (1.20.4)](https://modrinth.com/mod/female-gender/version/aV0Iv9GH), [3.2.1 (1.20.6)](https://modrinth.com/mod/female-gender/version/VIDqkPkA)
- 1.21.4: [4.3.3](https://modrinth.com/mod/female-gender/version/T31mEfNe)
- 1.21.5 and 1.21.6/1.21.8: [4.3.4 (1.21.5)](https://modrinth.com/mod/female-gender/version/Z8Fpc7Bt), [4.3.4 (1.21.6–1.21.8)](https://modrinth.com/mod/female-gender/version/Z3yx6MPE)
- 1.21.11: [5.0.0-Beta.3](https://modrinth.com/mod/female-gender/version/W7WJBV1r)
- 26.1.2: [5.1.0](https://modrinth.com/mod/female-gender/version/jnoXV94n), [5.1.1](https://modrinth.com/mod/female-gender/version/mi6CZXJO)
- 26.2: [5.1.0](https://modrinth.com/mod/female-gender/version/kGufRJhA), [5.1.1](https://modrinth.com/mod/female-gender/version/9M1uvb9n)
- 26.3: [5.1.0](https://modrinth.com/mod/female-gender/version/OvOq6gZ6), [5.1.1](https://modrinth.com/mod/female-gender/version/SiyFprBs)

The package channels and codecs were inspected from the official Modrinth artifacts, with SHA-512 verified on download. The 3.2.1 legacy profile variants carry the same 33-byte field sequence; 4.3.3/4.3.4 fixed codec class bytes match; modern serverbound sync classes match across the inspected 5.1.0/5.1.1 releases. The original Paper codecs were preserved by format. This is packet/protocol compatibility evidence, not a visual client integration test.

No official Folia builds were available for 26.4 or 26.4.1. The Paper 26.4.1 compatibility check is not a Folia claim. Existing Paper/Purpur/Spigot releases and sources have not been removed or replaced.

## Reproduction

See [QA source and instructions](../../folia/qa/README.md), [individual assertion transcripts](../../folia/qa/test-results/), and [server and plugin hashes](../../folia/qa/tested-builds.json).
