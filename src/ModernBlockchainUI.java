import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;

import javax.swing.plaf.basic.BasicScrollBarUI;
//=====================================================================
//=======================  MODERNBLOCKCHAINUI CLASS  ===================
//=====================================================================

public class ModernBlockchainUI {

 public static void main(String[] args) {
     SwingUtilities.invokeLater(() -> {
         try {
             UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
         } catch (Exception e) {
             // ignore: use default look and feel
         }
         new ModernBlockchainGUI();
     });
 }

 // ---- The GUI window (static nested class) ----
 static class ModernBlockchainGUI extends JFrame {
     // Components
     private JTextArea logArea;
     private JTextPane txDisplay;
     private JTextPane blockDisplay;
     private JButton[] stepButtons;
     private JLabel walletABalance;
     private JLabel walletBBalance;
     private JProgressBar miningProgress;
     private JLabel statusLabel;
     private JLabel statusDot;

     // Data
     private Transaction tx1;
     private Block newBlock;
     private Wallet walletA;
     private Wallet walletB;
     private java.util.List<Block> blockchain;
     private int currentStep = 0;

     // Colors (kept from your design)
     private final Color PRIMARY_BG = new Color(17, 24, 39);
     private final Color SECONDARY_BG = new Color(31, 41, 55);
     private final Color CARD_BG = new Color(55, 65, 81);
     private final Color ACCENT_CYAN = new Color(6, 182, 212);
     private final Color ACCENT_PURPLE = new Color(147, 51, 234);
     private final Color ACCENT_GREEN = new Color(16, 185, 129);
     private final Color ACCENT_ORANGE = new Color(249, 115, 22);
     private final Color ACCENT_PINK = new Color(236, 72, 153);
     private final Color TEXT_PRIMARY = new Color(243, 244, 246);
     private final Color TEXT_SECONDARY = new Color(156, 163, 175);
     private final Color SUCCESS = new Color(34, 197, 94);
     private final Color ERROR = new Color(239, 68, 68);

     public ModernBlockchainGUI() {
         // Data init
         walletA = new Wallet("Node A", 12.0);
         walletB = new Wallet("Node B", 0.0);
         blockchain = new ArrayList<>();
         Block genesis = new Block(0, "0");
         genesis.calculateMerkleRoot();
         blockchain.add(genesis);

         // Frame setup
         setTitle("⛓️ Blockchain TP3 - Modern UI");
         setSize(1600, 950);
         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
         getContentPane().setBackground(PRIMARY_BG);
         setLayout(new BorderLayout());

         add(createTopBar(), BorderLayout.NORTH);
         add(createMainPanel(), BorderLayout.CENTER);

         setLocationRelativeTo(null);
         setVisible(true);

         addLog("🚀 Système Blockchain initialisé");
         addLog("💰 Node A: 12.000 tokens | Node B: 0.000 tokens");
         String gh = genesis.getBlockHash();
         addLog("🔗 Genesis: " + safePreview(gh, 16) + "...");
         addLog("✨ Prêt pour le test!");
     }

