package searches;

import data.Edge;
import data.Graph;
import data.Nodes;
import utils.Heuristic;

import java.util.*;


// A* Search Algorithm Implementation
// Guided Search (Euclidean Distance) that uses the actual cost g(n) and heuristic h(n) to find
// the optimal path from start to goal 
public class ASearch implements Search {

	private Metrics metrics;  // Track performance statistics 
    private Runtime runtime; // Measures memory consumption during the search
    private Map<String, NodeInfo> nodeInfoMap; // Track node info during search

    // Constructor that initializes the Runtime instance for memory tracking
    public ASearch() {
        this.runtime = Runtime.getRuntime();  // Gets the Runtime instance
        this.nodeInfoMap = new HashMap<>();
    }
    
    // A* Search to find the optimal path from start to goal node
    @Override
    public Result search(Graph graph, String startName, String goalName) {
        metrics = new Metrics();  // new metrics object to track search execution
        nodeInfoMap.clear(); // Clear from any previous search
        metrics.startTimer();  // Start the timer to measure the total search time
        // For case sensitive 
        startName = startName.toLowerCase();
        goalName = goalName.toLowerCase();
        // Gets the actual node from graph using names
        Nodes start = graph.getNode(startName);
        Nodes goal = graph.getNode(goalName);
        // Both nodes must exist, so stop the timer and return a failure
        if (start == null || goal == null) {
            metrics.stopTimer();
            metrics.setSolutionFound(false);
            return new Result("A*", null, metrics, nodeInfoMap);
        }
        // Frontier Nodes, priority queue ordered by: f(n) = g(n) + h(n)
        PriorityQueue<SearchNode> frontier = new PriorityQueue<>(Comparator.comparingDouble(SearchNode::f));
        // Explored nodes, tracks which nodes have been expanded
        Set<Nodes> explored = new HashSet<>();
        // Tracks the lowest g(n) found for each node
        Map<Nodes, Double> lowestCost = new HashMap<>();

        // Calculates the heuristic from start to goal node using Euclidean
        // This is h(n) for start node
        double heuristic = Heuristic.calculateEuclideanDistance(start, goal);
        // Parameters: node, parent, cost, depth, heuristic
        // Start node has no parent, cost, or depth
        SearchNode startNode = new SearchNode(start, null, 0.0, 0, heuristic);
        // Record node info for start node
        nodeInfoMap.put(start.getCityName(), new NodeInfo(0.0, heuristic, heuristic, null));
        // Start node gets added to frontier
        frontier.add(startNode);
        // Record the best route/cost to reach the start is 0
        lowestCost.put(start, 0.0);
        // Start node is created, increment the nodes generated
        metrics.addNodesGenerated();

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

            // Remove and return the node with lowest f(n) from the frontier
            // This is because it is the most promising node to explore next
            SearchNode current = frontier.poll();
            if (explored.contains(current.node)) 
            	continue; // Skip if node has already been explored
            // Handle situation if nodes have the same best path in frontier 
            if (current.cost > lowestCost.getOrDefault(current.node, Double.MAX_VALUE)) 
            	continue;  
            // Mark this node as explored
            explored.add(current.node);
            // Add the count of nodes expanded-- moved on to children explored
            metrics.addNodesExpanded();

            // Goal test: Check that we reached the end goal node
            if (current.node.equals(goal)) {
            	// If goal found, Record that:
            	// Stop the timer
                metrics.stopTimer();
                // Solution was successfully found 
                metrics.setSolutionFound(true);
                // The depth of the solution (number of edges in path)
                metrics.setSolutionDepth(current.depth);
                // The total path cost to reach the goal 
                metrics.setPathCost(current.cost);
                // Mark as optimal
                metrics.setOptimal(true); 
                // The peak memory usage (difference from initial)
                metrics.setProcessMemoryPeak(peakMemory - initialMemory);
                // Reconstruct the path from start to end goal by following the parent pointers
                List<Nodes> path = followParent(current);
                // return the successful result with the path and the metrics
                return new Result("A*", path, metrics, nodeInfoMap);
            }

            // Expand the current node-- get all the outgoing edges (neighbors/branches)
            List<Edge> neighbors = current.node.getNeighbors();
            // Record the branching factor for this node (number of children/number of neighbors)
            metrics.recordBranchingFactor(neighbors.size());
            // Process each neighbor
            for (Edge edge : neighbors) {
            	// Get the neighbor node at the end of this edge (its neighbor)
                Nodes neighbor = edge.getEnd();
                
                // Calculate the cost to reach neighbor through the current node
                // g(neighbor) = g(current cost) + cost(current -> neighbor)
                double edgeCurCost = current.cost + edge.getCost();
                // Check if this path to neighbor it better than any previously found path
                // Only continue if edgeCurCost is better than the best known cost to neighbor
                if (edgeCurCost < lowestCost.getOrDefault(neighbor, Double.MAX_VALUE)) {
                    // Calculate h(n):heuristic from neighbor to goal
                	double newHeuristic = Heuristic.calculateEuclideanDistance(neighbor, goal);
                	// Create a new search node for this neighbor
                    // Parent is current node, depth increases by 1
                    SearchNode child = new SearchNode(neighbor, current, edgeCurCost, current.depth + 1, newHeuristic);
                    // Record node info for this neighbor
                    nodeInfoMap.put(neighbor.getCityName(), new NodeInfo(edgeCurCost, newHeuristic, edgeCurCost + newHeuristic, current.node.getCityName()));
                    // Add the new node to the frontier for future exploration
                    frontier.add(child);
                    // Update the best known route/cost to reach this neighbor
                    lowestCost.put(neighbor, edgeCurCost);
                    // Increment the nodes created/generated counter
                    metrics.addNodesGenerated();
                }
            }
        }
        // Exit the loop, clearly stop everything, but record the import stuff
        metrics.stopTimer();
        metrics.setSolutionFound(false);
        metrics.setProcessMemoryPeak(peakMemory - initialMemory);
        return new Result("A*", null, metrics, nodeInfoMap);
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
            // Then, move to the parent node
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
        Nodes node;  // the actual graph node (city name and coordinates)
        SearchNode parent;  // Pointer to the parent SearchNode in the search tree-- forms a linked list
        double cost; // The acutal cost from start to goal nodes
        int depth;  // the number of edges from start node to this node
        double heuristic;  // Euclidean distance, cost from this node to goal node

        // Constructs a new SearchNode will all the important search information
        // Called when creating the initial start node and when generating child nodes during expansion
        SearchNode(Nodes node, SearchNode parent, double cost, int depth, double heuristic) {
            this.node = node;
            this.parent = parent;
            this.cost = cost;
            this.depth = depth;
            this.heuristic = heuristic;
        }

        // Calculates the f(n) value, f(n) = g(n0 + h(n)
        // Where g(n) = actual cost from start to this node
        // Where h(n) = estimated cost from this node to goal node
        // This represents the total estimated cost of the cheapest solution that goes through this node
        // Example:
        // Cost = 50 (took 50 miles to get here from start
        // Heuristic = 30 (estimated 30 miles until goal)
        // f(n) = 80 (the total estimated cost for this path)
        double f() {
            return cost + heuristic;
        }
    }
}
