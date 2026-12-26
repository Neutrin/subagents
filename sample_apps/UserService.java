import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Sample JDBC helper for connecting to a database and managing users.
 * Update DB_URL, DB_USER, and DB_PASSWORD before running against a real database.
 */
public class UserService {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/appdb";
    private static final String DB_USER = "appuser";
    private static final String DB_PASSWORD = "changeme";

    private static final String CREATE_USERS_TABLE =
            "CREATE TABLE IF NOT EXISTS users ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT, "
                    + "username VARCHAR(100) NOT NULL UNIQUE, "
                    + "email VARCHAR(255) NOT NULL, "
                    + "password VARCHAR(255) NOT NULL"
                    + ")";

    private static final String ADD_USER_QUERY =
            "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";

    private static final String REMOVE_USER_QUERY =
            "DELETE FROM users WHERE id = ?";

    private static final String DELETE_USER_QUERY =
            "DELETE FROM users WHERE username = ?";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public static void createUsersTable(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_USERS_TABLE);
        }
    }

    public static int addUser(Connection connection, String username, String email, String password)
            throws SQLException {
        try (PreparedStatement statement =
                     connection.prepareStatement(ADD_USER_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, email);
            statement.setString(3, password);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public static int removeUser(Connection connection, int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(REMOVE_USER_QUERY)) {
            statement.setInt(1, userId);
            return statement.executeUpdate();
        }
    }

    public static int deleteUser(Connection connection, String username) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE_USER_QUERY)) {
            statement.setString(1, username);
            return statement.executeUpdate();
        }
    }

    public static void main(String[] args) {
        try (Connection connection = connect()) {
            createUsersTable(connection);

            int userId = addUser(connection, "alice", "alice@example.com", "secret123");
            System.out.println("Added user with id: " + userId);

            int removed = removeUser(connection, userId);
            System.out.println("Removed rows by id: " + removed);

            addUser(connection, "bob", "bob@example.com", "secret456");
            int deleted = deleteUser(connection, "bob");
            System.out.println("Deleted rows by username: " + deleted);
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
