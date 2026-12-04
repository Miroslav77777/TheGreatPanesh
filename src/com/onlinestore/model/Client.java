package com.onlinestore.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Полный класс сущности «Клиент» интернет-магазина.
 * Поддерживает инкапсуляцию, валидацию и перегруженные конструкторы (строка, JSON, Map).
 */
public class Client {
    public static final BigDecimal REGULAR_CLIENT_THRESHOLD = new BigDecimal("5000.00");
    public static final BigDecimal REGULAR_DISCOUNT_PERCENT = new BigDecimal("2.0");

    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 50;
    private static final int MIN_ADDRESS_LENGTH = 5;
    private static final int MAX_ADDRESS_LENGTH = 200;
    private static final int MIN_CLIENT_AGE_YEARS = 14;
    private static final int MAX_CLIENT_AGE_YEARS = 120;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[А-ЯЁA-Z][а-яёa-z]+(-[А-ЯЁA-Z][а-яёa-z]+)?$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+7\\d{10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern JSON_ENTRY_PATTERN = Pattern.compile(
            "\"([^\"]+)\"\\s*:\\s*(?:\"((?:[^\"\\\\]|\\\\.)*)\"|([^,}\\s]+))"
    );

    private int id;
    private String lastName;
    private String firstName;
    private String patronymic;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private String address;
    private BigDecimal totalSpent;

    public Client(
            int id,
            String lastName,
            String firstName,
            String patronymic,
            LocalDate birthDate,
            String phone,
            String email,
            String address,
            BigDecimal totalSpent
    ) {
        setId(id);
        setLastName(lastName);
        setFirstName(firstName);
        setPatronymic(patronymic);
        setBirthDate(birthDate);
        setPhone(phone);
        setEmail(email);
        setAddress(address);
        setTotalSpent(totalSpent);
    }

    /**
     * Перегрузка конструктора для нового клиента (начальная сумма покупок равна 0).
     */
    public Client(
            int id,
            String lastName,
            String firstName,
            String patronymic,
            LocalDate birthDate,
            String phone,
            String email,
            String address
    ) {
        this(id, lastName, firstName, patronymic, birthDate, phone, email, address, BigDecimal.ZERO);
    }

    /**
     * Перегрузка конструктора для создания клиента из ассоциативного массива (Map).
     */
    public Client(Map<String, String> fields) {
        this(
                parseId(requireField(fields, "id")),
                requireField(fields, "lastName"),
                requireField(fields, "firstName"),
                fields.getOrDefault("patronymic", ""),
                parseBirthDate(requireField(fields, "birthDate")),
                requireField(fields, "phone"),
                requireField(fields, "email"),
                requireField(fields, "address"),
                parseTotalSpent(fields.getOrDefault("totalSpent", "0"))
        );
    }

    /**
     * Перегрузка конструктора для создания клиента из строки:
     * автоматически распознаёт JSON-объект ({...}) или строку с разделителем ';'.
     */
    public Client(String rawData) {
        this(parseRawString(rawData));
    }

    /**
     * Перегрузка конструктора для создания клиента из строки с произвольным разделителем.
     */
    public Client(String delimitedData, String delimiter) {
        this(parseDelimited(delimitedData, delimiter));
    }

    private static Map<String, String> parseRawString(String rawData) {
        requireValid(rawData != null && !rawData.isBlank(), "Входная строка данных не может быть пустой.");
        String trimmed = rawData.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            return parseJson(trimmed);
        }
        return parseDelimited(trimmed, ";");
    }

    private static Map<String, String> parseJson(String json) {
        Map<String, String> result = new HashMap<>();
        Matcher matcher = JSON_ENTRY_PATTERN.matcher(json);
        while (matcher.find()) {
            String key = matcher.group(1).trim();
            String stringValue = matcher.group(2);
            String primitiveValue = matcher.group(3);
            if (stringValue != null) {
                result.put(key, stringValue.replace("\\\"", "\"").replace("\\\\", "\\"));
            } else if (primitiveValue != null && !"null".equals(primitiveValue)) {
                result.put(key, primitiveValue.trim());
            }
        }
        requireValid(!result.isEmpty(), "Не удалось разобрать JSON-объект клиента.");
        return result;
    }

    private static Map<String, String> parseDelimited(String delimitedData, String delimiter) {
        requireValid(delimitedData != null && !delimitedData.isBlank(), "Строка с данными клиента не может быть пустой.");
        requireValid(delimiter != null && !delimiter.isEmpty(), "Разделитель не может быть пустым.");

        String[] parts = delimitedData.split(Pattern.quote(delimiter), -1);
        requireValid(parts.length == 8 || parts.length == 9,
                "Ожидалось 8 или 9 полей в строке клиента, получено: " + parts.length);

        Map<String, String> map = new HashMap<>();
        map.put("id", parts[0].trim());
        map.put("lastName", parts[1].trim());
        map.put("firstName", parts[2].trim());
        map.put("patronymic", parts[3].trim());
        map.put("birthDate", parts[4].trim());
        map.put("phone", parts[5].trim());
        map.put("email", parts[6].trim());
        map.put("address", parts[7].trim());
        map.put("totalSpent", parts.length == 9 && !parts[8].isBlank() ? parts[8].trim() : "0");
        return map;
    }

    private static String requireField(Map<String, String> fields, String key) {
        requireValid(fields != null, "Словарь полей клиента не может быть null.");
        String value = fields.get(key);
        requireValid(value != null, "Отсутствует обязательное поле: " + key);
        return value;
    }

