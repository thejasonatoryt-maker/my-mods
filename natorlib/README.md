# NatorLib 1.2.0 (mod id: `natorlib`) with the Control Centre

NatorLib is the shared dependency of the Nator mods. Version 1.2.0 adds the **NatorLib Control Centre**: one screen
that lists every connected mod and generates a settings page for each one from what the mod registered.
Open it with **Right Shift + N** (both keys are changeable in Options > Controls) or `/natorlib menu`.

## Nothing that existed was changed
Existing classes, methods and signatures are untouched: `ModConfig`, `LibCommands`, `LibKeys` (one constant added),
`HudPanel`, `BlockStats`, `Hotbars`, `NatorLib`. The Control Centre is all new code in new packages. A mod that never
registers keeps working exactly as before, and no config file format changed. The one behaviour change is in another
mod: Block Tracker Table's "show table" key now defaults to *unbound*, because N is the Control Centre key (anyone who
already set their own key keeps it).

## For mod developers: connecting a mod
```java
ModSettings mod = ModSettings.create("my-mod", "My Mod")
    .fromFabricMod("mymod")                       // takes the version from the installed Fabric mod
    .description("What it does.")
    .master(new BooleanSetting("enabled", "My Mod", MyConfig::enabled, MyConfig::setEnabled, true));

mod.group("Hunger", g -> {
    g.add(NumberSetting.ofInt("level", "Eat at level", MyConfig::level, MyConfig::setLevel, 14, 2, 19, 1)
        .describe("Help text shown under the setting and searched by the global search."));
    g.subgroup("Advanced", sub -> sub.add(new BooleanSetting(...)));
});
NatorSettings.register(mod);                      // returns false and logs why if rejected
```
Call it from your `onInitializeClient`. The Control Centre builds the sidebar entry, dashboard row and settings page by
itself; adding a mod never requires a change to NatorLib.

**One copy of every value.** A setting is bound to your own getter and setter, so the value stays in *your* config
(for a `ModConfig`, the same properties file as before). The Control Centre reads it through the getter every time it
draws and writes it through your setter, which is where you save and apply it. Nothing is duplicated, so nothing can
drift. `ModSettingsIntegration.bool/integer/text/choice(modConfig, key, ...)` are shortcuts that bind straight to one key
of a `ModConfig`.

| setting type | shown as | notes |
|---|---|---|
| `BooleanSetting` | ON/OFF switch | |
| `NumberSetting` | slider + number box | min, max, step; `ofInt(...)` for whole numbers; values are clamped and snapped |
| `ChoiceSetting` | dropdown (opens a list) | option ids with display labels |
| `TextSetting` | text box | max length and a validator; invalid text is never passed to your setter |
| `KeybindSetting` | current key, conflict warning | the key itself is changed in Options > Controls |
| `ButtonSetting` | button | runs your action; `.confirm("...")` asks first |
| `SettingGroup` | expandable category | nesting with `subgroup(...)` |

Extras on every setting: `.describe(text)`, `.requiresRestart()` (shown with a star and "restart required"), `.onChange(runnable)`.
A setting's reset button calls your setter with the default you registered.
To add a new type: add a class extending `Setting`, then one branch in `gui/SettingWidgets`. Nothing else changes.

**Safety.** Duplicate mod ids and duplicate setting ids inside one mod are rejected (logged, other mods unaffected).
A getter or setter that throws is caught: the screen shows the default and never crashes. Registration can happen at any time.
The Control Centre only shows and changes what a mod registered, and it sends nothing to any server.

## What the Control Centre has
- Sidebar: Dashboard, Global, one button per mod (green / red / grey dot = enabled / disabled / no master switch).
- Dashboard: every mod with name, version, description, an Open button and the master ON/OFF switch.
- Mod pages: expandable categories, a category filter, per-setting reset (R), "Reset mod" with a confirmation.
- Search box: matches mod names and descriptions, category names, setting names and descriptions. Clicking a result opens
  the mod page at that setting, expands its categories and highlights it for a moment.
- Global page: accent colour, panel opacity, show descriptions, fade-in on/off, reset appearance, "Reset ALL mod settings"
  (with confirmation), and the two Control Centre keybinds. Saved in `config/natorlib.properties`.
- Dark translucent rounded panels, an accent colour line, a short fade-in, the game's own hover effects.

## Honest limits
- **Keybinds cannot be rebound inside the Control Centre yet.** It shows each key and warns about conflicts between
  registered keybinds, but you change them in Options > Controls. Capturing a key press needs an input API I could not
  verify for 26.4.
- **Mod icons are not drawn.** Each mod gets a letter badge. Drawing icon textures needs rendering calls I could not verify.
- **No hover tooltips**: descriptions are printed under each setting instead (switchable in Global).
- The dropdown is a dialog list, not an inline pop-down. Paging uses buttons, not the mouse wheel.
- Conflict detection only covers keybinds registered through NatorLib, not every key in the game.
- Settings are held by each mod. A mod that has not been started (or is missing) simply is not listed.
- I could not compile or run any of this. **Nothing has been tested.**

## Not verified (could not compile or run; please paste any build error)
From earlier working builds: `GuiGraphicsExtractor#fill/text`, `Button.builder`, `EditBox`, `Screen#removeWidget` pattern,
`ClientTickEvents`, `KeyMapping.Category`, natorlib `LibKeys` / `LibCommands` / `ModConfig`.
From memory, most likely to need a one-line fix: `AbstractSliderButton` (constructor, `value`, `updateMessage`, `applyValue`),
`EditBox#setResponder`, `Button#active`, `Screen#removeWidget`, `KeyMapping#isUnbound` / `isDown` / `getTranslatedKeyMessage`,
`FabricLoader#getModContainer`, `org.slf4j` imports, and the key declarations in `LibKeys`.

## Install
`natorlib-1.2.0.jar` and Fabric API in `mods/`. Mods built against 1.0.0 or 1.1.0 keep working with it.
