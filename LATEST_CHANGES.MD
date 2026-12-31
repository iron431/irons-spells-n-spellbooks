### Additions
- Added Gargoyle Statue
  - Breathes fire in the direction it faces when powered by redstone, on a cooldown
  - Craftable
- Added new room to Pyromancer Tower cellar dungeon
- Added `/irons_spellbooks config list`, which lists the spells with non-default config values
- Added `/irons_spellbooks config clean`, which removes entries equal to their default from spell config files

### Changes
- Cone of Cold, Dragon's Breath, Fire Breath, and Poison Spray particles now start closer to the caster

### Fixes
- Fixed a crash when searching the creative inventory with C2ME installed
- Fixed a crash when rendering the ice statue of a mob without arms
- Fixed Eldritch Blast ignoring Spell Projectile Piercing and Spell Projectile Ricochet
- Fixed Portals not expiring while unloaded
- Fixed Shields still blocking particles after you change dimension

### API
- Added `EffectCredits`, which tracks how many stacks of an effect each caster has put on an entity
- Added `SpellConfigManager#getNonDefaultParameters`
- `PortalData#ticksToLive` is now `expirationGameTime`, in game time
  - Removed `PortalData#setPortalDuration` and `PortalEntity#setTicksToLive`
