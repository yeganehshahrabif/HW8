package repositories;

import entities.BaseEntity;
import entities.User;
import repositories.base.AbstractCrudRepository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserRepositoryImpl extends AbstractCrudRepository implements UserRepository {

    public UserRepositoryImpl(Connection connection) {
        super(connection);
    }

    @Override
    public User findByUsername(String username) {
        try (var stmt = connection.prepareStatement(
                "SELECT * FROM users WHERE username = ?"
        )) {
            stmt.setString(1, username);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                User user = (User) getBaseEntity(rs);
                user.setId(rs.getInt("id"));
                return user;
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<BaseEntity> findAll() {
        List<BaseEntity> users = new ArrayList<>();
        try (var stmt = connection.prepareStatement("SELECT * FROM users")) {
            var rs = stmt.executeQuery();
            while (rs.next()) {
                User user = (User) getBaseEntity(rs);
                user.setId(rs.getInt("id"));
                users.add(user);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return users;
    }

    @Override
    public void deleteById(Integer id) {
        try (var stmt = connection.prepareStatement("DELETE FROM users WHERE id = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public long count() {
        try (var stmt = connection.prepareStatement("SELECT COUNT(*) FROM users")) {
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
    protected BaseEntity getBaseEntity(ResultSet resultSet) {
        User user = new User();
        try {
            user.setId(resultSet.getInt("id"));
            user.setUsername(resultSet.getString("username"));
            user.setPassword(resultSet.getString("password"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return user;
    }

    @Override
    public String getTableName() {
        return "users";
    }

    @Override
    public String[] getInsertColumns() {
        return new String[]{"username", "password"};
    }

    @Override
    protected void fillPreparedStatementForInsert(BaseEntity baseEntity) {
        try {
            User user = (User) baseEntity;
            insertStatement.setString(1, user.getUsername());
            insertStatement.setString(2, user.getPassword());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected String[] getUpdateColumns() {
        return getInsertColumns();
    }

    @Override
    protected void fillPreparedStatementForUpdate(BaseEntity baseEntity) {
        try {
            User user = (User) baseEntity;
            updateStatement.setString(1, user.getUsername());
            updateStatement.setString(2, user.getPassword());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
