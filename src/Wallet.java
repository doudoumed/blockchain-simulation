import java.security.*;
import java.util.*;

public class Wallet {
    private String owner;
    private double balance;
    private List<Transaction> transactionHistory;
    private KeyPair keyPair;
    private String publicKeyString;
    
    public Wallet(String owner, double initialBalance) {
        this.owner = owner;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        
        // Générer une paire de clés RSA
        generateKeyPair();
        this.publicKeyString = "PUBKEY_" + owner;
    }
    
    /**
     * Générer une paire de clés RSA (publique/privée)
     */
    private void generateKeyPair() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            this.keyPair = keyGen.generateKeyPair();
            
            System.out.println("✓ Paire de clés générée pour " + owner);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erreur génération de clés", e);
        }
    }
    
    /**
     * Ajouter un coinbase (tokens initiaux)
     */
    public void addCoinbase(double amount) {
        this.balance += amount;
        System.out.println(owner + " a reçu " + amount + " tokens en coinbase. Nouveau solde: " + balance);
    }
    
    /**
     * Envoyer des tokens (diminuer le solde)
     */
    public boolean sendTokens(double amount) {
        if (balance >= amount) {
            balance -= amount;
            System.out.println(owner + " a envoyé " + amount + " tokens. Nouveau solde: " + balance);
            return true;
        } else {
            System.out.println("✗ Solde insuffisant pour " + owner + " (solde: " + balance + ", requis: " + amount + ")");
            return false;
        }
    }
    
    /**
     * Recevoir des tokens (augmenter le solde)
     */
    public void receiveTokens(double amount) {
        balance += amount;
        System.out.println(owner + " a reçu " + amount + " tokens. Nouveau solde: " + balance);
    }
    
    /**
     * Créer et signer une transaction
     */
    public Transaction createTransaction(String receiverPublicKey, double amount) {
        // Vérifier le solde
        double fee = 0.001;
        if (balance < amount + fee) {
            System.out.println("✗ Solde insuffisant pour créer la transaction");
            return null;
        }
        
        // Créer la transaction
        Transaction tx = new Transaction(publicKeyString, receiverPublicKey, amount);
        
        // Signer la transaction avec la clé privée
        tx.signTransaction(keyPair.getPrivate());
        
        // Ajouter à l'historique
        transactionHistory.add(tx);
        
        return tx;
    }
    
    /**
     * Vérifier une transaction reçue
     */
    public boolean verifyTransaction(Transaction tx) {
        return tx.verifySignature(keyPair.getPublic());
    }
    
    // Getters
    public String getOwner() { return owner; }
    public double getBalance() { return balance; }
    public String getPublicKeyString() { return publicKeyString; }
    public PublicKey getPublicKey() { return keyPair.getPublic(); }
    public PrivateKey getPrivateKey() { return keyPair.getPrivate(); }
    public List<Transaction> getTransactionHistory() { return transactionHistory; }
    
    /**
     * Afficher les informations du portefeuille
     */
    public void displayBalance() {
        String separator = repeatChar('=', 50);
        System.out.println("\n" + separator);
        System.out.println("Portefeuille: " + owner);
        System.out.println("Solde: " + String.format("%.3f", balance) + " tokens");
        System.out.println("Clé publique: " + publicKeyString);
        System.out.println("Transactions: " + transactionHistory.size());
        System.out.println(separator + "\n");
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
    
    @Override
    public String toString() {
        return String.format("%s (%.3f tokens)", owner, balance);
    }
}