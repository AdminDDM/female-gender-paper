# 0.1.4 – Folia support

- Added region-owned profile synchronization and targeted-pat handling for the twelve official Folia server versions listed in the README.
- Replays profiles on tracking/visibility changes, including travel between regions, without reading foreign-region entities.
- Preserves the existing four Female Gender Mod packet formats and the UUID/profile/PDC storage layout. Supports the optional PatPatFGM protocol, with visibility, reach, line-of-sight and consent checks.
- Keeps the final rapid profile update on disconnect or shutdown; rejects malformed payloads and mismatched legacy profile UUIDs.
- Verified 794/794 assertions on 12 Folia and five Paper builds, including actual network traffic, independent player groups, reconnect and full restart. Existing Paper/Purpur/Spigot releases are preserved.
