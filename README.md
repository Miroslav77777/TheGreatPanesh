# TheGreatPanesh — Лабораторная работа №1 (Вариант 26: Интернет-магазин)

## Описание предметной области

Компания продаёт различные товары через Интернет. На сайте представлены товары, каждый из которых имеет название, цену и единицу измерения (штуки, килограммы, литры). Для проведения исследований и оптимизации работы магазина собираются данные клиентов: стандартные анкетные данные, телефон и адрес электронной почты для связи. При приобретении товаров на сумму свыше **5000 руб.** клиент переходит в категорию **постоянных** и получает скидку **2%** на каждую покупку. По каждому факту продажи фиксируются клиент, товары, количество, дата продажи и дата доставки.

---

## 1. ER-модель предметной области (3НФ)

Модель состоит из **4 таблиц**, приведённых к третьей нормальной форме (3НФ):

1. **`clients` (Клиенты)** — хранит анкетные и контактные данные клиентов.
   - `client_id` (PK) — уникальный идентификатор клиента
   - `last_name` — фамилия
   - `first_name` — имя
   - `patronymic` — отчество (может быть пустым)
   - `birth_date` — дата рождения
   - `phone` — номер телефона (уникальный)
   - `email` — адрес электронной почты (уникальный)
   - `address` — адрес доставки/проживания

2. **`products` (Товары)** — каталог товаров интернет-магазина.
   - `product_id` (PK) — уникальный идентификатор товара
   - `name` — название товара
   - `price` — текущая цена товара
   - `unit` — единица измерения (`шт`, `кг`, `л`)

3. **`sales` (Продажи)** — факты совершения покупок клиентами.
   - `sale_id` (PK) — уникальный идентификатор продажи
   - `client_id` (FK → `clients.client_id`) — клиент, совершивший покупку
   - `sale_date` — дата продажи
   - `delivery_date` — дата доставки

4. **`sale_items` (Позиции продажи)** — связующая таблица для отношения «многие ко многим» между продажами и товарами.
   - `sale_id` (PK, FK → `sales.sale_id`) — идентификатор продажи
   - `product_id` (PK, FK → `products.product_id`) — идентификатор товара
   - `quantity` — количество товара в заказе
   - `unit_price` — зафиксированная цена за единицу товара на момент продажи

### Обоснование соответствия 3НФ
- **1НФ**: все атрибуты атомарны (ФИО разделено на `last_name`, `first_name`, `patronymic`), повторяющиеся группы товаров в продаже вынесены в отдельную таблицу `sale_items`.
- **2НФ**: каждый неключевой атрибут полностью функционально зависит от всего первичного ключа (`quantity` и `unit_price` зависят от составного ключа `(sale_id, product_id)`, а `sale_date` и `delivery_date` — от `sale_id`).
- **3НФ**: отсутствуют транзитивные зависимости между неключевыми атрибутами. Статус постоянного клиента (при сумме покупок > 5000 руб.) и размер скидки (2%) являются вычисляемыми бизнес-правилами и не дублируются в таблице `clients` как зависимые друг от друга поля.

### ER-диаграмма (Mermaid)

> Редактируемая версия в формате draw.io: [diagrams/er-diagram.drawio](diagrams/er-diagram.drawio)

```mermaid
erDiagram
    CLIENTS {
        uuid client_id PK
        varchar last_name
        varchar first_name
        varchar patronymic
        date birth_date
        varchar phone UK
        varchar email UK
        varchar address
    }

    PRODUCTS {
        int product_id PK
        varchar name
        decimal price
        varchar unit
    }

    SALES {
        int sale_id PK
        uuid client_id FK
        date sale_date
        date delivery_date
    }

    SALE_ITEMS {
        int sale_id PK, FK
        int product_id PK, FK
        decimal quantity
        decimal unit_price
    }

    CLIENTS ||--o{ SALES : "совершает"
    SALES ||--|{ SALE_ITEMS : "содержит"
    PRODUCTS ||--o{ SALE_ITEMS : "входит в"
```

---

## 2. Выбор основной сущности

Из построенной ER-модели выбрана независимая сущность с наибольшим числом атрибутов — **`Client` (Клиент)** (таблица `clients`).

