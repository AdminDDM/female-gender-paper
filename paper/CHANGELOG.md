# 0.1.5

- Support Female Gender Mod 2.9 legacy profile packets, FGM 3.x on additional Minecraft versions (including the four-boolean profile body for genuine Minecraft 1.19.2 clients), FGM 4.3.4 on intermediate 1.21 versions, and both FGM 5.0 Beta1 and Beta2 protocol formats, including their different UV layouts and Beta2 play handshake.
- Keep existing UUID-bound validation, atomic profile storage and reconnect/restart persistence, targeted-pat permission and opt-out, normal PatPat fallback request, proximity and visibility protections.
- Add independently tested Leaf support; the separate 26.x Paper/Leaf JAR retains the 26.x FGM configuration handshake.
- No change to existing published Paper/Folia downloads. See the QA matrix for actual server and Minecraft versions; unavailable combinations are not advertised.
