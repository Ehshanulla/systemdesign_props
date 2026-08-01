package bullyafterleaderdies;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

class Node extends Thread {
    int nodeId;
    private List<Node> allNodes;
    private AtomicInteger leaderId;
    private volatile boolean active = true; // node alive flag

    public Node(int nodeId, List<Node> allNodes, AtomicInteger leaderId) {
        this.nodeId = nodeId;
        this.allNodes = allNodes;
        this.leaderId = leaderId;
    }

    @Override
    public void run() {
        try {
            Thread.sleep((int)(Math.random() * 500)); // startup delay
            startElection();

            // Node keeps running and checking leader
            while (active) {
                Thread.sleep(1000);
                checkLeader();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void startElection() {
        System.out.println("Node " + nodeId + " starts election");

        boolean higherNodeAlive = false;

        for (Node node : allNodes) {
            if (node.nodeId > this.nodeId && node.isActive()) {
                System.out.println("Node " + nodeId + " sends election message to Node " + node.nodeId);
                higherNodeAlive = true;
            }
        }

        if (!higherNodeAlive) {
            leaderId.set(nodeId);
            System.out.println("Node " + nodeId + " becomes the leader");
            announceLeader();
        }
    }

    public void announceLeader() {
        for (Node node : allNodes) {
            if (node.nodeId != this.nodeId && node.isActive()) {
                System.out.println("Node " + nodeId + " announces leader to Node " + node.nodeId);
            }
        }
    }

    public void checkLeader() {
        if (leaderId.get() == nodeId) return; // I am the leader, fine

        Node leaderNode = null;
        for (Node node : allNodes) {
            if (node.nodeId == leaderId.get()) {
                leaderNode = node;
                break;
            }
        }

        // Leader is dead
        if (leaderNode == null || !leaderNode.isActive()) {
            System.out.println("Node " + nodeId + " detects leader " + leaderId.get() + " is down!");
            startElection();
        }
    }

    public boolean isActive() {
        return active;
    }

    public void shutdown() {
        active = false;
        System.out.println("Node " + nodeId + " is shutting down");
    }
}

public class BullyAlgorithmWithFailure {
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger leaderId = new AtomicInteger(-1);
        List<Node> nodes = new ArrayList<>();

        // Create 5 nodes
        for (int i = 1; i <= 5; i++) {
            nodes.add(new Node(i, nodes, leaderId));
        }

        // Start all nodes
        for (Node node : nodes) {
            node.start();
        }

        // Wait some time and simulate leader failure
        Thread.sleep(3000);
        System.out.println("\n*** Simulating leader failure ***\n");

        // Shutdown the current leader
        for (Node node : nodes) {
            if (node.isActive() && node.nodeId == leaderId.get()) {
                node.shutdown();
                break;
            }
        }

        // Let the system stabilize
        Thread.sleep(5000);

        // Shutdown all nodes
        for (Node node : nodes) {
            node.shutdown();
        }

        // Wait for all to finish
        for (Node node : nodes) {
            node.join();
        }

        System.out.println("Final leader after recovery: Node " + leaderId.get());
    }
}
