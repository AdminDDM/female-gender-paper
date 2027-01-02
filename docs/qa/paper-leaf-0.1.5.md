# Female Gender Paper 0.1.5 — Paper and Leaf QA

**24/24 server combinations passed; 1065 successful functional assertions across the final release artifacts.**

The tests connect genuine TCP clients speaking each version's Minecraft protocol to original checksum-verified dedicated server JARs. The separate QA helper only places real player entities and controls walls/visibility; it does not simulate plugin events. This is not a graphical Fabric/Forge client test. Client wire format was checked against the actual FGM binaries. The add-on itself is independently tested on modded clients/servers; this report covers the plugin server behavior only.

Java 17 (Temurin 17.0.21.1) was used on Paper 1.18.2 and 1.19.2; Java 21 (OpenJDK) on all 1.21.x servers; Java 25 (Temurin 25.0.5.1+2) on Paper and Leaf 26.x. Every successful case includes two full boots, real client joins, and a clean shutdown. Source test harness and exact hashes are archived in [paper/qa](../../paper/qa).

| Platform | Minecraft | Official build | Assertions | Result |
|---|---|---|---:|---|
| Paper | 1.18.2 | 388 | 42 | PASS |
| Paper | 1.19.2 | 307 | 42 | PASS |
| Paper | 1.21.1 | 133 | 42 | PASS |
| Paper | 1.21.4 | 232 | 42 | PASS |
| Paper | 1.21.5 | 114 | 42 | PASS |
| Paper | 1.21.6 | 48 | 42 | PASS |
| Paper | 1.21.7 | 32 | 42 | PASS |
| Paper | 1.21.8 | 60 | 42 | PASS |
| Paper | 1.21.9 | 59 | 42 | PASS |
| Paper | 1.21.10 | 130 | 49 | PASS |
| Paper | 1.21.11 | 133 | 49 | PASS |
| Paper | 26.1.2 | 74 | 48 | PASS |
| Paper | 26.2 | 135 | 48 | PASS |
| Paper | 26.3 | 279 | 48 | PASS |
| Leaf | 1.21.1 | archived ver-1.21.1 | 42 | PASS |
| Leaf | 1.21.4 | 525 | 42 | PASS |
| Leaf | 1.21.5 | 68 | 42 | PASS |
| Leaf | 1.21.6 | 29 | 42 | PASS |
| Leaf | 1.21.7 | 53 | 42 | PASS |
| Leaf | 1.21.8 | 175 | 42 | PASS |
| Leaf | 1.21.11 | 188 | 49 | PASS |
| Leaf | 26.1.2 | 3 | 48 | PASS |
| Leaf | 26.2 | 138 | 48 | PASS |
| Leaf | 26.3 | 52 | 48 | PASS |

## Coverage

- UUID-bound profile sync with verified legacy and beta wire layouts; real client channel registration and 1.21.10/11 play HELLO or 26.x configuration HELLO.
- FGM updates relay to the intended viewers, never vanilla or hidden viewers; malformed profiles and spoofed UUIDs are rejected (legacy protocols), eligible actor/recipient effects route only to nearby allowed players.
- Opt-out reduces requests to normal-gesture fallback for the actor, suppresses targeted recipient effect, survives reconnect and restart; re-enable works without reconnect.
- Distance, walls, invalid side, unregistered sender and ineligible target checks; rapid final profile write persisted after disconnect and restored on server restart.
- The harness checked for plugin exceptions and clean shutdowns. External online-auth warnings in disposable offline servers do not represent a plugin failure.

## Limitations

- Leaf official releases were verified for the game versions listed above. No official Leaf build was located for 1.18.2, 1.19.2, 1.21.9, 1.21.10 or 26.4/26.4.1. Do not mark those Leaf combinations supported. Leaf 26.2/26.3 were verified against upstream experimental builds, not production recommendations.
- FGM/PatPat client graphics, Forge-specific FGM packet framing on Bukkit, rendering, and external PatPat Plugin normal-gesture integration were not checked by this protocol harness. Do not infer those from packet tests.
- 26.x uses the separate modern configuration-handshake build; do not install the 1.18–1.21 JAR there. Existing Paper and Folia downloads remain available.

## Artifacts

- `female-gender-paper-0.1.5-paper-leaf-1.18-1.21.jar` SHA256 `b989ef6aebcd0fb341a0090d2e778252ee3ef11d3d72f34d20aded9c6ff9fbea`
- `female-gender-paper-0.1.5-paper-leaf-26.x.jar` (byte-identical release-name copy of tested `...-leaf-26.x.jar`) SHA256 `775c810921b9f6cb47c9df7f37237b2ab598675c1d83b9cb4ef69737fbd8f5ca`

Official builds: [Paper archive](https://fill.papermc.io/v3/projects/paper), [Leaf releases](https://github.com/Winds-Studio/Leaf/releases).

## Additional actual-client integration: Fabric 1.21.10 → Paper

Two original Minecraft 1.21.10 graphical Fabric clients with FGM 5.0.0-Beta.2 and PatPat 1.3.1 connected to actual Paper build 130 running Female Gender Paper 0.1.5. Male-to-female FGM profile update, both targeted sides, effects on actor and recipient, sound events, opt-out reduced fallback, and re-enable passed. The protocol matrix above remains separately counted; these are additional graphical-client observations. See [the client QA report](https://github.com/AdminDDM/patpat-fgm/blob/main/docs/qa/1.21.10-fabric.md).
