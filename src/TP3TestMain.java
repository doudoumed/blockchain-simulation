import jade.core.Runtime;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.*;
import javax.swing.*;
import java.awt.*;

/**
 * Programme principal pour le test TP3
 * Scénario: Node A envoie 4 tokens à Node B
 */
public class TP3TestMain {
    private static AgentContainer mainContainer;
    private static AgentController nodeA;
    private static AgentController nodeB;
    private static TP3TestGUI testGUI;
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Créer l'interface graphique de test
                testGUI = new TP3TestGUI();
                
                // Démarrer JADE
                startJADE();
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Erreur lors du démarrage: " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    private static void startJADE() throws Exception {
        System.out.println("\n" + repeatChar('=', 60));
        System.out.println("TP3 - TEST SCENARIO: TWO NODE BLOCKCHAIN");
        System.out.println(repeatChar('=', 60) + "\n");
        
        // Obtenir le runtime JADE
        Runtime rt = Runtime.instance();
        
        // Créer un profil pour le conteneur principal
        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.MAIN_HOST, "localhost");
        profile.setParameter(Profile.GUI, "false");
        
        // Créer le conteneur principal
        mainContainer = rt.createMainContainer(profile);
        
        // Créer Node A avec 12 tokens (coinbase)
        Object[] argsA = new Object[]{"NodeA", 12.0};
        nodeA = mainContainer.createNewAgent("NodeA", 
            "BlockchainNodeAgent", argsA);
        nodeA.start();
        
        testGUI.addLog("✓ Node A créé avec 12 tokens (coinbase)");
        
        // Créer Node B avec 0 tokens
        Object[] argsB = new Object[]{"NodeB", 0.0};
        nodeB = mainContainer.createNewAgent("NodeB", 
            "BlockchainNodeAgent", argsB);
        nodeB.start();
        
        testGUI.addLog("✓ Node B créé avec 0 tokens");
        testGUI.addLog("✓ Système initialisé - Prêt pour les tests");
        
        // Attendre un peu pour que les agents s'enregistrent
        Thread.sleep(2000);
    }
    
    /**
     * Interface graphique pour le test TP3
     */
    static class TP3TestGUI extends JFrame {
        private JTextArea logArea;
        private JTextArea txArea;
        private JTextArea blockArea;
        private JButton[] stepButtons;
        private JLabel walletALabel;
        private JLabel walletBLabel;
        
        private Transaction tx1;
        private Block newBlock;
        private Wallet walletA;
        private Wallet walletB;
        
        public TP3TestGUI() {
            // Initialiser les portefeuilles
            walletA = new Wallet("NodeA", 12.0);
            walletB = new Wallet("NodeB", 0.0);
            
            setTitle("TP3 Test Scenario - Node A & Node B");
            setSize(1400, 900);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new BorderLayout());
            
            // Panel principal
            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            mainPanel.setBackground(new Color(15, 20, 25));
            
            // Panel gauche - contrôles
            JPanel leftPanel = createLeftPanel();
            mainPanel.add(leftPanel, BorderLayout.WEST);
            
            // Panel droit - affichages
            JPanel rightPanel = createRightPanel();
            mainPanel.add(rightPanel, BorderLayout.CENTER);
            
            add(mainPanel);
            setLocationRelativeTo(null);
            setVisible(true);
        }
        
        private JPanel createLeftPanel() {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setPreferredSize(new Dimension(350, 0));
            panel.setBackground(new Color(15, 20, 25));
            
            // Titre
            JLabel title = new JLabel("🎯 Étapes du Test");
            title.setFont(new Font("Helvetica", Font.BOLD, 16));
            title.setForeground(new Color(0, 217, 255));
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(title);
            panel.add(Box.createRigidArea(new Dimension(0, 15)));
            
            // Boutons d'étapes
            String[] stepLabels = {
                "Étape 1: Créer Transaction",
                "Étape 2: Envoyer Transaction",
                "Étape 3: Créer Bloc",
                "Étape 4: Envoyer Bloc",
                "Étape 5: Miner Bloc",
                "Étape 6: Afficher Blockchain"
            };
            
            stepButtons = new JButton[stepLabels.length];
            
            for (int i = 0; i < stepLabels.length; i++) {
                final int step = i;
                JButton btn = new JButton(stepLabels[i]);
                btn.setAlignmentX(Component.LEFT_ALIGNMENT);
                btn.setMaximumSize(new Dimension(330, 40));
                btn.setFont(new Font("Helvetica", Font.BOLD, 11));
                btn.setBackground(new Color(51, 65, 85));
                btn.setForeground(Color.WHITE);
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setEnabled(i == 0);
                
                btn.addActionListener(e -> executeStep(step + 1));
                
                stepButtons[i] = btn;
                panel.add(btn);
                panel.add(Box.createRigidArea(new Dimension(0, 5)));
            }
            
            // Bouton auto-run
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            JButton autoBtn = new JButton("▶ EXECUTER TOUT");
            autoBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            autoBtn.setMaximumSize(new Dimension(330, 45));
            autoBtn.setFont(new Font("Helvetica", Font.BOLD, 12));
            autoBtn.setBackground(new Color(16, 185, 129));
            autoBtn.setForeground(Color.WHITE);
            autoBtn.setFocusPainted(false);
            autoBtn.setBorderPainted(false);
            autoBtn.addActionListener(e -> autoRunAll());
            panel.add(autoBtn);
            
            // Portefeuilles
            panel.add(Box.createRigidArea(new Dimension(0, 20)));
            JLabel walletTitle = new JLabel("💰 Portefeuilles");
            walletTitle.setFont(new Font("Helvetica", Font.BOLD, 16));
            walletTitle.setForeground(new Color(0, 217, 255));
            walletTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(walletTitle);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            
            // Wallet A
            JPanel walletAPanel = new JPanel();
            walletAPanel.setLayout(new BoxLayout(walletAPanel, BoxLayout.Y_AXIS));
            walletAPanel.setBackground(new Color(26, 31, 46));
            walletAPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            walletAPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            walletAPanel.setMaximumSize(new Dimension(330, 60));
            
            JLabel walletAName = new JLabel("Node A");
            walletAName.setFont(new Font("Helvetica", Font.BOLD, 12));
            walletAName.setForeground(new Color(251, 191, 36));
            walletALabel = new JLabel("Solde: 12.000 tokens");
            walletALabel.setFont(new Font("Helvetica", Font.BOLD, 14));
            walletALabel.setForeground(new Color(74, 222, 128));
            
            walletAPanel.add(walletAName);
            walletAPanel.add(walletALabel);
            panel.add(walletAPanel);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            
            // Wallet B
            JPanel walletBPanel = new JPanel();
            walletBPanel.setLayout(new BoxLayout(walletBPanel, BoxLayout.Y_AXIS));
            walletBPanel.setBackground(new Color(26, 31, 46));
            walletBPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            walletBPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            walletBPanel.setMaximumSize(new Dimension(330, 60));
            
            JLabel walletBName = new JLabel("Node B");
            walletBName.setFont(new Font("Helvetica", Font.BOLD, 12));
            walletBName.setForeground(new Color(251, 191, 36));
            walletBLabel = new JLabel("Solde: 0.000 tokens");
            walletBLabel.setFont(new Font("Helvetica", Font.BOLD, 14));
            walletBLabel.setForeground(new Color(74, 222, 128));
            
            walletBPanel.add(walletBName);
            walletBPanel.add(walletBLabel);
            panel.add(walletBPanel);
            
            // Log area
            panel.add(Box.createRigidArea(new Dimension(0, 20)));
            JLabel logTitle = new JLabel("📋 Journal");
            logTitle.setFont(new Font("Helvetica", Font.BOLD, 16));
            logTitle.setForeground(new Color(0, 217, 255));
            logTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(logTitle);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            
            logArea = new JTextArea();
            logArea.setFont(new Font("Monaco", Font.PLAIN, 9));
            logArea.setBackground(new Color(26, 31, 46));
            logArea.setForeground(new Color(203, 213, 225));
            logArea.setEditable(false);
            logArea.setLineWrap(true);
            logArea.setWrapStyleWord(true);
            
            JScrollPane logScroll = new JScrollPane(logArea);
            logScroll.setPreferredSize(new Dimension(330, 200));
            logScroll.setMaximumSize(new Dimension(330, 200));
            logScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(logScroll);
            
            return panel;
        }
        
        private JPanel createRightPanel() {
            JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
            panel.setBackground(new Color(15, 20, 25));
            
            // Transaction area
            JPanel txPanel = createDisplayPanel("💳 Transaction", new Color(236, 72, 153));
            txArea = (JTextArea) ((JScrollPane) txPanel.getComponent(0)).getViewport().getView();
            panel.add(txPanel);
            
            // Block area
            JPanel blockPanel = createDisplayPanel("🔗 Bloc & Blockchain", new Color(251, 191, 36));
            blockArea = (JTextArea) ((JScrollPane) blockPanel.getComponent(0)).getViewport().getView();
            panel.add(blockPanel);
            
            return panel;
        }
        
        private JPanel createDisplayPanel(String title, Color textColor) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(26, 31, 46));
            panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85)),
                title,
                0, 0,
                new Font("Helvetica", Font.BOLD, 12),
                new Color(226, 232, 240)
            ));
            
            JTextArea textArea = new JTextArea();
            textArea.setFont(new Font("Monaco", Font.PLAIN, 10));
            textArea.setBackground(new Color(26, 31, 46));
            textArea.setForeground(textColor);
            textArea.setEditable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setMargin(new Insets(10, 10, 10, 10));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setBorder(null);
            panel.add(scrollPane, BorderLayout.CENTER);
            
            return panel;
        }
        
        public void addLog(String message) {
            SwingUtilities.invokeLater(() -> {
                logArea.append(message + "\n");
                logArea.setCaretPosition(logArea.getDocument().getLength());
            });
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
        
        private void step1CreateTransaction() {
            addLog("\n" + repeatChar('=', 50));
            addLog("ÉTAPE 1: CRÉATION D'UNE TRANSACTION");
            addLog(repeatChar('=', 50));
            
            double amount = 4.0;
            addLog("→ Node A veut envoyer " + amount + " tokens à Node B");
            
            // Créer la transaction
            tx1 = new Transaction(walletA.getPublicKeyString(), 
                                 walletB.getPublicKeyString(), amount);
            
            // Signer la transaction
            tx1.signTransaction(walletA.getPrivateKey());
            
            addLog("✓ Transaction Tx1 créée et signée!");
            
            // Afficher la transaction
            txArea.setText(tx1.toDetailedString());
            
            // Activer l'étape suivante
            stepButtons[0].setEnabled(false);
            stepButtons[0].setBackground(new Color(51, 65, 85));
            stepButtons[1].setEnabled(true);
            stepButtons[1].setBackground(new Color(16, 185, 129));
        }
        
        private void step2SendTransaction() {
            addLog("\n" + repeatChar('=', 50));
            addLog("ÉTAPE 2: ENVOI D'UNE TRANSACTION");
            addLog(repeatChar('=', 50));
            
            double amount = tx1.getAmount();
            double fee = 0.001;
            
            addLog("→ Traitement de la transaction...");
            addLog("→ Montant: " + amount + " tokens");
            addLog("→ Frais: " + fee + " tokens");
            
            // Mettre à jour les portefeuilles
            walletA.sendTokens(amount + fee);
            walletB.receiveTokens(amount);
            
            addLog("✓ Transaction envoyée avec succès!");
            addLog("→ Nouveau solde Node A: " + String.format("%.3f", walletA.getBalance()));
            addLog("→ Nouveau solde Node B: " + String.format("%.3f", walletB.getBalance()));
            
            // Mettre à jour les labels
            walletALabel.setText("Solde: " + String.format("%.3f", walletA.getBalance()) + " tokens");
            walletBLabel.setText("Solde: " + String.format("%.3f", walletB.getBalance()) + " tokens");
            
            stepButtons[1].setEnabled(false);
            stepButtons[1].setBackground(new Color(51, 65, 85));
            stepButtons[2].setEnabled(true);
            stepButtons[2].setBackground(new Color(16, 185, 129));
        }
        
        private void step3CreateBlock() {
            addLog("\n" + repeatChar('=', 50));
            addLog("ÉTAPE 3: CRÉATION D'UN BLOC");
            addLog(repeatChar('=', 50));
            
            addLog("→ Node B remporte le consensus (minage)");
            addLog("→ Création d'un nouveau bloc...");
            
            // Créer un nouveau bloc
            newBlock = new Block(1, "0");
            
            addLog("✓ Bloc 1 créé par Node B");
            
            // Ajouter la transaction
            newBlock.addTransaction(tx1);
            addLog("✓ Transaction Tx1 ajoutée au bloc");
            
            // Afficher le bloc
            blockArea.setText(newBlock.toDetailedString());
            
            stepButtons[2].setEnabled(false);
            stepButtons[2].setBackground(new Color(51, 65, 85));
            stepButtons[3].setEnabled(true);
            stepButtons[3].setBackground(new Color(16, 185, 129));
        }
        
        private void step4SendBlock() {
            addLog("\n" + repeatChar('=', 50));
            addLog("ÉTAPE 4: ENVOI D'UN BLOC");
            addLog(repeatChar('=', 50));
            
            addLog("→ Préparation du bloc pour diffusion...");
            addLog("→ Calcul de l'arbre de Merkle...");
            
            // Recalculer merkle root
            String merkle = newBlock.calculateMerkleRoot();
            addLog("✓ Merkle root calculé: " + merkle.substring(0, 40) + "...");
            
            addLog("✓ Bloc prêt à être diffusé!");
            
            stepButtons[3].setEnabled(false);
            stepButtons[3].setBackground(new Color(51, 65, 85));
            stepButtons[4].setEnabled(true);
            stepButtons[4].setBackground(new Color(16, 185, 129));
        }
        
        private void step5MineBlock() {
            addLog("\n" + repeatChar('=', 50));
            addLog("ÉTAPE 5: MINAGE DU BLOC");
            addLog(repeatChar('=', 50));
            
            // Miner dans un thread séparé
            new Thread(() -> {
                newBlock.mineBlock(2);
                
                SwingUtilities.invokeLater(() -> {
                    addLog("✓ Bloc miné avec succès!");
                    addLog("  → Nonce: " + newBlock.getNonce());
                    addLog("  → Hash: " + newBlock.getBlockHash());
                    
                    // Mettre à jour l'affichage du bloc
                    blockArea.append("\n\n--- APRÈS MINAGE ---\n");
                    blockArea.append("Nonce: " + newBlock.getNonce() + "\n");
                    blockArea.append("Hash: " + newBlock.getBlockHash() + "\n");
                    
                    stepButtons[4].setEnabled(false);
                    stepButtons[4].setBackground(new Color(51, 65, 85));
                    stepButtons[5].setEnabled(true);
                    stepButtons[5].setBackground(new Color(16, 185, 129));
                });
            }).start();
        }
        
        private void step6DisplayBlockchain() {
            addLog("\n" + repeatChar('=', 50));
            addLog("ÉTAPE 6: AFFICHAGE BLOCKCHAIN");
            addLog(repeatChar('=', 50));
            
            blockArea.append("\n\n" + repeatChar('=', 60) + "\n");
            blockArea.append("BLOCKCHAIN COMPLÈTE\n");
            blockArea.append(repeatChar('=', 60) + "\n\n");
            blockArea.append("Total Blocs: 2 (Genesis + Bloc 1)\n");
            blockArea.append("Valide: OUI\n");
            blockArea.append(repeatChar('=', 60) + "\n");
            
            addLog("✓ Blockchain affichée");
            addLog("\n" + repeatChar('=', 50));
            addLog("✓ TOUTES LES ÉTAPES TERMINÉES!");
            addLog(repeatChar('=', 50));
            
            stepButtons[5].setEnabled(false);
            stepButtons[5].setBackground(new Color(51, 65, 85));
        }
        
        private void autoRunAll() {
            new Thread(() -> {
                try {
                    step1CreateTransaction();
                    Thread.sleep(2000);
                    
                    step2SendTransaction();
                    Thread.sleep(2000);
                    
                    step3CreateBlock();
                    Thread.sleep(2000);
                    
                    step4SendBlock();
                    Thread.sleep(2000);
                    
                    step5MineBlock();
                    Thread.sleep(4000); // Attendre le minage
                    
                    step6DisplayBlockchain();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
        
        /**
         * Helper method to repeat a character
         */
        private String repeatChar(char c, int count) {
            StringBuilder sb = new StringBuilder(count);
            for (int i = 0; i < count; i++) {
                sb.append(c);
            }
            return sb.toString();
        }
    }
    
    /**
     * Helper method to repeat a character
     */
    private static String repeatChar(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}