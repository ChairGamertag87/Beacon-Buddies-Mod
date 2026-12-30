# Beacon Buddies

Find your friends at a glance. A Fabric mod for Minecraft **26.4.1** that puts a beacon beam on every friend, with their distance. It works as soon as it is installed, and shows nothing at all when no friend is around.

[Version française](#version-française)

![Four friends with a colored beam, a label and their distance, and the friends list in the corner](docs/beams.webp)

## What it does

- **Beacon beams**: each friend has a beam in their own color, with a label.
- **Friends list**: a small list in a corner of the screen with each friend's head, name and distance, closest first. No friends, no list.
- **Friends in another dimension**: the list shows which dimension they are in. Between the Overworld and the Nether, it also gives the coordinates to reach on your side to join them, for example `Nether, portal at 120 / -45`.
- **Shared death markers**: when a friend dies, the place is marked for a limited time. Needs the mod on the server. Nothing is marked when `keepInventory` is on.
- **Glowing outline**: off unless the server allows it.
- **Always mutual**: you only see players who can see you. Turn the mod off and you disappear from their screen too. While you are invisible or in spectator mode, you are not shown and you see nobody.

| Death marker | Friends in the Nether |
|---|---|
| ![A red beam with a timer where a friend died](docs/death-marker.webp) | ![Beams in the Nether, and the portal coordinates of a friend in the Overworld](docs/nether.webp) |

## Installation

Requires [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or newer, [Fabric API](https://modrinth.com/mod/fabric-api) and Java 25. The same `.jar` goes in the `mods` folder of the client and of the server.

| Setup | What happens |
|---|---|
| **Client and server** (recommended) | Everything goes through the Minecraft server. By default, all players on the server see each other. This also works for a LAN world, as long as the host has the mod. |
| **Client only** | The mod stays silent until you create or join a group for that server. It then uses an external relay. Every player who wants to see and be seen needs the mod and must be in the group. |

[Mod Menu](https://modrinth.com/mod/modmenu) is optional and adds a configuration button.

## Usage

Press `G` to open the settings, or use the Mod Menu button. The key can be changed in **Options > Controls**.

![The settings screen](docs/settings.webp)

| Command | Action |
|---|---|
| `/buddies` | Show the current state |
| `/buddies on`, `off`, `toggle` | Turn the mod on or off |
| `/buddies list` | List your friends and their distance in the chat |
| `/b <message>` | Send a message to your group only |

![Group messages in the chat](docs/group-chat.webp)

On a server that has the mod and uses private groups (`everyoneTogether` set to `false`):

| Command | Action |
|---|---|
| `/buddies invite <player>` | Invite a player to your group. The invite lasts 5 minutes. |
| `/buddies accept [player]` | Accept an invite. You leave your current group. |
| `/buddies kick <player>` | Remove a player, if you created the group |
| `/buddies leave` | Leave the group |

On a server that does not have the mod:

| Command | Action |
|---|---|
| `/buddies create` | Create a group and get a code to share |
| `/buddies join <code>` | Join a friend's group |
| `/buddies code` | Show the code again |
| `/buddies leave` | Leave the group |

## For modpack makers

You may include Beacon Buddies in any modpack: it is under the [MIT license](LICENSE). It needs no setup, and players without friends online will not notice it.

### Client files

| File | When it is read |
|---|---|
| `config/beaconbuddies-defaults.json` | Once, when the player has no `beaconbuddies.json` yet. **Use this one in your pack**: updating the pack never overwrites the player's choices. |
| `config/beaconbuddies.json` | At every launch. This is the player's own file, written by the settings screen. |

Both files use the same options. Only write the ones you want to change: missing options keep their default value, and unknown options are ignored. A file with a syntax error is left as it is and the defaults are used. If the player then changes a setting, the broken file is kept as `beaconbuddies.json.invalid`.

For example, `config/beaconbuddies-defaults.json`:

```json
{
  "hudPosition": "TOP_LEFT",
  "maxRows": 5
}
```

| Option | Default | Description |
|---|---|---|
| `enabled` | `true` | The mod is on |
| `hudVisible` | `true` | Show the friends list |
| `hudPosition` | `"TOP_RIGHT"` | `"TOP_RIGHT"`, `"TOP_LEFT"` or `"TOP_CENTER"` |
| `maxRows` | `8` | Friends shown before "+N more", from 3 to 15 |
| `showHeads` | `true` | Player heads in the list |
| `distanceColors` | `true` | Green under 50 blocks, yellow under 200, red beyond |
| `beams` | `true` | Beacon beams |
| `beamLabels` | `true` | Labels on the beams |
| `deathMarkers` | `true` | Shared death markers |
| `glow` | `true` | Glowing outline, only where the server allows it |
| `relayEnabled` | `true` | Allow the fallback relay. `false` means the mod only works on servers that have it. |
| `relayUrl` | `"wss://relay.beaconbuddies.fr/beaconbuddies"` | Address of the relay. It must start with `wss://` (`ws://` only works on localhost). |
| `relayGroups` | `{}` | Groups the player created or joined, by server address. Filled in by the mod and ignored in the defaults file: do not ship it. |

### Server file

`config/beaconbuddies-server.json`, on the server:

| Option | Default | Description |
|---|---|---|
| `enabled` | `true` | `false` turns the mod off for everyone on this server, relay included |
| `everyoneTogether` | `true` | All players see each other. `false`: only players in the same group do. |
| `allowGlow` | `false` | Allow the glowing outline, which can be seen through walls |
| `deathMarkers` | `true` | Share death markers |

## Privacy

- **The server has the mod**: positions only go through the Minecraft server you are playing on. Nothing is sent anywhere else, and the relay is never contacted. Group chat messages are written to the server log, like the normal chat.
- **The server does not have the mod**: nothing is sent unless you create or join a group yourself. From then on, the mod connects to the relay for that server and sends your player name, your UUID, the server address, your position and dimension, and your group chat messages. Your Minecraft account is checked with Mojang; your access token is never sent to the relay.

To stop using the relay, turn off "Fallback relay" in the settings.

## Limits

- The mod is for multiplayer. It has nothing to show when you play alone.
- Without the mod on the server, all players of a group must join with the same address. A domain name and its IP count as two different servers.
- The relay is an external service: if it is down, the mod does not work on servers that do not have it. Offline-mode accounts are not accepted by the relay.
- The glowing outline only appears on players loaded around you.
- The portal coordinates are a simple conversion of your friend's position. The mod does not know whether a portal exists there.
- Some servers forbid showing the position of other players. Check their rules. A server owner can install the mod with `enabled` set to `false` to turn it off.

## Building from source

Requires JDK 25.

```bash
./gradlew build
```

The `.jar` is in `build/libs/`.

## Version française

Beacon Buddies te fait retrouver tes amis d'un coup d'oeil : un faisceau de balise à la couleur de chacun, et une petite liste avec leur distance. Sans ami connecté, rien ne s'affiche. Si un ami est dans le Nether et toi dans l'Overworld, ou l'inverse, la liste donne les coordonnées où aller de ton côté pour le rejoindre.

**Installation** : mets le mod et [Fabric API](https://modrinth.com/mod/fabric-api) dans le dossier `mods`, chez toi et, si possible, sur le serveur. Avec le mod sur le serveur, tout marche sans réglage. Sans lui, il faut créer ou rejoindre un groupe, et le mod passe alors par un relais externe.

**Réglages** : touche `G`, ou bouton de Mod Menu.

**Vie privée** : si le serveur a le mod, rien ne sort du serveur. Sinon, rien n'est envoyé tant que tu n'as pas créé ou rejoint un groupe. Ensuite, le relais reçoit ton pseudo, ton UUID, l'adresse du serveur, ta position avec ta dimension, et tes messages de groupe.

**Créateurs de packs** : mets tes réglages dans `config/beaconbuddies-defaults.json`. Il n'est lu qu'une fois, donc une mise à jour du pack n'écrase pas les choix des joueurs. Les options sont dans la [section anglaise](#for-modpack-makers).

## License

[MIT](LICENSE)
