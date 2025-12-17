import java.io.Serializable;

public class Output implements Serializable {
    private double value;          // Montant à transférer
    private String scriptPubKey;   // Clé publique du bénéficiaire
    
    public Output(double value, String scriptPubKey) {
        this.value = value;
        this.scriptPubKey = scriptPubKey;
    }
    
    public double getValue() { return value; }
    public String getScriptPubKey() { return scriptPubKey; }
    
    @Override
    public String toString() {
        return "Output[" + value + " -> " + scriptPubKey.substring(0, 8) + "...]";
    }
}