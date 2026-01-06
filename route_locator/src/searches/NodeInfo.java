package searches;

// Stores cost and parent information for a node during search
// Used for displaying hover information in the UI
public class NodeInfo {
	public double gCost;  // Actual cost from start to this node
    public double hCost;  // Heuristic estimate from this node to goal
    public double fCost;  // Total estimated cost (g + h)
    public String parent; // Name of parent node in search tree

    public NodeInfo(double gCost, double hCost, double fCost, String parent) {
        this.gCost = gCost;
        this.hCost = hCost;
        this.fCost = fCost;
        this.parent = parent;
    }

}
