package data;

import java.util.*;

// The RandomGraphGenerator class is responsible for generating weighted graphs
// It supports the General Weighted Graph  
// General Weighted Graphs uses the Poisson distribution for connections (neighbors)
public class RandomGraphGenerator {
	// Random seed setup
	private final Random random;  // random number generator
	private long seed;  // for reproducibility 

	// Graph parameters
	private int numNodes = 20; // Number of nodes in general graph
	private int numberBranches = 4; // Expected number of neighbors per node (used as lambda in Poisson distribution)
	// Range for cost of edges
	private int minCost = 1; // minimum edge weight/cost
	private int maxCost = 10; // maximum edge weight/cost

	// Constructor using current system time as seed
	// Creates unique random graphs for each run due to time based seeding
	public RandomGraphGenerator() {
		this(System.currentTimeMillis());
	}

	// Constructor with specified seed for reproducible random graphs
	public RandomGraphGenerator(long seed) {
		this.seed = seed;
		this.random = new Random(seed);
	}

	// Generates the random cost for an edge between two nodes
	// The cost is uniformly distributed 
	public double generateCost(Nodes start, Nodes goal) {
		// Generates random cost distributed in range [minCost, maxCost]
		return minCost + random.nextDouble() * (maxCost - minCost);
	}

	// Generates a general weighted graph with random node placement and edge connections
	// Nodes are placed at random coordinates
	// For each node, samples from Poisson(numberBranches) to determine connection count (as suggested in assignment)
	// Randomly selects neighbors and creates birdirectional edges with random costs
	public Graph generateGeneralGraph() {
		Graph graph = new Graph();  // Empty graph
		List<Nodes> nodeList = new ArrayList<>();  // List for storing nodes

		// Create nodes
		// Each node gets a unique name and a random x and y coordinate in [0, 50]
		for (int i = 0; i < numNodes; i++) {
			String nodeName = "n" + i;  // Name format: n0, n1, n2,....,np
			double lat = random.nextDouble() * 50;  // Random y coordinate [0, 50]
			double lon = random.nextDouble() * 50;  // Random x coordinate [0, 50]
			Nodes node = new Nodes(nodeName, lat, lon);
			graph.addNode(node);  // Add node to the graph
			nodeList.add(node);  // Add node the the node list
		}

		// Create random edges using Poisson distribution
		// For each node, determine how many neighbors it should connect to using Poisson
		// lambda = numberBranches
		for (int i = 0; i < numNodes; i++) {
			Nodes current = nodeList.get(i);

			// Sample from the Poisson distribution to determine the connection count of neighbors
			// Ensure at least one connection for each node
			int connections = Math.max(1, poissonSample(numberBranches));

			// Build a list of all the potential neighbors (all other nodes except the current one)
			List<Integer> candiateOptions = new ArrayList<>();
			for (int j = 0; j < numNodes; j++) {
				if (i != j) // a node cannot connect to itself
					candiateOptions.add(j); // adds potential neighbor to the candidates list
			}

			// Randomly shuffles the candidate options and picks the first connections nodes
			Collections.shuffle(candiateOptions, random);
			int realConnections = Math.min(connections, candiateOptions.size());
			// Loops through the actual connections (edges) this node should have
			for (int k = 0; k < realConnections; k++) {
				// Get the index of the potential neighbor node from the candidates list
				// [1, 2, 3]; if k = 0, then neighbor value = 1
				int neighborValue = candiateOptions.get(k);  
				Nodes neighbor = nodeList.get(neighborValue);  // Gets the node object stored at that index

				// Check if edge already exists to avoid any duplicates 
				boolean exists = false;
				// Loop through all edges coming out of the current node 
				for (Edge edge : current.getNeighbors()) {
					// Checks if end node is the same as the one its going to connect
					if (edge.getEnd().equals(neighbor)) {
						exists = true;  // if thats the case, it already exists
						break;
					}
				}
				// Only add an edge if it does not already exist
				if (!exists) {
					// Generate random cost for this edge
					double cost = generateCost(current, neighbor);

					// Add an edge from current node to neighbor, including the weight
					Edge edge = new Edge(current, neighbor, cost);
					current.addNeighbor(edge);
					// Add reverse edge from neighbor to current (same costs)-- bidirectional
					Edge reverseEdge = new Edge(neighbor, current, cost);
					neighbor.addNeighbor(reverseEdge);
				}
			}
		}
		return graph;
	}

	// Generates a random sample from Poisson distribution with lambda
	private int poissonSample(double lambda) {
		double L = Math.exp(-lambda); // e^(-lambda), threshold
		double p = 1.0; // Running product of random values
		int k = 0; // Counter for number of iterations
		// Multiply random values until the product drops below threshold
		do {
			k++;
			p *= random.nextDouble(); // Multiply by random value in [0, 1]
		} while (p > L);  // until p < L

		return k - 1; // Return k-1 because we incremented an extra time in the loop
	}

	// Setters

	// Sets the number of nodes the generated graph will contain
	// Minimum value is two nodes
	public RandomGraphGenerator setNumNodes(int numNodes) {
		this.numNodes = Math.max(2, numNodes);
		return this;
	}

	// Set the average number of connections per node
	// Minimum value is one connection
	public RandomGraphGenerator setBranchingFactor(int branchingFactor) {
		this.numberBranches = Math.max(1, branchingFactor);
		return this;
	}

	// Defines the minimum and maximum possible generated edge weights
	// Uniformly distributed 
	public RandomGraphGenerator setCostRange(int minCost, int maxCost) {
		this.minCost = minCost;
		this.maxCost = Math.max(minCost, maxCost); // Ensure maxCost >= minCost
		return this;
	}
	
	// Getter
	// Returns the seed used for random number generation
	public long getSeed() {
		return seed;
	}
}
