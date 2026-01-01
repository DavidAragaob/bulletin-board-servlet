
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.ThreadPost;

public class ThreadServlet extends HttpServlet {

    //Oracle
    //private static final String URL = "jdbc:mysql://localhost:3306/DB01";
    //private static final String USER = "DB_USER";
    //private static final String PASSWORD = "DB_PASS";
    //MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/DB01"; 
    private static final String USER = "DB_USER";
    private static final String PASSWORD = "DB_PASS";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            int id = Integer.parseInt(req.getParameter("id"));

            // BUSCAR DO BANCO igual no InputServlet
            ThreadPost thread = getThreadFromDatabase(id);

            req.setAttribute("thread", thread);
            RequestDispatcher rd = req.getRequestDispatcher("thread.jsp");
            rd.forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect("error.jsp");
        }
    }

@Override
protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

    req.setCharacterEncoding("UTF-8");

    int id = Integer.parseInt(req.getParameter("id"));
    String content = req.getParameter("content");

    int userId = 1; // usuário fixo

    try {
        Class.forName("com.mysql.cj.jdbc.Driver");

        int nextPostNumber = 1;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            // 1. buscar próximo post_number
            String countSql = "SELECT IFNULL(MAX(post_number), 0) + 1 FROM POSTS WHERE thread_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    nextPostNumber = rs.getInt(1);
                }
            }

            // 2. inserir post
            String insertSql = "INSERT INTO POSTS (thread_id, user_id, post_number, post_content) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setInt(1, id);
                stmt.setInt(2, userId);
                stmt.setInt(3, nextPostNumber);
                stmt.setString(4, content);
                stmt.executeUpdate();
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }

    resp.sendRedirect("ThreadServlet?id=" + id);
}

    // MÉTODO PARA BUSCAR THREAD DO BANCO - igual ao getMessagesFromDatabase()
    private ThreadPost getThreadFromDatabase(int threadId) {
        String threadSql = "SELECT thread_id, thread_title FROM THREADS WHERE thread_id = ?";
        String postsSql = "SELECT u.user_name, p.post_content "
                + "FROM POSTS p JOIN USERS u ON p.user_id = u.user_id "
                + "WHERE p.thread_id = ? ORDER BY p.post_number";

        ThreadPost thread = null;

        try {

            //Oracle
            //Class.forName("oracle.jdbc.OracleDriver");
            //MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

                // Buscar dados do thread
                try (PreparedStatement stmt = conn.prepareStatement(threadSql)) {
                    stmt.setInt(1, threadId);
                    ResultSet rs = stmt.executeQuery();

                    if (rs.next()) {
                        thread = new ThreadPost(
                                rs.getInt("thread_id"),
                                rs.getString("thread_title")
                        );
                    }
                }

                // Buscar posts
                if (thread != null) {
                    try (PreparedStatement stmt = conn.prepareStatement(postsSql)) {
                        stmt.setInt(1, threadId);
                        ResultSet rs = stmt.executeQuery();

                        while (rs.next()) {
                            String userName = rs.getString("user_name");
                            String content = rs.getString("post_content");
                            String postText = userName + ": " + content;
                            thread.addPost(postText);
                        }
                    }
                }
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return thread;
    }
}
