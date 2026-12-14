import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/** Values kept server-side after customer authentication. */
public final class BankSession {
	private BankSession() { }
	public static String account(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		return session == null ? null : (String) session.getAttribute("accountNo");
	}
	public static String balance(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		return session == null ? null : (String) session.getAttribute("balance");
	}
	public static void setBalance(HttpServletRequest request, String balance) {
		HttpSession session = request.getSession(false);
		if (session != null) session.setAttribute("balance", balance);
	}
}
