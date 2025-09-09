package Blockchain;

import java.util.UUID;
import java.util.Random;

public class Wallet {
    private String address;
    private float balance;

    public Wallet() {
        this.address = UUID.randomUUID().toString();
        this.balance = new Random().nextInt(101); // 0 to 100
    }

    public String getAddress() { return address; }
    public float getBalance() { return balance; }

    public void addBalance(float amount) { balance += amount; }
    public void subtractBalance(float amount) { balance -= amount; }

    public Transaction sendFunds(String recipient, float amount) {
        if (balance >= amount) {
            balance -= amount;
            return new Transaction(this.address, recipient, amount);
        } else {
            return null; // Not enough balance
        }
    }

    @Override
    public String toString() {
        return address;
    }
}


