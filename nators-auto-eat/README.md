# Nator's Auto Eat (mod id: `natorautoeat`)

Client-side Fabric mod for Minecraft Java 26.4. When you get hungry it picks food from your hotbar (or offhand),
switches to it, holds "use" until you have finished eating, then switches back. Needs **natorlib 1.1.0+** and
Fabric API. Nothing is needed on the server.

## Custom food (alinea.gg and other servers)
It does not use a list of item names. An item counts as food if it carries the game's own **food** and **consumable**
data, which is what vanilla food, other mods' food and server custom food use, so those work automatically.
I could not find out how alinea.gg builds its custom food, so if some of it is not eaten:
- Hold it in your main hand and run `/autoeat addheld`. It is then eaten like any other food.
- Items with a custom name are remembered by id and name, so two custom foods built on the same base item stay separate.
- A custom food that does not raise your hunger twice in a row is ignored for 2 minutes, so it can never loop.

## What it does and does not do
- Eats when your food level is at or below the threshold (default 14 = 7 of 10 drumsticks).
- Picks the food that fits your missing hunger without wasting any, then the most saturating.
- Skips bad or special foods by default: rotten flesh, spider eye, pufferfish, poisonous potato, raw chicken,
  suspicious stew, golden apples, chorus fruit, ominous bottle (not when the item has a custom name).
- Only looks at the hotbar and offhand. It never moves items around your inventory.
- Waits while a screen is open, while you are already using an item or holding attack, and in creative or spectator.

## Controls
- Keybind (Options > Controls > Key Binds > "Nator's Auto Eat"): Toggle Auto Eat (unbound until you set it).
- `/autoeat` status, `/autoeat toggle`
- `/autoeat hunger_up` / `hunger_down`: eat later / sooner, in steps of 2 (between 2 and 19)
- `/autoeat addheld` / `removeheld`: add or remove the held item as food
- `/autoeat avoidheld` / `unavoidheld`: never eat the held item / allow it again
- `/autoeat list`: show both lists. Saved in `config/natorautoeat.properties`.

## Install
Put `nators-auto-eat-1.0.0.jar`, `natorlib-1.1.0.jar` and Fabric API 0.169.2+26.4 in `mods/`.

## Not verified (could not compile or run this here; please paste any build error)
From earlier working builds: `Hotbars.select`, `useItem`, natorlib `ModConfig` / `LibCommands`, `ClientTickEvents`.
Still from memory, most likely to need a one-line fix: `DataComponents.FOOD` / `CONSUMABLE` / `CUSTOM_NAME`,
`FoodProperties#nutrition()` / `saturation()`, `Player#getFoodData().getFoodLevel()`, `Player#isCreative()`,
`Player#getOffhandItem()`, `Minecraft#options` `keyUse` / `keyAttack` with `KeyMapping#setDown`,
`ItemStack#getHoverName()`.
Some servers ban auto-eat mods. I could not check the alinea.gg rules, so please check them before using it.
