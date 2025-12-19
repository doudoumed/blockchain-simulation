# Blockchain Simulation System

---


### Students:
- **DOUDOU Mohamed**
- **KHELAS Ouail**
- **FERRANI Houssem**

### Supervised by:
**Dr. BOUKHARROU R.**

---

# Project Report: Blockchain Simulation System

## 1. Introduction
### 1.1 Project Overview
This project is a comprehensive simulation of a Blockchain system developed in Java. It demonstrates the fundamental principles of decentralized ledger technology, including block creation, transaction management, cryptographic security, and consensus mechanisms. The system is designed to provide a practical understanding of how cryptocurrencies like Bitcoin operate under the hood.

### 1.2 Objectives
The primary objectives of this project are:
- To implement a functional Blockchain data structure.
- To simulate secure transactions using asymmetric cryptography (RSA).
- To implement a Proof of Work (PoW) consensus algorithm (Mining).
- To demonstrate data integrity using Merkle Trees and SHA-256 hashing.
- To provide a visual representation of the blockchain lifecycle through a Graphical User Interface (GUI).
- To simulate a peer-to-peer network environment using JADE agents.

### 1.3 Key Concepts
- **Blockchain**: A distributed database that maintains a continuously growing list of records, called blocks, secured from tampering and revision.
- **Cryptography**: Use of SHA-256 for hashing and RSA for digital signatures to ensure data integrity and authentication.
- **Proof of Work**: A consensus mechanism that requires members of a network to expend effort solving an arbitrary mathematical puzzle to prevent gaming the system.

## 2. System Architecture
### 2.1 High-Level Design
The system is built upon a modular architecture separating the core blockchain logic from the user interface and network simulation.

- **Core Layer**: Contains the fundamental classes (`Block`, `Transaction`, `Wallet`) that define the data structures and business logic.
- **Agent Layer**: Utilizes the JADE (Java Agent DEvelopment Framework) to simulate network nodes (`BlockchainNodeAgent`) that can communicate, broadcast transactions, and propagate blocks.
- **Presentation Layer**: A Swing-based GUI (`ModernBlockchainUI`) that allows users to interact with the system, visualize the blockchain state, and trigger events like transaction creation and mining.

### 2.2 Technologies Used
- **Language**: Java (JDK 8+)
- **GUI Framework**: Java Swing (with custom modern styling)
- **Agent Framework**: JADE (for multi-agent system simulation)
- **Security**: Java Security API (java.security) for RSA and SHA-256.

## 3. Class Design & Diagram
### 3.1 Class Diagram
The following diagram illustrates the relationships between the core classes, their attributes, and methods.

![Class Diagram](class_diagram.png)

### 3.2 Class Descriptions
- **Block**: The fundamental unit of the blockchain. It encapsulates a list of transactions and links to the previous block via `previousHash`. It includes the `mineBlock` method which implements the Proof of Work algorithm by incrementing the nonce until the hash meets the difficulty target.
- **Transaction**: Represents the transfer of value. It uses `TransactionInput` and `TransactionOutput` to model the flow of funds (UTXO model simplified). It ensures security through `signTransaction` (using the sender's private key) and `verifySignature` (using the sender's public key).
- **Wallet**: Acts as the user's interface to the blockchain. It holds the RSA KeyPair. The `createTransaction` method initiates a transfer, ensuring the user has sufficient balance and signing the request.

## 4. Implementation Details
### 4.1 Cryptographic Security
The system employs robust cryptographic standards:
- **Hashing**: SHA-256 is used to generate unique identifiers for blocks and transactions. This ensures that any modification to the data changes the hash, alerting the network to tampering.
- **Digital Signatures**: RSA encryption is used. A transaction is signed with the sender's private key. Any node can verify this signature using the sender's public key, proving authenticity and non-repudiation.

### 4.2 The Mining Process (Proof of Work)
Mining is simulated in the `Block.mineBlock()` method.
1. **Target**: A difficulty target is defined (e.g., hash must start with "00").
2. **Nonce**: A counter (nonce) is initialized to 0.
3. **Loop**: The system calculates the hash of the block (index + timestamp + data + previousHash + nonce).
4. **Check**: If the hash meets the target, the block is mined. If not, the nonce is incremented, and the hash is recalculated. This process requires computational power, securing the network against spam and rewriting history.

### 4.3 Merkle Tree
To efficiently verify the integrity of transactions within a block, a Merkle Tree is constructed.
- All transaction hashes are paired and hashed together recursively until a single root hash remains: the Merkle Root.
- This root is included in the block header. If a single transaction changes, the Merkle Root changes, invalidating the block.

### 4.4 Peer-to-Peer Simulation
The `BlockchainNodeAgent` class uses JADE behaviors (`CyclicBehaviour`) to listen for incoming messages.
- **Broadcasting**: When a node creates a transaction or mines a block, it broadcasts it to all other agents in the "blockchain-node" service directory.
- **Consensus**: Nodes validate received blocks before adding them to their local chain, ensuring all nodes agree on the state of the ledger.

## 5. Conclusion
### 5.1 Summary
This project successfully implements a functional blockchain simulation. It covers the complete lifecycle of a cryptocurrency system: from wallet creation and transaction signing to block mining and chain validation. The inclusion of a graphical interface makes abstract concepts concrete and interactive.

### 5.2 Achievements
- **Security**: Implemented real cryptographic signing and verification.
- **Integrity**: Successfully used Merkle Trees and Hash linking to secure the chain.
- **Visualization**: Created a modern, step-by-step UI to demonstrate the internal workings.

### 5.3 Future Work
- **Dynamic Difficulty**: Implement an algorithm to adjust mining difficulty based on network hashrate.
- **UTXO Set**: Implement a full Unspent Transaction Output database for more efficient balance calculation.
- **P2P Networking**: Replace JADE with raw Sockets or WebSockets for a standalone network implementation.

---
*Report generated on 2025-12-16*
