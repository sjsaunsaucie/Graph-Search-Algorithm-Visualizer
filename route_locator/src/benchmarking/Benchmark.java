package benchmarking;

import java.util.*;
import java.util.stream.Collectors;
import java.util.List;

import data.Graph;
import data.Nodes;
import searches.ASearch;
import searches.BFS;
import searches.Best_First;
import searches.DFS;
import searches.ID_DFS;
import searches.Metrics;
import searches.Result;
import searches.Search;

// The Benchmark class is responsible for testing and comparing the performances of the different search algorithms
// ID-DFS, DFS, BFS, Best-First, and A*
// It executes each algorithm multiple times on the same or different graphs, measures metrics
// such as runtime, memory usage, and nodes expanded, and summarizes the results in comparison tables and charts
public class Benchmark {
	private static final int numberOfRuns = 5;  // The number of times each algorithm is run 
    private final List<Search> algorithmsList;  // List that stores instances of search algorithms
    private final Map<String, String> algorithmNamesMap;  // Map that stores algorithm class names and their display names (values) for better output

    // Constructor for the Benchmark class, initializing the algorithms and their display names
    public Benchmark() {
        algorithmsList = Arrays.asList(new DFS(), new BFS(), new ID_DFS(), new Best_First(), new ASearch());
        // Initializes the algorithmNames map as a HashMap to store mappings of class names to display names
        // Populates the map with the pairs where the key is the simple class name (ASearch)
        // and the value is the display name used in outputs (A*).
        algorithmNamesMap = new HashMap<>();
        algorithmNamesMap.put("DFS", "DFS");
        algorithmNamesMap.put("BFS", "BFS");
        algorithmNamesMap.put("ID_DFS", "ID-DFS");
        algorithmNamesMap.put("Best_First", "Best-First");
        algorithmNamesMap.put("ASearch", "A*");
    }

    // Method to run a single search algorithm on a graph, from the start node to the goal node
    // Parameters: graph (the graph to search), start (starting node), goal (target node), algorithmIndex (index of the algorithm to use)
    // Returns: A Result object containing the search outcome and metrics, or null if the search fails
    public Result singleRun(Graph graph, String start, String goal, int algorithmIndex) {
        Search alg = algorithmsList.get(algorithmIndex);  // Retrieves the search algorithm instance from the algorithms list
        String displayName = algorithmNamesMap.get(alg.getClass().getSimpleName());  // Gets the display name for the algorithm
        // Executes the search algorithm on the graph from start to goal, returning a Result object
        // Contains path and metrics for performance
        Result result = alg.search(graph, start, goal);
        // Checks if the search returned null, indicating a failure, printing error message
        if (result == null) {
            System.out.println("Error: " + displayName + " returned null result.");
            return null;
        }
     
        return result;  // Returns Result object, containing the search outcome and metrics
    }

