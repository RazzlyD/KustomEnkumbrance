## Description

KustomEnkumbrance is a Fabric mod for minecraft 1.21.1. It creates a simple weight / encumbering system for minecraft, designed to be highly configurable for the sake of modpack developers.


## Functionality

Adds an encumbering score (0-100) and a configurable movement speed penalty triggered by said score (also 0-100, 0 being no penalty, and 100 rendering the player immobile). Score is applied when any configured item is present anywhere in the **vanilla** inventory, checked for every 10 ticks (0.5 seconds). The score given by any item is configurable through either its ID or its tags. Both the initial score threshold required to trigger penalties (0-100), and the maximum movement speed penalty (0-100) are configurable. The movement speed penalty scales linearly past the configured score threshold (default 0). All above support decimal values.

The config supports both item IDs and item tags. In case of a clash, the score given to the item ID supersedes any tags. In the case of an item with multiple tags configured with different values, the highest score amongst the tags takes precedence.

The mod utilises the GENERIC_MOVEMENT_SPEED attribute for its function. May not be very compatible with other mods that do the same.


## Configuration

This mod can be configured using Mod Menu, or optionally the "enkumbered.json" config file if you really hate yourself. Mod Menu configuration is easy and obvious, json config guide is below. Guide to configuring items is below the json config guide.

### JSON Configuration

"enabled": master switch for the mod. "true" = mod enabled, "false" = mod disabled

"maxSpeedReduction": value from 0.0 to 1.0. represents the maximum applicable speed penalty from the mod, in %. 0.0 (0%)= full movement speed at max penalty, 1.0 (100%) = no movement at all at maximum penalty

"speedLossThreshold": the value, from 0.0 to 1.0 (representing 1-100), that encumbrance score must reach before speed penalties begin. 0.0 = movement speed penalties begin immediately, 0.5 = movement speed penalties begin at 50/100 encumbrance, 1.0 = movement speed penalties are never incurred (what's the point?)

"showTooltip": toggles the showing of the "Encumbering" tooltip and weight of configured items under their name in game. "true" = tooltips shown, "false" = tooltip hidden.

"showIndicator": toggles the showing of the encumbering state HUD icon (the little kettlebell). "true" = show icon, "false" = hide it

"indicatorPosition" toggles base position of the kettlebell HUD icon to one of 5 presets, respecting any offset values. "hotbar_right" = to the right of the hotbar, "top_left" = top left corner, "top_right" = top right corner, "bottom_left" = bottom left corner, "bottom_right" = bottom right corner

"indicatorOffsetX": adjusts horizontal position of the HUD icon. positive values shift it right, negative values shift it left

"indicatorOffsetY" adjust vertical HUD icon position. positive values shift it down, negative values shift it up.

### Configuring Items

Individual items can have a 'weight' value configured using their item ID. Whole tags of items can be configured to have a shared 'weight' using the tag. Config guides for both Mod Menu and json are below:

#### Mod Menu

head to the "Item Weights" section of the config menu, where there's a drop down like: "(+) (-) Item and Tag Weights". the (+) opens a box for you to add either an item's internal ID (e.g., minecraft:iron_ingot) or a #tag (e.g., #minecraft:logs). in the box to the right you add the weight (encumbrance value) you wish to apply to the item or #tag. this can be any value from 0.0 to 100.0. to delete an entry, click inside its text box then click the (-).

#### JSON Config

here, there are separate "items" and "tags" sections. in both sections, you only write in the {}. for an item, here's a correctly formatted example of an iron ingot:

    {"minecraft:iron_ingot": 1.5}

listing looks like this:

    {"minecraft:iron_ingot": 1.5, "minecraft:oak_log": 5.0, "minecraft:oak_planks": 1.0}

tags work much the same, but when using the json config you must exclude the # of the tag (logs with a weight of 3 used as an example):

    {"minecraft:logs": 3.0}

listing is the same as it is for items:

    {"minecraft:logs": 3.0, "minecraft:axolotl_food": 0.5, "minecraft:dragon_immune": 8.3}


## Requirements

Minecraft 1.21.1
Fabric Loader 0.20.1 or later
Fabric API 0.116.19+1.21.1


## License

This project is licensed under the MIT Licence. 

    






