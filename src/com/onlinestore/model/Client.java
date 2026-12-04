package com.onlinestore.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Полный класс сущности «Клиент» интернет-магазина.
 * Обеспечивает инкапсуляцию всех полей и валидацию инвариантов.
 */
public class Client {
    public static final BigDecimal REGULAR_CLIENT_THRESHOLD = new BigDecimal("5000.00");
    public static final BigDecimal REGULAR_DISCOUNT_PERCENT = new BigDecimal("2.0");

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
        if (!validateId(id)) {
            throw new IllegalArgumentException("Идентификатор клиента должен быть положительным числом.");
        }
        if (!validateLastName(lastName)) {
            throw new IllegalArgumentException("Некорректная фамилия: " + lastName);
        }
        if (!validateFirstName(firstName)) {
            throw new IllegalArgumentException("Некорректное имя: " + firstName);
        }
        if (!validatePatronymic(patronymic)) {
            throw new IllegalArgumentException("Некорректное отчество: " + patronymic);
        }
        if (!validateBirthDate(birthDate)) {
            throw new IllegalArgumentException("Некорректная дата рождения: " + birthDate);
        }
        if (!validatePhone(phone)) {
            throw new IllegalArgumentException("Некорректный номер телефона (ожидается +7XXXXXXXXXX): " + phone);
        }
        if (!validateEmail(email)) {
            throw new IllegalArgumentException("Некорректный адрес электронной почты: " + email);
        }
        if (!validateAddress(address)) {
            throw new IllegalArgumentException("Некорректный адрес: " + address);
        }
        if (!validateTotalSpent(totalSpent)) {
            throw new IllegalArgumentException("Сумма покупок не может быть null или отрицательной: " + totalSpent);
        }

        this.id = id;
        this.lastName = lastName.trim();
        this.firstName = firstName.trim();
        this.patronymic = (patronymic == null || patronymic.isBlank()) ? "" : patronymic.trim();
        this.birthDate = birthDate;
        this.phone = phone.trim();
        this.email = email.trim();
        this.address = address.trim();
        this.totalSpent = totalSpent.setScale(2, RoundingMode.HALF_UP);
    }

    public static boolean validateId(int id) {
        return id > 0;
    }

    public static boolean validateLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) {
            return false;
        }
        String trimmed = lastName.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 50 && NAME_PATTERN.matcher(trimmed).matches();
    }

    public static boolean validateFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()) {
            return false;
        }
        String trimmed = firstName.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 50 && NAME_PATTERN.matcher(trimmed).matches();
    }

    public static boolean validatePatronymic(String patronymic) {
        if (patronymic == null || patronymic.isBlank()) {
            return true;
        }
        String trimmed = patronymic.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 50 && NAME_PATTERN.matcher(trimmed).matches();
    }

    public static boolean validateBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return !birthDate.isAfter(today.minusYears(14)) && !birthDate.isBefore(today.minusYears(120));
    }

    public static boolean validatePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean validateEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean validateAddress(String address) {
        if (address == null || address.isBlank()) {
            return false;
        }
        String trimmed = address.trim();
        return trimmed.length() >= 5 && trimmed.length() <= 200;
    }

    public static boolean validateTotalSpent(BigDecimal totalSpent) {
        return totalSpent != null && totalSpent.compareTo(BigDecimal.ZERO) >= 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (!validateId(id)) {
            throw new IllegalArgumentException("Идентификатор клиента должен быть положительным числом.");
        }
        this.id = id;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (!validateLastName(lastName)) {
            throw new IllegalArgumentException("Некорректная фамилия: " + lastName);
        }
        this.lastName = lastName.trim();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (!validateFirstName(firstName)) {
            throw new IllegalArgumentException("Некорректное имя: " + firstName);
        }
        this.firstName = firstName.trim();
    }

    public String getPatronymic() {
        return patronymic;
    }

    public void setPatronymic(String patronymic) {
        if (!validatePatronymic(patronymic)) {
            throw new IllegalArgumentException("Некорректное отчество: " + patronymic);
        }
        this.patronymic = (patronymic == null || patronymic.isBlank()) ? "" : patronymic.trim();
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        if (!validateBirthDate(birthDate)) {
            throw new IllegalArgumentException("Некорректная дата рождения: " + birthDate);
        }
        this.birthDate = birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (!validatePhone(phone)) {
            throw new IllegalArgumentException("Некорректный номер телефона (ожидается +7XXXXXXXXXX): " + phone);
        }
        this.phone = phone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (!validateEmail(email)) {
            throw new IllegalArgumentException("Некорректный адрес электронной почты: " + email);
        }
        this.email = email.trim();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (!validateAddress(address)) {
            throw new IllegalArgumentException("Некорректный адрес: " + address);
        }
        this.address = address.trim();
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(BigDecimal totalSpent) {
        if (!validateTotalSpent(totalSpent)) {
            throw new IllegalArgumentException("Сумма покупок не может быть null или отрицательной: " + totalSpent);
        }
        this.totalSpent = totalSpent.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isRegularClient() {
        return totalSpent.compareTo(REGULAR_CLIENT_THRESHOLD) > 0;
    }

    public BigDecimal getDiscountPercent() {
        return isRegularClient() ? REGULAR_DISCOUNT_PERCENT : BigDecimal.ZERO;
    }
}
