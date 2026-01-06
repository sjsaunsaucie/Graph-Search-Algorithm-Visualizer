package data;

import java.util.ArrayList;

// Nodes represent a city in the graph
// Each node contains a name and coordinates
// Each node also has a list of its adjacent (connecting) neighbors
// Used for path finding and search algorithms 
public class Nodes {

	private final String cityName; // The name of the city this node represents
	private final double latitude; // runs horizontally
	private final double longitude; // runs vertically
	private final ArrayList<Edge> neighbors; // List of edges to adjacent nodes

	// Constructs a new node representing a city with coordinates
	// Initializes an empty list of neighbors to be brought about during graph constructions
	public Nodes(String cityName, double latitude, double longitude) {
		this.cityName = cityName;
		this.latitude = latitude;
		this.longitude = longitude;
		this.neighbors = new ArrayList<>(); // gets edges once the graph is being built
	}

	// Add an edge (connection between cities) to this node
	public void addNeighbor(Edge edge) {
		neighbors.add(edge);
	}

	// Getters for a Node object

	/**
	 * @return the cityName to this node
	 */
	public String getCityName() {
		return cityName;
	}

	/**
	 * @return the latitude to this node
	 */
	public double getLatitude() {
		return latitude;
	}

	/**
	 * @return the longitude to this node
	 */
	public double getLongitude() {
		return longitude;
	}

	/**
	 * @return the neighbors to this node
	 */
	public ArrayList<Edge> getNeighbors() {
		return neighbors;
	}

	// Return a readable string with the city name and its coordinates
	@Override
	public String toString() {
		return cityName + "(" + latitude + "," + longitude + ")";
	}
}
