package ui;

import data.*;
import searches.ASearch;
import searches.BFS;
import searches.Best_First;
import searches.DFS;
import searches.ID_DFS;
import java.util.List;
import searches.NodeInfo;
import searches.Result;
import searches.Search;
import javax.swing.*;
import benchmarking.Benchmark;
import java.awt.*;
import java.awt.event.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

// The ViewGraph Class represents the user interface and displays the graphs visualization
// Control buttons, Algorithm options, results, metrics, and benchmark windows
public class ViewGraph extends JFrame {

	// UI Component Fields
	private JPanel topPanel;
	private GraphPanel graphPanel;
	private JTextArea reportArea;
	private JComboBox<String> graphTypeComboBox;
	private ButtonGroup algorithmGroup;
	private JRadioButton dfsRadio, bfsRadio, idDfsRadio, gbfsRadio, aStarRadio;
	private JTextField startNodeTxtField;
	private JTextField goalNodeTxtField;
	private JButton loadGraphButton;
	private JButton runSearchButton;
	private JButton benchmarkButton;
	private JTextField numberNodesField;
	private JTextField branchingField;
	private JTextField seedField;

	// Animation Control Components
	private JButton playPauseButton;
	private JButton stepButton;
	private JButton restartButton;
	private JSlider speedSlider;
	private JLabel speedLabel;
	private JLabel stepLabel;

	// Core Application State
	private Graph graph;
	private SearchAnimator animator;
	private JList<String> openListDisplay;
	private JPanel nodeInfoPanel;
	private Map<String, NodeInfo> nodeInfoMap;

