import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Shared Oracle connection settings for the legacy servlet application. */
public final class Database {
	private Database() { }

	public static Connection connect() throws SQLException, ClassNotFoundException {
		String url = setting("BANK_DB_URL", "jdbc:oracle:thin:@localhost:1522:xe");
		String user = setting("BANK_DB_USER", null);
		String password = setting("BANK_DB_PASSWORD", null);
		if (user == null || password == null) {
			throw new SQLException("Set BANK_DB_USER and BANK_DB_PASSWORD before starting Tomcat.");
		}
		Class.forName("oracle.jdbc.driver.OracleDriver");
		return DriverManager.getConnection(url, user, password);
	}

	private static String setting(String name, String fallback) {
		String value = System.getenv(name);
		return value == null || value.trim().isEmpty() ? fallback : value.trim();
	}
}
