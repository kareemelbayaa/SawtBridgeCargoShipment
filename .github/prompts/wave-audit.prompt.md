---
name: wave-audit
description: Audit a requested ROADMAP.md wave against repository implementation and verification evidence without changing files.
---

Audit the requested SawtBridge roadmap wave. Ask for the wave identifier only if it is not stated by the caller. This is a read-only audit unless the caller explicitly requests implementation.

1. Read the relevant section of `ROADMAP.md` and identify each in-scope checkbox/acceptance criterion.
2. Trace each criterion to current code, resources, tests, or CI evidence. Distinguish implemented, partial, missing, and blocked; do not infer completion from TODO wording or a screen existing.
3. Check cargo and winch boundaries, EN/AR resources, light/dark assets, and the repository's actual stack only where the selected wave requires them.
4. Report findings with file paths and evidence, then list minimal follow-up actions in priority order. Do not edit `ROADMAP.md`, `.claude/`, Kotlin, XML, Gradle, or assets; do not mark any task complete.
