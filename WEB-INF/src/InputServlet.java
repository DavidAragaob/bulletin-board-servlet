
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/InputServlet")
public class InputServlet extends HttpServlet {
    
    //Oracle
    //private static final String URL = "jdbc:mysql://localhost:3306/DB01";
    //private static final String USER = "DB_USER";
    //private static final String PASSWORD = "DB_PASS";
    //MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/DB01"; 
    private static final String USER = "DB_USER";
    private static final String PASSWORD = "DB_PASS";

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String userInput = request.getParameter("userInput");

        if (userInput != null && !userInput.trim().isEmpty()) {
            username = (username != null && !username.trim().isEmpty()) ? username : "名無し";
            saveMessageToDatabase(username, userInput);
        }

        response.sendRedirect("InputServlet");
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<String> messages = getMessagesFromDatabase();

        request.setAttribute("messages", messages);
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    private void saveMessageToDatabase(String username, String message) {
        String sql = "INSERT INTO messages (username, message) VALUES (?, ?)";

        try {

            //Oracle
            //Class.forName("oracle.jdbc.OracleDriver");
            //MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD); PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, message);
                stmt.executeUpdate();
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }

    private List<String> getMessagesFromDatabase() {
        List<String> messages = new ArrayList<>();
        
        //Oracle
        //String sql = "SELECT username, message FROM messages ORDER BY id DESC FETCH FIRST 10 ROWS ONLY";

        //MySQL
        String sql = "SELECT username, message FROM messages ORDER BY id DESC LIMIT 10";

        try {

            //Oracle
            //Class.forName("oracle.jdbc.OracleDriver");

            //MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    String username = rs.getString("username");
                    String message = rs.getString("message");

                    String formatMessage = "<div class='message-item'>"
                            + "<span class='username'>" + username + "</span>"
                            + "<span class='message'>" + message + "</span>"
                            + "</div>";

                    messages.add(formatMessage);

                }
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }
}
