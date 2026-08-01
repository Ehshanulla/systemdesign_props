package org.example;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

public class ShippingService {

    public static void main(String[] args) {

        Jedis jedis = new Jedis("localhost", 6379);

        System.out.println("Waiting for messages...");

        jedis.subscribe(new JedisPubSub() {

            @Override
            public void onMessage(String channel, String message) {

                System.out.println("Received message: " + message);

            }

        }, "order-channel");

    }
}
