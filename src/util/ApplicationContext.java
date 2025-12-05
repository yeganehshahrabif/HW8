package util;

import repositories.*;
import repositories.base.CrudRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ApplicationContext {

    private static ApplicationContext CTX;

    private Connection connection;

    private UserRepository userRepository;
    private BankCardRepository bankCardRepository;
    private TransactionRepository transactionRepository;

    private ApplicationContext() {}

    public static ApplicationContext getInstance() {
        if (CTX == null) {
            CTX = new ApplicationContext();
        }
        return CTX;
    }

    public Connection getConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(
                        ApplicationProperties.DATABASE_URL,
                        ApplicationProperties.DATABASE_USER,
                        ApplicationProperties.DATABASE_PASSWORD
                );
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return connection;
    }

    public UserRepository getUserRepository() {
        if (userRepository == null) {
            userRepository = new UserRepositoryImpl(getConnection());
        }
        return userRepository;
    }

    public BankCardRepository getBankCardRepository() {
        if (bankCardRepository == null) {
            bankCardRepository = new BankCardRepositoryImpl(getConnection());
        }
        return bankCardRepository;
    }

    public TransactionRepository getTransactionRepository() {
        if (transactionRepository == null) {
            transactionRepository = new TransactionRepositoryImpl(getConnection());
        }
        return transactionRepository;
    }
}
