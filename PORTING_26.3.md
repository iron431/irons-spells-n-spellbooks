# Minecraft 26.3 / NeoForge port — developer review

This branch contains a community porting effort for Iron's Spells 'n Spellbooks to Minecraft 26.3 and NeoForge 26.3.0.103. It is intended for upstream developer review, not as an official release or a claim of complete parity.

## Build environment

- Minecraft: `26.3`
- NeoForge: `26.3.0.103`
- Java: JDK 25
- Gradle wrapper: `9.2.1`

The exact dependency versions are maintained in `gradle.properties` and the Gradle build files.

### Build (Windows)

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-25'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat build --no-daemon --max-workers=4 --console=plain
```

Launch the development client with:

```powershell
.\gradlew.bat runClient --no-daemon --max-workers=4 --console=plain
```

## Validation performed

- `gradlew.bat build` completed successfully on 2026-12-19 after the final Angel Wings flight compatibility fix.
- The NeoForge development client launched and entered a single-player test world.
- JEI initialized; Arcane Anvil and Alchemist Cauldron recipe categories were checked.
- Alchemist Cauldron fluid rendering and potion/elixir tinting were visually checked.
- Mana numeric display and spell-wheel rendering were checked in-game.
- Angel Wings was updated to use the 26.3 glide eligibility hook and was built for in-game verification.

This is focused smoke testing, not a complete regression suite. Dedicated-server, multiplayer, compatibility, and broad progression testing remain necessary before any release.

## Scope and asset handling

This contribution contains Java source, build configuration, mixin configuration, and datapack data needed for the 26.3 migration. It intentionally does **not** include files from `src/main/resources/assets` or compiled mod binaries. The upstream license reserves all rights and prohibits redistribution of the mod's assets. The asset/model/animation migration therefore needs to be reviewed and integrated by the maintainers using their authorized source assets.

## Upstream relationship

The port was developed from the upstream `1.21` line. It should be reviewed as the basis for a separate Minecraft 26.3 development line, not merged directly into the 1.21 release branch without maintainer review.

## Remaining validation

- Review and integrate the 26.3 asset/model/animation resource migration on the maintainer side.
- Run dedicated-server and multiplayer tests.
- Perform broad gameplay and mod-compatibility regression testing.

No permission to redistribute the mod, its assets, or a compiled mod binary is claimed by this document.
