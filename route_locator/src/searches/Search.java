package searches;

import java.util.List;

import data.Graph;


// The Search interface defines a common contract for all search algorithms 
// This means that each algorithm class guarantees that it will provide it own version of the search method, 
// which takes a graph, a start node, and a goal node and returns a a Result object containing the path and metrics
public interface Search {

	// - Param: Graph object that contains all nodes and edges
	// - Param: Start the name (String) of the starting node
	// - Param: Goal the name (String) of the goal node (target we are trying to reach)
	// - Return: A Result object containing:
	//		- the path of nodes
	// 		- the algorithm name
	// 		- and the searchers metrics
	Result search(Graph graph, String start, String goal);
}