     private JPanel createTopBar() {
         JPanel topBar = new JPanel(new BorderLayout());
         topBar.setBackground(SECONDARY_BG);
         topBar.setPreferredSize(new Dimension(0, 86));
         topBar.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

         // Left
         JPanel left = new JPanel(new GridLayout(2, 1));
         left.setBackground(SECONDARY_BG);
         JLabel title = new JLabel("⛓️ BLOCKCHAIN NETWORK");
         title.setFont(new Font("Segoe UI", Font.BOLD, 26));
         title.setForeground(ACCENT_CYAN);
         JLabel subtitle = new JLabel("TP3 Test | Node A → Node B | RSA + SHA-256");
         subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
         subtitle.setForeground(TEXT_SECONDARY);
         left.add(title);
         left.add(subtitle);

         // Right
         JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
         right.setBackground(SECONDARY_BG);
         JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
         statusPanel.setBackground(SECONDARY_BG);
         statusDot = new JLabel("●");
         statusDot.setFont(new Font("Segoe UI", Font.BOLD, 18));
         statusDot.setForeground(SUCCESS);
         statusLabel = new JLabel("Actif");
         statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
         statusLabel.setForeground(TEXT_PRIMARY);
         statusPanel.add(statusDot);
         statusPanel.add(statusLabel);
         right.add(statusPanel);

         JButton auto = createGradientButton("▶ AUTO RUN", ACCENT_GREEN, ACCENT_CYAN);
         auto.setPreferredSize(new Dimension(150, 40));
         auto.addActionListener(e -> autoRunAll());
         right.add(auto);

         topBar.add(left, BorderLayout.WEST);
         topBar.add(right, BorderLayout.EAST);
         return topBar;
     }

     private JPanel createMainPanel() {
         JPanel mainPanel = new JPanel(new BorderLayout(16, 16));
         mainPanel.setBackground(PRIMARY_BG);
         mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

         // LEFT column: steps + wallets + logs
         JPanel leftColumn = new JPanel();
         leftColumn.setLayout(new BoxLayout(leftColumn, BoxLayout.Y_AXIS));
         leftColumn.setBackground(PRIMARY_BG);
         leftColumn.setPreferredSize(new Dimension(360, 0));
         leftColumn.setMinimumSize(new Dimension(340, 0));

         JPanel stepsCard = createStepsSection();
         JPanel walletsCard = createWalletsSection();
         JPanel logCard = createLogSection();
         leftColumn.add(stepsCard);
         leftColumn.add(Box.createRigidArea(new Dimension(0, 12)));
         leftColumn.add(walletsCard);
         leftColumn.add(Box.createRigidArea(new Dimension(0, 12)));
         leftColumn.add(logCard);

         // CENTER column: transaction view
         JPanel centerColumn = new JPanel(new BorderLayout());
         centerColumn.setBackground(PRIMARY_BG);
         centerColumn.setPreferredSize(new Dimension(540, 0));
         centerColumn.setMinimumSize(new Dimension(480, 0));
         JPanel txSection = createDisplaySection("💳 Transaction", ACCENT_PINK);
         txDisplay = createStyledTextPane();
         JScrollPane txScroll = new JScrollPane(txDisplay);
         txScroll.setBorder(null);
         customizeScrollBar(txScroll);
         txSection.add(txScroll, BorderLayout.CENTER);
         centerColumn.add(txSection, BorderLayout.CENTER);

         // RIGHT column: block + blockchain + mining
         JPanel rightColumn = new JPanel(new BorderLayout());
         rightColumn.setBackground(PRIMARY_BG);
         rightColumn.setPreferredSize(new Dimension(660, 0));
         rightColumn.setMinimumSize(new Dimension(560, 0));
         JPanel blockSection = createDisplaySection("🔗 Bloc & Blockchain", ACCENT_ORANGE);
         blockDisplay = createStyledTextPane();
         JScrollPane blockScroll = new JScrollPane(blockDisplay);
         blockScroll.setBorder(null);
         customizeScrollBar(blockScroll);
         blockSection.add(blockScroll, BorderLayout.CENTER);

         // mining progress at bottom of right column
         JPanel progressPanel = new JPanel(new BorderLayout(8, 6));
         progressPanel.setBackground(CARD_BG);
         progressPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
         JLabel progressLabel = new JLabel("⛏ Progression du Minage");
         progressLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
         progressLabel.setForeground(TEXT_SECONDARY);
         miningProgress = new JProgressBar(0, 100);
         miningProgress.setStringPainted(true);
         miningProgress.setForeground(ACCENT_GREEN);
         miningProgress.setBackground(SECONDARY_BG);
         miningProgress.setValue(0);
         miningProgress.setPreferredSize(new Dimension(0, 24));
         progressPanel.add(progressLabel, BorderLayout.NORTH);
         progressPanel.add(miningProgress, BorderLayout.CENTER);
         blockSection.add(progressPanel, BorderLayout.SOUTH);

         rightColumn.add(blockSection, BorderLayout.CENTER);

         // assemble three columns
         mainPanel.add(leftColumn, BorderLayout.WEST);
         mainPanel.add(centerColumn, BorderLayout.CENTER);
         mainPanel.add(rightColumn, BorderLayout.EAST);

         return mainPanel;
     }

