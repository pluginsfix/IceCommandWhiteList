# IceCommandWhiteList

Плагин фильтрации команд, TabCompleter и группового доступа по привилегиям в стиле **IceWorld** для Paper и Folia (Java 21).

## Возможности

- Полное скрытие неразрешённых команд из Tab-дополнения (`PlayerCommandSendEvent`)
- Блокировка `/pl`, `/plugins`, `/ver`, `/version`, `/about`, `/icanhasbukkit`, `/help` и всех команд вне белого списка
- Блокировка команд с двоеточием (`/bukkit:pl`, `/essentials:fly`, `/minecraft:me` и т.д.)
- Групповые белые списки команд по привилегиям (`default`, `ice`, `blaze`, `frost`, `dragon`, `phantom`, `astral` и любые свои группы)
- Мгновенное обновление списка команд у игроков онлайн после `/icwl reload`, `/icwl add` и `/icwl remove`
- Уведомления администраторам и в консоль при попытке игрока ввести заблокированную команду (`/icwl notify`)

## Команды

- `/icwl reload` — перезагрузить `config.yml` и `messages.yml`
- `/icwl list [группа]` — показать разрешённые команды группы
- `/icwl add <группа> <команда>` — добавить команду в белый список группы
- `/icwl remove <группа> <команда>` — удалить команду из белого списка группы
- `/icwl notify` — включить/выключить уведомления о попытках ввода запрещённых команд

Алиас: `/icecommandwhitelist`.

## Права (Permissions)

- `icecommandwhitelist.admin` — доступ ко всем командам `/icwl` и полный обход фильтра (по умолчанию `op`)
- `icecommandwhitelist.bypass` — обход фильтрации команд и TabCompleter (по умолчанию `op`)
- `icecommandwhitelist.notify` — получение уведомлений о попытках ввода заблокированных команд (по умолчанию `op`)
- `icecommandwhitelist.group.<группа>` — доступ к командам соответствующей группы (например, `icecommandwhitelist.group.dragon`)
- `icecommandwhitelist.group.default` — базовая группа для всех игроков (по умолчанию `true`)

## Установка

1. Скачайте готовый `.jar` файл из раздела **Releases**.
2. Поместите файл в папку `plugins/` вашего сервера (Paper / Purpur / Folia 1.21+).
3. Перезапустите сервер и настройте группы в `plugins/IceCommandWhiteList/config.yml`.