	// Constructor that builds the user interface
	// Initializes panels, along with the layout
	// Creates the main application window
	public ViewGraph() {
		setTitle("Graph Search Visualizer - Route Finder");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));
		setSize(1600, 1000);
		nodeInfoMap = new HashMap<>(); 
		
		// Top Panel
		createTopPanel();

		// Center Panel: Graph visualization
		// Creates the canvas for drawing the graph and an animator that will redraw
		// frames as the search runs
		graphPanel = new GraphPanel();
		animator = new SearchAnimator(graphPanel); // links animation controller to panel
		graphPanel.setPreferredSize(new Dimension(900, 700));

		JScrollPane graphScrollPane = new JScrollPane(graphPanel);
		graphScrollPane.setBorder(BorderFactory.createTitledBorder("Graph Visualizer"));

		// Left Panel: Algorithm selection and Animation controls
		JPanel leftPanel = createLeftPanel();

		// Right Panel: Results and metrics
		JPanel rightPanel = createRightPanel();

		// Bottom Panel: Open list display
		JPanel bottomPanel = createBottomPanel();

		// Assemble the main layout
		JPanel centerPanel = new JPanel(new BorderLayout());
		centerPanel.add(graphScrollPane, BorderLayout.CENTER);
		add(topPanel, BorderLayout.NORTH);
		add(leftPanel, BorderLayout.WEST);
		add(centerPanel, BorderLayout.CENTER);
		add(rightPanel, BorderLayout.EAST);

		setupActionListeners();
		loadGraph();
		setLocationRelativeTo(null);
		setVisible(true);
		pack();
	}

	// Top tool bar that allows user to choose graph type, provide start and goal
	// nodes, and tune parameters for a random graph
	private void createTopPanel() {
		topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
		graphTypeComboBox = new JComboBox<>(new String[] { "Preset Set1", "Preset Set2", "Random" }); // Types of graphs
																										// for user
																										// selections
		// Text fields for start and goal nodes
		startNodeTxtField = new JTextField(10);
		goalNodeTxtField = new JTextField(10);
		loadGraphButton = new JButton("Load Graph"); // Button to load the graph

		// Add components to the panel
		topPanel.add(new JLabel("Graph Type:"));
		topPanel.add(graphTypeComboBox);
		topPanel.add(new JLabel("Start Node:"));
		topPanel.add(startNodeTxtField);
		topPanel.add(new JLabel("Goal Node:"));
		topPanel.add(goalNodeTxtField);
		topPanel.add(loadGraphButton);

		// Text fields for random graph parameters (enabled only when random graph is selected)
		numberNodesField = new JTextField("20", 5); // User can change number of nodes
		branchingField = new JTextField("4", 5); // Or neighbors
		seedField = new JTextField(String.valueOf(System.currentTimeMillis()), 10); 
		topPanel.add(new JLabel("Node Count:"));
		topPanel.add(numberNodesField);
		topPanel.add(new JLabel("Branching:"));
		topPanel.add(branchingField);
		topPanel.add(new JLabel("Seed:"));
		topPanel.add(seedField);
	}

	// Left side bar with three stacked containers/groups:
	// - Algorithm Searches radio buttons
	// - Execution controls (Running the search and Running the Benchmark Results)
	// - Animation controls (play, pause, step, speed)
	// - Hover information panel for node information
	private JPanel createLeftPanel() {
		JPanel leftPanel = new JPanel();
		leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
		leftPanel.setBorder(BorderFactory.createEmptyBorder(13, 13, 13, 13));

		// Algorithm Selection Panel
		JPanel algorithmPanel = new JPanel();
		algorithmPanel.setLayout(new BoxLayout(algorithmPanel, BoxLayout.Y_AXIS));
		algorithmPanel.setBorder(BorderFactory.createTitledBorder("Search Algorithms"));

		// Radio buttons ensure only one algorithm is selected at a time
		algorithmGroup = new ButtonGroup();
		dfsRadio = new JRadioButton("DFS", true);
		bfsRadio = new JRadioButton("BFS");
		idDfsRadio = new JRadioButton("ID-DFS");
		gbfsRadio = new JRadioButton("Best-First");
		aStarRadio = new JRadioButton("A-Star");
		algorithmGroup.add(dfsRadio);
		algorithmGroup.add(bfsRadio);
		algorithmGroup.add(idDfsRadio);
		algorithmGroup.add(gbfsRadio);
		algorithmGroup.add(aStarRadio);
		algorithmPanel.add(dfsRadio);
		algorithmPanel.add(bfsRadio);
		algorithmPanel.add(idDfsRadio);
		algorithmPanel.add(gbfsRadio);
		algorithmPanel.add(aStarRadio);

		// Execute Panel-- Controls running the search and benchmark results
		JPanel controlPanel = new JPanel();
		controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
		controlPanel.setBorder(BorderFactory.createTitledBorder("Execute Algorithms and Performance"));
		runSearchButton = new JButton("Run Search");
		benchmarkButton = new JButton("Run Benchmark");
		runSearchButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		benchmarkButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		controlPanel.add(runSearchButton);
		controlPanel.add(Box.createVerticalStrut(10)); // Creates space between buttons
		controlPanel.add(benchmarkButton);

		// Animation Controls
		JPanel animControls = createAnimationControls();

		// Node Info Panel - displays cost values on hover
		nodeInfoPanel = new JPanel();
		nodeInfoPanel.setLayout(new BoxLayout(nodeInfoPanel, BoxLayout.Y_AXIS));
		nodeInfoPanel.setBorder(BorderFactory.createTitledBorder("Node Info (Hover)"));
		nodeInfoPanel.setPreferredSize(new Dimension(250, 150));
		JLabel hoverLabel = new JLabel("Hover over nodes for details");
		hoverLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		nodeInfoPanel.add(hoverLabel);

		// Include left panel sections, with appropriate spacing
		leftPanel.add(algorithmPanel);
		leftPanel.add(Box.createVerticalStrut(10));
		leftPanel.add(controlPanel);
		leftPanel.add(Box.createVerticalStrut(10));
		leftPanel.add(animControls);
		leftPanel.add(Box.createVerticalStrut(10));
		leftPanel.add(nodeInfoPanel);
		leftPanel.add(Box.createVerticalGlue());

		return leftPanel;
	}

	// Creates the Play/Step/Restart controls and speed slider
	// Buttons are initially disabled, but they become enabled once frames are
	// loaded
	private JPanel createAnimationControls() {
		JPanel animationControls = new JPanel();
		animationControls.setLayout(new BoxLayout(animationControls, BoxLayout.Y_AXIS));
		animationControls.setBorder(BorderFactory.createTitledBorder("Animation Controls"));

		// Playback buttons (initially disabled)
		playPauseButton = new JButton("Play");
		playPauseButton.setEnabled(false);
		stepButton = new JButton("Step Forward");
		stepButton.setEnabled(false);
		restartButton = new JButton("Restart");
		restartButton.setEnabled(false);

		// Center-align within the BoxLayout
		playPauseButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		stepButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		restartButton.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Step counter and speed indicator
		stepLabel = new JLabel("Step: 0 / 0", JLabel.CENTER);
		stepLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		speedLabel = new JLabel("Speed: Medium", JLabel.CENTER);
		speedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		speedSlider = new JSlider(1, 10, 5);
		speedSlider.setMajorTickSpacing(3);
		speedSlider.setPaintTicks(true);

		// Add components to the panel
		animationControls.add(stepLabel);
		animationControls.add(Box.createVerticalStrut(5));
		animationControls.add(playPauseButton);
		animationControls.add(Box.createVerticalStrut(5));
		animationControls.add(stepButton);
		animationControls.add(Box.createVerticalStrut(5));
		animationControls.add(restartButton);
		animationControls.add(Box.createVerticalStrut(10));
		animationControls.add(speedLabel);
		animationControls.add(speedSlider);

		return animationControls;
	}

	// Creates right-side panel for reporting: search reports, metrics, and logs
	private JPanel createRightPanel() {
		JPanel rightPanel = new JPanel(new BorderLayout());
		rightPanel.setPreferredSize(new Dimension(450, 700));

		reportArea = new JTextArea(40, 40);
		reportArea.setEditable(false);
		reportArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
		JScrollPane summaryScrollPane = new JScrollPane(reportArea);
		summaryScrollPane.setBorder(BorderFactory.createTitledBorder("Results & Metrics"));

		rightPanel.add(summaryScrollPane, BorderLayout.CENTER);
		return rightPanel;
	}

	// Creates Bottom Panel showing the frontier/open list during search
	private JPanel createBottomPanel() {
		JPanel bottomPanel = new JPanel(new BorderLayout());
		openListDisplay = new JList<>();
		openListDisplay.setFont(new Font("Monospaced", Font.PLAIN, 11));
		openListDisplay.setVisibleRowCount(4);
		JScrollPane openListScrollPane = new JScrollPane(openListDisplay);
		openListScrollPane.setBorder(BorderFactory.createTitledBorder("Open List / Frontier (Ordered)"));
		openListScrollPane.setPreferredSize(new Dimension(800, 120));
		bottomPanel.add(openListScrollPane, BorderLayout.CENTER);
		return bottomPanel;
	}

	// Sets up all event listeners for interactive UI components
	private void setupActionListeners() {
		loadGraphButton.addActionListener(e -> loadGraph()); // Loads graph button
		runSearchButton.addActionListener(e -> runSearch()); // runs the search
		benchmarkButton.addActionListener(e -> runBenchmark()); // runs the results and metrics

		// Animation playback controls
		playPauseButton.addActionListener(e -> {
			if (animator.isPlaying()) {
				animator.pause();
				playPauseButton.setText("Play");
			} else {
				animator.play();
				playPauseButton.setText("Pause");
			}
		});

		stepButton.addActionListener(e -> {
			animator.step();
			updateStepLabel();
		});

		restartButton.addActionListener(e -> {
			animator.restart();
			playPauseButton.setText("Play");
			updateStepLabel();
		});

		speedSlider.addChangeListener(e -> {
			int speed = speedSlider.getValue();
			animator.setSpeed(speed);
			String label = speed <= 3 ? "Slow" : speed <= 7 ? "Medium" : "Fast";
			speedLabel.setText("Speed: " + label);
		});

		// Enable/disable random graph parameter fields depending on graph type
		graphTypeComboBox.addActionListener(e -> {
			String selected = (String) graphTypeComboBox.getSelectedItem();
			boolean isRandom = "Random".equals(selected);

			numberNodesField.setEnabled(isRandom);
			branchingField.setEnabled(isRandom);
			seedField.setEnabled(isRandom);
		});

		// Display node cost information when hovering over nodes
		graphPanel.addMouseMotionListener(new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				updateNodeInfoOnHover(e.getPoint());
			}
		});
	}

	// Update the step to show current animation of the search step number out of the total steps
	private void updateStepLabel() {
		stepLabel.setText(String.format("Step: %d / %d", animator.getCurrentFrame() + 1, animator.getTotalFrames()));
	}

	// Updates the node info panel when mouse hovers over a node
	// Displays g(n), h(n), f(n) costs and parent node
	private void updateNodeInfoOnHover(Point mousePos) {
		if (graph == null || graphPanel.nodePositions == null)
			return;

		// Find node within 20px of mouse position
		String hoveredNode = null;
		for (Map.Entry<String, Point> entry : graphPanel.nodePositions.entrySet()) {
			Point p = entry.getValue();
			if (p.distance(mousePos) < 20) {
				hoveredNode = entry.getKey();
				break;
			}
		}

		// Update info panel with node details or default message
		nodeInfoPanel.removeAll();
		if (hoveredNode != null && nodeInfoMap.containsKey(hoveredNode)) {
			NodeInfo info = nodeInfoMap.get(hoveredNode);
			nodeInfoPanel.add(new JLabel("Node: " + hoveredNode));
			nodeInfoPanel.add(new JLabel(String.format("g(n): %.2f", info.gCost)));
			nodeInfoPanel.add(new JLabel(String.format("h(n): %.2f", info.hCost)));
			nodeInfoPanel.add(new JLabel(String.format("f(n): %.2f", info.fCost)));
			nodeInfoPanel.add(new JLabel("Parent: " + (info.parent != null ? info.parent : "None")));
		} else {
			nodeInfoPanel.add(new JLabel("Hover over nodes"));
		}
		nodeInfoPanel.revalidate();
		nodeInfoPanel.repaint();
	}

	// Graph Panel for the graph visualization
	// Handles node positioning, edge drawing, and search state 
	private class GraphPanel extends JPanel {
		public Map<String, Point> nodePositions;  // Maps node names to screen coordinates
		private Set<String> exploredNodes;
		private Set<String> frontierNodes;
		private String currentNode;
		private List<String> pathNodes;
		private String startNode;
		private String goalNode;

		public GraphPanel() {
			setBackground(Color.WHITE);
			setDoubleBuffered(true);
			nodePositions = new HashMap<>();
			exploredNodes = new HashSet<>();
			frontierNodes = new HashSet<>();
			pathNodes = new ArrayList<>();
		}

		// Updates visualization state during animation.
		public void setGraphState(Set<String> explored, Set<String> frontier, String current,
				List<String> path) {
			this.exploredNodes = new HashSet<>(explored);
			this.frontierNodes = new HashSet<>(frontier);
			this.currentNode = current;
			if (path != null) {
				this.pathNodes = new ArrayList<>(path);
			}
			repaint();
		}
		// Clear after 
		public void reset() {
			exploredNodes.clear();
			frontierNodes.clear();
			currentNode = null;
			pathNodes.clear();
			repaint();
		}

		// Core for how graph is drawn in the window
		@Override
		protected void paintComponent(Graphics graphic) {
			super.paintComponent(graphic);

			// If there is no graph loaded or it has no nodes, show message
			if (graph == null || graph.getAllNodes().isEmpty()) {
				graphic.setFont(new Font("Arial", Font.BOLD, 16));
				graphic.setColor(Color.GRAY);  // text color
				graphic.drawString("No graph loaded. Please load a graph.", 50, getHeight() / 2);
				return;
			}

			// If node positions have not yet been computed, calculate them before drawing
			if (nodePositions.isEmpty()) {
				calculateNodePositions();
			}

			Graphics2D graphics2d = (Graphics2D) graphic;
			// Enable smooth edges for lines, circles, and text
			graphics2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			// Draw the visual components of the graph in logical order
			drawEdges(graphics2d);   // 1. Draw all graph connections first 
			drawPath(graphics2d);    // 2. Highlight the path found by the search algorithm 
			drawNodes(graphics2d);   // 3. Draw nodes on top so they are visible over edges
		}

		private void calculateNodePositions() {
			// Get the current panel width and height to scale coordinates to fit the screen
			int width = getWidth();
			int height = getHeight();
			int margin = 400; // Separates the nodes

			// Track min and max latitude/longitude values 
			double minLat = Double.MAX_VALUE, maxLat = Double.MIN_VALUE;
			double minLon = Double.MAX_VALUE, maxLon = Double.MIN_VALUE;

			// Iterate through all nodes to determine the bounding 
			for (Nodes node : graph.getAllNodes()) {
				minLat = Math.min(minLat, node.getLatitude());
				maxLat = Math.max(maxLat, node.getLatitude());
				minLon = Math.min(minLon, node.getLongitude());
				maxLon = Math.max(maxLon, node.getLongitude());
			}
			// Compute total lat/lon range
			double latRange = maxLat - minLat;
			double lonRange = maxLon - minLon;
			// Prevents division by zero
			if (latRange == 0)
				latRange = 1;
			if (lonRange == 0)
				lonRange = 1;

			double scaleFactor = 7.0;  // Scaling factor to fine-tune spread of nodes 

			// Normalize each node’s latitude/longitude to fit the panel coordinate space
			for (Nodes node : graph.getAllNodes()) {
				double normalizedX = ((node.getLongitude() - minLon) / lonRange);
				double normalizedY = ((maxLat - node.getLatitude()) / latRange) * 1.4;

				normalizedX = Math.pow(normalizedX, 0.7) * scaleFactor;
				normalizedY = Math.pow(normalizedY, 0.7) * scaleFactor;

				normalizedX = Math.min(1.0, normalizedX / scaleFactor);
				normalizedY = Math.min(1.0, normalizedY / scaleFactor);

				// Converts the normalized coordinates into positions on panel
				int x = (int) (margin + normalizedX * (width - 2 * margin));
				int y = (int) (margin + normalizedY * (height - 2 * margin));

				// Stores the new positions 
				nodePositions.put(node.getCityName(), new Point(x, y));
			}

			separateOverlappingNodes();
		}

		// Adjusts node positions to prevent visual overlap on the graph 
		private void separateOverlappingNodes() {
			int minDistance = 65;  // Minimum allowed distance between two nodes
			int maxIterations = 50;  // Number of times to repeat the spacing adjustment loop

			// Create a list of all node names 
			List<String> nodeNames = new ArrayList<>(nodePositions.keySet());

			// Repeat several times to slowly space out overlapping nodes
			for (int iter = 0; iter < maxIterations; iter++) {
				boolean changed = false;  // Tracks whether any node was moved this iteration

				// Compare every unique pair of nodes
				for (int i = 0; i < nodeNames.size(); i++) {
					for (int j = i + 1; j < nodeNames.size(); j++) {
						// Retrieve each node’s current position
						Point point1 = nodePositions.get(nodeNames.get(i));
						Point point2 = nodePositions.get(nodeNames.get(j));

						// Calculate distance components between the two points
						double dx = point1.x - point2.x;
						double dy = point1.y - point2.y;
						double distance = Math.sqrt(dx * dx + dy * dy);

						// If nodes are too close 
						if (distance < minDistance && distance > 0) {
							changed = true;  // A position adjustment will be made

							// Calculate how far apart to push them (half each)
							double pushDistance = (minDistance - distance) / 2;
							double angle = Math.atan2(dy, dx);  // Direction between nodes

							// Determine how much to move each node in X and Y directions
							int pushX = (int) (pushDistance * Math.cos(angle));
							int pushY = (int) (pushDistance * Math.sin(angle));

							// Push nodes apart equally in opposite directions
							point1.x += pushX;
							point1.y += pushY;
							point2.x -= pushX;
							point2.y -= pushY;

							// Keep nodes within panel bounds using defined margin
							int margin = 80;
							point1.x = Math.max(margin, Math.min(getWidth() - margin, point1.x));
							point1.y = Math.max(margin, Math.min(getHeight() - margin, point1.y));
							point2.x = Math.max(margin, Math.min(getWidth() - margin, point2.x));
							point2.y = Math.max(margin, Math.min(getHeight() - margin, point2.y));
						}
					}
				}
				// Stop early if no nodes were moved
				if (!changed)
					break;
			}
		}

		// Draws all graph edges (connections) between nodes on the panel
		private void drawEdges(Graphics2D graphics2d) {
			graphics2d.setColor(new Color(220, 220, 220));
			graphics2d.setStroke(new BasicStroke(1.5f));
			Set<String> drawn = new HashSet<>();  // Keeps track of which edges have already been drawn

			// Loop through every node in the graph
			for (Nodes node : graph.getAllNodes()) {
				Point point1 = nodePositions.get(node.getCityName());  // Get the position of the current node
				if (point1 == null)
					continue;  // Skip it

				// Loop through each neighbor connected to this node
				for (Edge edge : node.getNeighbors()) {
					String key = node.getCityName() + "-" + edge.getEnd().getCityName();  // Create a unique string for this edge
					String rev = edge.getEnd().getCityName() + "-" + node.getCityName();   // Create a reverse for undirected edge detection

					if (drawn.contains(key) || drawn.contains(rev))
						continue;
					// Get the pixel position of the neighboring node
					Point point2 = nodePositions.get(edge.getEnd().getCityName());
					if (point2 != null) {
						// If both nodes have valid screen positions, draw a line between them
						graphics2d.drawLine(point1.x, point1.y, point2.x, point2.y);
						drawn.add(key);
					}
				}
			}
		}

		// Draws the solution path in orange
		private void drawPath(Graphics2D graphics2d) {
			if (pathNodes.size() < 2)
				return;

			// Set the line color to orange to highlight the solution path
			graphics2d.setColor(new Color(255, 165, 0));
			graphics2d.setStroke(new BasicStroke(4f));

			// Loop through consecutive pairs of nodes along the path
			for (int i = 0; i < pathNodes.size() - 1; i++) {
				// Get the positions for the current and next node in the path
				Point point1 = nodePositions.get(pathNodes.get(i));
				Point point2 = nodePositions.get(pathNodes.get(i + 1));
				
				// If both positions exist, draw a line segment between them
				if (point1 != null && point2 != null) {
					graphics2d.drawLine(point1.x, point1.y, point2.x, point2.y);
				}
			}
		}

		// Draws each graph node (city) as a colored circle with labels and outlines
		private void drawNodes(Graphics2D graphics2d) {
			int nodeRadius = 13; // Circle radius for node size
			startNode = startNodeTxtField.getText().trim().toLowerCase();
			goalNode = goalNodeTxtField.getText().trim().toLowerCase();

			// Loop through all nodes in the graph to draw them
			for (Nodes node : graph.getAllNodes()) {
				// Get this nodes pixel from the nodePositions map
				Point point = nodePositions.get(node.getCityName());
				if (point == null)
					continue;

				String nodeName = node.getCityName().toLowerCase();
				Color nodeColor;  // Will store the fill color based on node state

				// Determine node color based on its search status or role
				if (nodeName.equals(currentNode)) {
					// Current node being expanded — yellow
					nodeColor = new Color(255, 215, 0);
				} else if (nodeName.equals(startNode)) {
					// Start node — green
					nodeColor = new Color(46, 204, 113);
				} else if (nodeName.equals(goalNode)) {
					// Goal node — red
					nodeColor = new Color(231, 76, 60);
				} else if (pathNodes.contains(nodeName)) {
					// Node lies on the final path — orange
					nodeColor = new Color(255, 165, 0);
				} else if (exploredNodes.contains(nodeName)) {
					// Node has been visited/explored — gray
					nodeColor = new Color(149, 165, 166);
				} else if (frontierNodes.contains(nodeName)) {
					// Node is in the frontier/open list — purple
					nodeColor = new Color(155, 89, 182);
				} else {
					// Default unvisited node — blue, all nodes start off blue
					nodeColor = new Color(52, 152, 219);
				}

				// Draw the circle node
				graphics2d.setColor(nodeColor);
				// Draw filled circle centered at (x, y)
				graphics2d.fillOval(point.x - nodeRadius, point.y - nodeRadius, 2 * nodeRadius, 2 * nodeRadius);

				// Draw the node outline
				graphics2d.setColor(Color.BLACK);
				graphics2d.setStroke(new BasicStroke(2));
				graphics2d.drawOval(point.x - nodeRadius, point.y - nodeRadius, 2 * nodeRadius, 2 * nodeRadius);

				// Draw the city label
				graphics2d.setFont(new Font("Arial", Font.BOLD, 9));
				FontMetrics fontMetrics = graphics2d.getFontMetrics();
				String label = node.getCityName();
				// Truncate long city names
				if (label.length() > 15)
					label = label.substring(0, 12) + "...";
				int labelWidth = fontMetrics.stringWidth(label);
				graphics2d.drawString(label, point.x - labelWidth / 2, point.y - nodeRadius - 5);
			}
		}

		public void updatePositions() {
			nodePositions.clear();  // Remove all previously stored positions for nodes
			calculateNodePositions();   // Recompute positions
			repaint();  // Panel to redraw itself with the new positions
		}
	}

	// This class handles the animation logic-- it plays back the search algorithms progress step by step
	private class SearchAnimator {
		private GraphPanel panel;
		private javax.swing.Timer timer;
		private List<AnimationFrame> frames;
		private int currentFrame;
		private boolean playing;
		private int delay;

		// Initializes all state variables
		public SearchAnimator(GraphPanel panel) {
			this.panel = panel;
			this.frames = new ArrayList<>();
			this.currentFrame = 0;
			this.playing = false;
			this.delay = 500;

			timer = new javax.swing.Timer(delay, e -> {
				if (currentFrame < frames.size()) {
					applyFrame(frames.get(currentFrame));  // Draw the current frame
					currentFrame++;  // Move to next frame
					updateStepLabel();  // Update UI
				} else {
					pause();  // Stop when we reach the end
					playPauseButton.setText("Play");  // Reset the button label
				}
			});
		}

		// Loads a new animation
		public void loadFrames(List<AnimationFrame> newFrames) {
			this.frames = new ArrayList<>(newFrames);  // Copy frames
			this.currentFrame = 0;  // Start from first frame
			playPauseButton.setEnabled(true);  // Enable control buttons
			stepButton.setEnabled(true);
			restartButton.setEnabled(true);
			updateStepLabel();  // Update UI counter
		}

		// Playback Controls
		public void play() {
			if (currentFrame >= frames.size())
				restart();  // Restart if finished
			playing = true;
			timer.start();  // Start automatic play back
		}

		public void pause() {
			playing = false;
			timer.stop();  // Stop animation without resetting
		}

		public void step() {
			if (currentFrame < frames.size()) {
				applyFrame(frames.get(currentFrame));  // Show next frame
				currentFrame++;
			}
		}

		public void restart() {
			currentFrame = 0;  // Reset to start
			panel.reset();  // Clear panel state
			if (!frames.isEmpty()) {
				applyFrame(frames.get(0));  // Draw initial frame
			}
			updateStepLabel();
		}

		public void setSpeed(int speed) {
			delay = 1100 - (speed * 100);  // Higher the slider → faster, will be less delay
			timer.setDelay(delay);
		}

		// Getters
		public boolean isPlaying() {
			return playing;
		}

		public int getCurrentFrame() {
			return currentFrame;
		}

		public int getTotalFrames() {
			return frames.size();
		}

		// Updates the graph to match a single step of the search algorithms progress
		private void applyFrame(AnimationFrame frame) {
			panel.setGraphState(frame.explored, frame.frontier, frame.current, frame.path);  // Update the graph panel with this frames data

			if (frame.nodeInfoMap != null) {
				nodeInfoMap.putAll(frame.nodeInfoMap);
			}

			updateMetricsDisplay(frame);
		}

		// Updates the side bar text that reports the current algorithm progress
		private void updateMetricsDisplay(AnimationFrame frame) {
			StringBuilder sb = new StringBuilder();
			sb.append("=== SEARCH PROGRESS ===\n\n");
			sb.append(String.format("Step: %d / %d\n", currentFrame + 1, frames.size()));
			sb.append(String.format("Current Node: %s\n", frame.current != null ? frame.current : "N/A"));
			sb.append(String.format("Frontier Size: %d\n", frame.frontier.size()));
			sb.append(String.format("Explored Size: %d\n", frame.explored.size()));
			if (frame.message != null) {
				sb.append("\n").append(frame.message).append("\n");
			}
			reportArea.setText(sb.toString());
		}
	}

	// Represents a snapshot of the search algorithms state at a single moment in time
	// These frames are created by the algorithm and played back by the SearchAnimator
	private static class AnimationFrame {
		Set<String> explored;
		Set<String> frontier;
		String current;
		List<String> path;
		String message;
		Map<String, NodeInfo> nodeInfoMap;

		// Constructs a copy of an AnimationFrame from given collections
		public AnimationFrame(Set<String> explored, Set<String> frontier, List<String> openList, String current,
				List<String> path, String message, Map<String, NodeInfo> nodeInfoMap) {
			this.explored = new HashSet<>(explored);
			this.frontier = new HashSet<>(frontier);
			this.current = current;
			this.path = path != null ? new ArrayList<>(path) : null;
			this.message = message;
			this.nodeInfoMap = nodeInfoMap != null ? new HashMap<>(nodeInfoMap) : new HashMap<>();
		}
	}

	// Loads a graph based on the users selected type (Preset Set1, Preset Set2, or Random)
	// It also updates the GraphPanel
	private void loadGraph() {
		// Retrieve which type of graph the user selected from the drop down menu
		String type = (String) graphTypeComboBox.getSelectedItem();
		try {
			// Option 1: Load Preset Graph Set 1
			if ("Preset Set1".equals(type)) {
				graph = GraphLoader.loadFromSet1("coordinates.csv", "adjacency.txt");
			} else if ("Preset Set2".equals(type)) {
				graph = GraphLoader.loadFromSet2("kcNodes.csv", "kcEdges.csv");
			// Option 3: Generate Random Graph with user-defined parameters
			} else if ("Random".equals(type)) {
				int n = Integer.parseInt(numberNodesField.getText());
				int b = Integer.parseInt(branchingField.getText());
				long seed = Long.parseLong(seedField.getText());
				
				// Initialize a random graph generator
				RandomGraphGenerator ranGen = new RandomGraphGenerator(seed);
				ranGen.setNumNodes(n);
				ranGen.setBranchingFactor(b);
				ranGen.setCostRange(1, 10);  // random edge weights between 1 and 10
				graph = ranGen.generateGeneralGraph();   // Generate the random graph
			}
			graphPanel.updatePositions();
			reportArea.setText(
					"Graph loaded successfully!\n" + "Nodes: " + graph.getNodeCount() + "\n" + "Ready to run search.");
		} catch (Exception e) {
			reportArea.setText("Error loading graph: " + e.getMessage());
			e.printStackTrace();
		}
	}

	// Returns the Search algorithm currently selected by the user
	private Search getSelectedAlgorithm() {
		if (dfsRadio.isSelected())
			return new DFS();
		if (bfsRadio.isSelected())
			return new BFS();
		if (idDfsRadio.isSelected())
			return new ID_DFS();
		if (gbfsRadio.isSelected())
			return new Best_First();
		if (aStarRadio.isSelected())
			return new ASearch();
		return null;
	}

	// Executes the selected search algorithm on the currently loaded graph
	private void runSearch() {
		// Ensures a graph is loaded before attempting search
		if (graph == null) {
			reportArea.setText("Please load a graph first.");
			return;
		}

		String startInput = startNodeTxtField.getText();
		String goalInput = goalNodeTxtField.getText();

		// Normalize names to match the graph nodes
		String start = GraphLoader.resolveInput(graph, startInput);
		String goal = GraphLoader.resolveInput(graph, goalInput);

		if (start == null || goal == null) {
			reportArea.setText(
					"Start or goal node not found. Try including state (e.g., 'shawnee, ks') or a more complete name.");
			return;
		}

		// Retrieve the selected search algorithm object
		Search algo = getSelectedAlgorithm();
		// Execute search only if an algorithm was selected
		if (algo != null) {
			Result result = algo.search(graph, start, goal);
			if (result != null) {
				displayResults(result);
				nodeInfoMap.clear();
				nodeInfoMap.putAll(result.getNodeInfoMap());

				// If a valid path exists, animate the traversal
				if (result.getPath() != null) {
					List<String> pathNames = new ArrayList<>();
					for (Nodes n : result.getPath()) {
						pathNames.add(n.getCityName());
					}
					// Build the animation frames for visual step-by-step play back
					List<AnimationFrame> frames = createAnimationFrames(result);
					animator.loadFrames(frames);  // Feed frames into the animator
					
					// Update visual graph panel to highlight the final path
					graphPanel.setGraphState(new HashSet<>(), new HashSet<>(), null, pathNames);
				}
			}
		}
	}

	// Builds a list of AnimationFrame objects from the search result
	private List<AnimationFrame> createAnimationFrames(Result result) {
		List<AnimationFrame> frames = new ArrayList<>();
		Set<String> explored = new HashSet<>();
		Set<String> frontier = new HashSet<>();
		if (result.getPath() != null) {
			// Use the actual nodeInfoMap from the search result
			Map<String, NodeInfo> searchNodeInfoMap = result.getNodeInfoMap();

			// Loop through nodes in the final path to create step by step frames
			for (int i = 0; i < result.getPath().size(); i++) {
				String nodeName = result.getPath().get(i).getCityName();
				explored.add(nodeName);

				// Construct partial path up to current node
				List<String> pathThusFar = new ArrayList<>();
				for (int j = 0; j <= i; j++) {
					pathThusFar.add(result.getPath().get(j).getCityName());
				}

				// Frontier (open list) shows the node currently being processed
				List<String> openList = new ArrayList<>();
				openList.add(nodeName);

				// Create animation frame snapshot for this step
				AnimationFrame frame = new AnimationFrame(explored, frontier, openList, nodeName, pathThusFar,
						"Visiting: " + nodeName, searchNodeInfoMap);
				frames.add(frame);  // Add frame to sequence
			}
		}

		return frames;  // Return the full animation 
	}

	// Updates the report area with final algorithm results and path details
	private void displayResults(Result result) {
		StringBuilder sb = new StringBuilder();
		sb.append(result.getAlgReport());  // Include algorithm summary and metrics report
		sb.append("\n=== PATH ===\n");
		sb.append(result.getPathString());
		reportArea.setText(sb.toString());  // Display all text results in the report area
		graphPanel.repaint();
	}

	// Opens a separate window to run algorithm performance benchmarks
	// Allows the user to compare algorithms or analyze complexity trends
	// The single batch result is ran on the right side/panel of the UI
	private void runBenchmark() {
		if (graph == null) {
			reportArea.setText("Please load a graph first");
			return;
		}

		// Ensure same start and goal nodes for consistency
		String startInput = startNodeTxtField.getText();
		String goalInput = goalNodeTxtField.getText();
		String start = GraphLoader.resolveInput(graph, startInput);
		String goal = GraphLoader.resolveInput(graph, goalInput);

		// Create a new window for benchmark results
		JFrame benchmarkFrame = new JFrame("Benchmark Results");
		benchmarkFrame.setSize(1200, 800);
		benchmarkFrame.setLayout(new BorderLayout());

		// Text area for output logs
		JTextArea benchmarkArea = new JTextArea(40, 80);
		benchmarkArea.setEditable(false);
		benchmarkArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
		JScrollPane scrollPane = new JScrollPane(benchmarkArea);

		benchmarkFrame.add(scrollPane, BorderLayout.CENTER);

		// Add control panel for benchmark options
		JPanel benchmarkControlPanel = new JPanel();
		JButton runBatchButton = new JButton("Run Batch Evaluation");
		JButton runComplexityButton = new JButton("Run Complexity Analysis");
		JButton closeButton = new JButton("Close");

		 // Add buttons to control panel
		benchmarkControlPanel.add(runBatchButton);
		benchmarkControlPanel.add(runComplexityButton);
		benchmarkControlPanel.add(closeButton);
		benchmarkFrame.add(benchmarkControlPanel, BorderLayout.SOUTH);

		// Close the window
		closeButton.addActionListener(e -> benchmarkFrame.dispose());

		// Batch Evaluation button logic
		runBatchButton.addActionListener(e -> {
			ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			PrintStream printStream = new PrintStream(bytes);
			PrintStream oldPrint = System.out;
			System.setOut(printStream);

			try {
				Benchmark benchmark = new Benchmark();

				// Create 5 test scenarios with the current graphs
				List<Benchmark.BundleGraph> graphs = new ArrayList<>();
				for (int i = 0; i < 5; i++) {
					graphs.add(new Benchmark.BundleGraph(graph, start, goal));
				}

				// Run all 5 algorithms by index
				List<Integer> indexes = Arrays.asList(0, 1, 2, 3, 4); 
				benchmark.batchEvaluation(graphs, indexes);

				// Flush captured console output into the text area
				System.out.flush();
				benchmarkArea.setText(bytes.toString());
			} catch (Exception ex) {
				benchmarkArea.setText("Error running benchmark: " + ex.getMessage());
				ex.printStackTrace();
			} finally {
				System.setOut(oldPrint);  // Restore the normal console output
			}
		});

		// Complexity Analysis button logic
		runComplexityButton.addActionListener(e -> {
			ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			PrintStream printStream = new PrintStream(bytes);
			PrintStream oldPrint = System.out;
			System.setOut(printStream);

			try {
				Benchmark benchmark = new Benchmark();
				List<Integer> indexes = Arrays.asList(0, 1, 2, 3, 4); // Run all algorithms
				benchmark.runBatchWithComplexities(indexes);

				System.out.flush();
				benchmarkArea.setText(bytes.toString());
			} catch (Exception ex) {
				benchmarkArea.setText("Error running complexity analysis: " + ex.getMessage());
				ex.printStackTrace();
			} finally {
				System.setOut(oldPrint);
			}
		});

		// Finalize and Display Window
		benchmarkFrame.setLocationRelativeTo(this);
		benchmarkFrame.setVisible(true);

		// Display introductory text
		benchmarkArea.setText("Benchmark Window Ready\n\n"
				+ "Click 'Run Batch Evaluation' to compare all algorithms on the current graph.\n"
				+ "Click 'Run Complexity Analysis' to test algorithms with varying complexities on random graphs.\n\n" + "Graph: "
				+ graph.getNodeCount() + " nodes\n" + "Start: " + start + "\n" + "Goal: " + goal);
	}

}