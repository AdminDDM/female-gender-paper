# Paper and Leaf QA

Run only against disposable copies of checksum-verified official servers. The harness uses TCP clients speaking each version's game protocol. The helper merely places real connected players and sets up walls and visibility; it does not simulate plugin events. It tests profile sync, consent/opt-out, rejected payloads, recipient/actor effects, view and range checks, reconnect/restart persistence, and clean shutdown. It is not a graphical client test and doesn't verify animations or third-party PatPat Plugin integration.

1. Place the original server at `servers/{paper,leaf}-<game-version>/server.jar`. Fetch its exact Mojang runtime listed in `META-INF/download-context` into `cache`, then run `java -Dpaperclip.patchonly=true -jar server.jar` on a supported JVM; newer Leaf versions require their additional exact libraries.
2. Build the production jar: `JAVA_HOME=$JAVA17_HOME bash paper/build.sh servers/paper-1.18.2`.
3. Build the QA helper: `JAVA_HOME=$JAVA17_HOME bash paper/qa/build.sh servers/paper-1.18.2`.
4. Install locked Node dependencies: `(cd paper/qa && npm ci --ignore-scripts)`.
5. Set `JAVA17_HOME`, `JAVA21_HOME` and `JAVA25_HOME` (the Java 25 JDK also provides javap for the Mojang-mapped modern server packet tables). Run `python -u paper/qa/test.py paper 1.18.2 26731` or `python -u paper/qa/test.py leaf 1.21.5 26732`.
6. 26.x uses the separate configuration-handshake-specific `ModernGenderBridge` build with `JAVA_HOME=$JAVA25_HOME bash paper/build-modern.sh servers/leaf-26.1.2`, not the legacy Paper/Leaf jar.

A successful run ends in `QA_DONE <server> <version> <assertions>`. Do not claim compatibility when any assertion or dependency download is unresolved.

### 1.19.2 legacy profile format verification

The genuine Minecraft 1.19.2 FGM binaries must be used for this test: CurseForge [Fabric 4023966](https://www.curseforge.com/minecraft/mc-mods/female-gender-mod/files/4023966) (SHA256 `c2ce154ed15a258670641a05967ff69c414b936f84389f833b437b1b433e4770`, internal `1.19-3.0.0`) and [Forge 3920268](https://www.curseforge.com/minecraft/mc-mods/female-gender-mod/files/3920268) (SHA256 `0f0127cd1ce79780e501ec37ffc9a26634a1c95f5d11b3f3c5437991f6ffe749`). Both `PacketGenderInfo` constructors/encoders have UUID, gender, bust float, FOUR booleans (hurt sounds, breast physics, armor physics, show in armor), five floats, uniboob boolean and upper-position float. The profile body is 34 bytes excluding UUID. The previously consulted third-party catalog entry explicitly identifies itself as `1.19.3-3.0.1` in its manifest and has only three booleans after bust size. It is not a valid Minecraft 1.19.2 fixture. The 1.19.2 test now requires the correct 34-byte body and explicitly asserts that the 33-byte 1.19.3 body is rejected. This is a bytecode-layout verification, not a claim that Forge transport framing itself was exercised against Bukkit.
