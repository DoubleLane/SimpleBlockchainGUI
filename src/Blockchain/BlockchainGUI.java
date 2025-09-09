package Blockchain;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class BlockchainGUI extends JFrame {
    private JTextArea displayArea;
    private Blockchain blockchain;
    private ArrayList<Wallet> wallets;

    public BlockchainGUI() {
        blockchain = new Blockchain();
        wallets = new ArrayList<>();
        wallets.add(new Wallet());
        wallets.add(new Wallet());

        setTitle("Simple Blockchain GUI");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(displayArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(2, 4, 5, 5)); // 2 rows, 4 columns

        JButton addBlockButton = new JButton("Add Block");
        JButton viewButton = new JButton("View Blockchain");
        JButton validateButton = new JButton("Validate Blockchain");
        JButton sendTxButton = new JButton("Send Transaction");
        JButton mineTxButton = new JButton("Mine Pending Transactions");
        JButton createWalletButton = new JButton("Create Wallet");
        JButton checkBalanceButton = new JButton("Check Wallet Balance");

        buttonPanel.add(addBlockButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(validateButton);
        buttonPanel.add(sendTxButton);
        buttonPanel.add(mineTxButton);
        buttonPanel.add(createWalletButton);
        buttonPanel.add(checkBalanceButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add Block
        addBlockButton.addActionListener(e -> {
            String data = JOptionPane.showInputDialog("Enter block data:");
            if (data != null && !data.trim().isEmpty()) {
                blockchain.addBlock(data);
                displayArea.append("Block added: " + data + "\n");
            }
        });

        // View Blockchain
        viewButton.addActionListener(e -> displayArea.setText(blockchain.toString()));

        // Validate Blockchain
        validateButton.addActionListener(e -> {
            boolean valid = blockchain.isChainValid();
            displayArea.append("Blockchain valid? " + valid + "\n");
        });

        // Send Transaction
        sendTxButton.addActionListener(e -> {
            if (wallets.size() < 2) {
                JOptionPane.showMessageDialog(this, "Need at least 2 wallets to send transactions.");
                return;
            }

            String[] walletAddresses = wallets.stream().map(Wallet::getAddress).toArray(String[]::new);

            String senderAddr = (String) JOptionPane.showInputDialog(this, "Select sender", "Wallets",
                    JOptionPane.PLAIN_MESSAGE, null, walletAddresses, walletAddresses[0]);
            String recipientAddr = (String) JOptionPane.showInputDialog(this, "Select recipient", "Wallets",
                    JOptionPane.PLAIN_MESSAGE, null, walletAddresses, walletAddresses[1]);

            Wallet senderWallet = wallets.stream().filter(w -> w.getAddress().equals(senderAddr)).findFirst().orElse(null);

            if (senderWallet == null || senderWallet.getBalance() <= 0) {
                JOptionPane.showMessageDialog(this, "Selected wallet has zero balance and cannot send funds.");
                return;
            }

            String amountStr = JOptionPane.showInputDialog("Enter amount:");

            if (senderAddr != null && recipientAddr != null && amountStr != null) {
                try {
                    float amount = Float.parseFloat(amountStr);
                    if (amount <= 0 || amount > senderWallet.getBalance()) {
                        JOptionPane.showMessageDialog(this, "Invalid amount. Sender balance: " + senderWallet.getBalance());
                        return;
                    }

                    // Deduct balance and create transaction
                    Transaction tx = senderWallet.sendFunds(recipientAddr, amount);
                    blockchain.addTransaction(tx);
                    displayArea.append("Transaction added: " + tx + "\n");

                    // Display updated balances
                    displayArea.append("Wallet balances after transaction:\n");
                    for (Wallet w : wallets) {
                        displayArea.append(w.getAddress() + " : " + w.getBalance() + "\n");
                    }
                    displayArea.append("\n");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid amount");
                }
            }
        });

        // Mine Pending Transactions
        mineTxButton.addActionListener(e -> {
            if (wallets.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No wallets available to receive mining rewards.");
                return;
            }
            String[] walletAddresses = wallets.stream().map(Wallet::getAddress).toArray(String[]::new);
            String miner = (String) JOptionPane.showInputDialog(this, "Select wallet to receive mining rewards",
                    "Miner Wallet", JOptionPane.PLAIN_MESSAGE, null, walletAddresses, walletAddresses[0]);

            if (miner != null) {
                blockchain.minePendingTransactions(miner);
                displayArea.append("Pending transactions mined. Reward sent to " + miner + "\n");

                // Display updated balances
                displayArea.append("Wallet balances after mining:\n");
                for (Wallet w : wallets) {
                    displayArea.append(w.getAddress() + " : " + w.getBalance() + "\n");
                }
                displayArea.append("\n");
            }
        });

        // Create Wallet
        createWalletButton.addActionListener(e -> {
            Wallet newWallet = new Wallet();
            wallets.add(newWallet);
            displayArea.append("New wallet created: " + newWallet.getAddress() + " | Balance: " + newWallet.getBalance() + "\n");
        });

        // Check Wallet Balance
        checkBalanceButton.addActionListener(e -> {
            if (wallets.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No wallets available.");
                return;
            }
            String[] walletAddresses = wallets.stream().map(Wallet::getAddress).toArray(String[]::new);
            String selectedWallet = (String) JOptionPane.showInputDialog(this, "Select wallet", "Wallets",
                    JOptionPane.PLAIN_MESSAGE, null, walletAddresses, walletAddresses[0]);

            if (selectedWallet != null) {
                Wallet w = wallets.stream().filter(wallet -> wallet.getAddress().equals(selectedWallet)).findFirst().get();
                displayArea.append("Wallet " + w.getAddress() + " balance: " + w.getBalance() + "\n");
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlockchainGUI().setVisible(true));
    }
}

