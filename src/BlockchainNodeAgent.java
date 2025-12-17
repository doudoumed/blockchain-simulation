import jade.core.Agent;
import jade.core.behaviours.*;
import jade.lang.acl.*;
import jade.domain.*;
import jade.domain.FIPAAgentManagement.*;
import java.util.*;

public class BlockchainNodeAgent extends Agent {
    private Wallet wallet;
    private List<Block> blockchain;
    private List<Transaction> pendingTransactions;
    private String nodeName;
    private ModernBlockchainUI.ModernBlockchainGUI gui;
    
    @Override
    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            nodeName = (String) args[0];
            double initialBalance = args.length > 1 ? (Double) args[1] : 0.0;
            
            wallet = new Wallet(nodeName, initialBalance);
            blockchain = new ArrayList<>();
            pendingTransactions = new ArrayList<>();
            
            createGenesisBlock();
            
            System.out.println("✓ Agent " + nodeName + " démarré avec " + initialBalance + " tokens");
            
            registerAgent();
            
            addBehaviour(new TransactionReceiverBehaviour());
            addBehaviour(new BlockReceiverBehaviour());
        }
    }
    
    private void createGenesisBlock() {
        Block genesisBlock = new Block(0, "0");
        blockchain.add(genesisBlock);
        System.out.println("✓ Bloc genesis créé: " + genesisBlock.getBlockHash());
    }
    
    private void registerAgent() {
        try {
            DFAgentDescription dfd = new DFAgentDescription();
            dfd.setName(getAID());
            
            ServiceDescription sd = new ServiceDescription();
            sd.setType("blockchain-node");
            sd.setName(nodeName);
            dfd.addServices(sd);
            
            DFService.register(this, dfd);
            System.out.println("✓ Agent enregistré dans le DF");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void broadcastTransaction(Transaction tx) {
        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {
                try {
                    DFAgentDescription template = new DFAgentDescription();
                    ServiceDescription sd = new ServiceDescription();
                    sd.setType("blockchain-node");
                    template.addServices(sd);
                    
                    DFAgentDescription[] result = DFService.search(myAgent, template);
                    
                    ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
                    msg.setContent("TRANSACTION:" + serializeTransaction(tx));
                    msg.setConversationId("transaction-broadcast");
                    
                    for (DFAgentDescription agent : result) {
                        if (!agent.getName().equals(getAID())) {
                            msg.addReceiver(agent.getName());
                        }
                    }
                    
                    send(msg);
                    log("📤 Transaction " + tx.getTransactionId() + " diffusée à " + (result.length - 1) + " nœuds");
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
    
    public void broadcastBlock(Block block) {
        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {
                try {
                    DFAgentDescription template = new DFAgentDescription();
                    ServiceDescription sd = new ServiceDescription();
                    sd.setType("blockchain-node");
                    template.addServices(sd);
                    
                    DFAgentDescription[] result = DFService.search(myAgent, template);
                    
                    ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
                    msg.setContent("BLOCK:" + serializeBlock(block));
                    msg.setConversationId("block-broadcast");
                    
                    for (DFAgentDescription agent : result) {
                        if (!agent.getName().equals(getAID())) {
                            msg.addReceiver(agent.getName());
                        }
                    }
                    
                    send(msg);
                    log("📤 Bloc " + block.getIndex() + " diffusé à " + (result.length - 1) + " nœuds");
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
    
    private class TransactionReceiverBehaviour extends CyclicBehaviour {
        @Override
        public void action() {
            MessageTemplate mt = MessageTemplate.MatchConversationId("transaction-broadcast");
            ACLMessage msg = receive(mt);
            
            if (msg != null) {
                String content = msg.getContent();
                if (content.startsWith("TRANSACTION:")) {
                    Transaction tx = deserializeTransaction(content.substring(12));
                    handleReceivedTransaction(tx);
                }
            } else {
                block();
            }
        }
    }
    
    private class BlockReceiverBehaviour extends CyclicBehaviour {
        @Override
        public void action() {
            MessageTemplate mt = MessageTemplate.MatchConversationId("block-broadcast");
            ACLMessage msg = receive(mt);
            
            if (msg != null) {
                String content = msg.getContent();
                if (content.startsWith("BLOCK:")) {
                    Block block = deserializeBlock(content.substring(6));
                    handleReceivedBlock(block);
                }
            } else {
                block();
            }
        }
    }
    
    private void handleReceivedTransaction(Transaction tx) {
        log("📥 Transaction reçue: " + tx.getTransactionId());
        
        if (tx.isValid()) {
            log("✓ Transaction valide, ajout aux transactions en attente");
            pendingTransactions.add(tx);
            
            if (gui != null) {
                gui.addLog(nodeName + " - Transaction reçue: " + tx.getTransactionId());
            }
        } else {
            log("✗ Transaction invalide, rejetée");
        }
    }
    
    private void handleReceivedBlock(Block block) {
        log("📥 Bloc reçu: Index " + block.getIndex());
        
        if (validateReceivedBlock(block)) {
            log("✓ Bloc valide, ajout à la blockchain");
            
            block.setPreviousHash(getLastBlockHash());
            blockchain.add(block);
            
            removeConfirmedTransactions(block);
            
            if (gui != null) {
                gui.addLog(nodeName + " - Bloc " + block.getIndex() + " ajouté");
            }
        } else {
            log("✗ Bloc invalide, rejeté");
        }
    }
    
    private boolean validateReceivedBlock(Block block) {
        if (!block.isValid()) {
            log("✗ Hash du bloc invalide");
            return false;
        }
        
        String calculatedMerkle = block.calculateMerkleRoot();
        if (!calculatedMerkle.equals(block.getMerkleRoot())) {
            log("✗ Merkle root invalide");
            return false;
        }
        
        for (Transaction tx : block.getTransactions()) {
            if (!tx.isValid()) {
                log("✗ Transaction invalide dans le bloc");
                return false;
            }
        }
        
        if (block.hasDoubleSpending()) {
            log("✗ Double dépense détectée");
            return false;
        }
        
        return true;
    }
    
    private void removeConfirmedTransactions(Block block) {
        for (Transaction tx : block.getTransactions()) {
            pendingTransactions.removeIf(t -> t.getTransactionId().equals(tx.getTransactionId()));
        }
    }
    
    public Block createNewBlock() {
        int newIndex = blockchain.size();
        String previousHash = getLastBlockHash();
        
        Block newBlock = new Block(newIndex, previousHash);
        
        for (Transaction tx : pendingTransactions) {
            newBlock.addTransaction(tx);
        }
        
        return newBlock;
    }
    
    public void mineBlock(Block block, int difficulty) {
        log("⛏ Début du minage du bloc " + block.getIndex());
        block.mineBlock(difficulty);
        log("✓ Bloc miné! Nonce: " + block.getNonce());
        
        blockchain.add(block);
        pendingTransactions.clear();
    }
    
    private String getLastBlockHash() {
        if (blockchain.isEmpty()) {
            return "0";
        }
        return blockchain.get(blockchain.size() - 1).getBlockHash();
    }
    
    private void log(String message) {
        System.out.println("[" + nodeName + "] " + message);
        if (gui != null) {
            gui.addLog(nodeName + " - " + message);
        }
    }
    
    private String serializeTransaction(Transaction tx) {
        return tx.getTransactionId() + "|" + tx.getSenderPublicKey() + "|" + 
               tx.getReceiverPublicKey() + "|" + tx.getAmount();
    }
    
    private Transaction deserializeTransaction(String data) {
        String[] parts = data.split("\\|");
        return new Transaction(parts[1], parts[2], Double.parseDouble(parts[3]));
    }
    
    private String serializeBlock(Block block) {
        return block.getIndex() + "|" + block.getPreviousHash() + "|" + 
               block.getMerkleRoot() + "|" + block.getNonce();
    }
    
    private Block deserializeBlock(String data) {
        String[] parts = data.split("\\|");
        Block block = new Block(Integer.parseInt(parts[0]), parts[1]);
        block.setNonce(Integer.parseInt(parts[3]));
        return block;
    }
    
    public Wallet getWallet() { return wallet; }
    public List<Block> getBlockchain() { return blockchain; }
    public List<Transaction> getPendingTransactions() { return pendingTransactions; }
    public String getNodeName() { return nodeName; }
    public void setGUI(ModernBlockchainUI.ModernBlockchainGUI gui) { this.gui = gui; }
    
    @Override
    protected void takeDown() {
        try {
            DFService.deregister(this);
            System.out.println("✓ Agent " + nodeName + " désenregistré");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}