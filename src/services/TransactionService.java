package services;

import entities.*;
import repositories.BankCardRepository;
import repositories.TransactionRepository;

import java.time.LocalDateTime;
import java.util.List;

public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BankCardRepository bankCardRepository;

    public TransactionService(TransactionRepository transactionRepository, BankCardRepository bankCardRepository) {
        this.transactionRepository = transactionRepository;
        this.bankCardRepository = bankCardRepository;
    }

    public Transaction createTransaction(Integer senderCardId, Integer receiverCardId, double amount,
                                         TransferType transferType, int batchCount) {
        BankCard sender = (BankCard) bankCardRepository.findById(senderCardId);
        BankCard receiver = (BankCard) bankCardRepository.findById(receiverCardId);

        Transaction tx = new Transaction();
        tx.setSendercardId(senderCardId);
        tx.setReceivercardId(receiverCardId);
        tx.setAmount(amount);
        tx.setTransferType(transferType);
        tx.setTime(LocalDateTime.now());

        if (sender == null || receiver == null) {
            tx.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(tx);
            return tx;
        }

        if (!checkLimit(transferType, amount)) {
            tx.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(tx);
            return tx;
        }

        double fee = calculateFee(transferType, sender, receiver, amount, batchCount);
        double totalDebit = amount + fee;

        if (sender.getBalance() < totalDebit) {
            tx.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(tx);
            return tx;
        }

        sender.setBalance(sender.getBalance() - totalDebit);
        receiver.setBalance(receiver.getBalance() + amount);

        bankCardRepository.save(sender);
        bankCardRepository.save(receiver);

        tx.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(tx);
        return tx;
    }

    public List<Transaction> findAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(entity -> (Transaction) entity)
                .toList();
    }

    private boolean checkLimit(TransferType type, double amount) {
        switch (type) {
            case NORMAL: return amount <= 15_000_000;
            case PAYA_SINGLE:
            case PAYA_BATCH: return amount <= 50_000_000;
            case SATNA: return amount <= 200_000_000;
            default: return false;
        }
    }

    private double calculateFee(TransferType type, BankCard sender, BankCard receiver, double amount, int batchCount) {
        switch (type) {
            case NORMAL:
                if (sender.getBankName() == receiver.getBankName()) return 0;
                if (amount <= 10_000_000) return 720;
                double extraMillions = (amount - 10_000_000) / 1_000_000;
                return 720 + Math.ceil(extraMillions) * 100;
            case PAYA_SINGLE:
                return amount * 0.001;
            case PAYA_BATCH:
                if (batchCount <= 10) return 12_000;
                return 12_000 + (batchCount - 10) * 1_200;
            case SATNA:
                return amount * 0.002;
            default:
                return 0;
        }
    }
}
