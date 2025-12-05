package services;

import entities.BankCard;
import entities.BankName;
import repositories.BankCardRepository;

import java.time.LocalDate;
import java.util.List;

public class BankCardService {

    private final BankCardRepository bankCardRepository;

    public BankCardService(BankCardRepository bankCardRepository) {
        this.bankCardRepository = bankCardRepository;
    }

    public BankCard createCard(Integer userId, String cardNumber, BankName bankName, Double balance,
                               String cvv2, LocalDate expDate) {
        if (bankCardRepository.findByCardNumber(cardNumber) != null) {
            System.out.println("This BankCard already exists");
            return null;
        }

        BankCard card = new BankCard();
        card.setUserId(userId);
        card.setCardNumber(cardNumber);
        card.setBankName(bankName);
        card.setBalance(balance);
        card.setCvv2(cvv2);
        card.setExpDate(expDate);

        return (BankCard) bankCardRepository.save(card);
    }

    public BankCard findByCardNumber(String cardNumber) {
        return bankCardRepository.findByCardNumber(cardNumber);
    }

    public List<BankCard> findAllCards() {
        return bankCardRepository.findAll().stream()
                .map(entity -> (BankCard) entity)
                .toList();
    }
}
