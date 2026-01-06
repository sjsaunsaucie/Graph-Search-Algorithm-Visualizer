package utils;

import data.Nodes;


// The Heuristic class provides utility methods for calculating distances (heuristics) between two nodes in a graph
// These heuristics are used by informed search algorithms like A* and Best-First Search to estimate how close a node is to the goal
// A* Search uses the Euclidean distance heuristic
// Best-First Search uses the Chebyshev distance heuristic
public class Heuristic {
	// Calculates Euclidean distance between two nodes based on their coordinates.
	// Formula: sqrt((x2-x1)² + (y2-y1)²)
	public static double calculateEuclideanDistance(Nodes node1, Nodes node2) {
		double dx = node2.getLatitude() - node1.getLatitude();  // x2 - x1 = dx
		double dy = node2.getLongitude() - node1.getLongitude();  // y2 - y1 = dy
		return Math.sqrt(dx * dx + dy * dy);  // (dx)^2 + (dy)^2, then take sqrt
	}

	// Calculates the Chebyshev distance between two nodes
	// Formula: max(|x2 - x1|, |y2 - y1|)
	public static double calculateChebyshev(Nodes current, Nodes goal) {
        double dx = Math.abs(goal.getLatitude() - current.getLatitude()); // x2 - x1 = dx
        double dy = Math.abs(goal.getLongitude() - current.getLongitude());  // y2 - y1 = dy
        return Math.max(dx, dy);  // Takes the max value between dx and dy
    }

}
