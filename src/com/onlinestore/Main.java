package com.onlinestore;

import com.onlinestore.model.Client;

import java.math.BigDecimal;
import java.time.LocalDate;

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

        Client client1Copy = new Client(
                "{\"id\": 1, \"lastName\": \"Иванов\", \"firstName\": \"Иван\", \"patronymic\": \"Иванович\", " +
                "\"birthDate\": \"1995-05-15\", \"phone\": \"+79991234567\", \"email\": \"ivanov@example.com\", " +
                "\"address\": \"г. Краснодар, ул. Красная, д. 10\", \"totalSpent\": 6500}"
        );

        Client client2 = new Client(
                "2;Петрова;Анна;Сергеевна;1998-11-20;+79187654321;petrova@example.com;г. Краснодар, ул. Ставропольская, д. 45;3200.50"
        );

        System.out.println("=== Полная версия ===");
        System.out.println(client1);
        System.out.println(client2);

        System.out.println("\n=== Краткая версия ===");
        System.out.println(client1.toShortString());
        System.out.println(client2.toShortString());

        System.out.println("\n=== Сравнение на равенство ===");
        System.out.println("client1.equals(client1Copy): " + client1.equals(client1Copy));
        System.out.println("client1.hashCode() == client1Copy.hashCode(): " + (client1.hashCode() == client1Copy.hashCode()));
        System.out.println("client1.equals(client2): " + client1.equals(client2));
    }
}
