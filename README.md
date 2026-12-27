<p align="center">
  <a name="revel-lib-banner"><img src="https://raw.githubusercontent.com/reveltechnologies/Revel-Lib/common-api/docs/images/revel_lib_banner.png" alt="Revel Lib" width="460" /></a>
</p>

<p align="center">
  <strong>A cross-loader library mod providing a unified API for modders.</strong>
</p>

<p align="center">
  <a href="https://modrinth.com/mod/revel-lib"><img src="https://img.shields.io/modrinth/dt/revel-lib?label=Modrinth&color=FFE117&labelColor=252426&logo=modrinth&logoColor=FFE117" alt="Modrinth Downloads" /></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/revel-lib"><img src="https://img.shields.io/curseforge/dt/1877211?label=CurseForge&color=FFE117&labelColor=252426&logo=curseforge&logoColor=FFE117" alt="CurseForge Downloads" /></a>
  <a href="https://github.com/reveltechnologies/Revel-Lib/wiki"><img src="https://img.shields.io/badge/Docs-Wiki-FFE117?labelColor=252426" alt="Documentation Wiki" /></a>
  <a href="https://github.com/reveltechnologies/Revel-Lib/issues"><img src="https://img.shields.io/github/issues/reveltechnologies/Revel-Lib?label=Issues&color=FFE117&labelColor=252426" alt="GitHub Issues" /></a>
  <a href="https://discord.gg/WE4vFTRwcV"><img src="https://img.shields.io/discord/1496883883243733156?label=Discord&color=FFE117&labelColor=252426&logo=discord&logoColor=FFE117" alt="Discord" /></a>
  <a href="https://github.com/reveltechnologies/Revel-Lib/blob/common-api/LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0--or--later-FFE117?labelColor=252426" alt="License: GPL-3.0-or-later" /></a>
</p>

## Overview

**Revel Lib** is a cross-loader Minecraft library mod that lets mods share one unified codebase across **Forge**, **NeoForge**, and **Fabric** without repeating loader-specific work.

## For Players

Revel Lib is a **library mod** and does not add standalone gameplay items or blocks on its own. If a mod you use requires Revel Lib:

1. Download the release that matches your **Minecraft version** and **mod loader** (Forge, NeoForge, or Fabric) from [Modrinth](https://modrinth.com/mod/revel-lib) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/revel-lib).
2. Drop the `.jar` file into your `mods/` folder alongside the mod that depends on it.

## For Developers

Revel Lib lets you build a complete Minecraft mod from start to finish in a single shared codebase:

1. **Write Once in a Shared Project**: Keep your mod's core logic in one place without writing separate code for Forge, NeoForge, or Fabric.
2. **Create Content & Assets Easily**: Add custom blocks, items, creative tabs, sounds, and particles, then drop your models and textures into one folder while Revel Lib handles generating resources and loot tables automatically.
3. **Build Rich Mechanics & Interfaces**: Create machines with saved data and custom animations, connect blocks with wires or pipes, interact with the world, and build custom menus and screens that stay synced in multiplayer.
4. **Ship Across Loaders**: Release the same mod smoothly on **Forge**, **NeoForge**, and **Fabric** while Revel Lib bridges the differences between them underneath.

Follow the [Getting Started guide](https://github.com/reveltechnologies/Revel-Lib/wiki/Getting-Started) for project setup, start directly from the ready-to-build [Mod Template](https://github.com/reveltechnologies/revel-lib-mod-template) (with `./gradlew runclient` support), or browse the [Revel Lib Wiki](https://github.com/reveltechnologies/Revel-Lib/wiki) for full guides and API references.

## Links

- **Modrinth:** [modrinth.com/mod/revel-lib](https://modrinth.com/mod/revel-lib)
- **CurseForge:** [curseforge.com/minecraft/mc-mods/revel-lib](https://www.curseforge.com/minecraft/mc-mods/revel-lib)
- **Mod Template:** [reveltechnologies/revel-lib-mod-template](https://github.com/reveltechnologies/revel-lib-mod-template)
- **Packages:** [GitHub Packages](https://github.com/reveltechnologies/Revel-Lib/packages/3471382)
- **Wiki (Docs):** [GitHub Wiki](https://github.com/reveltechnologies/Revel-Lib/wiki)
- **Source:** [GitHub Repository](https://github.com/reveltechnologies/Revel-Lib)
- **Issues:** [GitHub Issues](https://github.com/reveltechnologies/Revel-Lib/issues)
- **Discord:** [Join our Discord](https://discord.gg/WE4vFTRwcV)

## License

Revel Lib is licensed under the **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)**. See [LICENSE](https://github.com/reveltechnologies/Revel-Lib/blob/common-api/LICENSE) for the full text.
