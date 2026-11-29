package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.User;

public interface UserDao {
    User findByLogin(String identifier) throws SQLException;

    User findById(long id) throws SQLException;

    long insert(User user) throws SQLException;

    void updateProfile(long id, String name, String phone) throws SQLException;

    void updatePassword(long id, String passwordHash) throws SQLException;

    long countAdmin(String query, String state) throws SQLException;

    List<User> findAdmin(String query, String state, int limit, int offset) throws SQLException;

    boolean setActiveAdmin(long targetUserId, long actorUserId, boolean active) throws SQLException;
}
