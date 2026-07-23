# 🎁 VaultCrates

> A crate and loot-box system with an animated spin GUI and PDC-based keys.

![Paper](https://img.shields.io/badge/Paper-1.21%2B-2196F3?style=for-the-badge&logo=minecraft&logoColor=white) ![Java](https://img.shields.io/badge/Java-21-E76F00?style=for-the-badge&logo=openjdk&logoColor=white) ![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white) ![License](https://img.shields.io/badge/License-MIT-3DA639?style=for-the-badge)

VaultCrates turns keys into an event. Keys are ItemStacks tagged in the PersistentDataContainer, and opening one launches a decelerating spin animation that lands on a weighted-random reward — delivered exactly once, even if the player closes the GUI early or the server shuts down mid-spin.

## ✨ Features

- Keys identified strictly by **PDC data**, never by display name
- Weighted reward rolls with per-reward commands and broadcasts
- Animated, decelerating spin GUI with ticking and fanfare sounds
- Reward granted **exactly once** — early close and shutdown safe
- `/vc preview` shows real win percentages computed from weights
- Two fully configured example crates (`common`, `legendary`)

## ⌨️ Commands

| Command | Aliases | Description | Permission |
| --- | --- | --- | --- |
| /vaultcrates give <player> <crate> <amount> | `vc`, `crates` | Give crate keys | `vaultcrates.admin` |
| /vaultcrates preview <crate> | `vc`, `crates` | Preview a crate's rewards and odds | `vaultcrates.use` |
| /vaultcrates list | `vc`, `crates` | List configured crates | `vaultcrates.use` |
| /vaultcrates reload | `vc`, `crates` | Reload the configuration | `vaultcrates.admin` |

## 🔐 Permissions

| Permission | Description | Default |
| --- | --- | --- |
| `vaultcrates.use` | Base command access | `op` |
| `vaultcrates.admin` | Give keys and reload | `op` |
| `vaultcrates.open` | Open crates with keys | `true` |

## ⚙️ Configuration

Everything is configurable in `config.yml`:

- `crates` map with per-crate key material, key name and a weighted `rewards` list
- `spin-duration-ticks`
- a full `messages:` section

## 📦 Installation

1. Download the latest release jar, or build it yourself (see below).
2. No hard dependencies.
3. Drop the jar into your server's `plugins/` folder and restart.

## 🛠️ Building from source

Requires **JDK 21** and **Maven 3.9+**.

```bash
mvn clean package
```

The runnable jar is written to `target/VaultCrates-1.0.0.jar`.

## 🧱 Architecture

Packages: `crate` (manager, crate, reward, weighted roller), `key` (PDC key factory), `gui` (spin animation + custom holder), `item` (fluent builder), `listener`, `command`, `util`.

This project targets **Paper 1.21+** and Paper forks (Purpur, Pufferfish). All user-facing text uses the Adventure API (MiniMessage), which is native to Paper. The source is written to a senior standard with clear package separation and no code comments.

## 📄 License

Released under the MIT License. © 2026 CraftForge.
