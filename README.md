# RealisticSizeMobs

[![GitHub license](https://img.shields.io/github/license/oshifugo/RealisticSizeMobs)](https://github.com/oshifugo/RealisticSizeMobs/blob/main/LICENSE)
[![Spigot](https://img.shields.io/badge/Spigot-1.21.1-orange)](https://spigotmc.org)

**RealisticSizeMobs** — a plugin for Minecraft that allows you to change the size and attributes of mobs through a simple config.

## ✨ Opportunities

- 📏 Changing the size of mobs
- 🦘 Setting the jump height
- 🚶 Setting the step height
- ⚔️ Damage Change
- ❤️ Changing Maximum Health
- 🌍 Multi-language support (RU/EN/DE)
- 🎮 A convenient command to set up via summoning eggs

![image](https://media.discordapp.net/attachments/1035207814194401360/1502242806394126376/rsp.png?ex=69ff0023&is=69fdaea3&hm=007f023dd2a07ef3c9145b2b5226c66ac685f7341feb231685ae468d23d53ee2&=&format=webp&quality=lossless)

## 📥 Установка

1. Download `RealisticSizeMobs.jar`
2. Put it in the folder `/plugins`
3. Restart the server
4. Configure it `config.yml`

## 🔧 Commands

| Team | Description | Permissions |
|---------|----------|-------|
| `/rsm reload` | Reload configs | realisticsizemobs.reload |
| `/rsm setsize <scale> [jump=value] [step=value] [damage=value] [health=value]` | Set the parameters of the mob from the egg | realisticsizemobs.setsize |

## 📁 Configuration

**config.yml**
```yaml
debug: false
lang: ru

mobs:
  ZOMBIE:
    scale: 1.5
    jump_height: default
    step_height: default
    damage: 5.0
    max_health: 30.0
  
  ALL:
    scale: default
    jump_height: default
    step_height: default
    damage: default
    max_health: default
```

## 📝 Requirements
- Minecraft: 1.21.1+
- Server: Paper / Purpur / Spigot

## 📜 License
- MIT License

## 👤 Author
- OshiFugo
