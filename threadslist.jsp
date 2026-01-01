<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.*, model.ThreadPost" %>
<%@ page import="java.sql.*" %>

<%
    // Declarar a lista no início para que fique visível em todo JSP
    List<ThreadPost> threads = new ArrayList<>();

    // Configurações do MySQL
    String URL = "jdbc:mysql://localhost:3306/DB01";
    String USER = "DB01";
    String PASSWORD = "Pro@1234!";
    String sql = "SELECT thread_id, thread_title FROM THREADS ORDER BY thread_id";

    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                ThreadPost thread = new ThreadPost(
                    rs.getInt("thread_id"),
                    rs.getString("thread_title")
                );
                threads.add(thread);
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
%>

<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>スレッド一覧 - Davidの掲示板</title>
    <link rel="stylesheet" href="CSS/style.css">
</head>
<body>
    <%@ include file="header.jsp" %>

    <div class="login-page">
        <div class="login-background"></div>

        <div class="login-container">
            <div class="login-card">
                <h1 class="login-title">スレッド一覧</h1>

                <a href="createthread.html" class="login-btn">新しいスレッドを作成</a>
                <br><br>

                <div class="threads-list">
                    <% if (threads != null && !threads.isEmpty()) { 
                        for (ThreadPost t : threads) { %>
                            <div class="thread-item">
                                <a href="ThreadServlet?id=<%= t.getId() %>" class="thread-link">
                                    <%= t.getTitle() %>
                                </a>
                            </div>
                    <%  } 
                    } else { %>
                        <p class="no-threads">スレッドがありません</p>
                    <% } %>
                </div>
            </div>
        </div>
    </div>

    <script src="js/script.js"></script>
</body>
</html>
