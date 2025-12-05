package ui;

import services.BankCardService;
import services.TransactionService;
import services.UserService;
import util.ApplicationContext;
import util.DatabaseInitializer;

public class Main {
    public static void main(String[] args) {

        var connection = ApplicationContext.getInstance().getConnection();

        DatabaseInitializer.initialize(connection);

        UserService userService = new UserService(ApplicationContext.getInstance().getUserRepository());
        BankCardService bankCardService = new BankCardService(ApplicationContext.getInstance().getBankCardRepository());
        TransactionService transactionService = new TransactionService(
                ApplicationContext.getInstance().getTransactionRepository(),
                ApplicationContext.getInstance().getBankCardRepository()
        );

        MenuManager menuManager = new MenuManager(userService, bankCardService, transactionService);
        menuManager.start();
    }
}
