# AutoRefill

A client-side Fabric mod that refills the item in your hand from your inventory when it runs out.

mod ฝั่ง client ที่หยิบของจากกระเป๋ามาเติมในมือให้เองเมื่อหมด ([อ่านภาษาไทย](#ภาษาไทย))

## Features

- Refills the held item with the same item, searching the main inventory first and then the hotbar
- Replaces an emptied bucket or bottle with a full one
- Puts a new Totem of Undying in your offhand after one is used (since 2.0.0)
- Shows a message above the hotbar and plays a sound on each refill
- Warns you when a held tool or worn armor has 10% durability or 15 uses left

## Versions

| Version | Minecraft | Fabric Loader | Fabric API | Java |
|---|---|---|---|---|
| [4.0.0](https://github.com/dioxygen11/autorefill/releases/tag/v4.0.0-mc1.20.1) (latest) | 1.20.1 | 0.19.2 or newer | Required | 17 or newer |
| [3.0.0](https://github.com/dioxygen11/autorefill/releases/tag/v3.0.0-mc1.20.1) | 1.20.1 | 0.19.2 or newer | Required | 17 or newer |
| [2.0.0](https://github.com/dioxygen11/autorefill/releases/tag/v2.0.0-mc1.21.11) | 1.21.11 | 0.19.2 or newer | Required | 21 or newer |
| [1.0.0](https://github.com/dioxygen11/autorefill/releases/tag/v1.0.0-mc1.21.11) | 1.21.11 | 0.19.2 or newer | Required | 21 or newer |

Pick the file that matches your Minecraft version. See [CHANGELOG.md](CHANGELOG.md) for what changed.

## Install

**Where it goes:** Client. The server does not need it, but some servers do not allow automatic inventory mods, so check the rules first.

1. Install [Fabric Loader](https://fabricmc.net/use/).
2. Download the `.jar` for your Minecraft version from [Releases](https://github.com/dioxygen11/autorefill/releases) and put it in the `mods` folder. Do not use the file ending in `-sources.jar`.
3. Put [Fabric API](https://modrinth.com/mod/fabric-api) for the same Minecraft version in the `mods` folder.

## Known issues

- There is no config screen. Settings are in `AutoRefillConfig.java` and need a rebuild
- There is no in-game key to turn it on or off

## Build from source

You need JDK 21.

```bash
./gradlew build
```

The mod is written to `build/libs/`.

Development notes are in [STATUS.md](STATUS.md) (Thai).

## ภาษาไทย

mod ฝั่ง client ที่หยิบของจากกระเป๋ามาเติมในมือให้เองเมื่อหมด

- เติมของชนิดเดียวกันในมือให้เองเมื่อหมด
- เปลี่ยนถังเปล่าหรือขวดเปล่าเป็นอันใหม่ที่มีของ
- เติม totem มือซ้ายหลังถูกใช้ (ตั้งแต่ 2.0.0)
- มีข้อความและเสียงเมื่อเติม
- เตือนเมื่อเครื่องมือหรือเกราะใกล้พัง

**วิธีลง:** ลง Fabric Loader แล้วโหลดไฟล์ `.jar` ที่ตรงกับเวอร์ชัน Minecraft จาก [Releases](https://github.com/dioxygen11/autorefill/releases) ไปใส่ในโฟลเดอร์ `mods` พร้อม Fabric API ข้อจำกัดและแผนพัฒนาอยู่ใน [STATUS.md](STATUS.md)

## License

[CC0 1.0](LICENSE)
