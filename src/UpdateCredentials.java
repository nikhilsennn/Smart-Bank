import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Updates the signed-in customer's login credentials. */
public class UpdateCredentials extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private Connection con;

	@Override
	public void init() throws ServletException {
		try { con = Database.connect(); }
		catch (Exception e) { throw new ServletException("Database connection failed; check BANK_DB_* settings.", e); }
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String account = BankSession.account(request);
		if (account == null) { response.sendError(HttpServletResponse.SC_UNAUTHORIZED); return; }
		String userId = trim(request.getParameter("newuid"));
		String password = trim(request.getParameter("newpword"));
		if (userId.isEmpty() && password.isEmpty()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Enter a new user ID or password.");
			return;
		}
		try {
			if (!userId.isEmpty()) {
				try (PreparedStatement check = con.prepareStatement("select 1 from customer where userid=? and actno<>?")) {
					check.setString(1, userId);
					check.setString(2, account);
					try (ResultSet rows = check.executeQuery()) {
						if (rows.next()) { writeMessage(response, "That user ID is already in use."); return; }
					}
				}
			}
			String sql = userId.isEmpty()
				? "update customer set pword=? where actno=?"
				: password.isEmpty() ? "update customer set userid=? where actno=?"
				: "update customer set userid=?,pword=? where actno=?";
			try (PreparedStatement update = con.prepareStatement(sql)) {
				if (userId.isEmpty()) { update.setString(1, password); update.setString(2, account); }
				else if (password.isEmpty()) { update.setString(1, userId); update.setString(2, account); }
				else { update.setString(1, userId); update.setString(2, password); update.setString(3, account); }
				if (update.executeUpdate() == 0) { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
			}
			if (!userId.isEmpty()) request.getSession(false).setAttribute("uname", userId);
			writeMessage(response, "Credentials updated successfully.");
		} catch (Exception e) {
			throw new ServletException("Unable to update credentials.", e);
		}
	}

	private static String trim(String value) { return value == null ? "" : value.trim(); }
	private static void writeMessage(HttpServletResponse response, String message) throws IOException {
		response.setContentType("text/html; charset=UTF-8");
		try (PrintWriter out = response.getWriter()) {
			out.println("<!doctype html><html><body><p>" + message + "</p><a href='welcome'>Home</a> | <a href='logout'>Log out</a></body></html>");
		}
	}
}
