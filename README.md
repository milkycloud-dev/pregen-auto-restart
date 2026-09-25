<p align="center"><img src="assets/icon.png" width="128" height="128" alt="Pregen Auto Restart icon"></p>

<h1 align="center">Pregen Auto Restart</h1>

<p align="center">Bukkit plugin that restarts the server on a fixed interval while world pregeneration is still running, and stops doing so once every world is done. Off by default.</p>

<p align="center">
  <a href="https://github.com/milkycloud-dev/pregen-auto-restart/actions/workflows/build.yml"><img src="https://github.com/milkycloud-dev/pregen-auto-restart/actions/workflows/build.yml/badge.svg" alt="Build"></a>
  <a href="https://github.com/milkycloud-dev/pregen-auto-restart/releases/latest"><img src="https://img.shields.io/github/v/release/milkycloud-dev/pregen-auto-restart" alt="Release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-proprietary-lightgrey" alt="License: proprietary"></a>
</p>

<p align="center"><a href="#english">English</a> | <a href="#русский">Русский</a></p>

<a id="english"></a>

## English

### Overview

On a heavily modded server a long Chunky run slows down with uptime. On the server this plugin was written for, generation fell from about 170 chunks per second to 0.3-4 within 10-25 minutes after start, because of memory pressure. Stopping the server after many hours of generation could also hang while saving worlds.

A regular clean restart keeps generation fast. Doing it by hand for days is not realistic, and a plain scheduled restart keeps restarting after the job is finished. This plugin restarts only while the pregeneration queue still has unfinished worlds.

### How it works

