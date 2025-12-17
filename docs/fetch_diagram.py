import base64
import urllib.request
import sys

mermaid_code = """classDiagram
    class Block {
        -int index
        -int version
        -long timestamp
        -String previousHash
        -String merkleRoot
        -int nonce
        -String target
        -String blockHash
        -List~Transaction~ transactions
        +Block(int index, String previousHash)
        +calculateHash() String
        +calculateMerkleRoot() String
        +addTransaction(Transaction tx) void
        +mineBlock(int difficulty) void
        +isValid() boolean
    }

    class Transaction {
        -String transactionId
        -String senderPublicKey
        -String senderHash
        -long timestamp
        -List~TransactionInput~ inputs
        -List~TransactionOutput~ outputs
        -byte[] signature
        +Transaction(String from, String to, double amount)
        +calculateTransactionId() String
        +signTransaction(PrivateKey key) void
        +verifySignature(PublicKey key) boolean
        +isValid() boolean
    }

    class TransactionInput {
        -String previousTxId
        -int outputIndex
        -String scriptSig
        -double value
        +TransactionInput(...)
    }

    class TransactionOutput {
        -double value
        -String scriptPubKey
        -boolean spent
        +TransactionOutput(...)
    }

    class Wallet {
        -String owner
        -double balance
        -KeyPair keyPair
        -String publicKeyString
        +Wallet(String owner, double balance)
        +generateKeyPair() void
        +sendTokens(double amount) boolean
        +createTransaction(String to, double amount) Transaction
    }

    class BlockchainNodeAgent {
        -Wallet wallet
        -List~Block~ blockchain
        -List~Transaction~ pendingTransactions
        +setup() void
        +createGenesisBlock() void
        +broadcastTransaction(Transaction tx) void
        +mineBlock(Block block, int difficulty) void
    }

    class ModernBlockchainUI {
        -Wallet walletA
        -Wallet walletB
        -List~Block~ blockchain
        +main(String[] args)
        +step1CreateTransaction()
        +step5MineBlock()
    }

    Block "1" *-- "*" Transaction : contains
    Transaction "1" *-- "*" TransactionInput : has
    Transaction "1" *-- "*" TransactionOutput : has
    Wallet "1" ..> "*" Transaction : creates
    BlockchainNodeAgent "1" *-- "1" Wallet : owns
    BlockchainNodeAgent "1" *-- "*" Block : maintains
    ModernBlockchainUI ..> Block : visualizes
    ModernBlockchainUI "1" *-- "2" Wallet : manages"""

encoded_string = base64.b64encode(mermaid_code.encode('utf-8')).decode('utf-8')
url = f"https://mermaid.ink/img/{encoded_string}"

print(f"Fetching from: {url}")

try:
    with urllib.request.urlopen(url) as response:
        if response.status == 200:
            with open('docs/class_diagram.png', 'wb') as f:
                f.write(response.read())
            print("Successfully saved to docs/class_diagram.png")
        else:
            print(f"Failed to fetch image. Status code: {response.status}")
except Exception as e:
    print(f"Error: {e}")
