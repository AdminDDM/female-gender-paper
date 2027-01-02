# Female Gender Paper 0.1.5 — Folia QA

**14/14 original official Folia builds passed the exact final release JARs, 666/666 successful server assertions.** Three independent tests of the actual published FGM 5.1.1 wire codec also passed. All twelve versions supported by 0.1.4 were retested; 1.19.4 and 26.4.1 are newly supported. Existing Paper and Leaf 0.1.5 source and artifacts are unchanged.

| Minecraft | Official Folia build/channel | Java | Assertions | Result |
| --- | --- | --- | --- | --- |
| 1.19.4 | 39 (ALPHA) | 17 | 45/45 | PASS |
| 1.20.1 | 17 (ALPHA) | 17 | 45/45 | PASS |
| 1.20.2 | 20 (ALPHA) | 17 | 45/45 | PASS |
| 1.20.4 | 31 (ALPHA) | 17 | 45/45 | PASS |
| 1.20.6 | 6 (ALPHA) | 21 | 45/45 | PASS |
| 1.21.4 | 6 (ALPHA) | 21 | 45/45 | PASS |
| 1.21.5 | 12 (ALPHA) | 21 | 45/45 | PASS |
| 1.21.6 | 6 (STABLE) | 21 | 45/45 | PASS |
| 1.21.8 | 6 (STABLE) | 21 | 45/45 | PASS |
| 1.21.11 | 14 (STABLE) | 21 | 53/53 | PASS |
| 26.1.2 | 8 (STABLE) | 25 | 52/52 | PASS |
| 26.2 | 7 (BETA) | 25 | 52/52 | PASS |
| 26.3 | 31 (STABLE) | 25 | 52/52 | PASS |
| 26.4.1 | 4 (ALPHA) | 25 | 52/52 | PASS |

The verification uses actual dedicated servers downloaded from the official [PaperMC download service](https://fill.papermc.io/v3/projects/folia), with both the published server SHA-256 and exact Mojang runtime verified. Every passing case uses the precise JAR hash below, real authenticated-by-session Minecraft TCP clients in two independently owned regions, and a fresh world plus restart for persistence. The FgmQA helper only sets up location/visibility/walls and asserts regional ownership; it does not simulate plugin events. Java runtimes: Temurin 17.0.21.1+2, OpenJDK 21.0.13.1, Temurin 25.0.5.1+2.

## New and corrected behavior

- **Minecraft 1.19.4:** authentic [FGM 3.0.1 Fabric artifact KGbQaWJJ](https://modrinth.com/mod/female-gender/version/KGbQaWJJ), filename `Female-Gender-Mod-fabric-1.19.4-3.0.1.jar`; embedded version `1.19.3-3.0.1` and Minecraft dependency `~1.19`. Its published SHA-512 is `6123ca9591b017430d3e7fba9bb4e043bbba09f0f160a42ea1c9f4444eb829e012334849c000cb522e3de85ee3dc0f1d57ea9bd9b6a232dcd5990f12626e3dfc`. Bytecode inspection confirms the three-booleans-after-bust 33-byte body (not the original 1.19.2 34-byte format). A real failing asynchronous cross-region migration was fixed: early Folia may omit initial tracking callbacks, so the owning scheduler reconciles newly local and visible peers once per second, de-duplicating successful sends. Existing tracking/show event behavior is maintained. Final 45/45 includes replay after migration, visibility, UUID spoof rejection, and persistent consent.
- **Minecraft 26.4.1:** official Folia build 4 ALPHA and [FGM 5.1.1 Fabric oaEcS7Po](https://modrinth.com/mod/female-gender/version/oaEcS7Po), SHA-512 `f7fe439bf4488463b94f24c94ab110c3bbfabb072493abbdffcebad9e72b0f86c17edfc4c649341549e965895c425ebe647e947a5a76be4692b448d64b25c65f`. The actual original published serverbound STREAM_CODEC encoded FEMALE/MALE/OTHER, passed the final plugin parser, and the original clientbound STREAM_CODEC decoded the plugin's UUID-prefixed output with zero bytes remaining (3/3). The real dedicated Folia server passed 52/52 including the configuration HELLO protocol.
- **Large profiles:** the original 0.1.4 disk-read limit was 256 bytes, below the new accepted parser bound of 496. The final store uses the same 496-byte limit as the parser. Tests for 1.21.11 and every 26.x server now send legal 4×5-face UV layouts with negative coordinates that exceed 256 bytes, confirm the last rapid update is written byte-for-byte on logout, then verify replay after restart.
- All cases check real profile sync and targeted effects, client registration, hidden players, region ownership, range/line of sight, malformed messages, opt-out reduced fallback, re-enable, reconnect and restart. Legacy UUID mismatches are rejected. No foreign-region reads were introduced.

## Upstream availability and limitations

- Official builds are published for precisely the 14 versions above; the exact endpoints for 1.18.2, 1.19.2, 1.21.1, 1.21.7, 1.21.9, 1.21.10 and 26.4 returned HTTP 404. The official source repository contains `dev/1.21.1` and `ver/1.21.7`, but those are not published verified server binaries and were not claimed as supported. See [availability snapshot](../../folia/qa/upstream-availability-0.1.5.json).
- Some historical upstream builds are ALPHA or BETA. An initial 1.21.4 Alpha world startup failed before any player joined in the upstream `MinecraftServer.setInitialSpawn`/`ServerChunkCache.syncLoad` ownership check (stack contains only Folia/Minecraft). The failed [console](../../folia/qa/test-results-0.1.5/folia-1.21.4-upstream-first-boot-console.txt) and [test transcript](../../folia/qa/test-results-0.1.5/folia-1.21.4-upstream-first-boot-fail.txt) are retained. The same exact plugin and server SHA passed all 45 assertions on the subsequent fresh-world run; Alpha server stability is not guaranteed.
- These are actual network clients implementing the wire protocol, plus actual FGM bytecode/codec inspection, **not graphical Fabric or Forge clients on Folia**. Rendering, animations, unrelated PatPat normal-gesture plugin, online account authentication and Forge-specific transport were not exercised in this Folia test. No visual integration or compatibility with nonexistent official server builds is claimed.

## Exact release artifacts

- `female-gender-paper-0.1.5-folia-1.19-1.21.jar` (15087 bytes), SHA-256 `92833c1c1de07c9787c63303203e23bfec9c4dde8faf5a5a8d7eb97d68eda095`. Java 17 class files; use the JVM required by the server.
- `female-gender-paper-0.1.5-folia-26.x.jar` (18142 bytes), SHA-256 `eba9451f7085454b6bbc399b5d14c1409ce71eeeb9aa7e4583cdb4b610b25d53`. Java 25.

Install only the artifact matching your server version. The complete [manifest](../../folia/qa/tested-builds-0.1.5.json) records the exact server and plugin hashes. Individual assertion transcripts, real FGM wire evidence and the upstream startup failure are in [test-results-0.1.5](../../folia/qa/test-results-0.1.5/). Reproduction is documented in [folia/qa](../../folia/qa/README.md). Historical [0.1.4 QA](folia-0.1.4.md) remains intact.