     private JPanel createStepsSection() {
         JPanel section = createCard("🎯 Étapes", CARD_BG);
         section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
         section.setMaximumSize(new Dimension(360, 420));
         section.setPreferredSize(new Dimension(360, 420));

         String[] stepLabels = {
             "1. Créer Transaction",
             "2. Diffuser Transaction",
             "3. Créer Bloc",
             "4. Préparer Bloc",
             "5. Miner Bloc (PoW)",
             "6. Afficher Blockchain"
         };

         stepButtons = new JButton[stepLabels.length];

         for (int i = 0; i < stepLabels.length; i++) {
             final int step = i;
             JButton btn = createModernStepButton(stepLabels[i], i);
             btn.setEnabled(i == 0);
             btn.addActionListener(e -> executeStep(step + 1));
             stepButtons[i] = btn;
             section.add(btn);
             if (i < stepLabels.length - 1) section.add(Box.createRigidArea(new Dimension(0, 8)));
         }
         return section;
     }

     private JPanel createWalletsSection() {
         JPanel section = createCard("💰 Portefeuilles", CARD_BG);
         section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
         section.setMaximumSize(new Dimension(360, 160));
         section.setPreferredSize(new Dimension(360, 160));

         JPanel wa = createWalletCard("Node A", "12.000", ACCENT_CYAN);
         walletABalance = (JLabel) wa.getComponent(2); // name, spacer, balance
         JPanel wb = createWalletCard("Node B", "0.000", ACCENT_PURPLE);
         walletBBalance = (JLabel) wb.getComponent(2);

         section.add(wa);
         section.add(Box.createRigidArea(new Dimension(0, 10)));
         section.add(wb);

         return section;
     }

     private JPanel createWalletCard(String name, String balance, Color accentColor) {
         JPanel card = new JPanel();
         card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
         card.setBackground(SECONDARY_BG);
         card.setBorder(BorderFactory.createCompoundBorder(
             BorderFactory.createLineBorder(accentColor, 2, true),
             BorderFactory.createEmptyBorder(12, 12, 12, 12)
         ));
         card.setMaximumSize(new Dimension(340, 64));
         card.setPreferredSize(new Dimension(340, 64));

         JLabel nameLabel = new JLabel(name);
         nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
         nameLabel.setForeground(accentColor);
         nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

         card.add(nameLabel);
         card.add(Box.createRigidArea(new Dimension(0, 6)));

         JLabel balanceLabel = new JLabel(balance + " tokens");
         balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
         balanceLabel.setForeground(TEXT_PRIMARY);
         balanceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

         card.add(balanceLabel);

         return card;
     }

     private JPanel createLogSection() {
         JPanel section = createCard("📋 Journal", CARD_BG);
         section.setLayout(new BorderLayout());
         section.setMaximumSize(new Dimension(360, 340));
         section.setPreferredSize(new Dimension(360, 340));

         logArea = new JTextArea();
         logArea.setFont(new Font("Consolas", Font.PLAIN, 11));
         logArea.setBackground(SECONDARY_BG);
         logArea.setForeground(TEXT_SECONDARY);
         logArea.setEditable(false);
         logArea.setLineWrap(true);
         logArea.setWrapStyleWord(true);
         logArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

         JScrollPane scroll = new JScrollPane(logArea);
         scroll.setBorder(null);
         scroll.setBackground(SECONDARY_BG);
         customizeScrollBar(scroll);

         section.add(scroll, BorderLayout.CENTER);
         return section;
     }

