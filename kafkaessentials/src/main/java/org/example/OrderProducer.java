package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import org.apache.kafka.clients.producer.*;

import java.util.Properties;

import java.util.Scanner;

public class OrderProducer {

    public static void main(String[] args) {

        Properties props = new Properties();

        props.put("bootstrap.servers", "localhost:9092");

        props.put("key.serializer",
                "org.apache.kafka.common.serialization.StringSerializer");

        props.put("value.serializer",
                "org.apache.kafka.common.serialization.StringSerializer");


        Producer<String, String> producer =
                new KafkaProducer<>(props);

        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter messages (type exit to stop):");

        while (true) {

            System.out.print("Enter Order ID (key): ");
            String orderId = scanner.nextLine();

            if (orderId.equalsIgnoreCase("exit"))
                break;

            System.out.print("Enter Message: ");
            String message = scanner.nextLine();


            ProducerRecord<String, String> record =
                    new ProducerRecord<>(
                            "order-topic",
                            orderId,
                            message
                    );


            producer.send(record, (metadata, exception) -> {

                if (exception == null) {

                    System.out.println(
                            "Message sent successfully → Partition: "
                                    + metadata.partition()
                                    + " Offset: "
                                    + metadata.offset()
                    );

                } else {

                    exception.printStackTrace();

                }

            });

        }

        producer.close();
        scanner.close();
    }
}