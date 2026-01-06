package searches;

import java.util.*;

import data.Edge;
import data.Graph;
import data.Nodes;
import utils.Heuristic;



// The Greedy Best First Search Algorithm Implementation
// Its search strategy expands nodes based on their heuristic value h(n)
// It will always choose to expand the node that appears closest to the goal according to the heuristic
// function, without considering the actual path cost accumulated
// So, it uses h(n) only for node evaluation not g(n) + h(n) like A*
// Therefore, it is not guaranteed to find optimal solutions
public class Best_First implements Search {
	private Metrics metrics; // tracks performance stats
    private Runtime runtime; // monitors memory during search execution
    private Map<String, NodeInfo> nodeInfoMap;

    // Constructor initialized the Runtime object for memory tracking
    public Best_First() {
        this.runtime = Runtime.getRuntime();
        this.nodeInfoMap = new HashMap<>();
    }
    
    // Performs Best-First Search from start node to goal node
    @Override
    public Result search(Graph graph, String startName, String goalName) {
        metrics = new Metrics();  // New metrics object to track this searches performance
        nodeInfoMap.clear();
        metrics.startTimer(); // Start the timer to measure total search time
        startName = startName.toLowerCase();
        goalName = goalName.toLowerCase();
        // Retrieve the actual node objects from the graph using their names
        Nodes start = graph.getNode(startName);
        Nodes goal = graph.getNode(goalName);

        // Ensure both start and goal nodes exist in the graph; and return failure if they do not
        if (start == null || goal == null) {
            metrics.stopTimer();
            metrics.setSolutionFound(false);
            return new Result("Best-First", null, metrics, nodeInfoMap);
        }

        // Frontier (open-list): priority queue that stores nodes to be explored
        PriorityQueue<SearchNode> frontier = new PriorityQueue<>();
        // Explored (Closed List): Set of nodes that have already been expanded
        Set<Nodes> explored = new HashSet<>();
        // In Frontier: lookup if a node is in a frontier
        Set<Nodes> inFrontier = new HashSet<>();
        // Calculates the heuristic from start to goal node using Chebyshev
        // This is h(n) for start node
        double heuristic = Heuristic.calculateChebyshev(start, goal);
        // Parameters: node, parent, cost, depth, heuristic
        // Start node has no parent, cost, or depth
        SearchNode startNode = new SearchNode(start, null, 0.0, 0, heuristic);
        // Start node gets added to frontier
        frontier.add(startNode);
        // Mark start node as being in the frontier
        inFrontier.add(start);
        // Add the start node to the add Nodes generated counter
        metrics.addNodesGenerated();
        
        // Record node info for start node (g=0, h=heuristic, f=heuristic, no parent) 
		nodeInfoMap.put(start.getCityName(), new NodeInfo(0.0, heuristic, heuristic, null));

        // Memory tracking: Record the initial memory usage before search begins
        // totalMemory - freeMemory = currently used memory
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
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
            // Remove this node from the inFrontier tracking 
            inFrontier.remove(current.node);
            // Skip this node if it was already explored
            if (explored.contains(current.node)) 
            	continue;
            // Mark this node as explored by adding it to the closed list
            explored.add(current.node);
            // Increment the counter for nodes expanded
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
                // Do not mark as optimal as it is not always guaranteed 
                metrics.setOptimal(false);
                // The peak memory usage (difference from initial)
                metrics.setProcessMemoryPeak(peakMemory - initialMemory);
                // Reconstruct the path from start to end goal by following the parent pointers
                List<Nodes> path = followParent(current);
                // return the successful result with the path and the metrics
                return new Result("Best-First", path, metrics, nodeInfoMap);
            }

            // Expand the current node-- get all the outgoing edges (neighbors/branches)
            List<Edge> neighbors = current.node.getNeighbors();
            // Record the branching factor for this node (number of children/number of neighbors)
            metrics.recordBranchingFactor(neighbors.size());
            // Process each neighbor
            for (Edge edge : neighbors) {
            	// Get the neighbor node at the end of this edge
                Nodes neighbor = edge.getEnd();
                // Skip if neighbor was already explored or if is already in the frontier
                if (explored.contains(neighbor) || inFrontier.contains(neighbor)) 
                	continue;
                // Calculate h(n):heuristic from neighbor to goal
                double newHeuristic = Heuristic.calculateChebyshev(neighbor, goal);
                // Calculate the actual cost to reach this neighbor from start
                // current path cost + cost of edge to neighbor
                double newCost = current.cost + edge.getCost();
                // Create a new search node for this neighbor
                // Parent is current node, depth increases by 1
                SearchNode child = new SearchNode(neighbor, current, newCost, current.depth + 1, newHeuristic);
                // Add child to frontier - it will be ordered by its heuristic value
                frontier.add(child);
                // Mark this neighbor as being in the frontier
                inFrontier.add(neighbor);
                // Increment the nodes created/generated counter
                metrics.addNodesGenerated();
                
                nodeInfoMap.put(neighbor.getCityName(), new NodeInfo(0.0, newHeuristic, 0.0, current.node.getCityName()));
            }
        }
        // Exit the loop, clearly stop everything, but record the import stuff
        metrics.stopTimer();
        metrics.setSolutionFound(false);
        metrics.setProcessMemoryPeak(peakMemory - initialMemory);
        return new Result("Best-First", null, metrics, nodeInfoMap);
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
            // Then, Move to the parent node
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
    public class SearchNode implements Comparable<SearchNode> {
        public Nodes node;
        public SearchNode parent;
        public double cost;
        public int depth;
        public double heuristic;
       
        // Constructs a new SearchNode will all the important search information
        // Called when creating the initial start node and when generating child nodes during expansion
        public SearchNode(Nodes node, SearchNode parent, double cost, int depth, double heuristic) {
            this.node = node;
            this.parent = parent;
            this.cost = cost;
            this.depth = depth;
            this.heuristic = heuristic;
        }

        // Defines Priority queue ordering
        // Nodes are prioritized based on their heuristic value, which estimates the cost to reach the goal node
        @Override
        public int compareTo(SearchNode other) {
        	// Orders by comparing the h(n) of this heuristic in comparison to the h(n) of another node
        	// The node with the smallest heuristic value is first in the priority list for expansion
            return Double.compare(this.heuristic, other.heuristic);
        } 
    }
}

