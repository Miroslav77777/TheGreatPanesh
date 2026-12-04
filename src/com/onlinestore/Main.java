package com.onlinestore;

import com.onlinestore.model.Client;

public class Main {
    public static void main(String[] args) {
        Client client = new Client();
        System.out.println("Initialized entity: " + client.getClass().getSimpleName());
    }
}
