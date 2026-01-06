package data;

import java.io.*;
import utils.Heuristic;
import java.util.*;

// The GraphLoader class is responsible for loading data from CSV/TXT files and constructs a graph
// It supports two types of graphs:
// Preset Graph: edges weights are calculated using Euclidean distance
// Random Graph: edge weights are randomly generated within a defined range [1, 10]

public class GraphLoader {

	// coordinateFile-- path to the coordinates CSV file
	// adjacencyFile-- path to the adjacency list text file
	// Loads Dataset2
	public static Graph loadFromSet1(String coordinateFile, String adjacencyFile) {
		// New empty graph object to hold all nodes and edges
		Graph graph = new Graph();
		// load all node from coordinates file
		loadNodes(graph, coordinateFile);
		// Load all edges from adjacency file
		loadEdgesAdjacencyFile(graph, adjacencyFile);

		return graph;
	}

	// Load Dataset2 For KC Metro Cities and Connections
	public static Graph loadFromSet2(String kcNodeFile, String kcEdgeFile) {
		Graph graph = new Graph();

		// Load all the nodes
		try (BufferedReader buffer = new BufferedReader(new FileReader(kcNodeFile))) {
			String line;
			boolean header = true;
			while ((line = buffer.readLine()) != null) {
				// Skip the header row
				if (header) {
					header = false;
					continue;
				}
				// Find the first comma, which is inside city name like "Kansas City, MO"
				int firstComma = line.indexOf(',');
				if (firstComma == -1)
					continue;

				// Find the second comma (after state, before latitude)
				int secondComma = line.indexOf(',', firstComma + 1);
				if (secondComma == -1)
					continue;

				// Find the third comma (after latitude, before longitude)
				int thirdComma = line.indexOf(',', secondComma + 1);
				if (thirdComma == -1)
					continue;

				// Find the fourth comma (after longitude) or end of numbers
				int fourthComma = line.indexOf(',', thirdComma + 1);

				// Extract city, latitude, and longitude
				String city = line.substring(0, secondComma).trim().replaceAll("^\"|\"$", "").toLowerCase();
				String latStr = line.substring(secondComma + 1, thirdComma).trim();
				String lonStr = (fourthComma != -1) ? line.substring(thirdComma + 1, fourthComma).trim(): line.substring(thirdComma + 1).trim();

				// Parse them there coordinates 
				try {
					double lat = Double.parseDouble(latStr);
					double lon = Double.parseDouble(lonStr);
					graph.addNode(new Nodes(city, lat, lon));
				} catch (NumberFormatException e) {
					System.err.println("Error parsing coordinates for: " + city);
				}
			}
		} catch (IOException e) {
			System.err.println("Error reading node file: " + e.getMessage());
		}

		// Load all the edges
		// Format: "Kansas City, MO","Independence, MO","I-70"
		try (BufferedReader buffer = new BufferedReader(new FileReader(kcEdgeFile))) {
			String line;
			boolean header = true;
			int count = 0;

			while ((line = buffer.readLine()) != null) {
				// Skip the header row
				if (header) {
					header = false;
					continue;
				}

				// Split the lines normally
				String[] parts = line.split(",", -1);
				if (parts.length < 4) {
					System.err.println("Invalid edge format: " + line);
					continue;
				}
				// Normalize city names to lowercase
				String from = (parts[0].trim() + ", " + parts[1].trim()).replaceAll("^\"|\"$", "").toLowerCase();
				String to = (parts[2].trim() + ", " + parts[3].trim()).replaceAll("^\"|\"$", "").toLowerCase();

				Nodes startNode = graph.getNode(from);
				Nodes endNode = graph.getNode(to);

				// Add an edge to goal and start node, getting weight using the Euclidean Distance heuristic
				if (startNode != null && endNode != null) {
					double cost = Heuristic.calculateEuclideanDistance(startNode, endNode);
					graph.addEdge(from, to, cost);
					count++;
				} else {
					System.err.println("Error: Missing node for edge: " + from + " <-> " + to + " (startNode: "
							+ (startNode == null ? "null" : startNode.getCityName()) + ", endNode: "
							+ (endNode == null ? "null" : endNode.getCityName()) + ")");
				}
			}
		} catch (IOException e) {
			System.err.println("Error reading edge file: " + e.getMessage());
		}

		// Verify data loaded
		System.out.println("Loaded " + graph.getNodeCount() + " nodes from " + kcNodeFile);
		if (!graph.getAllNodes().isEmpty()) {
			Nodes first = graph.getAllNodes().iterator().next();
			System.out.println("Sample connections from " + first.getCityName() + ":");
			for (Edge e : first.getNeighbors()) {
				System.out.println("  " + first.getCityName() + " -> " + e.getEnd().getCityName() + " (cost: "
						+ e.getCost() + ")");
			}
		}

		return graph;
	}

