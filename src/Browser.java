import javax.swing.*;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.HTMLDocument;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.net.URL;
import java.time.LocalTime;

public class Browser extends JFrame {

    private JEditorPane editorPane;
    private JTextField urlBar;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JTextArea monitorArea;
    private JTextField finderField;
    private java.util.Stack<String> historyBack;
    private java.util.Stack<String> historyForward;

    public Browser() {
        super("Web Browser");

        historyBack = new java.util.Stack<>();
        historyForward = new java.util.Stack<>();

        // Initialize JEditorPane
        editorPane = new JEditorPane();
        editorPane.setEditable(false);
        editorPane.setContentType("text/html");

        // Create UI components
        setLayout(new BorderLayout());

        // Top: Navigation bar
        JPanel navBar = createNavigationBar();

        // Center: Split pane with browser and monitor
        JSplitPane splitPane = new JSplitPane();
        splitPane.setLeftComponent(new JScrollPane(editorPane));
        splitPane.setRightComponent(createMonitorPanel());
        splitPane.setDividerLocation(700);
        splitPane.setResizeWeight(0.7);

        // Bottom: Status bar and finder
        JPanel bottomPanel = createBottomPanel();

        add(navBar, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Setup listeners for monitoring
        setupMonitoring();

        // Load default page
        loadUrl("https://www.google.com");

        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createNavigationBar() {
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JButton backBtn = new JButton("←");
        backBtn.addActionListener(e -> goBack());

        JButton forwardBtn = new JButton("→");
        forwardBtn.addActionListener(e -> goForward());

        JButton refreshBtn = new JButton("⟳");
        refreshBtn.addActionListener(e -> refresh());

        JButton homeBtn = new JButton("⌂");
        homeBtn.addActionListener(e -> loadUrl("https://www.google.com"));

        urlBar = new JTextField(50);
        urlBar.addActionListener(e -> loadUrlFromBar());

        JButton goBtn = new JButton("Go");
        goBtn.addActionListener(e -> loadUrlFromBar());

        navBar.add(backBtn);
        navBar.add(forwardBtn);
        navBar.add(refreshBtn);
        navBar.add(homeBtn);
        navBar.add(urlBar);
        navBar.add(goBtn);

        return navBar;
    }

    private JPanel createMonitorPanel() {
        JPanel monitorPanel = new JPanel(new BorderLayout(10, 10));
        monitorPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel monitorLabel = new JLabel("Monitor");
        monitorLabel.setFont(monitorLabel.getFont().deriveFont(Font.BOLD));

        monitorArea = new JTextArea(20, 30);
        monitorArea.setEditable(false);
        monitorArea.setLineWrap(true);
        monitorArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(monitorArea);

        monitorPanel.add(monitorLabel, BorderLayout.NORTH);
        monitorPanel.add(scrollPane, BorderLayout.CENTER);

        return monitorPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Finder
        JPanel finderBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JLabel finderLabel = new JLabel("Find:");
        finderField = new JTextField(20);

        JButton findBtn = new JButton("Find");
        findBtn.addActionListener(e -> findInPage());

        JButton clearFinderBtn = new JButton("Clear");
        clearFinderBtn.addActionListener(e -> {
            finderField.setText("");
            editorPane.select(0, 0);
        });

        finderBox.add(finderLabel);
        finderBox.add(finderField);
        finderBox.add(findBtn);
        finderBox.add(clearFinderBtn);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        statusLabel = new JLabel("Ready");
        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(200, 20));
        progressBar.setValue(0);

        statusBar.add(statusLabel);
        statusBar.add(progressBar);

        bottomPanel.add(finderBox);
        bottomPanel.add(statusBar);

        return bottomPanel;
    }

    private void setupMonitoring() {
        // Monitor hyperlink clicks
        editorPane.addHyperlinkListener(e -> {
            if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                try {
                    String url = e.getURL().toString();
                    loadUrl(url);
                } catch (Exception ex) {
                    logToMonitor("Error: " + ex.getMessage());
                }
            }
        });

        // Monitor property changes
        editorPane.addPropertyChangeListener("page", e -> {
            logToMonitor("Page loaded successfully");
            URL url = editorPane.getPage();
            if (url != null) {
                urlBar.setText(url.toString());
                logToMonitor("URL: " + url.toString());
            }
            statusLabel.setText("Status: Loaded");
            progressBar.setValue(100);
        });
    }

    private void loadUrlFromBar() {
        String url = urlBar.getText().trim();
        if (!url.isEmpty()) {
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }
            loadUrl(url);
        }
    }

    private void loadUrl(String urlString) {
        try {
            statusLabel.setText("Status: Loading...");
            progressBar.setValue(50);
            progressBar.setIndeterminate(true);

            logToMonitor("Loading: " + urlString);

            // Save to history
            URL currentUrl = editorPane.getPage();
            if (currentUrl != null) {
                historyBack.push(currentUrl.toString());
                historyForward.clear();
            }

            URL url = new URL(urlString);
            editorPane.setPage(url);

            progressBar.setIndeterminate(false);
        } catch (IOException ex) {
            statusLabel.setText("Status: Failed");
            progressBar.setValue(0);
            progressBar.setIndeterminate(false);
            logToMonitor("Error loading page: " + ex.getMessage());
            JOptionPane.showMessageDialog(this,
                "Failed to load URL: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void goBack() {
        if (!historyBack.isEmpty()) {
            URL currentUrl = editorPane.getPage();
            if (currentUrl != null) {
                historyForward.push(currentUrl.toString());
            }
            String url = historyBack.pop();
            loadUrlWithoutHistory(url);
        }
    }

    private void goForward() {
        if (!historyForward.isEmpty()) {
            URL currentUrl = editorPane.getPage();
            if (currentUrl != null) {
                historyBack.push(currentUrl.toString());
            }
            String url = historyForward.pop();
            loadUrlWithoutHistory(url);
        }
    }

    private void refresh() {
        URL url = editorPane.getPage();
        if (url != null) {
            loadUrlWithoutHistory(url.toString());
        }
    }

    private void loadUrlWithoutHistory(String urlString) {
        try {
            statusLabel.setText("Status: Loading...");
            progressBar.setIndeterminate(true);
            logToMonitor("Loading: " + urlString);
            URL url = new URL(urlString);
            editorPane.setPage(url);
            progressBar.setIndeterminate(false);
        } catch (IOException ex) {
            statusLabel.setText("Status: Failed");
            progressBar.setIndeterminate(false);
            logToMonitor("Error: " + ex.getMessage());
        }
    }

    private void logToMonitor(String message) {
        String timestamp = "[" + LocalTime.now() + "] ";
        monitorArea.append(timestamp + message + "\n\n");
        monitorArea.setCaretPosition(monitorArea.getDocument().getLength());
    }

    private void findInPage() {
        String searchText = finderField.getText();
        if (!searchText.isEmpty()) {
            try {
                String content = editorPane.getDocument().getText(0, editorPane.getDocument().getLength());
                int index = content.toLowerCase().indexOf(searchText.toLowerCase());

                if (index >= 0) {
                    editorPane.setCaretPosition(index);
                    editorPane.select(index, index + searchText.length());
                    editorPane.getCaret().setSelectionVisible(true);
                    logToMonitor("Found: " + searchText + " at position " + index);
                } else {
                    logToMonitor("Not found: " + searchText);
                    JOptionPane.showMessageDialog(this,
                        "Text not found: " + searchText,
                        "Find",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                logToMonitor("Error searching: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Browser());
    }
}
