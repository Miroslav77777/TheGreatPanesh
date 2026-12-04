package com.onlinestore;

import com.onlinestore.model.Client;
import com.onlinestore.model.ClientShort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        UUID client1Id = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
        UUID client2Id = UUID.fromString("550e8400-e29b-41d4-a716-446655440002");
        UUID client3Id = UUID.randomUUID();

        System.out.println("=== 1. Создание клиентов разными конструкторами ===");
        Client client1 = new Client(
                client1Id,
                "Анокв",
                "Мирослав",
                "Александрович",
                LocalDate.of(1995, 5, 15),
                "+79991234567",
                "ankov@example.com",
                "г. Краснодар, ул. Красная, д. 10",
                new BigDecimal("1200000.00")
        );

        Client clientFromJson = new Client(
                "{\"id\": \"550e8400-e29b-41d4-a716-446655440001\", \"lastName\": \"Иванов\", \"firstName\": \"Иван\", \"patronymic\": \"Иванович\", " +
                "\"birthDate\": \"1995-05-15\", \"phone\": \"+79991234567\", \"email\": \"ivanov@example.com\", " +
                "\"address\": \"г. Краснодар, ул. Красная, д. 10\", \"totalSpent\": 6500}"
        );

        Client clientFromString = new Client(
                client2Id + ";Петрова;Анна;Сергеевна;1998-11-20;+79187654321;petrova@example.com;г. Краснодар, ул. Ставропольская, д. 45;3200.50"
        );

        Client clientFromMap = new Client(Map.of(
                "id", client3Id.toString(),
                "lastName", "Кузнецова",
                "firstName", "Мария",
                "birthDate", "2001-07-04",
                "phone", "+79054445566",
                "email", "kuznetsova@example.com",
                "address", "г. Санкт-Петербург, Невский пр., д. 20"
        ));

        System.out.println(client1);
        System.out.println(clientFromString);
        System.out.println(clientFromMap);

        System.out.println("\n=== 2. Краткий вывод и класс ClientShort ===");
        ClientShort shortFromClient = new ClientShort(client1);
        ClientShort polymorphicRef = clientFromString;
        System.out.println("client1.toShortString(): " + client1.toShortString());
        System.out.println("ClientShort из Client:   " + shortFromClient);
        System.out.println("Полиморфизм (ClientShort ref = client): " + polymorphicRef);
        System.out.println("polymorphicRef.toShortString():         " + polymorphicRef.toShortString());

        System.out.println("\n=== 3. Сравнение на равенство ===");
        System.out.println("client1.equals(clientFromJson): " + client1.equals(clientFromJson));
        System.out.println("client1.equals(clientFromString): " + client1.equals(clientFromString));
        System.out.println("client1.equals(shortFromClient): " + client1.equals(shortFromClient));

        System.out.println("\n=== 4. Проверка валидации инвариантов ===");
        try {
            new Client("some-shit;Иванов;Иван;;1995-05-15;+79991234567;ivanov@example.com;г. Краснодар, ул. Красная, д. 10;0");
        } catch (IllegalArgumentException e) {
            System.out.println("Невалидный UUID отклонён: " + e.getMessage());
        }
    }
}
