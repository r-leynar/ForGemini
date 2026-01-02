# VesperiaStars - Плагин Экономики и Косметики для Minecraft

![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-green.svg)
![Paper](https://img.shields.io/badge/Paper-1.21.11-red.svg)

**VesperiaStars** — это комплексный плагин для Minecraft серверов на базе Paper 1.21.11, который реализует кастомную экономическую систему с валютой "Звёздочки" (✯), уникальную механику выпадения валюты с боссов с анимацией "Вознесения", систему косметических эффектов (партиклов) и динамический GUI магазин.

---

## 📋 Содержание

- [Особенности](#-особенности)
- [Требования](#-требования)
- [Установка](#-установка)
- [Конфигурация](#-конфигурация)
- [Команды](#-команды)
- [Права доступа (Permissions)](#-права-доступа-permissions)
- [PlaceholderAPI](#-placeholderapi)
- [API для разработчиков](#-api-для-разработчиков)
- [Механика дропа с боссов](#-механика-дропа-с-боссов)
- [Система косметики](#-система-косметики)
- [FAQ](#-faq)

---

## ✨ Особенности

### 💰 Экономика
- **Кастомная валюта "Звёздочки" (✯)** — виртуальная и физическая валюта
- **Интеграция с Vault** — поддержка долларов ($) через Vault API
- **База данных** — SQLite (локально) или MySQL (удалённо)
- **Физические предметы** — игроки могут выводить валюту в предметы для торговли

### 🎯 Механика дропа с боссов
- **Уникальная анимация "Вознесения"** — эпичная анимация подбора звезды
- **Anti-Steal защита** — звезда защищена для топ дамагера на 30 секунд
- **Настраиваемые источники** — конфигурируемые шансы и количество для каждого босса
- **Broadcast сообщения** — красивые уведомления о дропе

### 🎨 Система косметики
- **4 категории эффектов**: Крылья, Ауры Ног, Ауры Тела, След
- **5 уровней редкости**: Common, Rare, Epic, Mythic, Divine
- **72 готовых эффекта** — полный набор косметики из коробки
- **Аренда на время** — покупка на 1 день или 7 дней со скидкой
- **Асинхронный рендеринг** — оптимизированная обработка партиклов без лагов

### 🛒 GUI Магазин
- **Динамическое меню** — полностью настраиваемое через конфиг
- **Custom Heads** — красивые иконки товаров (Base64 текстуры)
- **Пагинация** — удобная навигация по страницам
- **Визуальные индикаторы** — показывает купленные и надетые эффекты

### 🔐 Гибридная система прав
- **База данных + LuckPerms** — гибкая система доступа к косметике
- **VIP/Bypass права** — для монетизации сервера
- **Точечные права** — доступ к конкретным эффектам

---

## 📦 Требования

### Обязательные зависимости:
- **Paper 1.21.11** или выше
- **Java 21** или выше
- **Vault** — для интеграции с экономикой
- **PlaceholderAPI** — для плейсхолдеров в чате/TAB
- **ProtocolLib** — для продвинутой работы с NBT (опционально, Paper 1.21+ имеет улучшенный NBT API)

### Рекомендуемые плагины:
- **LuckPerms** — для гибкой системы прав
- **EssentialsX** — для управления долларами (если не используете встроенную экономику)

---

## 🚀 Установка

1. **Скачайте плагин** `VesperiaStars-1.0.0.jar`
2. **Поместите в папку** `plugins/`
3. **Установите зависимости**: Vault, PlaceholderAPI, ProtocolLib
4. **Запустите сервер** — плагин создаст конфигурационные файлы
5. **Настройте конфиги** (см. раздел [Конфигурация](#-конфигурация))
6. **Перезагрузите плагин**: `/stars reload` или перезапустите сервер

---

## ⚙️ Конфигурация

Плагин создаёт следующие файлы в папке `plugins/VesperiaStars/`:

### `config.yml` — Основные настройки

```yaml
# Настройки базы данных
database:
  type: SQLITE  # SQLITE или MYSQL
  host: localhost
  port: 3306
  database: vesperia
  username: root
  password: ""
  table_prefix: "vesperia_"

# Общие настройки
settings:
  debug: false
  language: ru

# Настройки валют
currencies:
  stars:
    enabled: true
    display_name: "<gradient:#9F00FF:#8000FF>Звёздочки</gradient>"
    symbol: "✯"
    decimals: 0
    max_balance: 999999999
    physical_item:
      material: NETHER_STAR
      name: "<gradient:#9F00FF:#8000FF>✧ Звезда Vesperia ✧</gradient>"
      glow: true
```

### `drops.yml` — Настройки дропа с боссов

```yaml
mechanics:
  physical_item:
    prevent_fire: true
    prevent_blast: true
    prevent_despawn: true
    glowing: true
  
  ascension:
    enabled: true
    duration_ticks: 30
    lift_height: 2.0
    spin_speed: 20
    protection_duration: 30  # секунд
    sound_charge: BLOCK_NOTE_BLOCK_CHIME
    sound_finish: ENTITY_PLAYER_LEVELUP
    particle_finish: EXPLOSION

sources:
  ENDER_DRAGON:
    enabled: true
    min_amount: 5
    max_amount: 15
    chance: 100.0
    broadcast_message: "<gradient:#9F00FF:#8000FF>✧ Дракон повержен! ✧</gradient>"
```

### `cosmetics.yml` — Настройки косметики

```yaml
engine:
  update_rate_ticks: 4
  max_active_effects: 4
  hide_on_vanish: true
  hide_on_spectate: true

shop:
  title: "<gradient:#9F00FF:#8000FF>Магазин Vesperia</gradient>"
  weekly_discount: 10
  rounding_mode: FLOOR

wings:
  angel:
    enabled: true
    name: "&f&lАнгельские Крылья"
    rarity: COMMON
    particle: END_ROD
    shape: WINGS_STATIC
    price:
      1_day: 5
      7_days: 31
```

### `messages.yml` — Локализация сообщений

Все сообщения поддерживают **MiniMessage** формат с градиентами и Hex цветами.

---

## 📝 Команды

### 👤 Команды для игроков

#### `/stars` или `/stars balance`
Показывает текущий баланс звёздочек игрока.

**Пример:**
```
/stars
→ [VesperiaStars] Ваш баланс: 150 ✯
```

**Права:** `vesperia.use` (по умолчанию у всех)

---

#### `/stars shop` или `/vshop`
Открывает главное GUI меню магазина косметики.

**Права:** `vesperia.shop` (по умолчанию у всех)

---

#### `/stars withdraw <amount>`
Снимает валюту с баланса и выдаёт физический предмет (Звезду) в инвентарь.

**Параметры:**
- `<amount>` — количество звёздочек для вывода (целое число)

**Пример:**
```
/stars withdraw 50
→ Вы получили 50 ✯
```

**Требования:**
- Свободный слот в инвентаре
- Достаточный баланс

**Права:** `vesperia.withdraw` (по умолчанию у всех)

---

#### `/stars deposit`
Зачисляет звёздочки на баланс из предмета в руке.

**Использование:**
1. Возьмите звезду Vesperia в руку
2. Выполните команду `/stars deposit`
3. Предмет удалится, баланс пополнится

**Права:** `vesperia.use` (по умолчанию у всех)

---

#### `/stars toggle`
Переключает видимость чужой косметики (для игроков со слабым ПК).

**Права:** `vesperia.use` (по умолчанию у всех)

---

### 👮 Команды для администраторов

#### `/stars give <player> <amount>`
Выдаёт звёздочки игроку (для консоли, авто-доната, квестов).

**Параметры:**
- `<player>` — ник игрока или UUID
- `<amount>` — количество звёздочек

**Пример:**
```
/stars give PlayerName 100
→ Выдано 100 ✯ игроку PlayerName
```

**Права:** `vesperia.admin`

---

#### `/stars take <player> <amount>`
Забирает звёздочки у игрока.

**Параметры:**
- `<player>` — ник игрока или UUID
- `<amount>` — количество звёздочек

**Права:** `vesperia.admin`

---

#### `/stars set <player> <amount>`
Устанавливает баланс игрока на указанное значение.

**Параметры:**
- `<player>` — ник игрока или UUID
- `<amount>` — новое значение баланса

**Права:** `vesperia.admin`

---

#### `/stars giveitem <player> <amount>`
Выдаёт физический предмет (звезду) игроку без снятия с баланса.

**Параметры:**
- `<player>` — ник игрока или UUID
- `<amount>` — количество звёздочек в предмете

**Права:** `vesperia.admin`

---

#### `/stars spawnstar <amount> [player]`
Спавнит звезду в мире (для тестирования механики дропа).

**Параметры:**
- `<amount>` — количество звёздочек в звезде
- `[player]` — опционально, ник игрока (звезда заспавнится у него)

**Примеры:**
```
/stars spawnstar 10
→ Спавнит звезду с 10 ✯ перед вами

/stars spawnstar 50 PlayerName
→ Спавнит звезду с 50 ✯ у игрока PlayerName
```

**Особенности:**
- Звезда имеет защиту от подбора (30 секунд для указанного игрока)
- Отправляет broadcast сообщение с градиентом
- Идеально для тестирования анимации "Вознесения"

**Права:** `vesperia.admin`

---

#### `/stars unlock <player> <category> <cosmetic_id>`
Принудительно разблокирует косметику для игрока (запись в БД).

**Параметры:**
- `<player>` — ник игрока или UUID
- `<category>` — категория (WINGS, LEGS, BODY, TRAIL)
- `<cosmetic_id>` — ID косметики из конфига

**Пример:**
```
/stars unlock PlayerName WINGS angel
→ Косметика 'angel' разблокирована для PlayerName
```

**Права:** `vesperia.admin`

---

#### `/stars reload`
Перезагружает все конфигурационные файлы без перезапуска сервера.

**Перезагружает:**
- `config.yml`
- `drops.yml`
- `cosmetics.yml`
- `messages.yml`

**Права:** `vesperia.admin`

---

## 🔐 Права доступа (Permissions)

### Базовые права

| Право | Описание | По умолчанию |
|-------|----------|--------------|
| `vesperia.use` | Использовать основные команды плагина | `true` (у всех) |
| `vesperia.shop` | Открывать магазин косметики | `true` (у всех) |
| `vesperia.withdraw` | Выводить валюту в предметы | `true` (у всех) |
| `vesperia.admin` | Административные команды | `op` |

### Права на косметику (Bypass/VIP)

| Право | Описание |
|-------|----------|
| `vesperia.cosmetic.*` | Доступ ко **ВСЕЙ** косметике (для Создателя/Оп) |
| `vesperia.rarity.common` | Доступ ко всем "Обычным" эффектам (для VIP) |
| `vesperia.rarity.rare` | Доступ ко всем "Редким" эффектам |
| `vesperia.rarity.epic` | Доступ ко всем "Эпическим" эффектам (для MVP) |
| `vesperia.rarity.mythic` | Доступ ко всем "Мифическим" эффектам |
| `vesperia.rarity.divine` | Доступ ко всем "Божественным" эффектам |
| `vesperia.category.wings` | Доступ ко всем крыльям |
| `vesperia.category.legs` | Доступ ко всем аурам ног |
| `vesperia.category.body` | Доступ ко всем аурам тела |
| `vesperia.category.trail` | Доступ ко всем следам |

### Точечные права (Specific)

| Право | Описание |
|-------|----------|
| `vesperia.cosmetic.wings.angel` | Доступ конкретно к Ангельским крыльям |
| `vesperia.cosmetic.wings.galaxy` | Доступ конкретно к Галактическим крыльям |
| `vesperia.cosmetic.legs.lava_ring` | Доступ конкретно к Кольцу лавы |
| ... | И так далее для каждого эффекта |

### Примеры использования (LuckPerms)

```bash
# Выдать VIP доступ ко всем Common эффектам
/lp user PlayerName permission set vesperia.rarity.common true

# Выдать доступ к конкретным крыльям
/lp user PlayerName permission set vesperia.cosmetic.wings.angel true
/lp user PlayerName permission set vesperia.cosmetic.wings.galaxy true

# Выдать полный доступ (для админа)
/lp user AdminName permission set vesperia.cosmetic.* true
```

### Логика проверки доступа

Доступ к косметике разрешён, если:
- ✅ Игрок купил товар в БД **ИЛИ**
- ✅ Игрок имеет соответствующее Permission

**Приоритет:**
1. `vesperia.cosmetic.*` — полный доступ
2. Права на редкость (`vesperia.rarity.*`)
3. Права на категорию (`vesperia.category.*`)
4. Точечные права (`vesperia.cosmetic.*.*`)
5. Покупка в БД

---

## 📊 PlaceholderAPI

Плагин интегрирован с **PlaceholderAPI** и предоставляет следующие плейсхолдеры:

### Баланс

| Плейсхолдер | Описание | Пример |
|-------------|----------|--------|
| `%vesperia_stars%` | Баланс звёздочек (число) | `150` |
| `%vesperia_stars_formatted%` | Баланс с иконкой | `150 ✯` |
| `%vesperia_balance%` | Баланс долларов (через Vault) | `500.00` |

### Активная косметика

| Плейсхолдер | Описание | Пример |
|-------------|----------|--------|
| `%vesperia_active_wings%` | Название надетых крыльев | `Ангельские Крылья` |
| `%vesperia_active_legs%` | Название надетой ауры ног | `Кольцо Лавы` |
| `%vesperia_active_body%` | Название надетой ауры тела | `Спираль Энергии` |
| `%vesperia_active_trail%` | Название надетого следа | `Искрящийся След` |

### Статистика

| Плейсхолдер | Описание | Пример |
|-------------|----------|--------|
| `%vesperia_cosmetics_count%` | Количество открытой косметики | `12/80` |
| `%vesperia_total_purchased%` | Всего куплено косметики | `12` |

### Примеры использования

**В TAB списке:**
```
/stars balance: %vesperia_stars_formatted%
```

**В Scoreboard:**
```
Звёздочки: %vesperia_stars_formatted%
Крылья: %vesperia_active_wings%
```

**В Title/Subtitle:**
```
Title: Добро пожаловать!
Subtitle: У вас: %vesperia_stars_formatted%
```

---

## 🔧 API для разработчиков

Плагин предоставляет публичный API для интеграции с другими плагинами.

### Получение API

```java
VesperiaEconomyAPI api = VesperiaEconomy.getAPI();
```

### Методы API

#### Работа с балансом

```java
// Получить баланс
long balance = api.getBalance(playerUUID);

// Установить баланс
api.setBalance(playerUUID, 1000);

// Добавить баланс
api.addBalance(playerUUID, 100);

// Убрать баланс
boolean success = api.removeBalance(playerUUID, 50);
```

#### Работа с косметикой

```java
// Проверить доступ к косметике
boolean hasAccess = api.hasCosmeticAccess(playerUUID, Category.WINGS, "angel");

// Активировать косметику
boolean activated = api.activateCosmetic(playerUUID, Category.WINGS, "angel", 7); // 7 дней

// Деактивировать косметику
api.deactivateCosmetic(playerUUID, Category.WINGS);
```

### Пример интеграции

```java
public class MyPlugin extends JavaPlugin {
    
    private VesperiaEconomyAPI vesperiaAPI;
    
    @Override
    public void onEnable() {
        // Проверка наличия плагина
        if (getServer().getPluginManager().getPlugin("VesperiaStars") == null) {
            getLogger().warning("VesperiaStars не найден!");
            return;
        }
        
        // Получение API
        vesperiaAPI = VesperiaEconomy.getAPI();
        
        // Использование API
        UUID playerUUID = player.getUniqueId();
        long balance = vesperiaAPI.getBalance(playerUUID);
        getLogger().info("Баланс игрока: " + balance);
    }
}
```

---

## 🎯 Механика дропа с боссов

### Как это работает

1. **Босс умирает** → Плагин проверяет конфигурацию дропа
2. **Проверка шанса** → Вычисляется, выпадет ли звезда
3. **Определение топ дамагера** → Кто нанёс больше всего урона
4. **Спавн звезды** → Предмет с NBT тегами и защитой
5. **Broadcast сообщение** → Красивое уведомление всем игрокам

### Анимация "Вознесения"

Когда игрок подбирает звезду:

1. **Стадия 1 (Drop)**: Звезда лежит на земле с эффектом Glow
2. **Стадия 2 (Interaction)**: Игрок взаимодействует с предметом
3. **Анимация**:
   - Звезда телепортируется над головой игрока
   - Вращается вокруг игрока
   - Играет звук "зарядки" (Pitch rising)
   - Длительность: 1.5 секунды (30 тиков)
4. **Финал**:
   - Партикл взрыва (`EXPLOSION`)
   - Звук (`ENTITY_PLAYER_LEVELUP`)
   - Зачисление валюты на баланс
   - Сообщение в Action Bar: `+3 ✯ (Баланс: 15)`

### Anti-Steal защита

- Звезда защищена для **топ дамагера** на **30 секунд** (настраивается)
- Другие игроки не могут подобрать защищённую звезду
- После истечения времени защиты — подобрать может любой
- Звезда защищена от:
  - Огня (`prevent_fire: true`)
  - Взрывов (`prevent_blast: true`)
  - Деспавна (`prevent_despawn: true`)

### Настройка источников дропа

В `drops.yml` можно настроить дроп для любого моба:

```yaml
sources:
  ENDER_DRAGON:
    enabled: true
    min_amount: 5
    max_amount: 15
    chance: 100.0  # 100% шанс
    broadcast_message: "<gradient:#9F00FF:#8000FF>✧ Дракон повержен! ✧</gradient>"
  
  WARDEN:
    enabled: true
    min_amount: 3
    max_amount: 10
    chance: 50.0  # 50% шанс
    broadcast_message: "<gradient:#9F00FF:#8000FF>✧ Варден уничтожен! ✧</gradient>"
```

---

## 🎨 Система косметики

### Категории эффектов

#### 1. Крылья (Wings) — За спиной
- **18 эффектов**: от простых (Angel, Demon) до божественных (Vesperia God, Seraphim)
- **Формы**: Статические (`WINGS_STATIC`) и Анимированные (`WINGS_ANIMATED`)
- **Примеры**: Ангельские, Демонические, Галактические, Костяные

#### 2. Ауры Ног (Legs) — На полу
- **18 эффектов**: кольца, пентаграммы, радиары
- **Формы**: `LEGS_AURA`
- **Примеры**: Пыль, Кольцо Лавы, Пентаграмма, Черная Дыра

#### 3. Ауры Тела (Body) — Вокруг торса
- **18 эффектов**: спирали, сферы, орбиты
- **Формы**: `BODY_AURA`
- **Примеры**: Любовь, Спираль Энергии, Солнечная Система, Вознесение

#### 4. Линия Следа (Trail) — Хвост при беге
- **18 эффектов**: следы, остающиеся в воздухе
- **Формы**: `TRAIL`
- **Примеры**: Облака, Огненная Поступь, Радуга, Звездопад

### Уровни редкости

| Редкость | Цвет | Примеры |
|---------|------|---------|
| **Common** | Белый | Angel, Dust, Love, Clouds |
| **Rare** | Синий | Helix, Sparkles |
| **Epic** | Фиолетовый | Ice Dragon, Lava Ring, Helix Red |
| **Mythic** | Оранжевый | Void Lord, Pentagram, Solar System |
| **Divine** | Золотой | Vesperia God, Seraphim, Galaxy |

### Покупка косметики

1. Откройте магазин: `/stars shop`
2. Выберите категорию (Wings, Legs, Body, Trail)
3. Выберите эффект
4. Выберите срок аренды:
   - **1 День** — полная цена
   - **7 Дней** — со скидкой (настраивается в конфиге)
5. Подтвердите покупку

### Ограничения

- Максимум **1 эффект** из каждой категории одновременно
- Итого до **4 эффектов** одновременно (по одному из каждой категории)
- Эффекты автоматически отключаются по истечении времени
- Уведомление при истечении времени

### Оптимизация

- **Асинхронная обработка** — все расчёты партиклов в отдельном потоке
- **Синхронизация** — спавн партиклов синхронизирован с главным потоком
- **Лимиты** — максимальное количество активных эффектов на игрока
- **Скрытие** — эффекты скрываются при невидимости/режиме спектатора

---

## ❓ FAQ

### Вопросы по установке

**Q: Плагин не загружается, ошибка с SQLite?**  
A: Убедитесь, что используете Paper 1.21.11 или выше. SQLite JDBC требует нативные библиотеки, которые автоматически загружаются из jar.

**Q: Как переключиться с SQLite на MySQL?**  
A: Измените в `config.yml`:
```yaml
database:
  type: MYSQL
  host: localhost
  port: 3306
  database: vesperia
  username: root
  password: your_password
```

**Q: Нужен ли ProtocolLib?**  
A: Для Paper 1.21+ ProtocolLib опционален, так как Paper имеет улучшенный NBT API. Но рекомендуется для совместимости.

### Вопросы по использованию

**Q: Как выдать звёздочки игроку?**  
A: Используйте команду `/stars give <player> <amount>` или `/stars giveitem <player> <amount>` для физического предмета.

**Q: Как настроить дроп с нового босса?**  
A: Добавьте в `drops.yml`:
```yaml
sources:
  YOUR_MOB_TYPE:
    enabled: true
    min_amount: 1
    max_amount: 5
    chance: 25.0
    broadcast_message: "<gradient:#9F00FF:#8000FF>✧ Босс повержен! ✧</gradient>"
```

**Q: Как добавить новую косметику?**  
A: Добавьте в `cosmetics.yml` в соответствующую категорию:
```yaml
wings:
  my_cosmetic:
    enabled: true
    name: "&f&lМоя Косметика"
    rarity: COMMON
    particle: END_ROD
    shape: WINGS_STATIC
    price:
      1_day: 10
      7_days: 63
```

**Q: Как изменить префикс сообщений?**  
A: Измените в `messages.yml`:
```yaml
prefix: "<gradient:#9F00FF:#8000FF>[VesperiaStars]</gradient>"
```

### Вопросы по правам

**Q: Как выдать VIP доступ ко всей косметике?**  
A: Используйте LuckPerms:
```bash
/lp user PlayerName permission set vesperia.cosmetic.* true
```

**Q: Как выдать доступ только к Common эффектам?**  
A:
```bash
/lp user PlayerName permission set vesperia.rarity.common true
```

**Q: Как работает гибридная система прав?**  
A: Доступ разрешён, если игрок **купил** косметику в БД **ИЛИ** имеет соответствующее Permission. Это позволяет монетизировать сервер через права.

### Вопросы по производительности

**Q: Плагин лагает сервер?**  
A: Партиклы обрабатываются асинхронно, но если проблема есть:
- Увеличьте `update_rate_ticks` в `cosmetics.yml`
- Уменьшите `max_active_effects`
- Используйте `/stars toggle` для скрытия чужой косметики

**Q: Как оптимизировать для большого количества игроков?**  
A:
- Используйте MySQL вместо SQLite
- Уменьшите частоту обновления партиклов
- Ограничьте максимальное количество активных эффектов

---

## 📞 Поддержка

Если у вас возникли проблемы или вопросы:

1. Проверьте логи сервера (`logs/latest.log`)
2. Убедитесь, что все зависимости установлены
3. Проверьте конфигурационные файлы на ошибки
4. Используйте команду `/stars reload` для перезагрузки конфигов

---

## 📄 Лицензия

Этот плагин создан для использования на Minecraft серверах. Все права защищены.

---

## 🎉 Благодарности

Спасибо за использование **VesperiaStars**! Надеемся, что плагин сделает ваш сервер ещё лучше!

---

**Версия:** 1.0.0  
**Minecraft:** 1.21.11 Paper  
**Автор:** Vesperia Team  
**Дата:** 2024

