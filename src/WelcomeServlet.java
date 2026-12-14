

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet implementation class WelcomeServlet
 */
public class WelcomeServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public WelcomeServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see Servlet#init(ServletConfig)
	 */
    
    Connection con;
	public void init(ServletConfig config) throws ServletException {
		// TODO Auto-generated method stub
		
try{
			
			con=Database.connect();
			System.out.println("Database connection established successfully in Customer welcome servlet");
			
		}
		
		catch(Exception e){
			throw new ServletException("Database connection failed; check BANK_DB_* settings.", e);
			
		}
	}

	/**
	 * @see HttpServlet#service(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		
		
		//String s1=request.getParameter("uname");
		//String s2=request.getParameter("pword");
		
		
		HttpSession hs=request.getSession();
		
		String un=(String)hs.getAttribute("uname");
		String pwd=(String)hs.getAttribute("pword");
		if (un == null) {
			response.sendRedirect(request.getContextPath() + "/customerlogin.html");
			return;
		}
		
		
		try{
		PreparedStatement pstmt=con.prepareStatement("select * from customer where userid=?");
		
		pstmt.setString(1, un);
		
		
		PrintWriter pw=response.getWriter();
		
		
		
		ResultSet rs=pstmt.executeQuery();
	
		if (!rs.next()) {
			hs.invalidate();
			response.sendRedirect(request.getContextPath() + "/customerlogin.html");
			return;
		}
		
		
		
		
		hs.setAttribute("accountNo", rs.getString(6));
		hs.setAttribute("balance", rs.getString(8));
		response.setHeader("Cache-Control", "no-store");
		
		response.setContentType("text/html");
		
		
		
		pw.println("<html lang='en'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Account overview | Bank World</title><link rel='stylesheet' href='" + request.getContextPath() + "/css/style.css'></head><body><main class='dashboard container'>");
		pw.println("<nav class='navbar'><div class='container'><a class='navbar-brand' href='" + request.getContextPath() + "/bankhomepage.html'>Bank World</a><div class='navbar-nav' style='flex-direction:row'><a class='nav-link' href='" + request.getContextPath() + "/changecredentials.html'>Account settings</a><a class='nav-link' href='" + request.getContextPath() + "/logout'>Sign out</a></div></div></nav>");
		
		
		pw.println("<hr />");
		pw.println("<section class='account-summary'><p class='eyebrow'>ACCOUNT SUMMARY</p><h1>Welcome, "+escape(rs.getString(2))+"</h1><div class='summary-grid'><div><span>Account number</span><strong>"+escape(rs.getString(6))+"</strong></div><div><span>Available balance</span><strong>$ "+escape(rs.getString(8))+"</strong></div></div></section><section class='dashboard-section'><p class='eyebrow'>BANKING TOOLS</p><h2>What would you like to do?</h2><div class='dashboard-grid'>");
		
		
		// Account details are shown in the summary panel above.
		
		
		
		pw.println("<a class='dashboard-card' href='FTWithin.html'><span class='card-icon'>↗</span><strong>Transfer within Bank</strong><span>Send funds to another Bank World account.</span></a>");
		pw.println("<a class='dashboard-card' href='Ftother.html'><span class='card-icon'>⇢</span><strong>Transfer to another bank</strong><span>Start an external funds transfer.</span></a>");
		pw.println("<a class='dashboard-card' href='viewtransactions'><span class='card-icon'>≡</span><strong>Transaction history</strong><span>Review activity on your account.</span></a>");
		pw.println("<a class='dashboard-card' href='complaint.html'><span class='card-icon'>?</span><strong>Support request</strong><span>Create a complaint for our team.</span></a>");
		pw.println("<a class='dashboard-card' href='viewcomplaint'><span class='card-icon'>✓</span><strong>Complaint history</strong><span>Check updates on support requests.</span></a>");
		pw.println("<a class='dashboard-card' href='changecredentials.html'><span class='card-icon'>⚙</span><strong>Update credentials</strong><span>Change your sign-in details.</span></a></div></section></main></body></html>");
		
		
		}
		catch(Exception e){
			System.err.println(e);
		}
		
	}

	private static String escape(String value) {
		if (value == null) return "";
		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
	}

}
