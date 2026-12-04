package com.onlinestore.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Полный класс сущности «Клиент» интернет-магазина.
 * Все поля инкапсулированы с доступом через геттеры и сеттеры.
 */
public class Client {
    public static final BigDecimal REGULAR_CLIENT_THRESHOLD = new BigDecimal("5000.00");
    public static final BigDecimal REGULAR_DISCOUNT_PERCENT = new BigDecimal("2.0");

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
        this.id = id;
        this.lastName = lastName;
        this.firstName = firstName;
        this.patronymic = patronymic;
        this.birthDate = birthDate;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.totalSpent = totalSpent;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getPatronymic() {
        return patronymic;
    }

    public void setPatronymic(String patronymic) {
        this.patronymic = patronymic;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(BigDecimal totalSpent) {
        this.totalSpent = totalSpent;
    }

    public boolean isRegularClient() {
        return totalSpent != null && totalSpent.compareTo(REGULAR_CLIENT_THRESHOLD) > 0;
    }

    public BigDecimal getDiscountPercent() {
        return isRegularClient() ? REGULAR_DISCOUNT_PERCENT : BigDecimal.ZERO;
    }
}
