package repositories;

import entities.BaseEntity;
import entities.Transaction;
import entities.TransactionStatus;
import entities.TransferType;
import repositories.base.AbstractCrudRepository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepositoryImpl extends AbstractCrudRepository implements TransactionRepository {

    public TransactionRepositoryImpl(Connection connection) {
        super(connection);
    }

    @Override
    public List<BaseEntity> findAll() {
        List<BaseEntity> transactions = new ArrayList<>();
        try (var stmt = connection.prepareStatement("SELECT * FROM transactions")) {
            var rs = stmt.executeQuery();
            while (rs.next()) {
                Transaction tx = (Transaction) getBaseEntity(rs);
                tx.setId(rs.getInt("id"));
                transactions.add(tx);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return transactions;
    }

    @Override
    public void deleteById(Integer id) {
        try (var stmt = connection.prepareStatement("DELETE FROM transactions WHERE id = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public long count() {
        try (var stmt = connection.prepareStatement("SELECT COUNT(*) FROM transactions")) {
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean existsById(Integer id) {
        return findById(id) != null;
    }

    @Override
    protected BaseEntity getBaseEntity(ResultSet rs) {
        Transaction tx = new Transaction();
        try {
            tx.setId(rs.getInt("id"));
            tx.setSendercardId(rs.getInt("sender_card_id"));
            tx.setReceivercardId(rs.getInt("receiver_card_id"));
            tx.setAmount(rs.getDouble("amount"));
            tx.setTransferType(TransferType.valueOf(rs.getString("transfer_type")));
            tx.setStatus(TransactionStatus.valueOf(rs.getString("status")));
            Timestamp timestamp = rs.getTimestamp("created_at");
            if (timestamp != null) {
                tx.setTime(timestamp.toLocalDateTime());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return tx;
    }

    @Override
    public String getTableName() {
        return "transactions";
    }

    @Override
    public String[] getInsertColumns() {
        return new String[]{"sender_card_id", "receiver_card_id", "amount", "transfer_type", "status", "created_at"};
    }

    @Override
    protected void fillPreparedStatementForInsert(BaseEntity baseEntity) {
        try {
            Transaction tx = (Transaction) baseEntity;
            insertStatement.setInt(1, tx.getSendercardId());
            insertStatement.setInt(2, tx.getReceivercardId());
            insertStatement.setDouble(3, tx.getAmount());
            insertStatement.setString(4, tx.getTransferType().name());
            insertStatement.setString(5, tx.getStatus().name());
            insertStatement.setTimestamp(6, Timestamp.valueOf(tx.getTime()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String[] getUpdateColumns() {
        return getInsertColumns();
    }

    @Override
    protected void fillPreparedStatementForUpdate(BaseEntity baseEntity) {
        try {
            Transaction tx = (Transaction) baseEntity;
            updateStatement.setInt(1, tx.getSendercardId());
            updateStatement.setInt(2, tx.getReceivercardId());
            updateStatement.setDouble(3, tx.getAmount());
            updateStatement.setString(4, tx.getTransferType().name());
            updateStatement.setString(5, tx.getStatus().name());
            updateStatement.setTimestamp(6, Timestamp.valueOf(tx.getTime()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
