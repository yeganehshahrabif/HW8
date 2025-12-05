package entities;

import java.time.LocalDate;

public class BankCard extends BaseEntity {

    private Integer userId;
    private String cardNumber;
    private BankName bankName;
    private Double balance;
    private String cvv2;
    private LocalDate expDate;

    public BankCard() {}

    public BankCard(Integer userId, String cardNumber) {
        this.userId = userId;
        this.cardNumber = cardNumber;
    }

    public BankCard(Integer id, Integer userId, String cardNumber,
                    BankName bankName, Double balance, String cvv2, LocalDate expDate) {
        super(id);
        this.userId = userId;
        this.cardNumber = cardNumber;
        this.bankName = bankName;
        this.balance = balance;
        this.cvv2 = cvv2;
        this.expDate = expDate;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public BankName getBankName() {
        return bankName;
    }

    public void setBankName(BankName bankName) {
        this.bankName = bankName;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public String getCvv2() {
        return cvv2;
    }

    public void setCvv2(String cvv2) {
        this.cvv2 = cvv2;
    }

    public LocalDate getExpDate() {
        return expDate;
    }

    public void setExpDate(LocalDate expDate) {
        this.expDate = expDate;
    }

    @Override
    public String toString() {
        return "BankCard{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", cardNumber='" + cardNumber + '\'' +
                ", bankName=" + bankName +
                ", balance=" + balance +
                ", cvv2='" + cvv2 + '\'' +
                ", expDate=" + expDate +
                '}';
    }
}
