package bully;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;



public class BullyAlgorithmSimulation {
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger leaderId = new AtomicInteger(-1);
        List<Node> nodes = new ArrayList<>();

        // Create 5 nodes with IDs 1 to 5
        for (int i = 1; i <= 5; i++) {
            nodes.add(new Node(i, nodes, leaderId));
        }

        // Start all nodes
        for (Node node : nodes) {
            node.start();
        }

        // Wait for all nodes to finish
        for (Node node : nodes) {
            node.join();
        }

        System.out.println("Final Leader: Node " + leaderId.get());
    }
}
