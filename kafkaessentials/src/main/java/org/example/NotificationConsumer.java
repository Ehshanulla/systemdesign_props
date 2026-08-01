package org.example;

import org.apache.kafka.clients.consumer.*;

import java.time.Duration;
import java.util.*;

public class NotificationConsumer {

    public static void main(String[] args) {

        Properties props = new Properties();

        props.put("bootstrap.servers", "localhost:9092");

        props.put("group.id", "notification-group");

        props.put("auto.offset.reset", "earliest");

        props.put("key.deserializer",
                "org.apache.kafka.common.serialization.StringDeserializer");

        props.put("value.deserializer",
                "org.apache.kafka.common.serialization.StringDeserializer");


        KafkaConsumer<String,String> consumer =
                new KafkaConsumer<>(props);


        consumer.subscribe(
                Collections.singleton("order-topic")
        );


        while(true){

            ConsumerRecords<String,String> records =
                    consumer.poll(Duration.ofMillis(100));


            for(ConsumerRecord<String,String> record : records){

                System.out.println(
                        Thread.currentThread().getName()
                                + " -> partition: "
                                + record.partition()
                                + " message: "
                                + record.value()
                );

            }

        }

    }
}