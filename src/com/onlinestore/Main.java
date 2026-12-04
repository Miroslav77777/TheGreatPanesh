package com.onlinestore;

import com.onlinestore.model.Client;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Client client = new Client(
                1,
                "Иванов",
                "Иван",
                "Иванович",
                LocalDate.of(1995, 5, 15),
                "+79991234567",
                "ivanov@example.com",
                "г. Краснодар, ул. Красная, д. 10",
                new BigDecimal("6500.00")
        );

        System.out.println("Клиент: " + client.getLastName() + " " + client.getFirstName());
        System.out.println("Постоянный клиент: " + client.isRegularClient());
        System.out.println("Скидка: " + client.getDiscountPercent() + "%");
    }
}
