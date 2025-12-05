package repositories.base;

import entities.BaseEntity;

import java.sql.*;
import java.util.Arrays;
import java.util.Objects;

public abstract class AbstractCrudRepository implements CrudRepository {

    protected static final String QUERY_DELIMITER = ",";

    protected final Connection connection;

    protected PreparedStatement findByIdStatement;
    protected PreparedStatement insertStatement;
    protected PreparedStatement updateStatement;

    protected AbstractCrudRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public BaseEntity save(BaseEntity entity) {
        if (Objects.isNull(entity.getId())) {
            return insert(entity);
        } else {
            return update(entity);
        }
    }

    @Override
    public BaseEntity findById(Integer id) {
        try {
            PreparedStatement statement = getFindByIdStatement();
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                BaseEntity entity = getBaseEntity(resultSet);
                entity.setId(resultSet.getInt(1));
                return entity;
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    protected PreparedStatement getFindByIdStatement() {
        if (findByIdStatement == null) {
            try {
                findByIdStatement = connection.prepareStatement(
                        "SELECT * FROM " + getTableName() + " WHERE id = ?"
                );
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return findByIdStatement;
    }

    private BaseEntity insert(BaseEntity entity) {
        PreparedStatement statement = getInsertStatement();
        try {
            fillPreparedStatementForInsert(entity);
            statement.executeUpdate();
            ResultSet resultSet = statement.getGeneratedKeys();
            if (resultSet.next()) {
                entity.setId(resultSet.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return entity;
    }

    private BaseEntity update(BaseEntity entity) {
        PreparedStatement statement = getUpdateStatement();
        try {
            fillPreparedStatementForUpdate(entity);
            statement.setInt(getUpdateColumns().length + 1, entity.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return entity;
    }

    protected PreparedStatement getInsertStatement() {
        if (Objects.isNull(insertStatement)) {
            try {
                String[] columns = getInsertColumns();
                String[] placeholders = new String[columns.length];
                Arrays.fill(placeholders, "?");
                insertStatement = connection.prepareStatement(
                        "INSERT INTO " + getTableName() +
                                " (" + String.join(QUERY_DELIMITER, columns) + ")" +
                                " VALUES (" + String.join(QUERY_DELIMITER, placeholders) + ")",
                        Statement.RETURN_GENERATED_KEYS
                );
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return insertStatement;
    }

    protected PreparedStatement getUpdateStatement() {
        if (Objects.isNull(updateStatement)) {
            try {
                String[] columns = getUpdateColumns();
                String[] assignments = new String[columns.length];
                for (int i = 0; i < columns.length; i++) {
                    assignments[i] = columns[i] + " = ?";
                }
                updateStatement = connection.prepareStatement(
                        "UPDATE " + getTableName() + " SET " + String.join(QUERY_DELIMITER, assignments) + " WHERE id = ?",
                        Statement.RETURN_GENERATED_KEYS
                );
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return updateStatement;
    }

    protected abstract BaseEntity getBaseEntity(ResultSet resultSet) throws SQLException;

    protected abstract String getTableName();

    protected abstract String[] getInsertColumns();

    protected abstract void fillPreparedStatementForInsert(BaseEntity entity) throws SQLException;

    protected abstract String[] getUpdateColumns();

    protected abstract void fillPreparedStatementForUpdate(BaseEntity entity) throws SQLException;
}
