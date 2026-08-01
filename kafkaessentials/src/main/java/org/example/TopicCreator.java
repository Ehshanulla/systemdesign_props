package org.example;


import org.apache.kafka.clients.admin.*;

import java.util.Collections;
import java.util.Properties;

public class TopicCreator {

    public static void main(String[] args) {

        Properties props = new Properties();

        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");

        try (AdminClient adminClient = AdminClient.create(props)) {

            NewTopic topic = new NewTopic(
                    "order-topic", // topic name
                    3,                  // number of partitions
                    (short) 1           // replication factor
            );

            adminClient.createTopics(Collections.singleton(topic));

            System.out.println("Topic created successfully with 3 partitions!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
