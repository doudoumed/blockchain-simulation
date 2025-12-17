import java.util.*;

public class Block {
    private int index;
    private int version;
    private long timestamp;
    private String previousHash;
    private String merkleRoot;
    private int nonce;
    private String target;
    private String blockHash;
    private List<Transaction> transactions;
    
    public Block(int index, String previousHash) {
        this.index = index;
        this.version = 1;
        this.timestamp = System.currentTimeMillis();
        this.previousHash = previousHash;
        this.transactions = new ArrayList<>();
        this.nonce = 0;
        this.target = "0000ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff";
        this.merkleRoot = calculateMerkleRoot();
        this.blockHash = calculateHash();
    }
    
    public String calculateHash() {
        String data = String.format("%d%d%d%s%s%d%s",
            index, version, timestamp, previousHash, merkleRoot, nonce, target);
        return Transaction.calculateSHA256(data);
    }
    
    public String calculateMerkleRoot() {
        if (transactions.isEmpty()) {
            return "0";
        }
        
        List<String> txHashes = new ArrayList<>();
        for (Transaction tx : transactions) {
            txHashes.add(tx.getTransactionId());
        }
        
        return buildMerkleTree(txHashes);
    }
    
    private String buildMerkleTree(List<String> hashes) {
        if (hashes.size() == 1) {
            return hashes.get(0);
        }
        
        List<String> newLevel = new ArrayList<>();
        
        for (int i = 0; i < hashes.size(); i += 2) {
            String left = hashes.get(i);
            String right = (i + 1 < hashes.size()) ? hashes.get(i + 1) : left;
            
            String combined = left + right;
            String hash = Transaction.calculateSHA256(combined);
            newLevel.add(hash);
        }
        
        return buildMerkleTree(newLevel);
    }
    
    public void addTransaction(Transaction tx) {
        if (tx != null && tx.isValid()) {
            transactions.add(tx);
            this.merkleRoot = calculateMerkleRoot();
            this.blockHash = calculateHash();
            System.out.println("✓ Transaction ajoutée: " + tx.getTransactionId());
        } else {
            System.out.println("✗ Transaction invalide");
        }
    }
    
    public void mineBlock(int difficulty) {
        String targetPrefix = new String(new char[difficulty]).replace('\0', '0');
        
        System.out.println("⛏ Minage du bloc " + index + "...");
        System.out.println("→ Difficulté: " + difficulty);
        
        long startTime = System.currentTimeMillis();
        
        while (!blockHash.startsWith(targetPrefix)) {
            nonce++;
            blockHash = calculateHash();
            
            if (nonce % 10000 == 0) {
                System.out.println("   Tentatives: " + nonce);
            }
            
            if (nonce > 10000000) {
                System.out.println("⚠ Arrêt après 10M tentatives");
                break;
            }
        }
        
        long endTime = System.currentTimeMillis();
        double duration = (endTime - startTime) / 1000.0;
        
        System.out.println("✓ Bloc miné!");
        System.out.println("  → Nonce: " + nonce);
        System.out.println("  → Hash: " + blockHash);
        System.out.println("  → Temps: " + String.format("%.2f", duration) + "s");
    }
    
    public boolean isValid() {
        String calculatedHash = calculateHash();
        if (!calculatedHash.equals(blockHash)) {
            System.out.println("✗ Hash invalide");
            return false;
        }
        
        String calculatedMerkle = calculateMerkleRoot();
        if (!calculatedMerkle.equals(merkleRoot)) {
            System.out.println("✗ Merkle root invalide");
            return false;
        }
        
        for (Transaction tx : transactions) {
            if (!tx.isValid()) {
                System.out.println("✗ Transaction invalide: " + tx.getTransactionId());
                return false;
            }
        }
        
        return true;
    }
    
    public boolean hasDoubleSpending() {
        Set<String> spentOutputs = new HashSet<>();
        
        for (Transaction tx : transactions) {
            for (Transaction.TransactionInput input : tx.getInputs()) {
                String outputKey = input.getPreviousTxId() + ":" + input.getOutputIndex();
                
                if (spentOutputs.contains(outputKey)) {
                    System.out.println("✗ Double dépense: " + outputKey);
                    return true;
                }
                
                spentOutputs.add(outputKey);
            }
        }
        
        return false;
    }
    
    // Getters
    public int getIndex() { return index; }
    public int getVersion() { return version; }
    public long getTimestamp() { return timestamp; }
    public String getPreviousHash() { return previousHash; }
    public String getMerkleRoot() { return merkleRoot; }
    public int getNonce() { return nonce; }
    public String getTarget() { return target; }
    public String getBlockHash() { return blockHash; }
    public List<Transaction> getTransactions() { return transactions; }
    
    // Setters
    public void setPreviousHash(String previousHash) {
        this.previousHash = previousHash;
        this.blockHash = calculateHash();
    }
    
    public void setNonce(int nonce) {
        this.nonce = nonce;
        this.blockHash = calculateHash();
    }
    
    public String getDisplay() {
        String hashPreview = blockHash.length() >= 16 ? 
            blockHash.substring(0, 16) : blockHash;
        return String.format("Block %d | Nonce: %d | Hash: %s...", 
            index, nonce, hashPreview);
    }
    
    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔════════════════════════════════════════╗\n");
        sb.append("║         DÉTAILS DU BLOC                ║\n");
        sb.append("╠════════════════════════════════════════╣\n");
        sb.append(String.format("║ Index: %d\n", index));
        sb.append(String.format("║ Version: %d\n", version));
        sb.append(String.format("║ Timestamp: %s\n", new Date(timestamp)));
        
        String prevHashPreview = previousHash.length() >= 20 ? 
            previousHash.substring(0, 20) : previousHash;
        sb.append(String.format("║ Hash Précédent: %s...\n", prevHashPreview));
        
        String merklePreview = merkleRoot.length() >= 20 ? 
            merkleRoot.substring(0, 20) : merkleRoot;
        sb.append(String.format("║ Merkle Root: %s...\n", merklePreview));
        
        sb.append(String.format("║ Nonce: %d\n", nonce));
        
        String targetPreview = target.length() >= 20 ? 
            target.substring(0, 20) : target;
        sb.append(String.format("║ Target: %s...\n", targetPreview));
        
        sb.append(String.format("║ Hash: %s\n", blockHash));
        sb.append(String.format("║ Transactions: %d\n", transactions.size()));
        sb.append("║\n");
        
        for (int i = 0; i < transactions.size(); i++) {
            Transaction tx = transactions.get(i);
            sb.append(String.format("║  %d. %s\n", i + 1, tx.toString()));
        }
        
        sb.append("║\n");
        sb.append(String.format("║ Valide: %s\n", isValid() ? "OUI" : "NON"));
        sb.append("╚════════════════════════════════════════╝\n");
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return getDisplay();
    }
}