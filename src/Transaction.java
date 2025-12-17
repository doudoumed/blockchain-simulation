import java.security.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

public class Transaction {
    private String transactionId;
    private String version;
    private String senderPublicKey;
    private String senderHash;
    private long timestamp;
    private List<TransactionInput> inputs;
    private List<TransactionOutput> outputs;
    private byte[] signature;
    
    public static class TransactionInput {
        private String previousTxId;
        private int outputIndex;
        private String scriptSig;
        private double value;
        
        public TransactionInput(String previousTxId, int outputIndex, String scriptSig, double value) {
            this.previousTxId = previousTxId;
            this.outputIndex = outputIndex;
            this.scriptSig = scriptSig;
            this.value = value;
        }
        
        public String getPreviousTxId() { return previousTxId; }
        public int getOutputIndex() { return outputIndex; }
        public double getValue() { return value; }
        public String getScriptSig() { return scriptSig; }
        
        @Override
        public String toString() {
            return String.format("Input[%s:%d] -> %.3f", 
                previousTxId.substring(0, Math.min(10, previousTxId.length())), 
                outputIndex, value);
        }
    }
    
    public static class TransactionOutput {
        private double value;
        private String scriptPubKey;
        private boolean spent;
        
        public TransactionOutput(double value, String scriptPubKey) {
            this.value = value;
            this.scriptPubKey = scriptPubKey;
            this.spent = false;
        }
        
        public double getValue() { return value; }
        public String getScriptPubKey() { return scriptPubKey; }
        public boolean isSpent() { return spent; }
        public void setSpent(boolean spent) { this.spent = spent; }
        
        @Override
        public String toString() {
            return String.format("Output: %.3f -> %s", value, 
                scriptPubKey.substring(0, Math.min(15, scriptPubKey.length())));
        }
    }
    
    public Transaction(String senderPublicKey, String receiverPublicKey, double amount) {
        this.version = "1.0";
        this.senderPublicKey = senderPublicKey;
        this.timestamp = System.currentTimeMillis();
        this.inputs = new ArrayList<>();
        this.outputs = new ArrayList<>();
        
        // Calculer le hash de l'expéditeur avec SHA-256
        this.senderHash = calculateSHA256(senderPublicKey);
        
        // Créer les inputs (simplified - dans un vrai système, on récupère les UTXO)
        double inputAmount = 100.0;
        inputs.add(new TransactionInput("TX_INIT_" + senderPublicKey, 0, senderPublicKey, inputAmount));
        
        // Créer les outputs
        double fee = 0.001;
        double change = inputAmount - amount - fee;
        
        outputs.add(new TransactionOutput(amount, receiverPublicKey));      // Au destinataire
        outputs.add(new TransactionOutput(change, senderPublicKey));        // Change pour expéditeur
        outputs.add(new TransactionOutput(fee, "MINER_FEES"));              // Frais de minage
        
        // Calculer l'ID de la transaction
        this.transactionId = calculateTransactionId();
    }
    
