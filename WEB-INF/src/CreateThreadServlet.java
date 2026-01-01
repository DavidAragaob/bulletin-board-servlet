
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ThreadPost;

public class CreateThreadServlet extends HttpServlet {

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
        String title = req.getParameter("title");
        String content = req.getParameter("content");

        try {
            // 1. CRIAR THREAD NO BANCO
            int newThreadId = createThreadInDatabase(title);

            if (newThreadId > 0) {
                // 2. ADICIONAR PRIMEIRO POST NO BANCO
                // Por enquanto usa user_id = 1 (fixo), depois podemos pegar da sessão
                boolean postSuccess = addPostToDatabase(newThreadId, 1, content);

                if (postSuccess) {
                    // 3. TAMBÉM ATUALIZAR A MEMÓRIA (para compatibilidade)
                    updateMemoryThreads(newThreadId, title, content);

                    resp.sendRedirect("ThreadServlet?id=" + newThreadId);
                } else {
                    resp.sendRedirect("error.jsp?message=Erro ao criar primeiro post");
                }
            } else {
                resp.sendRedirect("error.jsp?message=Erro ao criar thread");
            }

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect("error.jsp");
        }
    }

    // MÉTODO PARA CRIAR THREAD NO BANCO
    private int createThreadInDatabase(String title) {
        //Oracle
        //String sql = "INSERT INTO THREADS (thread_id, thread_title) VALUES (SEQ_THREADS.NEXTVAL, ?)";
        //MuSQL
        String sql = "INSERT INTO THREADS (thread_title) VALUES (?)";

        try {

            //Oracle
            //Class.forName("oracle.jdbc.OracleDriver");
            //MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD); PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"thread_id"})) {

                stmt.setString(1, title);
                stmt.executeUpdate();

                // Pegar o ID gerado pela sequence
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // MÉTODO PARA ADICIONAR POST NO BANCO
    private boolean addPostToDatabase(int threadId, int userId, String content) {
        
        //Oracle
        //String sql = "INSERT INTO POSTS (post_id, thread_id, user_id, post_number, post_content) " + "VALUES (SEQ_POSTS.NEXTVAL, ?, ?, 1, ?)";

        //MySQL
        String sql = "INSERT INTO POSTS (thread_id, user_id, post_number, post_content) VALUES (?, ?, 1, ?)";

        try {
            //Oracle
            //Class.forName("oracle.jdbc.OracleDriver");

            //MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD); PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, threadId);
                stmt.setInt(2, userId);
                stmt.setString(3, content);
                stmt.executeUpdate();
                return true;
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // MÉTODO PARA MANTER COMPATIBILIDADE COM MEMÓRIA
    private void updateMemoryThreads(int threadId, String title, String content) {
        ServletContext app = getServletContext();
        List<ThreadPost> threads = (List<ThreadPost>) app.getAttribute("threads");

        if (threads == null) {
            threads = new ArrayList<>();
            app.setAttribute("threads", threads);
        }

        // Adicionar também na memória (para o doPost do ThreadServlet funcionar)
        ThreadPost tp = new ThreadPost(threadId, title);
        tp.addPost(content);
        threads.add(tp);
    }
}
