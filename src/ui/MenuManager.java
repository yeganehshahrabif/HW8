package ui;

import entities.*;
import services.BankCardService;
import services.TransactionService;
import services.UserService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class MenuManager {

    private final UserService userService;
    private final BankCardService bankCardService;
    private final TransactionService transactionService;

    private User loggedInUser;
    private final Scanner scanner = new Scanner(System.in);

    public MenuManager(UserService userService, BankCardService bankCardService, TransactionService transactionService) {
        this.userService = userService;
        this.bankCardService = bankCardService;
        this.transactionService = transactionService;
    }

    public void start() {
        while (true) {
            if (loggedInUser == null) {
                showWelcomeMenu();
            } else {
                showUserMenu();
            }
        }
    }

    private void showWelcomeMenu() {
        System.out.println("\n=== Welcome ===");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("0. Exit");
        System.out.print("Choose: ");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "0" -> {
                System.out.println("Bye!");
                System.exit(0);
            }
            default -> System.out.println("Invalid choice!");
        }
    }

    private void register() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = userService.register(username, password);
        if (user != null) {
            System.out.println("Registration successful! Please login.");
        }
    }

    private void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = userService.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            loggedInUser = user;
            System.out.println("Login successful! Welcome, " + loggedInUser.getUsername());
        } else {
            System.out.println("Invalid username or password");
        }
    }

    private void showUserMenu() {
        System.out.println("\n=== User Menu ===");
        System.out.println("1. Create Bank Card");
        System.out.println("2. View My Cards");
        System.out.println("3. Transfer Money");
        System.out.println("4. View Transactions");
        System.out.println("0. Logout");
        System.out.print("Choose: ");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1" -> createBankCard();
            case "2" -> viewMyCards();
            case "3" -> transferMoney();
            case "4" -> viewTransactions();
            case "0" -> {
                loggedInUser = null;
                System.out.println("Logged out!");
            }
            default -> System.out.println("Invalid choice!");
        }
    }

    private void createBankCard() {
        System.out.print("Enter card number (16 digits): ");
        String cardNumber = scanner.nextLine();
        System.out.print("Enter CVV2 (3 digits): ");
        String cvv2 = scanner.nextLine();
        System.out.print("Enter expiration date (YYYY-MM-DD): ");
        String expDateStr = scanner.nextLine();
        System.out.print("Enter initial balance: ");
        double balance = Double.parseDouble(scanner.nextLine());

        System.out.println("Choose bank:");
        for (BankName bank : BankName.values()) {
            System.out.println((bank.ordinal() + 1) + ". " + bank);
        }
        int bankChoice = Integer.parseInt(scanner.nextLine());
        BankName bankName = BankName.values()[bankChoice - 1];

        BankCard card = bankCardService.createCard(
                loggedInUser.getId(),
                cardNumber,
                bankName,
                balance,
                cvv2,
                LocalDate.parse(expDateStr)
        );

        if (card != null) {
            System.out.println("Bank card created successfully!");
        }
    }

    private void viewMyCards() {
        List<BankCard> cards = bankCardService.findAllCards();
        System.out.println("\n=== My Cards ===");
        for (BankCard card : cards) {
            if (card.getUserId().equals(loggedInUser.getId())) {
                System.out.println(card);
            }
        }
    }

    private void transferMoney() {
        System.out.print("Enter sender card number: ");
        String senderNumber = scanner.nextLine();
        System.out.print("Enter receiver card number: ");
        String receiverNumber = scanner.nextLine();
        System.out.print("Enter amount: ");
        double amount = Double.parseDouble(scanner.nextLine());

        System.out.println("Choose transfer type:");
        for (TransferType type : TransferType.values()) {
            System.out.println((type.ordinal() + 1) + ". " + type);
        }
        int typeChoice = Integer.parseInt(scanner.nextLine());
        TransferType type = TransferType.values()[typeChoice - 1];

        int batchCount = 1;
        if (type == TransferType.PAYA_BATCH) {
            System.out.print("Enter batch count: ");
            batchCount = Integer.parseInt(scanner.nextLine());
        }

        BankCard senderCard = bankCardService.findByCardNumber(senderNumber);
        BankCard receiverCard = bankCardService.findByCardNumber(receiverNumber);

        if (senderCard == null || !senderCard.getUserId().equals(loggedInUser.getId())) {
            System.out.println("Invalid sender card!");
            return;
        }

        if (receiverCard == null) {
            System.out.println("Receiver card not found!");
            return;
        }

        Transaction tx = transactionService.createTransaction(senderCard.getId(), receiverCard.getId(), amount, type, batchCount);
        System.out.println("Transaction status: " + tx.getStatus());
    }

    private void viewTransactions() {
        List<Transaction> transactions = transactionService.findAllTransactions();
        System.out.println("\n=== Transactions ===");
        for (Transaction tx : transactions) {
            if (tx.getSendercardId().equals(loggedInUser.getId()) || tx.getReceivercardId().equals(loggedInUser.getId())) {
                System.out.println(tx);
            }
        }
    }
}
