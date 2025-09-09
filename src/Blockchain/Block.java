package Blockchain;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Date;

public class Block {
    private String hash;
    private String previousHash;
    private String data; // optional text
    private long timeStamp;
    private int nonce;
    private ArrayList<Transaction> transactions = new ArrayList<>();

    public Block(String data, String previousHash) {
        this.data = data;
        this.previousHash = previousHash;
        this.timeStamp = new Date().getTime();
        this.nonce = 0;
        this.hash = calculateHash();
    }

    public void addTransaction(Transaction tx) {
        transactions.add(tx);
    }

    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    public String calculateHash() {
        StringBuilder txData = new StringBuilder();
        for (Transaction tx : transactions) {
            txData.append(tx.toString());
        }
        String input = previousHash + Long.toString(timeStamp) + Integer.toString(nonce) + data + txData;
        return applySha256(input);
    }

    public void mineBlock(int difficulty) {
        String target = new String(new char[difficulty]).replace('\0', '0');
        while (!hash.substring(0, difficulty).equals(target)) {
            nonce++;
            hash = calculateHash();
        }
        System.out.println("Block mined: " + hash);
    }

    public String getHash() { return hash; }
    public String getPreviousHash() { return previousHash; }

    @Override
    public String toString() {
        return "Block {" +
               "\n  Data = '" + data + '\'' +
               ",\n  Transactions = " + transactions +
               ",\n  Hash = '" + hash + '\'' +
               ",\n  PreviousHash = '" + previousHash + '\'' +
               ",\n  TimeStamp = " + timeStamp +
               ",\n  Nonce = " + nonce +
               "\n}";
    }

    public static String applySha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}


