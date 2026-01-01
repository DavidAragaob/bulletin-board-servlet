<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="model.ThreadPost" %>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>スレッド</title>
    <link rel="stylesheet" href="CSS/style.css">
</head>
<body class="login-page">
     <%@ include file="header.jsp" %>
    <!-- Fundo animado -->
    <div class="login-background"></div>

    <!-- Card central -->
    <div class="login-container">
        <div class="login-card">
            <%
                ThreadPost thread = (ThreadPost) request.getAttribute("thread");
                if (thread != null) {
            %>
                <h1 class="login-title"><%=thread.getTitle()%></h1>
                <hr>
                <%
                    for(String post : thread.getPosts()) {
                %>
                    <p><%=post%></p>
                    <hr>
                <%
                    }
                %>
            <%
                }
            %>

            <!-- Form para novo post -->
            <form action="ThreadServlet" method="post" class="login-form">
                <input type="hidden" name="id" value="<%=thread.getId()%>">
                
                <div class="form-group">
                    <label class="form-label">投稿</label>
                    <textarea name="content" class="form-input"></textarea>
                </div>
                
                <input type="submit" value="投稿する" class="login-btn">
            </form>

            <!-- Link de voltar -->
            <a href="threadslist.jsp" class="login-btn" style="margin-top: 1rem;">← スレッド一覧へ</a>
        </div>
    </div>

    <script src="js/script.js"></script>
</body>
</html>
