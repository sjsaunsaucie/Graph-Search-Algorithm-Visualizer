package searches;

import java.util.*;
import data.Nodes;

// This class encapsulates the outcomes of the searches
// It contains the sequence of node that make up the final path
// The metrics (runtime, memory, branching factors, etc)
// And the algorithm name
public class Result {

	private final List<Nodes> path;  // Ordered list of nodes from start to goal
	private final Metrics metrics;  // Metrics object that records search statistics
	private final String algorithmName;  // Identifies which search algorithm produces result
	private final Map<String, NodeInfo> nodeInfoMap;  // Node information--f(n0, g(n), and h(n)
	
	public Result(String algorithmName, List<Nodes> path, Metrics metrics) {
        this(algorithmName, path, metrics, new HashMap<>());
    }
	
	// Constructor to ensure Result object is initialized
	public Result(String algorithmName, List<Nodes> path, Metrics metrics, Map<String, NodeInfo> nodeInfoMap) {
        this.algorithmName = algorithmName;
        this.path = path != null ? new ArrayList<>(path) : new ArrayList<>();
        this.metrics = metrics;
        this.nodeInfoMap = nodeInfoMap != null ? new HashMap<>(nodeInfoMap) : new HashMap<>();
    }

	// Returns a copy of the path
	public List<Nodes> getPath() {
		return new ArrayList<>(path);
	}

	// Getters for metrics and algorithm name
	public Metrics getMetrics() {
		return metrics;
	}
	public String getAlgorithmName() {
		return algorithmName;
	}
	

    // Add getter for node info map
    public Map<String, NodeInfo> getNodeInfoMap() {
        return new HashMap<>(nodeInfoMap);
    }

	// Returns true if a path exists and a solution is found
	//Otherwise, false if the list is empty (no solution found)
	public boolean hasSolution() {
		return !path.isEmpty();
	}

	// Gets a formatted string representation of the path
	// First, checks if the path is empty or null
	public String getPathString() {
	    if (path == null || path.isEmpty()) {
	        return "No path found.";  // No path found if that is the case
	    }

	    // List to hold cityNames for each node
	    List<String> cityNames = new ArrayList<>();
	    // Loops through all nodes in the path and extracts their cityNames
	    for (Nodes node : path) {
	        cityNames.add(node.getCityName());
	    }
	    // Joins them together with a separator (->)
	    return String.join(" -> ", cityNames);
	}

	// Gets a detailed report including path and metrics
	public String getAlgReport() {
	    StringBuilder report = new StringBuilder();

	    // Header section
	    String headerLine = "══════════════════════════════════════════════";
	    report.append("\n╔").append(headerLine).append("╗\n");
	    report.append(String.format("║  %-40s  ║\n", (algorithmName + " RESULTS").toUpperCase()));
	    report.append("╚").append(headerLine).append("╝\n");

	    // Path section
	    if (hasSolution()) {
	        report.append("\nPath Found:\n")
	              .append(getPathString())
	              .append("\n")
	              .append(String.format("Path Length: %d nodes\n", path.size()));
	    } else {
	        report.append("\nNo path found.\n");
	    }

	    // Append metrics report
	    report.append(metrics.getFormattedReport());

	    return report.toString();
	}

	@Override
	public String toString() {
		return getAlgReport();
	}
}