- Every 20 seconds the plugin checks the interval and the pregeneration queue file.
- The queue file is `config/notebuns_pregen.json`, written by the [Hybrid Server Toolkit](https://github.com/milkycloud-dev/hybrid-server-toolkit) mod. The server counts as unfinished while any world in `worlds` is missing from `done`, including worlds that wait for a disk check at startup.
- `warn-seconds` before the restart, players get a chat message.
- The restart is a normal `stop`. Bringing the server back up is the job of the hosting panel or the start script.
- If the queue is disabled, finished or unreadable, nothing happens, even with `enabled: true`. An unreadable file is logged once.

### Requirements

- Java 21
- Bukkit, Spigot or Paper API 1.21
- A process manager that starts the server again after a stop: Pterodactyl or another panel with auto restart, or a start script with a loop
- The Hybrid Server Toolkit pregeneration queue, or any file in the same format

### Installation

1. Download `pregen-auto-restart-<version>.jar` from [Releases](https://github.com/milkycloud-dev/pregen-auto-restart/releases) and put it into `plugins/`.
2. Start the server. The plugin is installed switched off.
3. Turn it on with `/autorestart on` when a pregeneration run starts.

### Configuration

`plugins/NoteBunsRestart/config.yml`:

| Key | Default | Meaning |
|---|---|---|
| `enabled` | `false` | master switch, also changed by `/autorestart on` and `off` |
| `interval-minutes` | `15` | time between restarts, 2 to 1440 |
| `warn-seconds` | `60` | chat warning before a restart, at most half of the interval |
| `queue-file` | `config/notebuns_pregen.json` | queue file, relative to the server root |

### Commands and permissions

| Command | Permission | Effect |
|---|---|---|
| `/autorestart status` | `notebuns.autorestart` (op) | on or off, interval, minutes to the next restart, queue progress |
| `/autorestart on` | `notebuns.autorestart` | switch on; the first restart comes one full interval later |
| `/autorestart off` | `notebuns.autorestart` | switch off; a pending warning is cancelled in chat |
| `/autorestart <minutes>` | `notebuns.autorestart` | set the interval |

The internal plugin name and the permission node are kept from the first deployment, so existing configs keep working.

### Releases

Every tag `v*` is built by GitHub Actions from this source and published in [Releases](../../releases). The build log of each release is public, so every jar can be traced to its commit.

### Known limitations

- The plugin only stops the server. Without a panel or script that starts it again, the server stays down.
- It understands one queue format. The file is read with regular expressions, not a full JSON parser, which is enough for the file the toolkit writes.
- The interval counts from server start or from the moment `/autorestart on` was run, not from wall clock time.
- Messages are in Russian.

### License

Proprietary, all rights reserved. Official release binaries may be run unmodified on servers you operate. Copying, modifying or redistributing the code or the binaries requires written permission. Full terms: [LICENSE](LICENSE).

<a id="русский"></a>

## Русский

### Обзор

На сервере с большим количеством модов долгий прогон Chunky замедляется по мере работы сервера. На сервере, для которого писался этот плагин, генерация через 10-25 минут после старта падала примерно со 170 чанков в секунду до 0.3-4 из-за нехватки памяти. К тому же остановка сервера после многих часов генерации могла зависнуть на сохранении миров.

Регулярный чистый перезапуск держит скорость генерации. Делать его руками несколько суток подряд нереально, а обычный перезапуск по расписанию продолжит работать и после того, как генерация закончится. Этот плагин перезапускает сервер, только пока в очереди прегенерации есть незаконченные миры.

### Как работает

- Раз в 20 секунд плагин проверяет интервал и файл очереди прегенерации.
- Файл очереди `config/notebuns_pregen.json` пишет мод [Hybrid Server Toolkit](https://github.com/milkycloud-dev/hybrid-server-toolkit). Генерация считается незаконченной, пока в `done` нет хотя бы одного мира из `worlds`, включая миры, которые ждут проверки диска при старте.
- За `warn-seconds` до перезапуска игроки получают сообщение в чат.
- Перезапуск идёт обычным `stop`. Поднять сервер обратно должна панель хостинга или стартовый скрипт.
- Если очередь выключена, закончена или файл не читается, ничего не происходит даже при `enabled: true`. Нечитаемый файл пишется в лог один раз.

### Требования

- Java 21
- API Bukkit, Spigot или Paper 1.21
- Что-то, что поднимает сервер после остановки: Pterodactyl или другая панель с автоперезапуском, либо стартовый скрипт с циклом
- Очередь прегенерации из Hybrid Server Toolkit или любой файл того же формата

### Установка

1. Скачать `pregen-auto-restart-<версия>.jar` из [Releases](https://github.com/milkycloud-dev/pregen-auto-restart/releases) и положить в `plugins/`.
2. Запустить сервер. Плагин ставится выключенным.
3. Включить его командой `/autorestart on`, когда начинается прогон прегенерации.

### Настройки

`plugins/NoteBunsRestart/config.yml`:

| Ключ | По умолчанию | Назначение |
|---|---|---|
| `enabled` | `false` | главный выключатель, его же меняют `/autorestart on` и `off` |
| `interval-minutes` | `15` | время между перезапусками, от 2 до 1440 |
| `warn-seconds` | `60` | предупреждение в чат перед перезапуском, не больше половины интервала |
| `queue-file` | `config/notebuns_pregen.json` | файл очереди относительно корня сервера |

### Команды и права

| Команда | Право | Что делает |
|---|---|---|
| `/autorestart status` | `notebuns.autorestart` (op) | включён ли, интервал, минут до следующего перезапуска, прогресс очереди |
| `/autorestart on` | `notebuns.autorestart` | включить; первый перезапуск через полный интервал |
| `/autorestart off` | `notebuns.autorestart` | выключить; уже объявленный перезапуск отменяется в чате |
| `/autorestart <минуты>` | `notebuns.autorestart` | задать интервал |

Внутреннее имя плагина и право доступа остались от первой установки, чтобы старые конфиги продолжали работать.

### Релизы

Каждый тег `v*` собирается из этих исходников в GitHub Actions и публикуется в [Releases](../../releases). Лог сборки каждого релиза открыт, так что любой jar можно сверить с его коммитом.

### Известные ограничения

- Плагин только останавливает сервер. Без панели или скрипта, который его поднимет, сервер так и останется выключенным.
- Понимает один формат очереди. Файл читается регулярными выражениями, а не полноценным разбором JSON. Для файла, который пишет мод, этого хватает.
- Интервал отсчитывается от старта сервера или от момента `/autorestart on`, а не по часам.
- Сообщения на русском.

### Лицензия

Проприетарная, все права защищены. Официальные сборки из релизов можно запускать без изменений на своих серверах. Копировать, изменять и распространять код или сборки можно только с письменного разрешения. Полный текст: [LICENSE](LICENSE).
