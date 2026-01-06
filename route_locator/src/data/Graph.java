package data;

import java.util.*;

// The Graph class represents the overall network of cities (nodes) and their connections (edges)
// Uses an adjacency list where each node maintains its own list of neighbors
// Provides methods for building the graph and reading/searching the graph
public class Graph {

	// Map will store all nodes (cityName) for a fast lookup
	private final Map<String, Nodes> nodes;

	// Constructor for Graph, will initialize an empty graph
	public Graph() {
		this.nodes = new HashMap<>();
	}

	// Adds a new city node to the graph
	// The node is stored in the map using the city name
	public void addNode(Nodes node) {
		nodes.put(node.getCityName(), node);
	}

	// Retrieve a city node by its name
	public Nodes getNode(String cityName) {
		return nodes.get(cityName);
	}

	// Retrieve all nodes that are currently in the graph
	public Collection<Nodes> getAllNodes() {
		return nodes.values();
	}

	// Adds a bidirectional edge between two cities with the cost
	// Creates two edge objects (bidirectional) to represent an undirected connection
	public void addEdge(String startingCity, String endingCity, double cost) {
		Nodes startNode = nodes.get(startingCity);
		Nodes endNode = nodes.get(endingCity);

		// Both nodes must exist before connecting an edge to them
		if (startNode == null || endNode == null) {
			throw new IllegalArgumentException("Error: Nodes must exist to add an edge");
		}

		// Check if edge already exists
		for (Edge e : startNode.getNeighbors()) {
			if (e.getEnd().equals(endNode)) {
				return; // Edge already exists, skip
			}
		}
		// Bidirectional connections for edges (undirected)
		Edge edgeA = new Edge(startNode, endNode, cost);  // Starting City -> Ending City 
		Edge edgeB = new Edge(endNode, startNode, cost); // Ending city -> Starting City (same cost)

		// Add the edges to the list of neighboring connections in Nodes class
		// Allowing each city to know there is a connection to the other
		startNode.addNeighbor(edgeA);
		endNode.addNeighbor(edgeB);
	}

	// Get all the neighboring edges for a city
	// Will return all the outgoing edges from a city
	public List<Edge> getNeighbors(String cityName) {
		Nodes node = nodes.get(cityName);
		// If the node is present, return the list of its adjacent cities
		if (node != null) {
			return node.getNeighbors();
		}
		// Otherwise, return an empty list
		return Collections.emptyList();
	}
	
	// Creates a deep copy of the current graph, duplicating all nodes and edges
	public Graph deepCopy() {
	    Graph clone = new Graph();

	    // 1. Copy all nodes (city name, latitude, longitude)
	    for (Nodes node : this.getAllNodes()) {
	        clone.addNode(new Nodes(node.getCityName(), node.getLatitude(), node.getLongitude()));
	    }

	    // 2. Copy all edges
	    // Loop through each node and its outgoing edges
	    for (Nodes node : this.getAllNodes()) {
	        for (Edge edge : node.getNeighbors()) {
	            String from = node.getCityName();
	            String to = edge.getEnd().getCityName();
	            double cost = edge.getCost();

	            // Add the same edge to the cloned graph (addEdge handles bidirectionality)
	            // But to prevent double-adding edges, only add one direction
	            if (from.compareTo(to) < 0) {
	                clone.addEdge(from, to, cost);
	            }
	        }
	    }

	    return clone;
	}
	
	// Returns how many nodes exist in the graph
	public int getNodeCount() {
		return nodes.size();
	}
}
