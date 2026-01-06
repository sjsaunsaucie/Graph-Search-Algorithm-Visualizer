package searches;

import java.util.*;


// The Metrics class is responsible for tracking performance and memory metrics for search algorithms
// It monitors runtime, memory usage, search effort, and the quality of the solution
//Updates all memory metrics simultaneously
// 1) ALGORITHMIC FOOTPRINT:
//  - Measures: The number of nodes stored in memory 
//  - Method: Tracks the peak simultaneous size of both data structures
//  - Units: Node count (integers)
//  - Formula: max(frontierSize + exploredSize) 
// 2) PROCESS MEMORY PEAK:
//  - Measures: The JVM heap memory consumption
//  - Method: Runtime.getRuntime() - tracks (totalMemory - freeMemory)
//  - Units: Bytes (converted to MB for reporting)
//  - Includes: All Java objects, data structures, and overhead
public class Metrics {
	// Runtime metrics
    private long startTime;
    private long endTime;
    private double runtimeMS;  // Total runtime is milliseconds
    
    // Memory metrics
    private int peakFrontierSize;  // maximum size of the frontier 
    private int peakExploredSet;  // Maximum size of the explored set
    private int algorithmicFootprint; // Peak of frontier + explored-- total nodes kept in memory
    private long processMemoryStart;
    private long processMemoryPeak; // Estimated bytes of RAM used during searches
    
    // Search effort metrics
    private int nodesGenerated;  // total nodes created during search
    private int nodesExpanded;  // total node whose successors were generated 
    private int solutionDepth; // The depth of solution in search tree
    private double pathCost;  // Total cost of solution path
    private List<Integer> branchingFactor; // The number of children for each expanded node
    
    // Solution status
    private boolean solutionFound;  // Whether a solution was found
    private boolean isOptimal; // Whether the solution is guaranteed optimal
    
    // Initializes a new metrics object with initial default values, in which the values are explained above
    public Metrics() {
        this.branchingFactor = new ArrayList<>();
        this.nodesGenerated = 0;
        this.nodesExpanded = 0;
        this.peakFrontierSize = 0;
        this.peakExploredSet = 0;
        this.algorithmicFootprint = 0;
        this.solutionFound = false;
        this.isOptimal = false;
        this.processMemoryPeak = 0;
    }
    
    // Timer methods-- starts the runtime timer--gets called before search begins
    public void startTimer() {
        startTime = System.nanoTime();
        // Capture starting memory
        Runtime runtime = Runtime.getRuntime();
        runtime.gc(); // Garbage collection for clearing any unreferenced objects
        processMemoryStart = runtime.totalMemory() - runtime.freeMemory();
    }
    
    // Stops the timer, the calculates total runtime and converts to ms
    public void stopTimer() {
        endTime = System.nanoTime();
        runtimeMS = (endTime - startTime) / 1_000_000.0; // convert to milliseconds, duhhhh
        // Final memory check
        updateProcessMemory();
    }
    
    // Memory tracking methods
    // Updates the max frontier size if current size is greater than the previous max
    public void updateFrontierSize(int currentSize) {
        peakFrontierSize = Math.max(peakFrontierSize, currentSize);
    }
    
    // Updates the max explored set size if current size is greater than the previous max
    public void updateExploredSize(int currentSize) {
        peakExploredSet = Math.max(peakExploredSet, currentSize);
    }
    
    // Updates all memory metrics simultaneously
    public void updateTotalMemory(int frontierSize, int exploredSet) {
    	// Updates the algorithmic footprint
        int currentTotal = frontierSize + exploredSet;
        // Stores the largest number of nodes ever held in memory
        // Compares the current number of nodes being held right now, with the previously recorded peak
        // Then, stores the larger value of the two
        algorithmicFootprint = Math.max(algorithmicFootprint, currentTotal);
        // Update individual peaks for reporting
        updateFrontierSize(frontierSize);
        updateExploredSize(exploredSet);
        
        // Update process memory during search
        updateProcessMemory();
    }
    
    // Tracks the actual JVM memory usage
    // Uses Runtime.getRuntime() which provides:
    // - totalMemory(): current heap size allocated by JVM
    // - freeMemory(): unused portion of heap
    // Memory used = totalMemory - freeMemory - baseline
    private void updateProcessMemory() {
        Runtime runtime = Runtime.getRuntime();
        long currentMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = currentMemory - processMemoryStart;
        processMemoryPeak = Math.max(processMemoryPeak, memoryUsed);
    }
    
    // Search effort tracking
    // Increments the count of nodes generated by one
    public void addNodesGenerated() {
        nodesGenerated++;
    }
 
    // Increments the number of nodes expanded by 1
    // Number of expanded nodes represents the search effort
    public void addNodesExpanded() {
        nodesExpanded++;
    }
    
    // Records the branching factor (number of successors/children) a node has
    public void recordBranchingFactor(int branches) {
        branchingFactor.add(branches);
    }
    
