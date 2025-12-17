/*import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BlockchainGUI extends JFrame {
    private JTextArea consoleArea;
    private JTextArea blocksArea;
    private JTextArea transactionsArea;
    private JLabel statusLabel;
    private JButton startButton;
    private JButton stopButton;
    private JPanel walletPanel;
    
    private BlockchainNodeAgent nodeAgent;
    private String nodeName;
    
    // Couleurs du thème sombre
    private final Color BG_DARK = new Color(15, 20, 25);
    private final Color BG_PANEL = new Color(26, 31, 46);
    private final Color TEXT_LIGHT = new Color(226, 232, 240);
    private final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private final Color ACCENT_BLUE = new Color(0, 217, 255);
    private final Color ACCENT_GREEN = new Color(16, 185, 129);
    private final Color ACCENT_RED = new Color(239, 68, 68);
    private final Color ACCENT_YELLOW = new Color(251, 191, 36);
    
    public BlockchainGUI(String nodeName) {
        this.nodeName = nodeName;
        initializeGUI();
    }
    
    private void initializeGUI() {
        setTitle("⛓️  Blockchain - " + nodeName);
        setSize(1500, 950);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());
        
        // Header
        add(createHeader(), BorderLayout.NORTH);
        
        // Main content
        add(createMainContent(), BorderLayout.CENTER);
        
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setPreferredSize(new Dimension(getWidth(), 80));
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        
        // Left side - title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(BG_PANEL);
        
        JLabel titleLabel = new JLabel("⛓️  BLOCKCHAIN NETWORK - " + nodeName);
        titleLabel.setFont(new Font("Helvetica", Font.BOLD, 18));
        titleLabel.setForeground(ACCENT_BLUE);
        leftPanel.add(titleLabel);
        
        // Right side - status and buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(BG_PANEL);
        
        statusLabel = new JLabel("● Idle");
        statusLabel.setFont(new Font("Helvetica", Font.BOLD, 11));
        statusLabel.setForeground(ACCENT_YELLOW);
        rightPanel.add(statusLabel);
        
        startButton = createStyledButton("▶ START", ACCENT_GREEN);
        startButton.addActionListener(e -> startSimulation());
        rightPanel.add(startButton);
        
        stopButton = createStyledButton("⏹ STOP", ACCENT_RED);
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopSimulation());
        rightPanel.add(stopButton);
        
        header.add(leftPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Helvetica", Font.BOLD, 10));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(100, 35));
        return button;
    }
    
    private JPanel createMainContent() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        
        // Split pane vertical
        JSplitPane verticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        verticalSplit.setDividerLocation(600);
        verticalSplit.setBackground(BG_DARK);
        
        // Top split pane horizontal
        JSplitPane horizontalSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        horizontalSplit.setDividerLocation(500);
        horizontalSplit.setBackground(BG_DARK);
        
        // Console area
        JPanel consolePanel = createTextPanel("📋  System Log", Color.WHITE);
        consoleArea = (JTextArea) ((JScrollPane) consolePanel.getComponent(0)).getViewport().getView();
        horizontalSplit.setLeftComponent(consolePanel);
        
        // Blocks area
        JPanel blocksPanel = createTextPanel("🔗  Blocks", ACCENT_YELLOW);
        blocksArea = (JTextArea) ((JScrollPane) blocksPanel.getComponent(0)).getViewport().getView();
        horizontalSplit.setRightComponent(blocksPanel);
        
        verticalSplit.setTopComponent(horizontalSplit);
        
        // Transactions area
        JPanel txPanel = createTextPanel("💰  Transactions", new Color(236, 72, 153));
        transactionsArea = (JTextArea) ((JScrollPane) txPanel.getComponent(0)).getViewport().getView();
        verticalSplit.setBottomComponent(txPanel);
        
        mainPanel.add(verticalSplit, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private JPanel createTextPanel(String title, Color textColor) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BG_PANEL),
            title,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Helvetica", Font.BOLD, 11),
            TEXT_LIGHT
        );
        panel.setBorder(border);
        
        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Monaco", Font.PLAIN, 10));
        textArea.setBackground(BG_PANEL);
        textArea.setForeground(textColor);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setMargin(new Insets(12, 12, 12, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(null);
        scrollPane.setBackground(BG_PANEL);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    public void addLog(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
            consoleArea.append("[" + timestamp + "] " + message + "\n");
            consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
        });
    }
    
    public void addBlock(String blockInfo) {
        SwingUtilities.invokeLater(() -> {
            blocksArea.append(blockInfo + "\n\n");
            blocksArea.setCaretPosition(blocksArea.getDocument().getLength());
        });
    }
    
    public void addTransaction(String txInfo) {
        SwingUtilities.invokeLater(() -> {
            transactionsArea.append(txInfo + "\n\n");
            transactionsArea.setCaretPosition(transactionsArea.getDocument().getLength());
        });
    }
    
    public void updateStatus(String status, Color color) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("● " + status);
            statusLabel.setForeground(color);
        });
    }
    
    private void startSimulation() {
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        updateStatus("Active", ACCENT_GREEN);
        addLog("Système blockchain démarré");
    }
    
    private void stopSimulation() {
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        updateStatus("Stopped", ACCENT_RED);
        addLog("Système blockchain arrêté");
    }
    
    public void setAgent(BlockchainNodeAgent agent) {
        this.nodeAgent = agent;
    }
}*/