# Blockchain Simulation Project

This project is a Java-based simulation of a Blockchain system, demonstrating core concepts such as blocks, transactions, wallets, mining (Proof of Work), and peer-to-peer communication using JADE agents. It also includes a modern Swing-based GUI for visualization.

## Features

-   **Blockchain Structure**: Implements a chain of blocks linked by hashes.
-   **Transactions**: Supports transaction creation, signing (RSA), and verification.
-   **Wallets**: Manages public/private keys and token balances.
-   **Mining**: Implements Proof of Work (PoW) with adjustable difficulty.
-   **Merkle Tree**: Uses Merkle Trees to efficiently summarize transactions in a block.
-   **P2P Network**: Simulates network nodes using JADE (Java Agent DEvelopment Framework).
-   **Modern UI**: A user-friendly interface to visualize the blockchain lifecycle step-by-step.

## Project Structure

The source code is located in `src/` and consists of the following main classes:

-   **`Block.java`**: Defines the block structure (index, timestamp, previous hash, Merkle root, nonce). Handles hash calculation and mining.
-   **`Transaction.java`**: Defines transactions with inputs, outputs, and signatures. Handles SHA-256 hashing and RSA signing/verification.
-   **`Wallet.java`**: Manages user identity (keys) and balance. Creates and signs transactions.
-   **`BlockchainNodeAgent.java`**: A JADE agent representing a node in the network. Handles broadcasting and receiving blocks/transactions.
-   **`ModernBlockchainUI.java`**: The main entry point for the graphical interface. Orchestrates the simulation steps.

## How to Run

1.  **Prerequisites**: Java Development Kit (JDK) installed.
2.  **Compile**: Compile the Java files in the `src` directory.
3.  **Run UI**: Execute the `ModernBlockchainUI` class to start the visual simulation.
    ```bash
    java ModernBlockchainUI
    ```
    (Note: Ensure dependencies like JADE are in the classpath if running the agent-based part, though the UI simulation runs independently for demonstration).

## Simulation Steps (UI)

The UI guides you through a typical blockchain workflow:
1.  **Create Transaction**: Generate a signed transaction from Node A to Node B.
2.  **Broadcast Transaction**: Simulate network propagation and update balances.
3.  **Create Block**: Package the transaction into a new block.
4.  **Prepare Block**: Calculate the Merkle Root.
5.  **Mine Block**: Perform Proof of Work to find a valid nonce.
6.  **Display Blockchain**: Show the updated chain and verify its integrity.
