package searches;

import java.util.*;

import data.Edge;
import data.Graph;
import data.Nodes;

// Iterative Deepening Depth-First Search implementation
// This algorithm performs repeated depth restricted searches with increasing depth limits,
// re-exploring the entire search space at each iteration to find the shallowest solution, working towards the goal node
public class ID_DFS implements Search {

	private Metrics metrics;  // Track performance statistics 
    private Runtime runtime;  // Runtime object to measure memory usage
    private Map<String, NodeInfo> nodeInfoMap;

    // Constructor initializes runtime for memory tracking
    public ID_DFS() {
        this.runtime = Runtime.getRuntime();
        this.nodeInfoMap = new HashMap<>();
    }
    
    // Search method to find a path from startName to goalName in the graph
    @Override
    public Result search(Graph graph, String startName, String goalName) {
        metrics = new Metrics();  // Initialize metrics object to track performance across all iterations
        nodeInfoMap.clear();
        metrics.startTimer();   // Start timing the entire search process
        startName = startName.toLowerCase();
        goalName = goalName.toLowerCase();
        // Retrieve the actual node objects from the graph using their names
        Nodes start = graph.getNode(startName);
        Nodes goal = graph.getNode(goalName);

        // Validate that both start and goal nodes exist in the graph
        if (start == null || goal == null) {
        	// If either node is missing, stop timer and return failure
            metrics.stopTimer();
            metrics.setSolutionFound(false);
            return new Result("ID-DFS", null, metrics, nodeInfoMap);
        }

        // Calculate baseline memory usage before search begins
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        // Track the peak memory usage throughout all iterations
        long peakMemory = initialMemory;

        // Variable to store the found goal node once discovered
        SearchNode found = null;
        // Start with depth limit of 0 and increase after each iteration
        int depth = 0;
        // Keep searching with progressively deeper limits until the solution is found
        // Try depth 0, then depth 1, then depth 2, etc.
        while (found == null) {
        	// Measure current memory usage before this iteration
            long currentMemory = runtime.totalMemory() - runtime.freeMemory();
            // Update peak if current usage exceeds previous maximum
            peakMemory = Math.max(peakMemory, currentMemory);
            // Performs depth restricted search at the current depth limit
            // Each iteration searches the entire graph up to depth levels 
            found = depthLimitedSearch(graph, start, goal, depth, metrics);
            // Increment the depth limit for next iteration
            depth++;
        }

        // Stop the timer once goal is found
        metrics.stopTimer();
        metrics.setSolutionFound(true);  // Mark that a solution was successfully found
        metrics.setSolutionDepth(found.depth);  // Record the depth at which the goal was found
        metrics.setPathCost(found.cost);  // Record the total path cost from start to goal
        metrics.setOptimal(false); // Not optimal for varying weights
        metrics.setProcessMemoryPeak(peakMemory - initialMemory);  // Calculate memory overhead = peak usage - baseline
            List<Nodes> path = followParent(found);  // Reconstruct the complete path by following parent pointers
            return new Result("ID-DFS", path, metrics, nodeInfoMap);  // Return successful result with path and metrics
        } 

    // Performs one round of ID-DFS, but with a depth restriction 
    // The main search method calls this function multiple times:
    // - First call (limit = 0): Only check the start node
    // - Second call (limit = 1): Check the start node (depth 0) + neighbor (depth 1), etc.
    private SearchNode depthLimitedSearch(Graph graph, Nodes start, Nodes goal, int limit, Metrics metrics) {
    	// Stack for ID-DFS frontier - uses LIFO ordering
        Stack<SearchNode> frontier = new Stack<>();
        // Explored set is created fresh for each depth iteration
        // allowing nodes to be explored again across different depth limits
        Set<Nodes> explored = new HashSet<>();
        // Track which nodes are currently waiting in the frontier
        Set<Nodes> inFrontier = new HashSet<>();

        // Create the initial search node: start location, no parent, zero cost, depth 0
        SearchNode startNode = new SearchNode(start, null, 0.0, 0);
        // Add start node to the frontier stack
        frontier.push(startNode);
        // Mark start node as being in the frontier
        inFrontier.add(start);
        // Increment the total count of nodes generated
        metrics.addNodesGenerated();
        
        // Record node info for start node 
		if (!nodeInfoMap.containsKey(start.getCityName())) {
			nodeInfoMap.put(start.getCityName(), 
				new NodeInfo(0.0, 0.0, 0.0, null));
		}

        // Main search loop for this depth restricted iteration
        // Uses DFS implementation (stack/LIFO), but stops at the depth limit
        while (!frontier.isEmpty()) {
        	// Update memory metrics
            metrics.updateTotalMemory(frontier.size(), explored.size());
 
            // Pop the most recently added node from frontier
            SearchNode current = frontier.pop();
            // Remove this node from frontier tracking since it is being processed now
            inFrontier.remove(current.node);
            // Skip this node if we've already explored it in this iteration
            if (explored.contains(current.node)) 
            	continue;

            // Mark current node as explored in this iteration
            explored.add(current.node);
            // Increment the total count of nodes expanded
            metrics.addNodesExpanded();

            // check if we have reached the goal node
            if (current.node.equals(goal)) {
            	// Goal has been found! Return the search node with path information
                return current;
            }

            // Depth cutoff: don not expand any nodes that are already at the depth limit
            // Nodes at depth=limit are generated but not expanded
            if (current.depth >= limit) 
            	continue;

            // Get all outgoing edges (neighbors) from the current node
            List<Edge> neighbors = current.node.getNeighbors();
            // Record this nodes branching factor 
            metrics.recordBranchingFactor(neighbors.size());

            // Expand current node by examining all neighbors
            for (Edge edge : neighbors) {
            	// Get the destination node of this edge
                Nodes neighbor = edge.getEnd();
                // Skip this neighbor if it has already been explored it or if it is in the frontier
                if (explored.contains(neighbor) || inFrontier.contains(neighbor)) 
                	continue;

                // Calculate cumulative path cost: parent's cost + edge cost
                double newCost = current.cost + edge.getCost();
                // Create new search node for this neighbor with updated cost and depth
                SearchNode child = new SearchNode(neighbor, current, newCost, current.depth + 1);
                // Add child to the frontier for future expansion
                frontier.push(child);
                // Mark the neighbor as in the frontier
                inFrontier.add(neighbor);
                // Increment nodes generated counter
                metrics.addNodesGenerated();
                
                // Update node info if a better path was found, or add if new 
				// Since ID-DFS re-explores nodes, we keep the best cost found
				if (!nodeInfoMap.containsKey(neighbor.getCityName()) || 
					newCost < nodeInfoMap.get(neighbor.getCityName()).gCost) {
					nodeInfoMap.put(neighbor.getCityName(), 
						new NodeInfo(newCost, 0.0, 0.0, current.node.getCityName()));
				}
            }
        }
        // If goal was not found at this depth limit, return null
        return null;
    }

    // Reconstructs the path from start to goal by following parent pointers
    private List<Nodes> followParent(SearchNode goalNode) {
    	// Initialize list to collect path nodes
        List<Nodes> path = new ArrayList<>();
        // Start at the goal and work backwards
        SearchNode current = goalNode;
        // Follow the parent pointers back to the start node
        while (current != null) {
        	// Add the graph node to our path
            path.add(current.node);
            // Move to the parent in the search tree
            current = current.parent;
        }
        // Reverse the path
        Collections.reverse(path);
        // Return the path (start node to goal node)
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
}

