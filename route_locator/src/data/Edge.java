package data;

// Edge class represents the connections between nodes in the graph
// Each edge connects to connects to a start node to a end node and has a weight attached to it
// The weight represents the distance cost between two nodes
public class Edge {

	private final Nodes start; // The city where the edge (connection) begins
	private final Nodes end; // The city where the connection ends
	private final double cost; // The weight of the edge

	// Constructor for an edge object
	public Edge(Nodes start, Nodes end, double cost) {
		this.start = start;
		this.end = end;
		this.cost = cost;
	}

	// Getters for an Edge object

	/**
	 * @return the start
	 */
	public Nodes getStart() {
		return start;
	}

	/**
	 * @return the end
	 */
	public Nodes getEnd() {
		return end;
	}

	/**
	 * @return the cost
	 */
	public double getCost() {
		return cost;
	}

	// Formatted String
	@Override
	public String toString() {
		return start.getCityName() + "->" + end.getCityName() + "(" + cost + ")";
	}

}
