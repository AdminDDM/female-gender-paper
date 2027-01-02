# 0.1.5 – Folia compatibility expansion

- Add official Folia 1.19.4 support using the verified published FGM 3.0.1 33-byte profile format (distinct from the earlier 1.19.2 34-byte layout).
- Correct early Folia region-migration replay by reconciling newly owned and visible peers only on each player's tick scheduler. Existing tracking events and visibility checks remain in place.
- Add official Folia 26.4.1 support using the separate configuration-handshake build and verified FGM 5.1.1 codec.
- Carry forward the Paper/Leaf 0.1.5 bounded profile parser and protocol layouts, and fix large valid UV profile replay after restart (disk read limit matches the parser). Existing Paper and Leaf artifacts and historical Folia 0.1.4 releases are unchanged.
- All supported Folia combinations are recorded in the separate 0.1.5 QA matrix, including official upstream build channels.

# 0.1.4 – Folia support

- Added region-owned profile synchronization and targeted-pat handling for the twelve official Folia server versions listed in the README.
- Replays profiles on tracking/visibility changes, including travel between regions, without reading foreign-region entities.
- Preserves the existing four Female Gender Mod packet formats and the UUID/profile/PDC storage layout. Supports the optional PatPatFGM protocol, with visibility, reach, line-of-sight and consent checks.
- Keeps the final rapid profile update on disconnect or shutdown; rejects malformed payloads and mismatched legacy profile UUIDs.
- Verified 794/794 assertions on 12 Folia and five Paper builds, including actual network traffic, independent player groups, reconnect and full restart. Existing Paper/Purpur/Spigot releases are preserved.
