package Blockchain;

import java.util.ArrayList;

public class Blockchain {
    private ArrayList<Block> chain;
    private ArrayList<Transaction> pendingTransactions = new ArrayList<>();
    private int difficulty = 4;

    public Blockchain() {
        chain = new ArrayList<>();
        Block genesis = new Block("Genesis Block", "0");
        genesis.mineBlock(difficulty);
        chain.add(genesis);
    }

    public void addBlock(String data) {
        Block previousBlock = chain.get(chain.size() - 1);
        Block newBlock = new Block(data, previousBlock.getHash());
        newBlock.mineBlock(difficulty);
        chain.add(newBlock);
    }

    public void addTransaction(Transaction tx) {
        pendingTransactions.add(tx);
    }

    public void minePendingTransactions(String minerAddress) {
        Block block = new Block("Pending Transactions", chain.get(chain.size()-1).getHash());
        for (Transaction tx : pendingTransactions) {
            block.addTransaction(tx);
        }
        block.mineBlock(difficulty);
        chain.add(block);
        pendingTransactions.clear();

        // Reward miner
        Transaction rewardTx = new Transaction("SYSTEM", minerAddress, 50);
        pendingTransactions.add(rewardTx);
    }

    public boolean isChainValid() {
        for (int i = 1; i < chain.size(); i++) {
            Block currentBlock = chain.get(i);
            Block previousBlock = chain.get(i - 1);

            if (!currentBlock.getHash().equals(currentBlock.calculateHash())) return false;
            if (!currentBlock.getPreviousHash().equals(previousBlock.getHash())) return false;
        }
        return true;
    }

    public ArrayList<Block> getChain() {
        return chain;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Block block : chain) sb.append(block.toString()).append("\n\n");
        return sb.toString();
    }
}


