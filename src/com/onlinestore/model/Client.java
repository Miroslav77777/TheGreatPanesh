package com.onlinestore.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Полный класс сущности «Клиент» интернет-магазина.
 * Обеспечивает инкапсуляцию всех полей и валидацию инвариантов без дублирования кода.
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
}