    // Method to evaluate multiple algorithms across multiple graphs, computing average metrics over multiple runs
    // Parameters: graphs (list of graphs with start and goal nodes), algorithmIndexes (indexes of algorithms to evaluate)
    // Returns: A list of BenchmarkResults objects summarizing performance for each algorithm
    public List<BenchmarkResults> batchEvaluation(List<BundleGraph> graphs, List<Integer> algorithmIndexes) {
        List<Search> selectedAlgorithmsList;  // Declares a list to store the algorithms to be evaluated
        // Checks if no specific algorithm indices were provided
        if (algorithmIndexes == null || algorithmIndexes.isEmpty()) {
            selectedAlgorithmsList = algorithmsList;  // Will use all algorithms if no indexes are provided
        } else {
        	// Initializes an empty list for selected algorithms
        	selectedAlgorithmsList = new ArrayList<>();
        	// Iterates over the provided algorithm indexes
        	for (int index : algorithmIndexes) {
                // Adds the corresponding algorithm to the selectedAlgorithms list
                selectedAlgorithmsList.add(algorithmsList.get(index));
            }
        }

        // Initializes a list to store BenchmarkResults objects for each algorithm
        List<BenchmarkResults> results = new ArrayList<>();
        // Iterates over each selected algorithm to evaluate its performance
        for (Search algo : selectedAlgorithmsList) {
            String displayName = algorithmNamesMap.get(algo.getClass().getSimpleName());  // Gets the display name for the algorithm

            List<Double> runtimes = new ArrayList<>();  // List to store runtime measurements (in milliseconds) for each run
            List<Integer> memories = new ArrayList<>();  // List to store peak memory usage measurements
            List<Integer> nodesExpanded = new ArrayList<>();  // List to store the number of nodes expanded during each run
            List<Integer> pathLengths = new ArrayList<>();  // List to store the lengths of the paths found in each run
            List<Double> pathCosts = new ArrayList<>();  // List to store the costs of the paths found in each run

            // Encapsulates a graph along with start and goal nodes
            // Bundles: graph object, start node, and goal node
            // Iterates over each graph (with start and goal nodes) to evaluate the algorithm
            for (BundleGraph bundle : graphs) {
            	// Make a deep copy of the current graph so each algorithm has a clean slate
            	// Runs the algorithm on the current graph from start to goal, obtaining a Result object
            	 Graph graphCopy = bundle.graph.deepCopy(); 
            	 Result result = algo.search(graphCopy, bundle.start, bundle.goal);
                // Checks if the search failed, prints an error message
                if (result == null || result.getMetrics() == null) {
                    System.err.println("Error: Null result or metrics from " + displayName);
                    continue;  // Skips to the next graph, ignoring this run in the metrics
                }
                
                // Retrieves the Metrics object containing performance data for this run
                Metrics metrics = result.getMetrics();
                runtimes.add(metrics.getRuntimeMs());  // Adds the runtime (in milliseconds) to the runtimes list
                memories.add(metrics.getPeakTotalMemory());  // Adds the peak memory usage to the memories list
                nodesExpanded.add(metrics.getNodesExpanded());  // Adds the peak memory usage to the memories list

                // Checks if a path was found in this run
                if (result.getPath() != null) {
                    pathLengths.add(result.getPath().size());  // Adds the length of the path (number of nodes) to the pathLengths list
                    pathCosts.add(metrics.getPathCost());  // Adds the total cost of the path to the pathCosts list
                }

            }
            
            // Calculates the mean runtime by converting the runtimes list to a double stream
            // Computes the average/mean runtime and returned 0.0 if the list is empty
            double meanRuntime = runtimes.stream()
            		.mapToDouble(Double::doubleValue)
            		.average()
            		.orElse(0.0);
            // Calculates the standard deviation of runtimes using the calculateStdDev method
            double stdRuntime = calculateStdDev(runtimes, meanRuntime);
            // Calculates the mean memory usage by converting the memories list to a double stream
            // Computes the average/mean memory and returned 0.0 if the list is empty
            double meanMemory = memories.stream()
            		.mapToDouble(Integer::doubleValue)
            		.average()
            		.orElse(0.0);
            // Calculates the standard deviation of memory usage by converting the memories list to doubles
            // Then calculates the standard deviation of memory using the calculateStdDev method
            double stdMemory = calculateStdDev(memories.stream()
            		.map(Double::valueOf)
            		.collect(Collectors.toList()), meanMemory);
            // Calculates the mean number of nodes expanded, returning 0.0 if the list is empty
            double meanNodesExpanded = nodesExpanded.stream()
            		.mapToDouble(Integer::doubleValue)
            		.average()
            		.orElse(0.0);
            // Calculates the standard deviation of nodes expanded
            double stdNodesExpanded = calculateStdDev(nodesExpanded.stream()
            		.map(Double::valueOf)
            		.collect(Collectors.toList()), meanNodesExpanded);
      
            // Creates a BenchmarkResults object to store the summarized metrics for this algorithm,
            // including means and standard deviations for: path length, path cost, runtime, memory, and nodes expanded, and the optimal flag
            BenchmarkResults algoSummary = new BenchmarkResults(displayName, meanRuntime, stdRuntime, meanMemory, stdMemory,
                    meanNodesExpanded, stdNodesExpanded);
            results.add(algoSummary);  // Adds the BenchmarkResults object to the results list
        }

        printComparisonTable(results); // Prints a formatted comparison table based on components above
        return results;  // Returns the list of BenchmarkResults objects
    }

