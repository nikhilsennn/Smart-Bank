import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Administrator-only CRUD for customer records. */
public class CustomerCrud extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		if (session == null || !Boolean.TRUE.equals(session.getAttribute("bankAdmin"))) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Administrator login required.");
			return;
		}
		if ("POST".equalsIgnoreCase(request.getMethod())) {
			String expected = (String) session.getAttribute("bankAdminCsrf");
			if (expected == null || !constantTimeEquals(expected, request.getParameter("csrf"))) {
				response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid request token.");
				return;
			}
			mutate(request, response);
			return;
		}
		list(request, response, null);
	}

	private void mutate(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String action = request.getParameter("action");
		String account = trim(request.getParameter("actno"));
		try (Connection connection = Database.connect()) {
			if ("create".equals(action)) {
				String sql = "insert into customer(fname,lname,bdate,userid,pword,actno,gender,balance) values(?,?,?,?,?,?,?,?)";
				try (PreparedStatement statement = connection.prepareStatement(sql)) {
					statement.setString(1, trim(request.getParameter("fname")));
					statement.setString(2, trim(request.getParameter("lname")));
					statement.setDate(3, date(request.getParameter("bdate")));
					statement.setString(4, trim(request.getParameter("userid")));
					statement.setString(5, trim(request.getParameter("pword")));
					statement.setString(6, account);
					statement.setString(7, trim(request.getParameter("gender")));
					statement.setBigDecimal(8, new java.math.BigDecimal(trim(request.getParameter("balance"))));
					statement.executeUpdate();
				}
			} else if ("update".equals(action)) {
				String sql = "update customer set fname=?,lname=?,bdate=?,userid=?,gender=?,balance=?,pword=coalesce(?,pword) where actno=?";
				try (PreparedStatement statement = connection.prepareStatement(sql)) {
					statement.setString(1, trim(request.getParameter("fname")));
					statement.setString(2, trim(request.getParameter("lname")));
					statement.setDate(3, date(request.getParameter("bdate")));
					statement.setString(4, trim(request.getParameter("userid")));
					statement.setString(5, trim(request.getParameter("gender")));
					statement.setBigDecimal(6, new java.math.BigDecimal(trim(request.getParameter("balance"))));
					String newPassword = trim(request.getParameter("pword"));
					statement.setString(7, newPassword.isEmpty() ? null : newPassword);
					statement.setString(8, account);
					if (statement.executeUpdate() == 0) throw new SQLException("No customer found for that account number.");
				}
			} else if ("delete".equals(action)) {
				try (PreparedStatement statement = connection.prepareStatement("delete from customer where actno=?")) {
					statement.setString(1, account);
					if (statement.executeUpdate() == 0) throw new SQLException("No customer found for that account number.");
				}
			} else {
				throw new SQLException("Unknown customer operation.");
			}
			response.sendRedirect(request.getContextPath() + "/customers");
		} catch (Exception error) {
			list(request, response, error.getMessage());
		}
	}

	private void list(HttpServletRequest request, HttpServletResponse response, String error) throws IOException {
		response.setContentType("text/html; charset=UTF-8");
		HttpSession session = request.getSession(false);
		String csrf = (String) session.getAttribute("bankAdminCsrf");
		try (Connection connection = Database.connect();
			PreparedStatement statement = connection.prepareStatement("select fname,lname,bdate,userid,actno,gender,balance from customer order by actno");
			ResultSet rows = statement.executeQuery(); PrintWriter out = response.getWriter()) {
			String context = request.getContextPath();
			out.println("<!doctype html><html lang='en'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Customer records | Bank World</title><link rel='stylesheet' href='" + context + "/css/style.css'></head><body class='admin-shell'>");
			out.println("<main class='crud-page'><p class='eyebrow'>ADMINISTRATION</p><h1>Customer records</h1><p>Manage customer accounts and profile information.</p><p><a href='" + context + "/logout'>Sign out</a></p>");
			if (error != null) out.println("<p role='alert'>" + escape(error) + "</p>");
			out.println("<h2>Create customer</h2><form method='post'><input type='hidden' name='csrf' value='" + escape(csrf) + "'><input type='hidden' name='action' value='create'>");
		fields(out); out.println("<button type='submit'>Create</button></form><h2>Existing customers</h2><table border='1'><tr><th>Name</th><th>DOB</th><th>User ID</th><th>Account</th><th>Gender</th><th>Balance</th><th>Actions</th></tr>");
			while (rows.next()) {
				out.println("<tr><td>" + escape(rows.getString(1)) + " " + escape(rows.getString(2)) + "</td><td>" + escape(rows.getString(3)) + "</td><td>" + escape(rows.getString(4)) + "</td><td>" + escape(rows.getString(5)) + "</td><td>" + escape(rows.getString(6)) + "</td><td>" + escape(rows.getString(7)) + "</td><td>");
				out.println("<form method='post'><input type='hidden' name='csrf' value='" + escape(csrf) + "'><input type='hidden' name='action' value='update'><input type='hidden' name='actno' value='" + escape(rows.getString(5)) + "'>");
				out.println("<input required name='fname' value='" + escape(rows.getString(1)) + "'><input required name='lname' value='" + escape(rows.getString(2)) + "'><input name='bdate' value='" + escape(rows.getString(3)) + "'><input required name='userid' value='" + escape(rows.getString(4)) + "'><input name='gender' value='" + escape(rows.getString(6)) + "'><input required name='balance' type='number' step='0.01' value='" + escape(rows.getString(7)) + "'><input name='pword' type='password' placeholder='Leave blank to keep password'><button>Save</button></form>");
				out.println("<form method='post' onsubmit=\"return confirm('Delete this customer record?')\"><input type='hidden' name='csrf' value='" + escape(csrf) + "'><input type='hidden' name='action' value='delete'><input type='hidden' name='actno' value='" + escape(rows.getString(5)) + "'><button>Delete</button></form></td></tr>");
			}
			out.println("</table></main></body></html>");
		} catch (Exception exception) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Could not load customer records. Check Oracle settings and schema.");
		}
	}

	private static void fields(PrintWriter out) {
		out.println("<input required name='fname' placeholder='First name'><input required name='lname' placeholder='Last name'><input name='bdate' type='date'><input required name='userid' placeholder='User ID'><input required name='pword' type='password' placeholder='Password'><input required name='actno' placeholder='Account number'><input name='gender' placeholder='Gender'><input required name='balance' type='number' step='0.01' value='0'>");
	}
	private static String trim(String value) { return value == null ? "" : value.trim(); }
	private static java.sql.Date date(String value) {
		String date = trim(value);
		return date.isEmpty() ? null : java.sql.Date.valueOf(date);
	}
	private static String escape(String value) {
		if (value == null) return "";
		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
	}
	private static boolean constantTimeEquals(String a, String b) {
		if (a == null || b == null) return false;
		return java.security.MessageDigest.isEqual(a.getBytes(java.nio.charset.StandardCharsets.UTF_8), b.getBytes(java.nio.charset.StandardCharsets.UTF_8));
	}
}