    // Solution information
    // Sets if a path to a goal was found
    public void setSolutionFound(boolean found) {
        this.solutionFound = found;
    }
    
    // Sets the depth of the solution in the search tree
    public void setSolutionDepth(int depth) {
        this.solutionDepth = depth;
    }
    
    // Sets the total cost of the solution path
    public void setPathCost(double cost) {
        this.pathCost = cost;
    }
    
    // Sets the optimality of the search performance-- if a solution is or is not optimal
    public void setOptimal(boolean optimal) {
        this.isOptimal = optimal;
    }
    
    // Sets the process memory peak in bytes--converted to MB for reporting
    public void setProcessMemoryPeak(long bytes) {
        this.processMemoryPeak = bytes;
    }
    
    // Computed metrics
    // Calculates the average (mean) branching factor across all the expanded nodes
    // Formula: AverageBranchFactor = (sum of all branching factors)/(number or expanded nodes)
    // Ex: 5 nodes expanded, N(1)= 3 neighbors, N(2)= 2 neighbors, N(3)=2, N(4)=1, N(5)=2
    // sum of all branching factors = 3+2+2+1+2 = 10
    // Sum of all branching factors/number of expanded nodes = 10/5 = 2
    public double averageBranchingFactor() {
        // No nodes expanded = no branching factor
    	if (branchingFactor.isEmpty()) 
        	return 0.0;  
        // Stream to calculate average
    	return branchingFactor.stream()  // Converts list to a stream
                .mapToInt(Integer::intValue)  // Converts integers to an int value
                .average()  // Calculates the mean
                .orElse(0.0);  // Default to zero if stream is empty
    }
    
    // Finds the maximum branching factor among all expanded nodes
    public int getMaxBranchingFactor() {
        if (branchingFactor.isEmpty()) 
        	return 0;
        return branchingFactor.stream()
                .mapToInt(Integer::intValue)
                .max()  // Finds the maximum value using stream
                .orElse(0);
    }
    
    // Getters 
    public double getAverageBranchingFactor() {
        return averageBranchingFactor();
    }
    
    public double getRuntimeMs() { 
    	return runtimeMS; 
    	}
    
    public int getPeakFrontierSize() { 
    	return peakFrontierSize; 
    	}
    
    public int getPeakExploredSize() {
    	return peakExploredSet; 
    	}
    
    public int getPeakTotalMemory() { 
    	return algorithmicFootprint; 
    	}
    
    public long getProcessMemoryPeakBytes() { 
    	return processMemoryPeak; 
    	}
    
    public int getNodesGenerated() { 
    	return nodesGenerated; 
    	}
    
    public int getNodesExpanded() {
    	return nodesExpanded;
    }
    
    public int getSolutionDepth() { 
    	return solutionDepth; 
    	}
    
    public double getPathCost() {
    	return pathCost; 
    	}
    
    public boolean isSolutionFound() {
    	return solutionFound; 
    	}
    
    public boolean isOptimal() { 
    	return isOptimal;
    	}
    
    // Formatted output for easy implementation to GUI
    public String getFormattedReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== SEARCH METRICS ===\n");
        sb.append(String.format("Runtime: %.2f ms (%.4f seconds)\n", runtimeMS, runtimeMS / 1000.0));
        sb.append(String.format("Solution Found: %s\n", solutionFound ? "Yes" : "No"));
        
        if (solutionFound) {
            sb.append(String.format("Solution Depth: %d\n", solutionDepth));
            sb.append(String.format("Path Cost: %.2f\n", pathCost));
            sb.append(String.format("Optimal: %s\n", isOptimal ? "Yes" : "No"));
        }
        
        sb.append("\n--- Memory Usage ---\n");
        sb.append(String.format("Peak Frontier Size: %d nodes\n", peakFrontierSize));
        sb.append(String.format("Peak Explored Size: %d nodes\n", peakExploredSet));
        sb.append(String.format("Peak Total (F+E): %d nodes\n", algorithmicFootprint));
        
        sb.append("\nPROCESS MEMORY:\n");
        if (processMemoryPeak > 0) {
            sb.append(String.format("  Peak Usage: %.2f MB\n", 
                processMemoryPeak / (1024.0 * 1024.0)));
            sb.append("  ^ Measures actual JVM heap consumption\n");
            sb.append("  ^ Method: Runtime.getRuntime() (totalMemory - freeMemory)\n");
        } else {
            sb.append("  Peak Usage: < 0.01 MB\n");
        }
        
        sb.append("\n--- Search Effort ---\n");
        sb.append(String.format("Nodes Generated: %d\n", nodesGenerated));
        sb.append(String.format("Nodes Expanded: %d\n", nodesExpanded));
        sb.append(String.format("Avg Branching Factor: %.2f\n", getAverageBranchingFactor()));
        sb.append(String.format("Max Branching Factor: %d\n", getMaxBranchingFactor()));
        sb.append("===================\n");
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return getFormattedReport();
    }
}