### Выбранные поля класса `Client`
| Поле | Тип | Описание |
|---|---|---|
| `id` | `UUID` | Уникальный идентификатор клиента (UUID) |
| `lastName` | `String` | Фамилия |
| `firstName` | `String` | Имя |
| `patronymic` | `String` | Отчество (может быть пустым) |
| `birthDate` | `LocalDate` | Дата рождения |
| `phone` | `String` | Контактный телефон (`+7XXXXXXXXXX`) |
| `email` | `String` | Адрес электронной почты |
| `address` | `String` | Адрес доставки / проживания |
| `totalSpent` | `BigDecimal` | Накопленная сумма покупок (при > 5000 руб. — постоянный клиент со скидкой 2%) |

---

## 3. Диаграмма классов (UML)

> Редактируемая версия в формате draw.io: [diagrams/class-diagram.drawio](diagrams/class-diagram.drawio)

```mermaid
classDiagram
    class ClientShort {
        -int MIN_NAME_LENGTH$
        -int MAX_NAME_LENGTH$
        -Pattern NAME_PATTERN$
        -Pattern PHONE_PATTERN$
        -UUID id
        -String lastName
        -String firstName
        -String patronymic
        -String phone
        +ClientShort(UUID id, String lastName, String firstName, String patronymic, String phone)
        +ClientShort(Client client)
        #requireValid(boolean isValid, String errorMessage)$ void
        #matchesPattern(String value, Pattern pattern)$ boolean
        -isValidNamePart(String value, boolean required)$ boolean
        +validateId(UUID id)$ boolean
        +validateId(String rawId)$ boolean
        +validateLastName(String lastName)$ boolean
        +validateFirstName(String firstName)$ boolean
        +validatePatronymic(String patronymic)$ boolean
        +validatePhone(String phone)$ boolean
        +getId() UUID
        +setId(UUID id) void
        +getLastName() String
        +setLastName(String lastName) void
        +getFirstName() String
        +setFirstName(String firstName) void
        +getPatronymic() String
        +setPatronymic(String patronymic) void
        +getPhone() String
        +setPhone(String phone) void
        +getFullName() String
        +getShortFullName() String
        +toShortString() String
        +toString() String
        +equals(Object o) boolean
        +hashCode() int
    }

    class Client {
        +BigDecimal REGULAR_CLIENT_THRESHOLD$
        +BigDecimal REGULAR_DISCOUNT_PERCENT$
        -Pattern EMAIL_PATTERN$
        -Pattern JSON_ENTRY_PATTERN$
        -LocalDate birthDate
        -String email
        -String address
        -BigDecimal totalSpent
        +Client(UUID id, String lastName, String firstName, String patronymic, LocalDate birthDate, String phone, String email, String address, BigDecimal totalSpent)
        +Client(UUID id, String lastName, String firstName, String patronymic, LocalDate birthDate, String phone, String email, String address)
        +Client(Map~String, String~ fields)
        +Client(String rawData)
        +Client(String delimitedData, String delimiter)
        -parseRawString(String rawData)$ Map~String, String~
        -parseJson(String json)$ Map~String, String~
        -parseDelimited(String delimitedData, String delimiter)$ Map~String, String~
        +validateBirthDate(LocalDate birthDate)$ boolean
        +validateEmail(String email)$ boolean
        +validateAddress(String address)$ boolean
        +validateTotalSpent(BigDecimal totalSpent)$ boolean
        +getBirthDate() LocalDate
        +setBirthDate(LocalDate birthDate) void
        +getEmail() String
        +setEmail(String email) void
        +getAddress() String
        +setAddress(String address) void
        +getTotalSpent() BigDecimal
        +setTotalSpent(BigDecimal totalSpent) void
        +isRegularClient() boolean
        +getDiscountPercent() BigDecimal
        +toString() String
        +equals(Object o) boolean
        +hashCode() int
    }

    class Main {
        +main(String[] args)$ void
    }

    ClientShort <|-- Client : extends
    Main ..> Client : uses
    Main ..> ClientShort : uses
```

---

## 4. Сборка и запуск

```bash
javac -d out src/com/onlinestore/model/ClientShort.java src/com/onlinestore/model/Client.java src/com/onlinestore/Main.java
java -cp out com.onlinestore.Main
```

Ответы на теоретические вопросы находятся в файле [THEORY.md](THEORY.md).
