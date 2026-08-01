//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.util.concurrent.atomic.AtomicInteger;

class Node extends Thread {
    private int nodeId;
    private AtomicInteger leaderId;

    public Node(int nodeId, AtomicInteger leaderId) {
        this.nodeId = nodeId;
        this.leaderId = leaderId;
    }

    @Override
    public void run() {
        try {
            // Simulate some startup delay
            Thread.sleep((int) (Math.random() * 1000));

            System.out.println("Node " + nodeId + " is up");

            // Try to become leader if its ID is higher
            leaderId.updateAndGet(current -> Math.max(current, nodeId));

            System.out.println("Node " + nodeId + " finished leader election");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

public class LeaderElectionSimulation {
    public static void main(String[] args) throws InterruptedException {
        int numNodes = 5;
        AtomicInteger leaderId = new AtomicInteger(-1);

        Node[] nodes = new Node[numNodes];

        // Create nodes
        for (int i = 0; i < numNodes; i++) {
            nodes[i] = new Node(i + 1, leaderId);
            nodes[i].start();
        }

        // Wait for all nodes to finish
        for (Node node : nodes) {
            node.join();
        }

        System.out.println("Leader elected: Node " + leaderId.get());
    }
}