    private static int parseId(String rawId) {
        try {
            return Integer.parseInt(rawId.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный числовой формат id: " + rawId, e);
        }
    }

    private static LocalDate parseBirthDate(String rawDate) {
        try {
            return LocalDate.parse(rawDate.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Некорректный формат даты рождения (ожидается YYYY-MM-DD): " + rawDate, e);
        }
    }

    private static BigDecimal parseTotalSpent(String rawAmount) {
        try {
            return new BigDecimal(rawAmount.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный формат суммы покупок: " + rawAmount, e);
        }
    }

    private static void requireValid(boolean isValid, String errorMessage) {
        if (!isValid) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private static boolean matchesPattern(String value, Pattern pattern) {
        return value != null && !value.isBlank() && pattern.matcher(value.trim()).matches();
    }

    private static boolean isValidNamePart(String value, boolean required) {
        if (value == null || value.isBlank()) {
            return !required;
        }
        String trimmed = value.trim();
        return trimmed.length() >= MIN_NAME_LENGTH
                && trimmed.length() <= MAX_NAME_LENGTH
                && NAME_PATTERN.matcher(trimmed).matches();
    }

    public static boolean validateId(int id) {
        return id > 0;
    }

    public static boolean validateLastName(String lastName) {
        return isValidNamePart(lastName, true);
    }

    public static boolean validateFirstName(String firstName) {
        return isValidNamePart(firstName, true);
    }

    public static boolean validatePatronymic(String patronymic) {
        return isValidNamePart(patronymic, false);
    }

    public static boolean validateBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return !birthDate.isAfter(today.minusYears(MIN_CLIENT_AGE_YEARS))
                && !birthDate.isBefore(today.minusYears(MAX_CLIENT_AGE_YEARS));
    }

    public static boolean validatePhone(String phone) {
        return matchesPattern(phone, PHONE_PATTERN);
    }

    public static boolean validateEmail(String email) {
        return matchesPattern(email, EMAIL_PATTERN);
    }

    public static boolean validateAddress(String address) {
        if (address == null || address.isBlank()) {
            return false;
        }
        String trimmed = address.trim();
        return trimmed.length() >= MIN_ADDRESS_LENGTH && trimmed.length() <= MAX_ADDRESS_LENGTH;
    }

    public static boolean validateTotalSpent(BigDecimal totalSpent) {
        return totalSpent != null && totalSpent.compareTo(BigDecimal.ZERO) >= 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        requireValid(validateId(id), "Идентификатор клиента должен быть положительным числом.");
        this.id = id;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        requireValid(validateLastName(lastName), "Некорректная фамилия: " + lastName);
        this.lastName = lastName.trim();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        requireValid(validateFirstName(firstName), "Некорректное имя: " + firstName);
        this.firstName = firstName.trim();
    }

    public String getPatronymic() {
        return patronymic;
    }

    public void setPatronymic(String patronymic) {
        requireValid(validatePatronymic(patronymic), "Некорректное отчество: " + patronymic);
        this.patronymic = (patronymic == null || patronymic.isBlank()) ? "" : patronymic.trim();
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        requireValid(validateBirthDate(birthDate), "Некорректная дата рождения: " + birthDate);
        this.birthDate = birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        requireValid(validatePhone(phone), "Некорректный номер телефона (ожидается +7XXXXXXXXXX): " + phone);
        this.phone = phone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        requireValid(validateEmail(email), "Некорректный адрес электронной почты: " + email);
        this.email = email.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        requireValid(validateAddress(address), "Некорректный адрес: " + address);
        this.address = address.trim();
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(BigDecimal totalSpent) {
        requireValid(validateTotalSpent(totalSpent), "Сумма покупок не может быть null или отрицательной: " + totalSpent);
        this.totalSpent = totalSpent.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isRegularClient() {
        return totalSpent.compareTo(REGULAR_CLIENT_THRESHOLD) > 0;
    }

    public BigDecimal getDiscountPercent() {
        return isRegularClient() ? REGULAR_DISCOUNT_PERCENT : BigDecimal.ZERO;
    }

    public String getShortFullName() {
        StringBuilder sb = new StringBuilder();
        sb.append(lastName).append(' ').append(firstName.charAt(0)).append('.');
        if (!patronymic.isEmpty()) {
            sb.append(' ').append(patronymic.charAt(0)).append('.');
        }
        return sb.toString();
    }

    public String toShortString() {
        return String.format("Client[#%d] %s | Тел: %s", id, getShortFullName(), phone);
    }

    @Override
    public String toString() {
        String fullName = patronymic.isEmpty()
                ? lastName + " " + firstName
                : lastName + " " + firstName + " " + patronymic;
        String status = isRegularClient()
                ? String.format("Постоянный (скидка %s%%)", getDiscountPercent())
                : "Обычный (скидка 0%)";
        return String.format(
                "Client{id=%d, fullName='%s', birthDate=%s, phone='%s', email='%s', address='%s', totalSpent=%s руб., status='%s'}",
                id, fullName, birthDate, phone, email, address, totalSpent, status
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Client other = (Client) o;
        return id == other.id
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(firstName, other.firstName)
                && Objects.equals(patronymic, other.patronymic)
                && Objects.equals(birthDate, other.birthDate)
                && Objects.equals(phone, other.phone)
                && Objects.equals(email, other.email)
                && Objects.equals(address, other.address)
                && totalSpent.compareTo(other.totalSpent) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                id,
                lastName,
                firstName,
                patronymic,
                birthDate,
                phone,
                email,
                address,
                totalSpent.stripTrailingZeros()
        );
    }
}
