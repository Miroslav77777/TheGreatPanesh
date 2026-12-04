package com.onlinestore;

import com.onlinestore.model.Client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Client client1 = new Client(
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

        Client clientFromString = new Client(
                "2;Петрова;Анна;Сергеевна;1998-11-20;+79187654321;petrova@example.com;г. Краснодар, ул. Ставропольская, д. 45;3200.50"
        );

        Client clientFromJson = new Client(
                "{\"id\": 3, \"lastName\": \"Сидоров\", \"firstName\": \"Алексей\", \"patronymic\": \"Петрович\", " +
                "\"birthDate\": \"1990-03-10\", \"phone\": \"+79281112233\", \"email\": \"sidorov@example.com\", " +
                "\"address\": \"г. Москва, ул. Тверская, д. 7\", \"totalSpent\": 12450.00}"
        );

        Client clientFromMap = new Client(Map.of(
                "id", "4",
                "lastName", "Кузнецова",
                "firstName", "Мария",
                "birthDate", "2001-07-04",
                "phone", "+79054445566",
                "email", "kuznetsova@example.com",
                "address", "г. Санкт-Петербург, Невский пр., д. 20"
        ));

        System.out.println("Из обычного конструктора: " + client1.getLastName() + " (скидка " + client1.getDiscountPercent() + "%)");
        System.out.println("Из строки с ';': " + clientFromString.getLastName() + " (скидка " + clientFromString.getDiscountPercent() + "%)");
        System.out.println("Из JSON: " + clientFromJson.getLastName() + " (скидка " + clientFromJson.getDiscountPercent() + "%)");
        System.out.println("Из Map: " + clientFromMap.getLastName() + " (скидка " + clientFromMap.getDiscountPercent() + "%)");
    }
}
