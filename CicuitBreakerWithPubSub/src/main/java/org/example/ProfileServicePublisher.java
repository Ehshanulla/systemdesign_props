package org.example;

import redis.clients.jedis.Jedis;
import java.net.HttpURLConnection;
import java.net.URL;

public class ProfileServicePublisher {

    private static final String CHANNEL = "service-status";
    private static final String SERVICE_NAME = "profile-service";
    private static final String HEALTH_URL = "http://localhost:8082/health";

    public static void main(String[] args) throws InterruptedException {
        try (Jedis jedis = new Jedis("localhost", 6379)) {
            while (true) {
                String status = isHealthy() ? "UP" : "DOWN";
                jedis.publish(CHANNEL, SERVICE_NAME + ":" + status);
                jedis.set(SERVICE_NAME, status); // store last known status
                Thread.sleep(5000); // heartbeat
            }
        }
    }

    private static boolean isHealthy() {
        try {
            URL url = new URL(HEALTH_URL);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(1000);
            con.setReadTimeout(1000);

            int responseCode = con.getResponseCode();
            return responseCode == 200;
        } catch (Exception e) {
            return false;
        }
    }
}
