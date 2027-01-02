# Female Gender Paper 0.1.5 — Paper and Leaf QA

**24/24 server combinations passed; 1066 successful functional assertions across the final release artifacts.**

The tests connect genuine TCP clients speaking each version's Minecraft protocol to original checksum-verified dedicated server JARs. The separate QA helper only places real player entities and controls walls/visibility; it does not simulate plugin events. The 24-server matrix is not a graphical Fabric/Forge client test. Separate actual Fabric client integrations are described below. Client wire format was checked against the actual FGM binaries. The add-on itself is independently tested on modded clients/servers; this report covers the plugin server behavior only.

Java 17 (Temurin 17.0.21.1) was used on Paper 1.18.2 and 1.19.2; Java 21 (OpenJDK) on all 1.21.x servers; Java 25 (Temurin 25.0.5.1+2) on Paper and Leaf 26.x. Every successful case includes two full boots, real client joins, and a clean shutdown. Source test harness and exact hashes are archived in [paper/qa](../../paper/qa).

| Platform | Minecraft | Official build | Assertions | Result |
|---|---|---|---:|---|
| Paper | 1.18.2 | 388 | 42 | PASS |
| Paper | 1.19.2 | 307 | 43 | PASS |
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
- Forge-specific FGM packet framing on Bukkit and external PatPat Plugin normal-gesture integration were not checked by this protocol harness; graphical client verification is limited to the separate integrations below. Do not infer those from packet tests.
- 26.x uses the separate modern configuration-handshake build; do not install the 1.18–1.21 JAR there. Existing Paper and Folia downloads remain available.

## Authentic 1.19.2 codec correction and regression

The genuine 1.19.2 Fabric and Forge FGM artifacts contain a four-boolean profile body (34 bytes excluding UUID), unlike a mislabeled catalog entry whose embedded metadata actually targets 1.19.3. We corrected the version routing to the 34-byte codec, added an explicit negative test for 33-byte bodies on 1.19.2, and repeated all 18 legacy Paper/Leaf runs on the corrected SHA. All 778 legacy assertions passed; the modern 26.x artifact remains byte-identical with 288 previously passed assertions. See [verified binary hashes and exact codec layout](../../paper/qa/README.md#1192-legacy-profile-format-verification).

### Separate live Fabric client integration

- **Minecraft 1.19.2:** two real graphical Fabric clients with authentic CurseForge FGM 4023966 and candidate PatPatFGM connected to Paper build 307 running the corrected plugin SHA `67db495c148fa0a8ea58539dca2808909e6053d45370c4799c6e29d7c334f237`. The fixture verified actual FGM profile synchronization, both left/right targeted gestures and visible rendered hand/sound on actor and recipient, opt-out reduced ordinary fallback with no recipient target effect, and re-enable. The run completed `PAPER INTEGRATION DONE`. Full [client log](../../paper/qa/integration-results/fabric-1.19.2-paper-qa.txt) and [server console](../../paper/qa/integration-results/fabric-1.19.2-paper-console.txt) are included.
- **Minecraft 1.21.10:** two real graphical Fabric clients with final PatPatFGM 0.1.9 connected to Paper build 130 running the corrected plugin SHA `67db495c148fa0a8ea58539dca2808909e6053d45370c4799c6e29d7c334f237`. Actual FGM male-to-female sync, both sides, visible rendered hand and sound, opt-out reduced fallback, and re-enable passed. The graphical fixture confirmed the previously corrected client light/render issue on actual framebuffers. Full [client log](../../paper/qa/integration-results/fabric-1.21.10-paper-qa.txt) and [server console](../../paper/qa/integration-results/fabric-1.21.10-paper-console.txt) are included.

- **Minecraft 1.21.8 (Leaf):** two real graphical Fabric clients with PatPat 1.3.1, FGM 4.3.4 and the candidate PatPatFGM connected to official Leaf build 175 running the corrected plugin SHA `67db495c148fa0a8ea58539dca2808909e6053d45370c4799c6e29d7c334f237`. Actual male-to-female FGM refresh, targeted left/right gesture sides and pulses, visible rendered textured hand in completed framebuffer, opt-out reduced fallback, and re-enable passed. Full [client log](../../paper/qa/integration-results/fabric-1.21.8-leaf-qa.txt) and [Leaf console](../../paper/qa/integration-results/fabric-1.21.8-leaf-console.txt) are included.

## Artifacts

- `female-gender-paper-0.1.5-paper-leaf-1.18-1.21.jar` SHA256 `67db495c148fa0a8ea58539dca2808909e6053d45370c4799c6e29d7c334f237`
- `female-gender-paper-0.1.5-paper-leaf-26.x.jar` (byte-identical release-name copy of tested `...-leaf-26.x.jar`) SHA256 `775c810921b9f6cb47c9df7f37237b2ab598675c1d83b9cb4ef69737fbd8f5ca`

Official builds: [Paper archive](https://fill.papermc.io/v3/projects/paper), [Leaf releases](https://github.com/Winds-Studio/Leaf/releases).
