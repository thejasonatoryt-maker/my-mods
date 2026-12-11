# Survival Suite (mod id: `survivalsuite`) - stage 1

Client-side Fabric mod for Minecraft Java 26.4 (assumed: it is the version the rest of this workspace targets).
Needs **natorlib 1.1.0+** and Fabric API. Nothing is needed on the server and nothing about the server is touched.

The full spec has six modules. They are built one at a time so each can be checked before the next starts.

| module | status |
|---|---|
| Daily Schedule (editor, always-on panel, start notices) | **built in this stage** |
| Reminders (one-time and recurring, snooze, dismiss, history, overdue handling) | **built in this stage** |
| Main menu, keybinds, local saving | **built in this stage** (menu tiles for the other four are greyed out) |
| Advanced HUD (coordinates, biome, FPS, drag-and-drop editor, presets ...) | next stage |
| Inventory Intelligence and slot locks | next stage |
| Chest Memory | next stage |
| Potion Optimiser | next stage |

## Daily Schedule
- Open with **O** (menu) then Daily Schedule, or bind "Open schedule editor", or `/suite schedule`.
- Each entry: name, start, end, description, colour, optional reminder (with lead time), weekdays, enabled.
  Times accept `9`, `9:05`, `0905`, `9pm`, `9:05 PM`. Add, Copy (duplicate) and Del buttons; edits save as you type.
- Entries whose end is at or before their start run past midnight and belong to the day they start on.
- The 24-hour preview bar under the form shows any weekday (arrows) with a white marker for "now" on today.
- The always-on **schedule panel** shows the current activity with its times and "ends in", and the next activity
  with "in ...". It changes by itself when a slot ends or starts. Panel button: corner, distance from edges, width,
  opacity, hide/show, minimise. 12-hour or 24-hour format.
- Uses your computer's local clock only. It is right while the game is paused or you are in menus.
- If two entries overlap, the one that started most recently is "current".

## Reminders
- Open from the menu, or `/suite menu`. One-time (date + time) or recurring (weekdays + time), title, description,
  sound on/off per reminder, enabled, Test button, Add / Copy / Del.
- **Quick reminder** (bind it, or `/suite quick`): a title and "N minutes from now".
- When one fires, a notice slides in at the top centre. **B** dismisses it, **H** snoozes it (snooze length: 1, 5, 10,
  15 or 30 min, set on the Reminders screen). The same Dismiss / Snooze buttons are on the Reminders screen.
- Checked at most once a second, and each reminder remembers its last fire date, so nothing repeats or fires every tick.
- **History** screen lists fired / overdue / missed / dismissed / snoozed events.
- Overdue: anything that came due more than 2 minutes ago (game closed, computer asleep, title screen) is "overdue".
  Setting "Overdue: show / skip" decides whether it is shown when you are next in a world, or only logged as missed.

## Limits (please read)
- Notices only appear while you are **in a world or server** (that is where the on-screen notice is drawn). If a
  reminder comes due while you sit on the title screen, it follows the overdue rule above once you join.
- The sound is the vanilla experience-orb ping at normal UI volume.
- The notice is a HUD banner, so its Dismiss / Snooze are key presses, not mouse buttons (mouse buttons are on the
  Reminders screen). I chose this so a pop-up never grabs your mouse in the middle of play.
- The screens use the game's normal buttons and text boxes inside a dark translucent panel. The accent colour, panel
  and HUD are customisable, but it is not a fully custom widget set.
- Schedule entries and reminders are the same for every world and server (they are about your real-world day).

## Saved files
`config/survivalsuite/settings.json`, `schedule.json`, `reminders.json` (readable, editable text). Written about once a
second after a change, when a screen closes and when the game closes. A file that cannot be read is kept as `*.broken`.

## Install
`survival-suite-0.1.0.jar`, `natorlib-1.1.0.jar`, Fabric API 0.169.2+26.4 in `mods/`.

## Not verified (could not compile or run this here; please paste any build error)
Confirmed from earlier working builds: `GuiGraphicsExtractor#fill/text`, `Button.builder`, `EditBox`,
`HudElementRegistry`, `ClientTickEvents`, natorlib `LibKeys` / `LibCommands`.
From memory, most likely to need a one-line fix: `EditBox#setResponder`, `Screen#rebuildWidgets`, `Button#active`,
`Window#getGuiScaledWidth/Height`, `KeyMapping#getTranslatedKeyMessage`, `ClientLifecycleEvents.CLIENT_STOPPING`,
`SimpleSoundInstance#forUI` with `SoundEvents.EXPERIENCE_ORB_PICKUP` (package paths too), and `extractBackground`
(if its name differs the screen draws its panel itself, which is fine).
