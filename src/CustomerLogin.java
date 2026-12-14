import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Validates customer credentials and starts a server-side session. */
public class CustomerLogin extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String userId = request.getParameter("uname");
		String password = request.getParameter("pword");
		if (userId == null || userId.trim().isEmpty()) {
			redirectWithError(request, response, "username");
			return;
		}
		if (password == null || password.isEmpty()) {
			redirectWithError(request, response, "password");
			return;
		}

		try (Connection connection = Database.connect();
			PreparedStatement statement = connection.prepareStatement("select userid from customer where userid=? and pword=?")) {
			statement.setString(1, userId.trim());
			statement.setString(2, password);
			try (ResultSet rows = statement.executeQuery()) {
				if (!rows.next()) {
					redirectWithError(request, response, "invalid");
					return;
				}
			}
			HttpSession oldSession = request.getSession(false);
			if (oldSession != null) oldSession.invalidate();
			HttpSession session = request.getSession(true);
			session.setAttribute("uname", userId.trim());
			response.sendRedirect(request.getContextPath() + "/welcome");
		} catch (Exception databaseError) {
			getServletContext().log("Customer login could not connect to the database.", databaseError);
			redirectWithError(request, response, "database");
		}
	}

	private static void redirectWithError(HttpServletRequest request, HttpServletResponse response, String code)
			throws IOException {
		response.sendRedirect(request.getContextPath() + "/customerlogin.html?error=" + code);
	}
}
