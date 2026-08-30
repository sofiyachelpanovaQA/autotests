package api.steps;

import api.dao.TransactionDao;
import api.database.Condition;
import api.database.DBRequest;
import api.dao.UserDao;
import api.dao.AccountDao;
import api.configs.Config;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DataBaseSteps {

    @Getter
    @AllArgsConstructor
    public enum Tables {
        CUSTOMERS("customers"),
        ACCOUNTS("accounts"),
        TRANSACTIONS("transactions");
        private final String name;
    }

    @Getter
    @AllArgsConstructor
    public enum customersTableColumns {
        USERNAME("username"),
        ID("id"),
        ROLE("role");
        private final String name;
    }

    @Getter
    @AllArgsConstructor
    public enum accountsTableColumns {
        ACCOUNT_NUMBER("account_number"),
        ID("id"),
        CUSTOMER_ID("customer_id");
        private final String name;
    }

    @Getter
    @AllArgsConstructor
    public enum transactionsTableColumns {
        ID("id"),
        ACCOUNT_ID("account_id");
        private final String name;
    }

    public static UserDao getUserByUsername(String username) {
            return DBRequest.builder()
                    .requestType(DBRequest.RequestType.SELECT)
                    .table(Tables.CUSTOMERS.getName())
                    .where(Condition.equalTo(customersTableColumns.USERNAME.getName(), username))
                    .extractAs(UserDao.class);
    }

    public static UserDao getUserById(Long id) {
            return DBRequest.builder()
                    .requestType(DBRequest.RequestType.SELECT)
                    .table(Tables.CUSTOMERS.getName())
                    .where(Condition.equalTo(customersTableColumns.ID.getName(), id))
                    .extractAs(UserDao.class);
    }

    public static UserDao getUserByRole(String role) {
            return DBRequest.builder()
                    .requestType(DBRequest.RequestType.SELECT)
                    .table(Tables.CUSTOMERS.getName())
                    .where(Condition.equalTo(customersTableColumns.ROLE.getName(), role))
                    .extractAs(UserDao.class);
    }

    public static TransactionDao[] getTransactions(long accountId) {
        return DBRequest.builder()
                .requestType(DBRequest.RequestType.SELECT)
                .table(Tables.TRANSACTIONS.getName())
                .where(Condition.equalTo(transactionsTableColumns.ACCOUNT_ID.getName(), accountId))
                .extractAs(TransactionDao[].class);
    }

    public static AccountDao getAccountByAccountNumber(String accountNumber) {
            return DBRequest.builder()
                    .requestType(DBRequest.RequestType.SELECT)
                    .table(Tables.ACCOUNTS.getName())
                    .where(Condition.equalTo(accountsTableColumns.ACCOUNT_NUMBER.getName(), accountNumber))
                    .extractAs(AccountDao.class);
    }

    public static AccountDao getAccountById(Long id) {
            return DBRequest.builder()
                    .requestType(DBRequest.RequestType.SELECT)
                    .table(Tables.ACCOUNTS.getName())
                    .where(Condition.equalTo(accountsTableColumns.ID.getName(), id))
                    .extractAs(AccountDao.class);
    }

    public static AccountDao getAccountByCustomerId(Long customerId) {
            return DBRequest.builder()
                    .requestType(DBRequest.RequestType.SELECT)
                    .table(Tables.ACCOUNTS.getName())
                    .where(Condition.equalTo(accountsTableColumns.CUSTOMER_ID.getName(), customerId))
                    .extractAs(AccountDao.class);
    }

    public static int updateAccountBalance(Long accountId, Double newBalance) {
            try (Connection connection = DriverManager.getConnection(
                    Config.getProperty("db.url"),
                    Config.getProperty("db.username"),
                    Config.getProperty("db.password"))) {

                String sql = "UPDATE accounts SET balance = ? WHERE id = ?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setDouble(1, newBalance);
                    statement.setLong(2, accountId);
                    int rowsAffected = statement.executeUpdate();

                    if (rowsAffected == 0) {
                        throw new RuntimeException("No account found with ID: " + accountId);
                    }

                    return rowsAffected;
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to update account balance", e);
            }
    }
}