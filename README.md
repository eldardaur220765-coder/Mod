# Buddy — Minecraft Forge 1.20.1

Buddy is a companion NPC mod for Minecraft 1.20.1 (Forge).

## Requirements
- Minecraft 1.20.1
- Minecraft Forge 47.2.0 or compatible 47.x build
- Java 17

## Commands
- `/buddy summon` — summon your companion
- `/buddy follow` — make Buddy follow you
- `/buddy stay` — make Buddy stay where it is
- `/buddy come` — teleport Buddy to you if it is far away, then follow
- `/buddy say <message>` — make Buddy say a message
- `/buddy help` — show commands

In chat, address the companion with `@Buddy`, for example: `@Buddy hello`.

## Build
Run `gradle build` with Java 17. The mod jar is created in `build/libs/`.
GitHub Actions builds the mod on every push and pull request.