    /**
     * Calculer le hash SHA-256 d'une chaîne
     */
    public static String calculateSHA256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 non disponible", e);
        }
    }
    
    /**
     * Convertir bytes en hexadécimal
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
    
    /**
     * Calculer l'ID de la transaction
     */
    private String calculateTransactionId() {
        StringBuilder data = new StringBuilder();
        data.append(version).append(senderPublicKey).append(senderHash).append(timestamp);
        for (TransactionInput input : inputs) {
            data.append(input.getPreviousTxId()).append(input.getOutputIndex());
        }
        String hash = calculateSHA256(data.toString());
        return "TX_" + hash.substring(0, 16);
    }
    
    /**
     * Signer la transaction avec la clé privée
     */
    public void signTransaction(PrivateKey privateKey) {
        try {
            Signature signatureAlgo = Signature.getInstance("SHA256withRSA");
            signatureAlgo.initSign(privateKey);
            
            // Données à signer
            String dataToSign = senderHash + timestamp + transactionId;
            signatureAlgo.update(dataToSign.getBytes(StandardCharsets.UTF_8));
            
            this.signature = signatureAlgo.sign();
            System.out.println("✓ Transaction signée avec succès");
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la signature", e);
        }
    }
    
    /**
     * Vérifier la signature de la transaction
     */
    public boolean verifySignature(PublicKey publicKey) {
        if (signature == null) {
            return false;
        }
        
        try {
            Signature signatureAlgo = Signature.getInstance("SHA256withRSA");
            signatureAlgo.initVerify(publicKey);
            
            String dataToSign = senderHash + timestamp + transactionId;
            signatureAlgo.update(dataToSign.getBytes(StandardCharsets.UTF_8));
            
            return signatureAlgo.verify(signature);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Valider la transaction
     */
    public boolean isValid() {
        // Vérifier que total inputs >= total outputs
        double totalInput = getTotalInput();
        double totalOutput = getTotalOutput();
        
        if (totalInput < totalOutput) {
            System.out.println("✗ Transaction invalide: inputs < outputs");
            return false;
        }
        
        // Vérifier la signature si elle existe
        if (signature != null) {
            // Dans un vrai système, on vérifierait avec la vraie clé publique
            return true;
        }
        
        return true;
    }
    
    /**
     * Calculer le total des inputs
     */
    public double getTotalInput() {
        return inputs.stream().mapToDouble(TransactionInput::getValue).sum();
    }
    
    /**
     * Calculer le total des outputs
     */
    public double getTotalOutput() {
        return outputs.stream().mapToDouble(TransactionOutput::getValue).sum();
    }
    
    /**
     * Obtenir le montant de la transaction (amount envoyé au destinataire)
     */
    public double getAmount() {
        for (TransactionOutput output : outputs) {
            if (!output.getScriptPubKey().equals("MINER_FEES") && 
                !output.getScriptPubKey().equals(senderPublicKey)) {
                return output.getValue();
            }
        }
        return 0.0;
    }
    
    /**
     * Obtenir la clé publique du destinataire
     */
    public String getReceiverPublicKey() {
        for (TransactionOutput output : outputs) {
            if (!output.getScriptPubKey().equals("MINER_FEES") && 
                !output.getScriptPubKey().equals(senderPublicKey)) {
                return output.getScriptPubKey();
            }
        }
        return "UNKNOWN";
    }
    
    // Getters
    public String getTransactionId() { return transactionId; }
    public String getVersion() { return version; }
    public String getSenderPublicKey() { return senderPublicKey; }
    public String getSenderHash() { return senderHash; }
    public long getTimestamp() { return timestamp; }
    public List<TransactionInput> getInputs() { return inputs; }
    public List<TransactionOutput> getOutputs() { return outputs; }
    public byte[] getSignature() { return signature; }
    
    /**
     * Affichage détaillé de la transaction
     */
    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔════════════════════════════════════════╗\n");
        sb.append("║        DÉTAILS DE LA TRANSACTION       ║\n");
        sb.append("╠════════════════════════════════════════╣\n");
        sb.append(String.format("║ ID: %s\n", transactionId));
        sb.append(String.format("║ Version: %s\n", version));
        sb.append(String.format("║ Expéditeur: %s\n", senderPublicKey));
        sb.append(String.format("║ Hash Expéditeur: %s...\n", senderHash.substring(0, 20)));
        sb.append(String.format("║ Timestamp: %s\n", new Date(timestamp)));
        sb.append(String.format("║ Signé: %s\n", signature != null ? "OUI" : "NON"));
        sb.append(String.format("║ Valide: %s\n", isValid() ? "VALIDE" : "INVALIDE"));
        
        sb.append(String.format("║ Inputs: %d\n", inputs.size()));
        for (TransactionInput input : inputs) {
            sb.append(String.format("║   %s\n", input));
        }
        
        sb.append(String.format("║ Outputs: %d\n", outputs.size()));
        for (TransactionOutput output : outputs) {
            sb.append(String.format("║   %s\n", output));
        }
        
        sb.append(String.format("║ Total Input: %.3f\n", getTotalInput()));
        sb.append(String.format("║ Total Output: %.3f\n", getTotalOutput()));
        sb.append("║ Frais Mineur: 0.001\n");
        sb.append("╚════════════════════════════════════════╝");
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        String senderDisplay = senderPublicKey.replace("PUBKEY_", "");
        String receiverDisplay = getReceiverPublicKey().replace("PUBKEY_", "");
        return String.format("%s | %s -> %s | %.2f", 
            transactionId, senderDisplay, receiverDisplay, getAmount());
    }
}