# Female Gender Paper 0.1.5 Paper/Leaf ports

This standalone Java 17 Bukkit-API JAR extends the profile and targeted-pat bridge to additional Minecraft versions, without invalidating older existing Paper/Folia downloads. Do not mix it with another FemaleGenderPaper JAR. Use Minecraft 1.18.2 or 1.19.2 with Java 17, and 1.21.x with Java 21. For 26.x use the separate configuration-protocol-specific build. See the [QA matrix](../docs/qa/paper-leaf-0.1.5.md) before choosing a supported game version. Both builds run on the listed Paper and Leaf versions; Leaf has fewer historic versions than Paper.

Wire changes versus prior ports: FGM 2.9 on 1.18.2 adds a fourth boolean (armor physics); legacy 3.x on 1.19.2 and 1.21.1 uses the 33-byte body; 4.3.4 on 1.21.5–1.21.8 uses the 37-byte body; 5.0 beta1 on 1.21.9 uses four fixed UV layouts (80 VarInts, no HELLO); beta2 on 1.21.10 and beta3 on 1.21.11 use bounded variable UV layouts and play-state HELLO protocol 1. Incoming FGM settings remain UUID-bound and validated; writes are atomic and coalesced, and the final rapid update is preserved. Targeted-pat opt-out, normal PatPat fallback request, proximity and visibility protections are retained.

Build using `JAVA_HOME=/path/to/jdk17 bash paper/build.sh /path/to/expanded-paper-1.18.2`. See `qa/README.md` for the real-server QA procedure. No FGM or PatPat assets are bundled.
