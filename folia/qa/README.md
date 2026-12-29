# Folia real-server QA

The harness connects protocol clients to the actual dedicated server over TCP. `FgmQA.jar` is a test-only location/visibility helper, never part of the production plugin. It does not simulate plugin-message events. The test drives raw Female Gender Mod and PatPatFGM custom payloads, and validates actual responses, persistence, rejection and region ownership.

**Only use disposable server directories:** test.py deletes the synthetic worlds and test-only FGM profile directory before each full run. It restarts that same QA server to verify persistence. Do not point it at a production server.

1. Place official, checksum-verified server JARs under `servers/folia-<version>/server.jar` or `servers/paper-<version>/server.jar`. Expand each runtime using its appropriate Java and `-Dpaperclip.patchonly=true`. Keep the resulting cache, libraries and versions directories.
2. JDK 25, Java 17 and Java 21 used for the tests were Temurin 25.0.5.1+2, Temurin 17.0.17+10 and system OpenJDK 21. The scripts use `tools/jdk-25.0.5.1+2`, `tools/jdk-17.0.17+10-jre` and `/usr/lib/jvm/java-21-openjdk-amd64`; adjust those paths in test.py if required.
3. Build the production pair with JDK 25: `JAVA_HOME=/path/to/jdk25 bash folia/build.sh servers/folia-1.20.1 servers/folia-26.1.2`
4. Compile the separate QA helper: `JAVA_HOME=/path/to/jdk25 bash folia/qa/build.sh servers/folia-1.20.1`
5. Run `cd folia/qa && npm ci --ignore-scripts && cd ../..` (Node 24 used for 1.20.1/2/4, Python 3 for 1.20.6 and later).
6. Run `python -u folia/qa/test.py folia 1.20.1 25901` or `python -u folia/qa/test.py paper 26.4.1 25902`. Each successful run prints `QA_DONE <platform> <version> <assertions>`. The modern packet tables are extracted from the specific expanded official server JAR.

Test-client limitation: these are network protocol clients, not the Fabric graphical client. Visual model appearance, hand animations and external PatPat/protection-plugin integration were not rendered or asserted. No official Folia 26.4/26.4.1 release was available.
