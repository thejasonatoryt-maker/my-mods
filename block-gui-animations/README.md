# Block GUI Animations (mod id: `guianimations`)

Client-side Fabric mod for Minecraft Java 26.3. Every time you open a block GUI, a short animation (about 0.9 s)
plays over the screen, and each kind of block has its own. Needs **natorlib 1.0.0+** and Fabric API. Nothing is
needed on the server.

## How it picks the animation
It remembers the block you last right-clicked. When a container screen opens right after (within 2.5 s) that block
picks the animation. If no block was clicked (villager trades, some modded GUIs) the screen's menu type picks it.
Your own inventory (E), creative inventory and screens with no menu type get no animation.

| block | animation |
|---|---|
| crafting table | a 3x3 grid of gold squares pops out from the centre |
| crafter | the same in red |
| furnace / blast furnace / smoker | warm glow along the bottom with rising embers (hotter red, or smoky) |
| anvil (all 3) | a block drops in, shockwave ring and sparks |
| enchanting table | purple and blue sparkles swirl outward |
| grindstone | sparks spray sideways |
| smithing table | three hammer-blow flashes with sparks |
| stonecutter | saw lines sweep down the screen |
| loom | coloured threads draw downward |
| cartography table / lectern | a sheet of paper unfolds |
| brewing stand | green and purple bubbles rise |
| villager trading | green sparkles rise |
| chest / trapped chest | two dark bars slide apart like a lid opening, wood dust |
| barrel / ender chest / shulker boxes | the same in other colours |
| hopper / dispenser / dropper | little items fall from the top |
| beacon | a bright beam with sparkles |
| anything else | soft light along the screen edges |

The animations are drawn on top of the screen with plain rectangles (no textures), so they never look different
between resource packs. They are overlays: the GUI itself is not moved or scaled.

## Commands
`/blockanim` shows status. `/blockanim toggle` turns it on/off. `/blockanim faster` / `slower` change the speed in
steps of 25% (50% to 300%). Saved in `config/guianimations.properties`.

## Install
Put `block-gui-animations-1.0.0.jar`, `natorlib-1.0.0.jar` and Fabric API 0.161.0+26.3 in `mods/`.

## Build
Folder `block-gui-animations/` in the my-mods workspace; root `settings.gradle` has `include 'block-gui-animations'`.
Upload the workspace to GitHub and let the Actions workflow build it.

## Not verified (could not compile or run this here; please paste any build error)
Confirmed from Fabric sources: `ScreenEvents.AFTER_INIT`, `ScreenEvents.afterExtract(screen)` with
`(screen, graphics, mouseX, mouseY, tickProgress)` (replaces the old afterRender). From earlier builds of your other
mods: `GuiGraphicsExtractor#fill`, `BuiltInRegistries`, `Identifier`, natorlib `ModConfig` / `LibCommands`.
Still from memory, most likely to need a one-line fix: `AbstractContainerScreen#getMenu()`,
`AbstractContainerMenu#getType()`, `BuiltInRegistries.MENU`, `UseBlockCallback` lambda
`(player, level, hand, hitResult)`, the `AbstractContainerScreen` package path, `Screen#width` / `height`.
