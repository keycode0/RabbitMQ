package com.example.config;

import com.rabbitmq.client.ConnectionFactory;

public class RabbitMQConfig {

    public static final String HOST = "localhost";
    public static final int PORT = 5672;
    public static final String USERNAME = "admin";
    public static final String PASSWORD = "admin123";
    public static final String QUEUE = "cola_personas";

    public static ConnectionFactory createFactory(){
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(HOST);
        factory.setPort(PORT);
        factory.setUsername(USERNAME);
        factory.setPassword(PASSWORD);
        return factory;
    }

}
