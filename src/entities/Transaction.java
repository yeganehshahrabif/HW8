package entities;

import java.time.LocalDateTime;

public class Transaction extends BaseEntity {
    private Integer sendercardId;
    private Integer receivercardId;
    private double amount;
    private TransferType transferType;
    private TransactionStatus status;
    private LocalDateTime time;

    public Transaction() {}

    public Transaction(Integer id, Integer sendercardId, Integer receivercardId, double amount, TransferType transferType,
                       TransactionStatus status, LocalDateTime time) {
        super(id);
        this.sendercardId = sendercardId;
        this.receivercardId = receivercardId;
        this.amount = amount;
        this.transferType = transferType;
        this.status = status;
        this.time = time;
    }

    public Integer getSendercardId() {
        return sendercardId;
    }

    public void setSendercardId(Integer sendercardId) {
        this.sendercardId = sendercardId;
    }

    public Integer getReceivercardId() {
        return receivercardId;
    }

    public void setReceivercardId(Integer receivercardId) {
        this.receivercardId = receivercardId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public TransferType getTransferType() {
        return transferType;
    }

    public void setTransferType(TransferType transferType) {
        this.transferType = transferType;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + getId() +
                ", sendercardId=" + sendercardId +
                ", receivercardId=" + receivercardId +
                ", amount=" + amount +
                ", transferType=" + transferType +
                ", status=" + status +
                ", time=" + time +
                '}';
    }
}
