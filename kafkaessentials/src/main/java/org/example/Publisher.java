package org.example;

import redis.clients.jedis.Jedis;

public class Publisher {

    public static void main(String[] args) {

        Jedis jedis = new Jedis("localhost", 6379);

        jedis.publish("order-channel", "Order Created Successfully");

        System.out.println("Message sent!");

    }
}
