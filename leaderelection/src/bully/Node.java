package bully;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

class Node extends Thread {
    private int nodeId;
    private List<Node> allNodes;
    private AtomicInteger leaderId;

    public Node(int nodeId, List<Node> allNodes, AtomicInteger leaderId) {
        this.nodeId = nodeId;
        this.allNodes = allNodes;
        this.leaderId = leaderId;
    }

    @Override
    public void run() {
        try {
            Thread.sleep((int) (Math.random() * 500)); // startup delay
            startElection();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void startElection() {
        System.out.println("Node " + nodeId + " starts election");

        boolean higherNodeResponded = false;

        // Notify nodes with higher IDs
        for (Node node : allNodes) {
            if (node.nodeId > this.nodeId) {
                System.out.println("Node " + nodeId + " sends election message to Node " + node.nodeId);
                higherNodeResponded = true;
            }
        }

        // If no higher node responded, become leader
        if (!higherNodeResponded) {
            leaderId.set(nodeId);
            System.out.println("Node " + nodeId + " becomes the leader");
            announceLeader();
        } else {
            // Wait a bit for higher nodes to elect themselves
            try {
                Thread.sleep(500);
                System.out.println("Node " + nodeId + " acknowledges leader as Node " + leaderId.get());
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void announceLeader() {
        for (Node node : allNodes) {
            if (node.nodeId != this.nodeId) {
                System.out.println("Node " + nodeId + " announces leader to Node " + node.nodeId);
            }
        }
    }
}