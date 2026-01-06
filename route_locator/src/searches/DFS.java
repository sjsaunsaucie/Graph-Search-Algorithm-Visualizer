package searches;

import java.util.*;

import data.Edge;
import data.Graph;
import data.Nodes;


// Depth-First Search Algorithm Implementation
// Uninformed Search that explores nodes as deeply as possible using a stack to find a path from start to goal 
// Not guaranteed to be shortest
public class DFS implements Search {

	// Metrics object to track performance
	private Metrics metrics;
	// Runtime object to measure memory usage
	private Runtime runtime;
	private Map<String, NodeInfo> nodeInfoMap;

	// Constructor initializes runtime for memory tracking
	public DFS() {
		this.runtime = Runtime.getRuntime();
		this.nodeInfoMap = new HashMap<>();
	}

	// Search method to find a path from startName to goalName in the graph
	@Override
	public Result search(Graph graph, String startName, String goalName) {
		metrics = new Metrics(); // Initialize metrics to track performance
		nodeInfoMap.clear();
		metrics.startTimer();  // Start the timer for measuring execution time
		// Input to lower case
		startName = startName.toLowerCase();
		goalName = goalName.toLowerCase();
		// Get start and goal nodes
	    Nodes start = graph.getNode(startName);
	    Nodes goal = graph.getNode(goalName);

		// Validate inputs
	    // If start or goal node is not found, return failure result
		if (start == null || goal == null) {
			metrics.stopTimer(); // Stop the timer
			// Mark solution as not found
			metrics.setSolutionFound(false);
			// Print error message for invalid nodes
			System.err.println("Start or goal node not found: " + startName + " or " + goalName);
			return new Result("DFS", null, metrics, nodeInfoMap);
		}

		// Initialize data structures
		// Stack to hold nodes to explore (LIFO for DFS)
		Stack<SearchNode> frontier = new Stack<>();
		Set<Nodes> explored = new HashSet<>();  // Set to track explored nodes
		Set<Nodes> inFrontier = new HashSet<>(); // Track nodes in frontier

		// Create initial search node
		SearchNode startNode = new SearchNode(start, null, 0.0, 0);
		// Push start node onto the stack
		frontier.push(startNode);
		inFrontier.add(start); // Add to frontier set
		// Increment nodes generated counter
		metrics.addNodesGenerated();
		// Record node info for start node (g=0, h=0, f=0, no parent)
		nodeInfoMap.put(start.getCityName(), new NodeInfo(0.0, 0.0, 0.0, null));

		// Track initial memory
		long initialMemory = runtime.totalMemory() - runtime.freeMemory();
		// Track peak memory usage starting with initial memory
		long peakMemory = initialMemory;

		// Main search loop
		while (!frontier.isEmpty()) {
			// Update memory metrics
			metrics.updateTotalMemory(frontier.size(), explored.size());

			// Track process memory
			long currentMemory = runtime.totalMemory() - runtime.freeMemory();
			peakMemory = Math.max(peakMemory, currentMemory);

			// Pop from stack (LIFO - depth first)
			SearchNode current = frontier.pop();
			inFrontier.remove(current.node); // Remove from frontier set
			// Skip if already explored
			if (explored.contains(current.node)) {
				continue;
			}

			// Mark as explored
			explored.add(current.node);
			metrics.addNodesExpanded();

			// Goal test
			if (current.node.equals(goal)) {
				metrics.stopTimer();
				metrics.setSolutionFound(true);
				// Record the depth of the solution
				metrics.setSolutionDepth(current.depth);
				// Record the total path cost
				metrics.setPathCost(current.cost);
				metrics.setOptimal(false); // DFS is not optimal
				// Record peak memory used by the process
				metrics.setProcessMemoryPeak(peakMemory - initialMemory);
				// Reconstruct the path from start to goal
				List<Nodes> path = followParent(current);
				return new Result("DFS", path, metrics, nodeInfoMap);
			}

			// Get neighbors and record branching factor
			List<Edge> neighbors = current.node.getNeighbors();
			metrics.recordBranchingFactor(neighbors.size());

			// Expand neighbors (add to frontier)
			for (Edge edge : neighbors) {
				// Get the neighboring node
				Nodes neighbor = edge.getEnd();
				if (explored.contains(neighbor) || inFrontier.contains(neighbor)) {
	                continue; // Skip if already explored or in frontier
	            }
				// Calculate new path cost to the neighbor
				double newCost = current.cost + edge.getCost();
				// Create a new SearchNode for the neighbor
				SearchNode childNode = new SearchNode(neighbor, current, newCost, current.depth + 1);
				// Push the neighbor onto the stack
				frontier.push(childNode);
				// Mark the neighbor as in the frontier
				inFrontier.add(neighbor); 
				metrics.addNodesGenerated();
				
				// Record the node info for each child
				nodeInfoMap.put(neighbor.getCityName(), new NodeInfo(newCost, 0.0, 0.0, current.node.getCityName()));
			}
		}

		// No solution found
		metrics.stopTimer();
		metrics.setSolutionFound(false);
		metrics.setProcessMemoryPeak(peakMemory - initialMemory);

		return new Result("DFS", null, metrics, nodeInfoMap);
	}

	// Reconstructs the path from start to goal by following parent pointers.
	private List<Nodes> followParent(SearchNode goalNode) {
		List<Nodes> path = new ArrayList<>();
		// Start from the goal node-- working backwards, aye!
		SearchNode current = goalNode;
		
		// Follow the parent pointer back to start (where the OG is null)
		while (current != null) {
			path.add(current.node);
			current = current.parent;
		}
		// Path was built backwards (goal to start), so reverse it
		Collections.reverse(path);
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

	// Gets the metrics from the most recent search
	public Metrics getMetrics() {
		return metrics;
	}
}
