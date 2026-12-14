import java.io.IOException;
import java.security.SecureRandom;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AdminLogin extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final SecureRandom RANDOM = new SecureRandom();

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String expectedUser = System.getenv("BANK_ADMIN_USER");
		String expectedPassword = System.getenv("BANK_ADMIN_PASSWORD");
		String user = request.getParameter("username");
		String password = request.getParameter("password");
		if (expectedUser == null || expectedPassword == null || !expectedUser.equals(user)
				|| !expectedPassword.equals(password)) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid administrator credentials or server configuration.");
			return;
		}
		HttpSession previous = request.getSession(false);
		if (previous != null) previous.invalidate();
		HttpSession session = request.getSession(true);
		session.setAttribute("bankAdmin", Boolean.TRUE);
		byte[] token = new byte[24];
		RANDOM.nextBytes(token);
		session.setAttribute("bankAdminCsrf", toHex(token));
		response.sendRedirect(request.getContextPath() + "/customers");
	}

	private static String toHex(byte[] bytes) {
		StringBuilder value = new StringBuilder(bytes.length * 2);
		for (byte b : bytes) value.append(String.format("%02x", b & 0xff));
		return value.toString();
	}
}
