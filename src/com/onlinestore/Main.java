package com.onlinestore;

import com.onlinestore.model.Client;
import com.onlinestore.model.ClientShort;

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

        ClientShort shortFromClient = new ClientShort(client);
        ClientShort shortDirect = new ClientShort(2, "Петрова", "Анна", "Сергеевна", "+79187654321");

        System.out.println("Полный объект: " + client);
        System.out.println("Краткий объект из Client: " + shortFromClient);
        System.out.println("Краткий объект напрямую: " + shortDirect);
    }
}
