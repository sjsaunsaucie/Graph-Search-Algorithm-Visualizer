package searches;

import java.util.*;

import data.Edge;
import data.Graph;
import data.Nodes;


// Breadth-First Search Algorithm Implementation
// Uninformed Search that explores nodes level-by-level using a queue to find the shortest path from start to goal
public class BFS implements Search {

	// Metrics object to track performance (nodes, time, memory, etc.)
	private Metrics metrics;
	// Runtime object to measure memory usage
    private Runtime runtime;
    private Map<String, NodeInfo> nodeInfoMap;

    // Constructor initializes runtime for memory tracking
    public BFS() {
        this.runtime = Runtime.getRuntime();
        this.nodeInfoMap = new HashMap<>();
    }
 
    // Search method to find a path from startName to goalName in the graph
    @Override
    public Result search(Graph graph, String startName, String goalName) {
        metrics = new Metrics();   // new metrics object to track search execution
        nodeInfoMap.clear();
        metrics.startTimer();  // Start the timer to measure the total search time
        startName = startName.toLowerCase();
        goalName = goalName.toLowerCase();
        // Gets the actual node from graph using names
        Nodes start = graph.getNode(startName);
        Nodes goal = graph.getNode(goalName);

        // If start or goal node is not found, return failure result
        if (start == null || goal == null) {
            metrics.stopTimer();
            metrics.setSolutionFound(false);
            return new Result("BFS", null, metrics, nodeInfoMap);
        }
        // Queue to hold nodes to explore (FIFO for BFS)
        Queue<SearchNode> frontier = new LinkedList<>();
        // Set to track explored nodes
        Set<Nodes> explored = new HashSet<>();
        // Set to track nodes in the frontier
        Set<Nodes> inFrontier = new HashSet<>();

        // Create a SearchNode for the start node with no parent, zero cost, depth 0
        SearchNode startNode = new SearchNode(start, null, 0.0, 0);
        // Add start node to the frontier
        frontier.add(startNode);
        // Mark start node as in the frontier
        inFrontier.add(start);
        // Increment nodes generated counter
        metrics.addNodesGenerated();
        // Record node info for start node
    	nodeInfoMap.put(start.getCityName(), new NodeInfo(0.0, 0.0, 0.0, null));

        // Memory tracking: Record the initial memory usage before search begins
        // totalMemory - freeMemory = currently used memory
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        // Track the peak memory throughout the search
        long peakMemory = initialMemory;
    
        // Main Loop: Continue until frontier is empty or the goal is found
        while (!frontier.isEmpty()) {
        	// Update memory metrics based on the current frontier and explored sets
            metrics.updateTotalMemory(frontier.size(), explored.size());
            // Calculate the current memory usage
            long currentMemory = runtime.totalMemory() - runtime.freeMemory();
            // Update peak memory is the current usage exceeds the previous peak
            peakMemory = Math.max(peakMemory, currentMemory);

            // Get the next node from the frontier (FIFO)
            SearchNode current = frontier.poll();
            // Remove the node from the frontier set
            inFrontier.remove(current.node);
            // Skip if node was already explored
            if (explored.contains(current.node)) 
            	continue;
            // Mark the current node as explored
            explored.add(current.node);
            // Increment nodes expanded counter
            metrics.addNodesExpanded();
            // If the current node is the goal, return the result
            if (current.node.equals(goal)) {
                metrics.stopTimer();
                metrics.setSolutionFound(true);
                metrics.setSolutionDepth(current.depth);
                metrics.setPathCost(current.cost);
                metrics.setOptimal(false); // Not optimal because of the varying edge weights
                // Record peak memory used by the process
                metrics.setProcessMemoryPeak(peakMemory - initialMemory);
                List<Nodes> path = followParent(current);
                // Return the result with the path and metrics
                return new Result("BFS", path, metrics, nodeInfoMap);
            }
            // Get the neighbors of the current node
            List<Edge> neighbors = current.node.getNeighbors();
            // Record the branching factor (number of neighbors)
            metrics.recordBranchingFactor(neighbors.size());

            // Process each neighbor
            for (Edge edge : neighbors) {
            	// Get the neighboring node (end node)
                Nodes neighbor = edge.getEnd();
                // Skip if neighbor was explored or is in the frontier
                if (explored.contains(neighbor) || inFrontier.contains(neighbor)) 
                	continue;

                // Calculate new path cost to the neighbor
                double newCost = current.cost + edge.getCost();
                // Create a new SearchNode for the neighbor
                // Parent is current node, depth increases by 1
                SearchNode child = new SearchNode(neighbor, current, newCost, current.depth + 1);
                // Add the neighbor to the frontier, making it a child
                frontier.add(child);
                // Mark the neighbor as in the frontier 
                inFrontier.add(neighbor);
                // Increment nodes generated counter
                metrics.addNodesGenerated();
                // Record node info for each child g=cost, h=0 for uninformed, parent
                nodeInfoMap.put(neighbor.getCityName(), new NodeInfo(newCost, 0.0, 0.0, current.node.getCityName()));
            }
        }
        // Exit the loop, clearly stop everything, but record the import stuff
        metrics.stopTimer();
        metrics.setSolutionFound(false);
        metrics.setProcessMemoryPeak(peakMemory - initialMemory);
        return new Result("BFS", null, metrics, nodeInfoMap);
    }

    // Reconstructs the path from start node to end goal node by following the parent pointers
    private List<Nodes> followParent(SearchNode goalNode) {
    	// Creates a list to store the path
        List<Nodes> path = new ArrayList<>();
        // Start from the goal node-- working backwards, aye!
        SearchNode current = goalNode;
        // Follow the parent pointer back to start (where the OG is null)
        while (current != null) {
        	// During this time, add the current node to the path
            path.add(current.node);
            // Then, move to the parent node (parent pointer)
            current = current.parent;
        }
        // Path was built backwards (goal to start), so reverse it
        Collections.reverse(path);
        // Return the path from start to goal 
        return path;
    }

    // Represents a node in a search tree
    // It is a wrapper class that combines a graph node (city/coordinates) and 
    // Search information: cost, parent, heuristic 
    private static class SearchNode {
        Nodes node;
        SearchNode parent;
        double cost;
        int depth;

        // Constructs a new SearchNode will all the important search information
        // Called when creating the initial start node and when generating child nodes during expansion
        SearchNode(Nodes node, SearchNode parent, double cost, int depth) {
            this.node = node;
            this.parent = parent;
            this.cost = cost;
            this.depth = depth;
        }
    }
    // Getter for metrics object
    public Metrics getMetrics() {
        return metrics;
    }
}

