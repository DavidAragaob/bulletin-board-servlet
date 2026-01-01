
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    //Oracle
    //private static final String URL = "jdbc:mysql://localhost:3306/DB01";
    //private static final String USER = "DB_USER";
    //private static final String PASSWORD = "DB_PASS";
    //MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/DB01"; 
    private static final String USER = "DB_USER";
    private static final String PASSWORD = "DB_PASS";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            if ("testuser".equals(username) && "1234".equals(password)) {
                HttpSession session = req.getSession();
                session.setAttribute("username", username);
                session.setAttribute("userId", getUserId(username)); // Salva o ID também
                resp.sendRedirect("threadslist.jsp");
            } else {
                resp.sendRedirect("error.jsp");
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect("error.jsp");
        }
    }

    private boolean authenticateUser(String username, String password) {
        String sql = "SELECT user_id FROM USERS WHERE user_name = ? AND user_pass = ?";

        try {

            //Oracle
            //Class.forName("oracle.jdbc.OracleDriver");
            //MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD); PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();

                return rs.next(); // Retorna true se encontrou usuário
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private int getUserId(String username) {
        String sql = "SELECT user_id FROM USERS WHERE user_name = ?";

        try {

            //Oracle
            //Class.forName("oracle.jdbc.OracleDriver");
            
            //MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD); PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, username);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}
