# Hypixel Rank Logger

A client-side Minecraft Fabric mod that monitors the Hypixel network chat and logs when players with specific ranks (such as Admin, Game Master, Moderator, Helper, Owner, Youtuber or MVP++) join or leave the network. When a tracked rank joins, the mod prints a message like "PlayerName (Admin) JOIN the network" in your local chat in green, and when they leave, it prints a red message. Only players matching your configured rank list are logged, and the mod only runs while you are connected to a Hypixel server. Messages can be customized with a template using {rank}, {player} and {event} placeholders, and everything is managed in-game through the /ranklog command. The mod is purely client-side: it only reads publicly visible join/leave chat messages and does not automate any gameplay.

## Install

1. Install the Fabric Loader for Minecraft 26.3 (Loader 0.20.1 or newer) and Fabric API.
2. Place the mod jar file into your `.minecraft/mods` folder.
3. Launch the game with the Fabric profile. On first start the mod creates the config file `config/hypixelranklog.json` with a default list of tracked ranks.
4. Join `hypixel.net` to start logging.

## Use

1. Open the config file `.minecraft/config/hypixelranklog.json` to set the tracked ranks and message template, or manage everything in-game (see below).
2. Connect to Hypixel. Whenever a player with a tracked rank joins or leaves the network, you will see a colored message in your chat (green = join, red = leave) with a timestamp.
3. Available client commands:
   - `/ranklog status` – show current settings.
   - `/ranklog toggle` – enable or disable logging.
   - `/ranklog ranks` – list the currently tracked ranks.
   - `/ranklog add <rank>` – add a rank to the tracked list.
   - `/ranklog remove <rank>` – remove a rank from the tracked list.
   - `/ranklog template <text>` – change the message template. Placeholders: `{rank}`, `{player}`, `{event}` (JOIN or LEAVE).
4. Config file options: `trackedRanks` (list of ranks to watch), `template` (log message format), `channelPrefix` and `enabled` (turn logging on/off).

---

More Minecraft mod projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/35d9df71-7808-4436-b16c-d217887ecb45?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=35d9df71-7808-4436-b16c-d217887ecb45