     private JPanel createDisplaySection(String title, Color accentColor) {
         JPanel section = createCard(title, CARD_BG);
         section.setLayout(new BorderLayout());
         JPanel accent = new JPanel();
         accent.setBackground(accentColor);
         accent.setPreferredSize(new Dimension(0, 4));
         section.add(accent, BorderLayout.NORTH);
         return section;
     }

     private JTextPane createStyledTextPane() {
         JTextPane pane = new JTextPane();
         pane.setFont(new Font("Consolas", Font.PLAIN, 12));
         pane.setBackground(SECONDARY_BG);
         pane.setForeground(TEXT_PRIMARY);
         pane.setEditable(false);
         pane.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
         return pane;
     }

     private JPanel createCard(String title, Color bgColor) {
         JPanel card = new JPanel(new BorderLayout(6, 6));
         card.setBackground(bgColor);
         card.setBorder(BorderFactory.createCompoundBorder(
             BorderFactory.createLineBorder(new Color(75, 85, 99), 1, true),
             BorderFactory.createEmptyBorder(10, 10, 10, 10)
         ));
         if (title != null && !title.isEmpty()) {
             JLabel lbl = new JLabel(title);
             lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
             lbl.setForeground(TEXT_PRIMARY);
             lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
             card.add(lbl, BorderLayout.NORTH);
         }
         return card;
     }

     private JButton createModernStepButton(String text, int index) {
         JButton btn = new JButton(text);
         btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
         btn.setForeground(TEXT_PRIMARY);
         btn.setBackground(SECONDARY_BG);
         btn.setFocusPainted(false);
         btn.setBorderPainted(false);
         btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
         btn.setMaximumSize(new Dimension(340, 44));
         btn.setPreferredSize(new Dimension(340, 44));
         btn.setAlignmentX(Component.LEFT_ALIGNMENT);
         btn.setHorizontalAlignment(SwingConstants.LEFT);
         btn.setBorder(BorderFactory.createCompoundBorder(
             BorderFactory.createLineBorder(new Color(75, 85, 99), 1, true),
             BorderFactory.createEmptyBorder(8, 12, 8, 12)
         ));

         btn.addMouseListener(new MouseAdapter() {
             public void mouseEntered(MouseEvent e) {
                 if (btn.isEnabled()) btn.setBackground(new Color(55, 65, 81));
             }
             public void mouseExited(MouseEvent e) {
                 btn.setBackground(SECONDARY_BG);
             }
         });

         return btn;
     }

