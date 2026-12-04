package com.onlinestore.model;

import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Краткая версия сущности «Клиент»:
 * содержит идентификатор (UUID), ФИО (с выводом в формате «Фамилия И. О.») и один контакт (телефон).
 */
public class ClientShort {
    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 50;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[А-ЯЁA-Z][а-яёa-z]+(-[А-ЯЁA-Z][а-яёa-z]+)?$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+7\\d{10}$");

    private UUID id;
    private String lastName;
    private String firstName;
    private String patronymic;
    private String phone;

    public ClientShort(UUID id, String lastName, String firstName, String patronymic, String phone) {
        setId(id);
        setLastName(lastName);
        setFirstName(firstName);
        setPatronymic(patronymic);
        setPhone(phone);
    }

    public ClientShort(Client client) {
        this(
                requireNotNull(client).getId(),
                client.getLastName(),
                client.getFirstName(),
                client.getPatronymic(),
                client.getPhone()
        );
    }

    private static Client requireNotNull(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Объект Client не может быть null.");
        }
        return client;
    }

    protected static void requireValid(boolean isValid, String errorMessage) {
        if (!isValid) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    protected static boolean matchesPattern(String value, Pattern pattern) {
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

    public static boolean validateId(UUID id) {
        return id != null;
    }

    public static boolean validateId(String rawId) {
        if (rawId == null || rawId.isBlank()) {
            return false;
        }
        try {
            UUID.fromString(rawId.trim());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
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

    public static boolean validatePhone(String phone) {
        return matchesPattern(phone, PHONE_PATTERN);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        requireValid(validateId(id), "Идентификатор клиента (UUID) не может быть null.");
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        requireValid(validatePhone(phone), "Некорректный номер телефона (ожидается +7XXXXXXXXXX): " + phone);
        this.phone = phone.trim();
    }

    public String getFullName() {
        return patronymic.isEmpty()
                ? lastName + " " + firstName
                : lastName + " " + firstName + " " + patronymic;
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
        return String.format("%s[#%s] %s | Тел: %s", getClass().getSimpleName(), id, getShortFullName(), phone);
    }

    @Override
    public String toString() {
        return toShortString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ClientShort other = (ClientShort) o;
        return Objects.equals(id, other.id)
                && Objects.equals(lastName, other.lastName)
                && Objects.equals(firstName, other.firstName)
                && Objects.equals(patronymic, other.patronymic)
                && Objects.equals(phone, other.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, lastName, firstName, patronymic, phone);
    }
}
