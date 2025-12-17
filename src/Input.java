import java.io.Serializable;

public class Input implements Serializable {
    private String previousTx;  // ID de la transaction précédente
    private int index;          // Position dans la liste des outputs
    private String scriptSig;   // Clé publique du propriétaire
    
    public Input(String previousTx, int index, String scriptSig) {
        this.previousTx = previousTx;
        this.index = index;
        this.scriptSig = scriptSig;
    }
    
    public String getPreviousTx() { return previousTx; }
    public int getIndex() { return index; }
    public String getScriptSig() { return scriptSig; }
    
    @Override
    public String toString() {
        return "Input[" + previousTx + ":" + index + "]";
    }
}