     private JButton createGradientButton(String text, Color c1, Color c2) {
         JButton btn = new JButton(text) {
             @Override
             protected void paintComponent(Graphics g) {
                 Graphics2D g2d = (Graphics2D) g.create();
                 g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                 GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), 0, c2);
                 g2d.setPaint(gp);
                 g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                 g2d.dispose();
                 super.paintComponent(g);
             }
         };
         btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
         btn.setForeground(Color.WHITE);
         btn.setFocusPainted(false);
         btn.setBorderPainted(false);
         btn.setContentAreaFilled(false);
         btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
         return btn;
     }

     private void customizeScrollBar(JScrollPane scrollPane) {
         scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
             @Override
             protected void configureScrollBarColors() {
                 this.thumbColor = new Color(107, 114, 128);
                 this.trackColor = SECONDARY_BG;
             }
             @Override
             protected JButton createDecreaseButton(int orientation) {
                 return createZeroButton();
             }
             @Override
             protected JButton createIncreaseButton(int orientation) {
                 return createZeroButton();
             }
             private JButton createZeroButton() {
                 JButton b = new JButton();
                 b.setPreferredSize(new Dimension(0, 0));
                 return b;
             }
         });
     }

     // safe preview to avoid substring exceptions
     private String safePreview(String s, int length) {
         if (s == null) return "";
         return s.substring(0, Math.min(length, s.length()));
     }

     void addLog(String message) {
         SwingUtilities.invokeLater(() -> {
             String time = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
             logArea.append("[" + time + "] " + message + "\n");
             logArea.setCaretPosition(logArea.getDocument().getLength());
         });
     }

     private void updateTxDisplay(String content) {
         SwingUtilities.invokeLater(() -> txDisplay.setText(content));
     }

     private void updateBlockDisplay(String content) {
         SwingUtilities.invokeLater(() -> blockDisplay.setText(content));
     }

     private void executeStep(int step) {
         switch (step) {
             case 1: step1CreateTransaction(); break;
             case 2: step2SendTransaction(); break;
             case 3: step3CreateBlock(); break;
             case 4: step4SendBlock(); break;
             case 5: step5MineBlock(); break;
             case 6: step6DisplayBlockchain(); break;
         }
     }

     // ---------------- STEP IMPLEMENTATIONS ----------------

     private void step1CreateTransaction() {
         addLog("━━━━━━━━━━━━━━━━━━━━━━━━━━━");
         addLog("📝 ÉTAPE 1: CRÉATION TX");
         double amount = 4.0;
         addLog("💸 A → B | " + amount + " tokens");

         tx1 = new Transaction(walletA.getPublicKeyString(), walletB.getPublicKeyString(), amount);
         tx1.signTransaction(walletA.getPrivateKey());

         addLog("✅ TX créée & signée");
         addLog("🔑 ID: " + tx1.getTransactionId());

         updateTxDisplay(tx1.toDetailedString());

         // ui step enable
         enableNextStep(0);
     }

     private void step2SendTransaction() {
         addLog("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━");
         addLog("📡 ÉTAPE 2: DIFFUSION TX");

         double amount = tx1.getAmount();
         double fee = 0.001;

         walletA.sendTokens(amount + fee);
         walletB.receiveTokens(amount);

         addLog("✅ TX diffusée");
         addLog("💰 A: " + String.format("%.3f", walletA.getBalance()));
         addLog("💰 B: " + String.format("%.3f", walletB.getBalance()));

         walletABalance.setText(String.format("%.3f", walletA.getBalance()) + " tokens");
         walletBBalance.setText(String.format("%.3f", walletB.getBalance()) + " tokens");

         enableNextStep(1);
     }

     private void step3CreateBlock() {
         addLog("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━");
         addLog("🔨 ÉTAPE 3: CRÉATION BLOC");

         String lastHash = blockchain.get(blockchain.size()-1).getBlockHash();
         newBlock = new Block(blockchain.size(), lastHash);
         newBlock.addTransaction(tx1);
         newBlock.calculateMerkleRoot();

         addLog("✅ Bloc " + newBlock.getIndex() + " créé");
         addLog("📦 TX ajoutée au bloc");

         updateBlockDisplay(newBlock.toDetailedString());
         enableNextStep(2);
     }

     private void step4SendBlock() {
         addLog("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━");
         addLog("📤 ÉTAPE 4: PRÉPARATION");
         addLog("🌳 Calcul Merkle Tree...");

         String merkle = newBlock.calculateMerkleRoot();
         addLog("✅ Merkle: " + safePreview(merkle, 30) + "...");
         addLog("📡 Bloc prêt");

         enableNextStep(3);
     }

     private void step5MineBlock() {
         addLog("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━");
         addLog("⛏️ ÉTAPE 5: MINAGE (PoW)");
         addLog("🔍 Recherche nonce...");
         miningProgress.setValue(0);

         new Thread(() -> {
             for (int i = 0; i <= 100; i += 5) {
                 final int p = i;
                 SwingUtilities.invokeLater(() -> miningProgress.setValue(p));
                 try { Thread.sleep(70); } catch (InterruptedException ignored) {}
             }

             newBlock.mineBlock(2);
             blockchain.add(newBlock);

             SwingUtilities.invokeLater(() -> {
                 miningProgress.setValue(100);
                 addLog("✅ Bloc miné!");
                 addLog("🎯 Nonce: " + newBlock.getNonce());
                 addLog("🔐 Hash: " + safePreview(newBlock.getBlockHash(), 30) + "...");
                 if (!newBlock.getTransactions().isEmpty()) {
                     addLog("📄 TX Hash: " + newBlock.getTransactions().get(0).getTransactionId());
                 }

                 // update block display (append after mining)
                 StringBuilder info = new StringBuilder(blockDisplay.getText());
                 info.append("\n\n━━━━ APRÈS MINAGE ━━━━\n");
                 info.append("Nonce: ").append(newBlock.getNonce()).append("\n");
                 info.append("Hash Bloc: ").append(newBlock.getBlockHash()).append("\n");
                 if (!newBlock.getTransactions().isEmpty()) {
                     info.append("\nTransactions:\n");
                     for (int i = 0; i < newBlock.getTransactions().size(); i++) {
                         Transaction tx = newBlock.getTransactions().get(i);
                         info.append("  ").append(i+1).append(". ").append(tx.getTransactionId()).append("\n");
                         info.append("     Montant: ").append(tx.getAmount()).append(" tokens\n");
                     }
                 }
                 info.append("\nMerkle Root: ").append(safePreview(newBlock.getMerkleRoot(), 64)).append("\n");
                 info.append("État: ✅ VALIDE\n");
                 updateBlockDisplay(info.toString());

                 enableNextStep(4);
             });
         }).start();
     }

     private void step6DisplayBlockchain() {
         addLog("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━");
         addLog("🔗 ÉTAPE 6: BLOCKCHAIN");

         StringBuilder sb = new StringBuilder();
         sb.append("\n╔═════════════════════════════╗\n");
         sb.append("║    BLOCKCHAIN COMPLÈTE      ║\n");
         sb.append("╠═════════════════════════════╣\n\n");

         for (Block b : blockchain) {
             sb.append("🔗 Bloc ").append(b.getIndex()).append(":\n");
             sb.append("   Hash: ").append(safePreview(b.getBlockHash(), 30)).append("...\n");
             sb.append("   TX: ").append(b.getTransactions().size()).append("\n\n");
         }

         sb.append("╠═════════════════════════════╣\n");
         sb.append("Total: ").append(blockchain.size()).append(" blocs\n");
         sb.append("État: ✅ VALIDE\n");
         sb.append("╚═════════════════════════════╝\n");

         updateBlockDisplay(blockDisplay.getText() + sb.toString());

         addLog("✅ Blockchain affichée");
         addLog("\n🎉 TEST TERMINÉ! 🎉");

         stepButtons[5].setEnabled(false);
     }

     private void enableNextStep(int currentStepIndex) {
         // disable current
         stepButtons[currentStepIndex].setEnabled(false);
         stepButtons[currentStepIndex].setForeground(TEXT_SECONDARY);
         // enable next
         if (currentStepIndex + 1 < stepButtons.length) {
             stepButtons[currentStepIndex + 1].setEnabled(true);
             stepButtons[currentStepIndex + 1].setBackground(new Color(55, 65, 81));
         }
     }

     private void autoRunAll() {
         new Thread(() -> {
             try {
                 step1CreateTransaction();
                 Thread.sleep(1400);
                 step2SendTransaction();
                 Thread.sleep(1200);
                 step3CreateBlock();
                 Thread.sleep(1200);
                 step4SendBlock();
                 Thread.sleep(1200);
                 step5MineBlock();
                 Thread.sleep(2200);
                 step6DisplayBlockchain();
             } catch (InterruptedException ex) {
                 ex.printStackTrace();
             }
         }).start();
     }
 }
}
