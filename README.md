# PinataParty — Folia / Canvas Patched

![Java 25](https://img.shields.io/badge/Java-25-orange)
![PinataParty 2.71.0](https://img.shields.io/badge/PinataParty-2.71.0-green)
![Server: Canvas / Folia](https://img.shields.io/badge/Server-Canvas%20%7C%20Folia-blue)

Patch layer kompatibilitas **Folia / Canvas** untuk plugin **PinataParty 2.71.0**.

Repo ini berisi source patch + build script untuk menghasilkan JAR yang aman dijalankan di Folia/Canvas. Scheduling sudah memakai API Folia langsung; FoliaLib, bStats, dan update-checker sudah dibuang.

> README ini sekaligus menjadi wiki ringkas plugin: fitur, command, permission, placeholder, config, dan cara build.

## Daftar Isi

- [Tentang PinataParty](#tentang-pinataparty)
- [Fitur Utama](#fitur-utama)
- [Cara Kerja Event Pinata](#cara-kerja-event-pinata)
- [Requirement & Hook](#requirement--hook)
- [Command](#command)
- [Permission](#permission)
- [Placeholder PlaceholderAPI](#placeholder-placeholderapi)
- [File Config](#file-config)
- [Reward Command & Cumulative Reward](#reward-command--cumulative-reward)
- [Build dari Source](#build-dari-source)
- [Struktur Patch Layer](#struktur-patch-layer)

---

## Tentang PinataParty

**PinataParty** adalah plugin event server berbasis vote. Vote dari player mengisi counter global; saat target vote tercapai, muncul **Pinata** (Llama) dengan boss bar, hitbox, effect, ability, dan reward command. Player memukul Pinata sampai habis, lalu mendapatkan reward sesuai konfigurasi.

Selain vote, Pinata juga bisa dipicu lewat **money pool** (`/pinatapool`) menggunakan ekonomi Vault, atau secara manual oleh admin lewat `/pp summon` / `/pp spawn`.

Cocok untuk server yang ingin event otomatis dari vote tanpa harus memiliki event manager eksternal.

## Fitur Utama

- **Auto summon dari vote** — Pinata muncul setelah sejumlah vote global tercapai.
- **Countdown & boss bar** — Countdown sebelum spawn, health boss bar, nama Pinata, dan efek visual.
- **Rainbow & particle effect** — Nama/boss bar rainbow dan beberapa gaya particle.
- **Pinata abilities** — Teleport, knockback, shoot-up, baby transform, speed-up.
- **Reward command lengkap** — Command untuk vote, hit, last-hit, die, spawn, countdown, dan sebagainya.
- **Cumulative rewards** — Reward berdasarkan total vote atau reward berulang setiap X vote.
- **Offline voting** — Vote saat player offline masuk antrean dan diproses saat player masuk (termasuk dukungan HuskSync).
- **Money pool** — Pool uang menggunakan Vault; Pinata otomatis summon saat target uang terpenuhi.
- **Vote reminder** — Pesan pengingat ke player yang belum vote.
- **Material whitelist** — Batasi item yang boleh dipakai memukul Pinata.
- **Hit cooldown & hit amount** — Cooldown hit global/per-player dan batas jumlah hit bebas per player.
- **Advanced pathfinding** — Pathfinding Pinata untuk Paper/Canvas.
- **PlaceholderAPI** — Placeholder global, pool, dan per-player.
- **CrackShot & HuskSync hook** — Integrasi opsional.
- **Folia/Canvas ready** — Semua task dijalankan lewat scheduler Folia/region/entity yang sesuai.

## Cara Kerja Event Pinata

1. Player vote lewat plugin Votifier-compatible.
2. Vote global bertambah (`current_votes`).
3. Jika `auto-summon.votes-needed` tercapai:
   - command `votes-reached` dijalankan,
   - counter vote di-reset,
   - Pinata dipilih dari `auto-summon.spawn-locations`,
   - countdown dimulai (jika `pinata.countdown.enabled: true`),
   - Pinata spawn setelah countdown selesai.
4. Player memukul Pinata:
   - dicek permission, material whitelist, cooldown, dan recent-voter restriction,
   - health Pinata berkurang,
   - aba tangan Pinata menyimpan daftar hitter,
   - command event `hit` dijalankan,
   - ability Pinata bisa terpilih secara acak.
5. Hit terakhir:
   - command `last-hit` dijalankan,
   - command `die` dijalankan untuk player terkait (atau sekali jika `once: true`),
   - firework, sound, dan effect kematian diproses.

## Requirement & Hook

- **Server:** Folia / Canvas (build patch repo ini). Base plugin: PinataParty 2.71.0, minimal Minecraft 1.13; patch layer ini ditujukan untuk Canvas 26.1.2 / Java 25.
- **Wajib:** Java 25 untuk build dari source.
- **Opsional (hook runtime):**
  - **Votifier / NuVotifier / VotifierPlus / ZenVotifier bridge** — sumber vote.
  - **Vault + ekonomi** — mengaktifkan `/pinatapool`.
  - **PlaceholderAPI** — mengaktifkan placeholder `%pinataparty_*%`.
  - **CrackShot** — Pinata bisa dikenai damage senjata CrackShot.
  - **HuskSync** — antrean offline vote diproses setelah sinkronisasi data player selesai.

## Command

### `/pinataparty` (alias: `/pinatap`, `/pparty`, `/pinata`, `/pp`)

Base command untuk admin. Semua subcommand membutuhkan permission `pinataparty.admin`.

| Command | Fungsi |
|---|---|
| `/pp` | Menampilkan halaman bantuan. |
| `/pp summon [player]` | Summon Pinata di lokasi player yang disebut, atau di lokasi sendiri jika tanpa argumen (harus player). |
| `/pp spawn <location>` | Summon Pinata di lokasi custom dari config (`custom-locations`). |
| `/pp spawn <loc1/loc2/loc3/...>` | Summon Pinata di salah satu lokasi custom secara acak. |
| `/pp spawn <player>` | Summon Pinata di lokasi player online. |
| `/pp spawn <player1/player2/...>` | Summon Pinata di lokasi salah satu player online secara acak. |
| `/pp killall` | Menghapus semua Pinata aktif. |
| `/pp reload` | Reload config plugin dan menghapus Pinata aktif. Beberapa setting tetap butuh restart server. |
| `/pp testvote <player> [amount]` | Simulasi vote lewat event Votifier. Butuh Votifier/VotifierPlus terpasang. |
| `/pp addvote <player> [amount]` | Tambah vote langsung tanpa event Votifier. |
| `/pp list` | Menampilkan daftar Pinata aktif beserta entity ID, koordinat, dan world; menampilkan juga jumlah Pinata yang masih countdown. |
| `/pp modifyvote <player> <add/remove/set> <amount>` | Ubah jumlah vote player. Tidak memberi reward vote. |

### `/pinatapool [amount]`

Menambah uang ke money pool. Hanya bisa dipakai player dan hanya tersedia jika Vault + ekonomi terdeteksi.

- Tanpa argumen: menampilkan jumlah uang pool saat ini dan targetnya.
- Dengan `amount`: menyetor uang ke pool (dibatasi `money-pool.command.min` / `max` dan cooldown).
- Permission: `pinataparty.pool`.

### `/vote`

Menampilkan pesan vote dari `language.vote-command` (link vote bisa diedit di config). Hanya didaftarkan jika `vote-command: true`.

## Permission

| Permission | Fungsi | Default |
|---|---|---|
| `pinataparty.admin` | Akses `/pp` dan semua subcommand admin. | Perlu diberi ke admin/OP. |
| `pinataparty.pool` | Akses `/pinatapool`. | Perlu diberi ke player yang boleh isi pool. |
| `pinataparty.hit` | Permission untuk memukul Pinata, jika `hit-permission.enabled: true`. Nama permission bisa diubah lewat `hit-permission.permission`. | Opsional. |
| `pinataparty.hitamount.<n>` | Menentukan jumlah hit per pemukulan untuk player. Nilai `n` dicek dari `max-player-hit-amount` turun ke `1`; default `1`. | Opsional. |
| `pinataparty.extrarewards` | Contoh permission di `commands.yml` untuk reward tambahan; sifatnya hanya contoh config, bukan hardcoded. | Opsional. |

> Permission di atas tidak dideklarasikan di `plugin.yml`, jadi atur lewat LuckPerms/permission manager. Untuk admin, berikan `pinataparty.admin` (OP juga bisa diberi wildcard/OP sesuai kebijakan server).

## Placeholder PlaceholderAPI

Format: `%pinataparty_<key>%`

Contoh: `%pinataparty_votes_left%`, `%pinataparty_votes_total%`.

Tampilan/format nilai placeholder bisa diubah di `placeholders.yml` (bagian `placeholders:`).

### Placeholder Global / Event

| Placeholder | Keterangan |
|---|---|
| `%pinataparty_votes_left%` | Sisa vote sampai auto-summon (`votes-needed - current votes`). |
| `%pinataparty_votes_needed%` | Target vote untuk auto-summon (`auto-summon.votes-needed`). |
| `%pinataparty_current_votes%` | Jumlah vote global saat ini. |
| `%pinataparty_is_active%` | `true` jika ada Pinata aktif, `false` jika tidak ada. |
| `%pinataparty_active_count%` | Jumlah Pinata aktif. |
| `%pinataparty_money_left%` | Sisa uang yang dibutuhkan money pool. |
| `%pinataparty_money_needed%` | Target uang money pool (`money-pool.money-needed`). |
| `%pinataparty_current_money%` | Uang yang sudah terkumpul di money pool. |

### Placeholder Player

| Placeholder | Keterangan |
|---|---|
| `%pinataparty_votes_total%` | Total vote player. |
| `%pinataparty_votes_queued%` | Jumlah vote offline yang masih di antrean player. |
| `%pinataparty_votes_total_and_queued%` | Total vote player + vote yang masih di antrean. |
| `%pinataparty_last_vote_time%` | Timestamp vote terakhir dalam milidetik (raw long). |
| `%pinataparty_next_vote_time%` | Timestamp vote berikutnya dalam milidetik (last vote + 24 jam). |
| `%pinataparty_last_vote_time_formatted%` | Waktu vote terakhir sesuai format `last_vote_time_formatted.format`, atau pesan `never-voted` jika belum pernah vote. |
| `%pinataparty_next_vote_time_formatted%` | Waktu vote berikutnya sesuai format, atau pesan `never-voted` jika belum pernah vote. |
| `%pinataparty_next_vote_time_countdown%` | Countdown `HH:mm:ss` menuju vote berikutnya, atau pesan `can-vote` jika sudah bisa vote/belum pernah vote. |

Format tanggal memakai pola `SimpleDateFormat` (default `MM:dd:yyyy HH:mm:ss`). Countdown hanya mendukung `HH`, `mm`, dan `ss`.

## File Config

Config bawaan dipisah per topik. File-file tambahan di-merge sebagai **default** ke `config.yml` saat enable/reload; nilai yang sudah ada di config live tetap menang.

| File | Isi |
|---|---|
| `config.yml` | Setting inti: update-notify, save task, vote reminder, offline voting, vote command, whitelist material, hit permission, recent-voter restriction. |
| `locations.yml` | Auto-summon (`votes-needed`, `amount`, `spawn-locations`) dan `custom-locations`. |
| `pinata.yml` | Health, life-span, warna/glow/particle/carpet/chest Llama, boss bar, countdown, movement, pathfinding, hit cooldown, hit sound. |
| `abilities.yml` | Ability Pinata: teleport, knockback, shoot-up, baby-transform, speed-up (chance, radius, sound, duration). |
| `pool.yml` | Money pool: target uang, min/max setoran, cooldown command, cooldown pool, lokasi spawn. |
| `commands.yml` | Command event (`votes-reached`, `countdown-start`, `countdown-end`, `spawn`, `hit`, `last-hit`, `die`, `player-vote`) dan `cumulative-rewards`. |
| `language.yml` | Semua pesan in-game (no permission, spawn, die, boss bar, countdown, money pool, vote reminder, vote command). |
| `placeholders.yml` | Template output untuk semua placeholder `%pinataparty_*%`. |
| `death-beat.yml` | Melodi note block saat Pinata mati. |

Data runtime disimpan di folder plugin (`data.yml`): total vote global, saldo money pool, vote per player, antrean vote offline, dan timestamp vote terakhir.

> Beberapa setting hanya aktif setelah **restart server**, bukan `/pp reload` (misalnya pendaftaran command `/vote` dan perubahan hook).

## Reward Command & Cumulative Reward

Di `commands.yml`, command dijalankan dari atas ke bawah dan mendukung opsi:

| Opsi | Fungsi |
|---|---|
| `chance` | Persentase peluang command dijalankan (0–100). |
| `stop` | Jika reward ini kena, berhenti mengecek reward berikutnya. |
| `permission` | Command hanya jalan untuk player yang punya permission tersebut. |
| `random-line` | Pilih satu baris command secara acak dari list `command`. |
| `once` | Command dijalankan sekali saja (untuk event seperti `die`) tanpa replace `%player%`. |
| `ignore-vanish` | Lewati player yang sedang vanish. |
| `ignore-offline-vote` | Lewati command yang berasal dari vote offline. |

Placeholder di command: `%player%` selalu diganti nama player; jika PlaceholderAPI aktif, placeholder PAPI juga ikut diproses.

Event yang tersedia:

- `votes-reached`
- `countdown-start`
- `countdown-end`
- `spawn`
- `hit`
- `last-hit`
- `die`
- `player-vote`

`cumulative-rewards` mendukung:

- `type: total` — reward diberikan sekali saat jumlah vote player mencapai `amount`.
- `type: repeat` — reward diberikan setiap kelipatan `amount` vote.
- `permission` — opsional.
- `command` — list command yang dijalankan.

## Build dari Source

Butuh JDK 25 (`java` di PATH atau `JAVA_HOME`), `git`, `bash`, `curl`, `unzip`, dan akses jaringan (Maven + Vineflower).

```bash
cp /path/to/PinataParty-2.71.0.jar libs/pinataparty/
bash tools/scripts/decompile_src.sh
bash tools/scripts/apply_patches.sh
./gradlew clean build
# → build/libs/PinataParty-2.71.0-folia-patched.jar
```

Siklus edit:

```bash
# edit file di work/patched/
bash tools/scripts/generate_patches.sh
./gradlew clean build
```

Agent rules detail ada di [`AGENTS.md`](AGENTS.md). Catatan perubahan ada di [`CHANGELOG.md`](CHANGELOG.md).

## Struktur Patch Layer

```
libs/pinataparty/PinataParty-2.71.0.jar
        │  decompile (Vineflower)          work/decompiled/  (read-only)
        │  apply patches/*.patch            work/patched/     (edit di sini)
        ▼  compile patched classes (Canvas API via Maven)
2-layer JAR:  original classes  →  patched classes override
              (FoliaLib/bStats/removed paths excluded)
```

Base: **PinataParty 2.71.0**

Patch: lihat folder [`patches/`](patches/) (satu patch per class yang diubah).