    // Method to evaluate algorithms across graphs with varying complexity (branching factor and goal depht)
    // Parameters: algorithmIndexes (indexes of algorithms to evaluate)
    public void runBatchWithComplexities(List<Integer> algorithmIndexes) {
    	// Defines a list of ComplexitySetting objects, representing different graph complexities:
        // - Easy: branching factor 2, goal depth 5
        // - Medium: branching factor 4, goal depth 10
        // - Hard: branching factor 6, goal depth 15
        List<ComplexitySetting> settings = Arrays.asList(
                new ComplexitySetting("Easy", 2, 4),
                new ComplexitySetting("Medium", 3, 6),
                new ComplexitySetting("Hard", 4, 7));
        // Initializes a map to store the average number of nodes expanded for each branching factor
        // Outer Map: Algorithm name
        // Inner Map: branching factor to average nodes expanded
        Map<String, Map<Integer, Double>> nodesExpanded = new HashMap<>();  

        // Iterates over each complexity setting (Easy, Medium, Hard)
        for (ComplexitySetting setting : settings) {
        	// Each setting specifies a name, branching factor, and goal depth for graph generation
        	// Prints a header for the current complexity setting, including its name, branching factor, and goal depth
        	System.out.println("\n--- Complexity Setting: " + setting.name + " (Branching Factor b="
                    + setting.branchingFactor + ", Goal Depth=" + setting.goalDepth + ") ---");

        	// Initializes an empty ArrayList to store BundleGraph objects, each representing a generated graph, with start and 
        	// goal nodes for the current complexity setting 
            List<BundleGraph> graphs = new ArrayList<>();
            // Loops 5 times to generate multiple graphs for the current complexity setting
            for (int i = 0; i < numberOfRuns; i++) {
            	// Generates a seed for random graph generation by combining the current system time (in milliseconds)
            	// with an offset (i * 1000) to ensure each iteration uses a different seed
                long seed = System.currentTimeMillis() + i * 1000;
                // Generates a tree-structured graph with the specified branching factor, goal depth, and seed
                BundleGraph bundle = generateTreeGraph(setting.branchingFactor, setting.goalDepth, seed);
                graphs.add(bundle);  // Adds the generated graph bundle to the graphs list
            }

            // Runs batch evaluation on all generated graphs for the current complexity setting
            // Returns a list of BenchmarkResults containing mean and std statistics for each algorithm
            List<BenchmarkResults> results = batchEvaluation(graphs, algorithmIndexes);

            // Iterates over each algorithm's results to store the mean nodes expanded
            for (BenchmarkResults benchRes : results) {
            	// Uses computeIfAbsent to create a new TreeMap for the algorithm if it does not exist
            	// Then stores the mean nodes expanded for the current branching factor
                nodesExpanded.computeIfAbsent(benchRes.algorithm, k -> new TreeMap<>())
                        .put(setting.branchingFactor, benchRes.meanNodesExpanded);
            }
        }
    }

