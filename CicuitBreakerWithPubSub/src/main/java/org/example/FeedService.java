package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FeedService {

    // real-time map of available services
    private static Map<String, Boolean> serviceStatusMap = new ConcurrentHashMap<>();

    public static void main(String[] args) {

        // Start subscriber thread
        new Thread(() -> subscribeToServiceStatus()).start();

        // Simulate feed request
        while (true) {
            try {
                Thread.sleep(10000); // every 10 sec
                System.out.println(getFeed());
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private static void subscribeToServiceStatus() {
        try (Jedis jedis = new Jedis("localhost", 6379)) {
            jedis.subscribe(new JedisPubSub() {
                @Override
                public void onMessage(String channel, String message) {
                    String[] parts = message.split(":");
                    if (parts.length == 2) {
                        String serviceName = parts[0];
                        String status = parts[1];
                        serviceStatusMap.put(serviceName, "UP".equalsIgnoreCase(status));
                        System.out.println("Updated " + serviceName + " -> " + status);
                    }
                }
            }, "service-status");
        }
    }

    // Fetch feed only from available services
    public static String getFeed() {
        StringBuilder feed = new StringBuilder("Feed:\n");

        if (serviceStatusMap.getOrDefault("post-service", false)) {
            feed.append(callService("http://localhost:8081/posts")).append("\n");
        } else {
            feed.append("Post Service is DOWN\n");
        }

        if (serviceStatusMap.getOrDefault("profile-service", false)) {
            feed.append(callService("http://localhost:8082/profiles")).append("\n");
        } else {
            feed.append("Profile Service is DOWN\n");
        }

        return feed.toString();
    }

    // Make real HTTP GET requests
    private static String callService(String serviceUrl) {
        try {
            URL url = new URL(serviceUrl);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");

            int status = con.getResponseCode();
            if (status != 200) {
                return serviceUrl + " returned error: " + status;
            }

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(con.getInputStream()));
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                content.append(line);
            }

            in.close();
            con.disconnect();
            return content.toString();

        } catch (Exception e) {
            return serviceUrl + " call failed: " + e.getMessage();
        }
    }
}