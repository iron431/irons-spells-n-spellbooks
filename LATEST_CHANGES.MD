### Additions
- 

### Changes
- Updated Japanese translations (Thanks to ZAKOZAKO)
- Updated Korean translations (Thanks to spongebob98636e)
- Staves now appear slanted on the ground (matching the Pyrium staff)

### Fixes
- Fixed trading wizards being able to start a trade while already trading with another player (Thanks to Styly)
- Fixed hostile wizards using neutral sound source (Thanks to Styly)
- Fixed books inserted into lecterns by hoppers being lost when Amendments is installed (Thanks to Styly)
- Fixed zap particle rendering incorrectly on fabulous graphics (Thanks to Styly)
- Fixed structure generation log spam (Thanks to Styly)
- Fixed c2me crash when generating random numbers in loot (Thanks to Julian Krings)
- Optimized Arcane Anvil JEI recipes using excessive memory in large modpacks (Thanks to Styly)
- Fixed certain ray spell visuals from being able to cast infinitely far (caused hang with sable)
- Fixed Autoloader Crossbow playing reequip animation every tick in hand
- Fixed Pedestal item rotation being choppy

### API
- Most data is now datagenerated, and the implementation of `datagen.DamageTypeTagGenerator` has moved to the `datagen.tags` package. A bridge class exists but is deprecated, so addons do not break