    // Method to generate a tree-structured graph for benchmarking purposes
    // Parameters: branchingFactor (number of children per node), goalDepth (depth of the tree), seed (for reproducibility)
    // Returns: A BundleGraph containing the generated graph, start node, and a goal node at the specified depth
    private BundleGraph generateTreeGraph(int branchingFactor, int goalDepth, long seed) {
        Graph graph = new Graph();  // Creates a new empty graph
        Random random = new Random(seed);  // Initializes a random number generator with the provided seed for reproducibility
        Queue<String> queue = new LinkedList<>();  // Queue for breadth-first tree construction
        String start = "start";  // Defines the start node name
        graph.addNode(new Nodes(start, 0.0, 0.0));  // Adds the start node to the graph with coordinates (0, 0)
        queue.add(start);  // Adds start node to the queue 
        int nodeCounter = 1;  // Counter for generating unique node names
        int currentDepth = 0; // Tracks the current depth level being constructed 
        // Map to track which nodes exist at each depth level
        // Key: depth level, Value: list of node names at that depth
        Map<Integer, List<String>> depthLevel = new HashMap<>();
        depthLevel.computeIfAbsent(0, k -> new ArrayList<>()).add(start);  // Adds start node to level 0

        // Continues generating the tree until the queue is empty or the goal depth is reached
        while (!queue.isEmpty() && currentDepth < goalDepth) {
            int size = queue.size();  // Gets the number of nodes at the current depth level
            currentDepth++;  // Moves to the next depth level
            depthLevel.computeIfAbsent(currentDepth, k -> new ArrayList<>());  // Initializes list for the new depth level
            // Processes all nodes at the current depth level
            for (int i = 0; i < size; i++) {
                String parent = queue.poll();  // Retrieves and removes the next parent node from the queue
                // Creates branchingFactor number of children for this parent
                for (int j = 0; j < branchingFactor; j++) {
                    String child = "node" + nodeCounter++;  // Generates a unique name for the child node
                    // Adds the child node to the graph with random coordinates between 0 and 1
                    graph.addNode(new Nodes(child, random.nextDouble(), random.nextDouble()));
                    // Creates a randome edge cost
                    double cost = random.nextDouble() * 10 + 1;
                    // Adds bidirectional edges between parent and child with the same cost
                    graph.addEdge(parent, child, cost);
                    graph.addEdge(child, parent, cost);
                    // Adds the child to the queue for processing in the next depth level
                    queue.add(child);
                    // Tracks that this child node exists at the current depth level
                    depthLevel.get(currentDepth).add(child);
                }
            }
        }

        // Retrieves the list of nodes at the goal depth level
        List<String> goalLevel = depthLevel.get(goalDepth);
        // Validates that nodes exist at the goal depth
        if (goalLevel == null || goalLevel.isEmpty()) {
            throw new IllegalStateException("No nodes at goal depth");
        }
        // Randomly selects one node from the goal depth level to be the goal node
        String goal = goalLevel.get(random.nextInt(goalLevel.size()));
        return new BundleGraph(graph, start, goal);  // Returns a BundleGraph containing the generated graph, start node, and selected goal node
    }
    
    // Method to calculate the standard deviation of a list of values
    // Parameters: values (list of numerical values), mean (the mean of the values)
    // Returns: The standard deviation as a double
    private double calculateStdDev(List<Double> values, double mean) {
    	// Returns 0 if the list is empty
    	if (values.isEmpty()) 
        	return 0.0;
        double sum = 0.0;  // Accumulator for the sum of squared differences
        
        // Iterates over each value to calculate the squared difference from the mean
        for (double v : values) {
            double difference = v - mean;  // Calculates the difference from the mean
            sum += difference * difference;  // Adds the squared difference to the sum
        }
        // Returns the square root of the average squared difference (standard deviation)
        return Math.sqrt(sum / values.size());
    }

