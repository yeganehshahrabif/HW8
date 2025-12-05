package repositories;

import entities.BaseEntity;
import entities.BankCard;
import entities.BankName;
import repositories.base.AbstractCrudRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BankCardRepositoryImpl extends AbstractCrudRepository implements BankCardRepository {

    public BankCardRepositoryImpl(Connection connection) {
        super(connection);
    }

    @Override
    public BankCard findByCardNumber(String cardNumber) {
        String sql = "SELECT * FROM bank_cards WHERE card_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, cardNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return (BankCard) getBaseEntity(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<BaseEntity> findAll() {
        List<BaseEntity> cards = new ArrayList<>();
        String sql = "SELECT * FROM bank_cards";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                cards.add(getBaseEntity(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return cards;
    }

    @Override
    public void deleteById(Integer id) {
        String sql = "DELETE FROM bank_cards WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM bank_cards";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getLong(1);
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
    protected BaseEntity getBaseEntity(ResultSet rs) throws SQLException {
        BankCard card = new BankCard();
        card.setId(rs.getInt("id"));
        card.setUserId(rs.getInt("user_id"));
        card.setCardNumber(rs.getString("card_number"));
        card.setBankName(BankName.valueOf(rs.getString("bank_name")));
        card.setBalance(rs.getDouble("balance"));
        card.setCvv2(rs.getString("cvv2"));
        card.setExpDate(rs.getDate("exp_date").toLocalDate());
        return card;
    }

    @Override
    public String getTableName() {
        return "bank_cards";
    }

    @Override
    public String[] getInsertColumns() {
        return new String[]{"user_id", "card_number", "bank_name", "balance", "cvv2", "exp_date"};
    }

    @Override
    protected void fillPreparedStatementForInsert(BaseEntity entity) throws SQLException {
        BankCard card = (BankCard) entity;
        PreparedStatement stmt = getInsertStatement();
        stmt.setInt(1, card.getUserId());
        stmt.setString(2, card.getCardNumber());
        stmt.setString(3, card.getBankName().name());
        stmt.setDouble(4, card.getBalance());
        stmt.setString(5, card.getCvv2());
        stmt.setDate(6, java.sql.Date.valueOf(card.getExpDate()));
    }

    @Override
    public String[] getUpdateColumns() {
        return getInsertColumns();
    }

    @Override
    protected void fillPreparedStatementForUpdate(BaseEntity entity) throws SQLException {
        BankCard card = (BankCard) entity;
        PreparedStatement stmt = getUpdateStatement();
        stmt.setInt(1, card.getUserId());
        stmt.setString(2, card.getCardNumber());
        stmt.setString(3, card.getBankName().name());
        stmt.setDouble(4, card.getBalance());
        stmt.setString(5, card.getCvv2());
        stmt.setDate(6, java.sql.Date.valueOf(card.getExpDate()));
    }
}