	// Load nodes (cities) from the coordinates CSV file
	private static void loadNodes(Graph graph, String coordinateFile) {
		try (BufferedReader fileReader = new BufferedReader(new FileReader(coordinateFile))) {
			String line; // holds each line of the csv file as it is read in

			// Read until there are no more lines to read
			while ((line = fileReader.readLine()) != null) {
				// Split line by commas into an array
				String[] index = line.split(",");
				// Ensure each line has exactly 3 columns: City, latitude, and longitude
				if (index.length == 3) {
					// Extract and clean each value
					try {
						String city = index[0].trim().toLowerCase();
						double latitude = Double.parseDouble(index[1].trim());
						double longitude = Double.parseDouble(index[2].trim());

						// Create a Node object from this data
						Nodes node = new Nodes(city, latitude, longitude);

						// Add the node to the graph
						graph.addNode(node);
					}
					// catch any parsing errors
					catch (NumberFormatException e) {
						System.out.println("Could not parse item from file: " + line);
					}
				}
			}
		} // handles any file input/output errors and prints exception type
		catch (IOException e) {
			System.out.println("Error reading coordinates file" + e.getMessage());
		}
	}

	// Loads edges from the adjacency list file
	private static void loadEdgesAdjacencyFile(Graph graph, String adjacencyFile) {
		int edgesAdded = 0;
	    Set<String> missingCities = new HashSet<>();
		// Load the edges (connections) from the Adjacency File
		try (BufferedReader reader = new BufferedReader(new FileReader(adjacencyFile))) {
			String line; // holds each line of the txt file as it is read in

			// Read until there are no more lines to read
			while ((line = reader.readLine()) != null) {
				// Split line by commas into an array
				String[] index = line.split(",");
				// Ensure each line has exactly 2 columns: CityA and CityB
				if (index.length == 2) {
					// Extract and clean each value
					try {
						// Normalize city names to lowercase and replace underscores with spaces
	                    String cityA = index[0].trim().toLowerCase().replace(" ", "_");
	                    String cityB = index[1].trim().toLowerCase().replace(" ", " _");

						// Locate both cities in the graph
						Nodes start = graph.getNode(cityA);
						Nodes goal = graph.getNode(cityB);

						// verify both cities exist
						if (start == null || goal == null) {
	                        if (start == null) missingCities.add(cityA);
	                        if (goal == null) missingCities.add(cityB);
	                        System.err.println("Error: Missing city in adjacency list: " + cityA + " or " + cityB);
	                        continue;
	                    }

						// Generate the weight of edge using Euclidean distance
						double cost = Heuristic.calculateEuclideanDistance(start, goal);

						// Add the bidirectional edge to the graph
						graph.addEdge(cityA, cityB, cost);
						edgesAdded++;
					} catch (NumberFormatException e) {
						System.err.println("Could not parse adjacency from line: " + line);
					}
				} else {
					System.err.println("Invalid format in adjacency file: " + line);
				}
			}
		} catch (IOException e) {
			System.err.println("Error reading adjacency file: " + e.getMessage());
		}
	}
	
	// Important for user input
	public static String resolveInput(Graph graph, String userInput) {
	    if (graph == null || userInput == null) return null;
	    String query = userInput.trim().toLowerCase();

	    // Exact match
	    if (graph.getNode(query) != null)
	        return query;

	    // Try ignoring commas and spaces
	    String simple = query.replaceAll("[^a-z]", "");
	    for (Nodes node : graph.getAllNodes()) {
	        String simplifiedNode = node.getCityName().replaceAll("[^a-z]", "");
	        if (simplifiedNode.contains(simple)) {
	            return node.getCityName();
	        }
	    }

	    return null; // No match found
	}
}
