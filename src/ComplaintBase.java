

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class ComplaintBase
 */
public class ComplaintBase extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ComplaintBase() {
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
			System.out.println("Database connection established successfully in retrieviing complaints from Database");
			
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
		
		
		PreparedStatement pstmt;
		response.setContentType("text/html; charset=UTF-8");
		PrintWriter pw=response.getWriter();
		
		String account=BankSession.account(request);
		String balance=BankSession.balance(request);
		if (account == null) { response.sendError(HttpServletResponse.SC_UNAUTHORIZED); return; }
		pw.println("<!doctype html><html lang='en'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Support requests | Bank World</title><link rel='stylesheet' href='" + request.getContextPath() + "/css/style.css'></head><body><main class='crud-page'><a href='" + request.getContextPath() + "/welcome'>← Account overview</a><h1>Support requests</h1><p>Track complaints submitted for your account.</p>");
		
		
		try{
			
			pstmt=con.prepareStatement("select * from complaint where actno=?",ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE);
			pstmt.setString(1, account);
			
			ResultSet rs=pstmt.executeQuery();
			
		
			if(rs.absolute(1))
			{
			
			
						
						
						ResultSetMetaData rm=rs.getMetaData();
						
						int colcnt=rm.getColumnCount();
						
						pw.println("<div class='table-responsive'><table><thead><tr>");
						for(int i=1;i<=colcnt;i++) pw.print("<th>"+escape(rm.getColumnName(i))+"</th>");
						pw.println("</tr></thead><tbody>");
						
						rs.first();
						do {
							
							pw.println("<tr>");
							for(int i=1;i<=colcnt;i++){
								
								
								pw.print("<td>"+escape(rs.getString(i))+"</td>");
								
							} //for
							pw.println("</tr>");
							
										
						} while(rs.next());//while
						pw.println("</tbody></table></div>");
			
			}//if
			
			else{
				pw.println("<p class='empty-state'>You have no support requests yet.</p>");
			}
		}
		
		catch(Exception e){
			getServletContext().log("Could not load support requests.", e);
		}
		pw.println("</main></body></html>");
	}

	private static String escape(String value) {
		if (value == null) return "";
		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
	}

}
