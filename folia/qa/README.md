# Folia real-server QA

The harness connects protocol clients to the actual dedicated server over TCP. `FgmQA.jar` is a test-only location/visibility helper, never part of the production plugin. It does not simulate plugin-message events. The test drives raw Female Gender Mod and PatPatFGM custom payloads, and validates actual responses, persistence, rejection and region ownership.

**Only use disposable server directories:** test.py deletes the synthetic worlds and test-only FGM profile directory before each full run. It restarts that same QA server to verify persistence. Do not point it at a production server.

1. Place official, checksum-verified server JARs under `servers/folia-<version>/server.jar` or `servers/paper-<version>/server.jar`. Expand each runtime using its appropriate Java and `-Dpaperclip.patchonly=true`. Keep the resulting cache, libraries and versions directories.
2. JDK 25, Java 17 and Java 21 used for the tests were Temurin 25.0.5.1+2, Temurin 17.0.21.1+2 and system OpenJDK 21. Set `JAVA25_HOME`, `JAVA17_HOME`, and `JAVA21_HOME` to their actual locations before running the harness.
3. Build the production pair with JDK 25: `JAVA_HOME=/path/to/jdk25 bash folia/build.sh servers/folia-1.19.4 servers/folia-26.1.2`
4. Compile the separate QA helper: `JAVA_HOME=/path/to/jdk25 bash folia/qa/build.sh servers/folia-1.19.4`
5. Run `cd folia/qa && npm ci --ignore-scripts && cd ../..` (Node used for 1.19.4 and 1.20.1/2/4, Python 3 for 1.20.6 and later).
6. Run `python -u folia/qa/test.py folia 1.20.1 25901` or `python -u folia/qa/test.py folia 26.4.1 25902`. Each successful run prints `QA_DONE <platform> <version> <assertions>`. The modern packet tables are extracted from the specific expanded official server JAR.

Test-client limitation: these are network protocol clients, not the Fabric graphical client. Visual model appearance, hand animations and external PatPat/protection-plugin integration were not rendered or asserted. The 0.1.5 matrix includes official Folia 26.4.1 (ALPHA). No official Folia 26.4 release was found.

`CodecCheck26.java` separately exercises the actual published FGM 5.1.1 serverbound and clientbound sync codecs against the exact expanded Folia 26.4.1 runtime and the 0.1.5 plugin JAR. Compile it using those libraries and the verified upstream FGM JAR on the classpath, then run `rolano.bridge.CodecCheck26`.