    // Method to print a formatted comparison table showing algorithm performance metrics
    private void printComparisonTable(List<BenchmarkResults> results) {
        System.out.println(
                "\n|==================================================================================|");
        System.out.println(
                "                 Benchmark Comparison (Mean ± Std over 5 runs)                      ");
        System.out.println(
                "|====================================================================================|");
        System.out.printf("| %-10s │ %-20s │ %-20s │ %-20s |%n",
                "Algorithm", "Runtime (ms)", "Memory Usage", "Nodes Expanded");
        System.out.println(
                "|=============|====================|======================|==========================|");

        // Iterates over each BenchmarkResults object to print a row in the table
        for (BenchmarkResults res : results) {
            System.out.printf(
                    "| %-10s │ %8.2f ± %8.2f │ %8.2f ± %8.2f │ %8.2f ± %8.2f |%n",
                    res.algorithm, res.meanRuntime, res.stdRuntime, res.meanMemory, res.stdMemory,
                    res.meanNodesExpanded, res.stdNodesExpanded);
        }
        System.out.println(
                "============|================|===============|================|======================|");

        // Add charts
        printBarChart(results, "Runtime");
        printBarChart(results, "Memory");
        printBarChart(results, "Nodes Expanded");
    }

    // Method to print a horizontal bar chart for a specific metric
    private void printBarChart(List<BenchmarkResults> results, String metric) {
        System.out.println("\n" + metric + " Bar Chart");
        double maxVal = 0;
        for (BenchmarkResults result : results) {
            double v = getValue(result, metric);
            maxVal = Math.max(maxVal, v);
        }
        int barWidth = 50;
        for (BenchmarkResults result : results) {
            double value = getValue(result, metric);
            int length = maxVal > 0 ? (int) (value / maxVal * barWidth) : 0;
            System.out.printf("%-10s | %s (%.2f)\n", result.algorithm, repeat('#', length), value);
        }
    }

    // Helper method to extract a specific metric value from a BenchmarkResults object
    private double getValue(BenchmarkResults result, String metric) {
        switch (metric) {
            case "Runtime":
                return result.meanRuntime;
            case "Memory":
                return result.meanMemory;
            case "Nodes Expanded":
                return result.meanNodesExpanded;
            default:
                return 0.0;
        }
    }

    // Helper method to create a string by repeating # number of times
    private static String repeat(char ch, int n) {
        if (n <= 0) return "";
        char[] arr = new char[n];
        Arrays.fill(arr, ch);
        return new String(arr);
    }

    // Inner class to store benchmark results for a single algorithm
    // Contains mean and standard deviation values for all measured metrics
    public static class BenchmarkResults {
        public final String algorithm;
        public final double meanRuntime;
        public final double stdRuntime;
        public final double meanMemory;
        public final double stdMemory;
        public final double meanNodesExpanded;
        public final double stdNodesExpanded;
        // Constructor to initialize all fields of a BenchmarkResults object
        BenchmarkResults(String algorithm, double meanRuntime, double stdRuntime,
                         double meanMemory, double stdMemory, double meanNodesExpanded, double stdNodesExpanded) {
            this.algorithm = algorithm;
            this.meanRuntime = meanRuntime;
            this.stdRuntime = stdRuntime;
            this.meanMemory = meanMemory;
            this.stdMemory = stdMemory;
            this.meanNodesExpanded = meanNodesExpanded;
            this.stdNodesExpanded = stdNodesExpanded;
        }
    }

    // Inner class to bundle a graph with its start and goal nodes
    // Used to pass search problems between methods
    public static class BundleGraph {
        public final Graph graph;
        public final String start;
        public final String goal;
        // Constructor to initialize a BundleGraph with a graph and its start and goal nodes
        public BundleGraph(Graph graph, String start, String goal) {
            this.graph = graph;
            this.start = start;
            this.goal = goal;
        }
    }

    // Inner class to define a complexity setting for benchmark testing
    // Encapsulates the parameters that define graph complexity
    private static class ComplexitySetting {
        public final String name;
        public final int branchingFactor;
        public final int goalDepth;
        // Constructor to initialize a ComplexitySetting with name, branching factor, and goal depth
        public ComplexitySetting(String name, int branchingFactor, int goalDepth) {
            this.name = name;
            this.branchingFactor = branchingFactor;
            this.goalDepth = goalDepth;
        }
    }
}