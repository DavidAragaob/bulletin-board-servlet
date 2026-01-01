<%@ page contentType="text/html; charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>

<html>
<head>
    <meta charset="UTF-8">
    <title>Davidの掲示板</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/style.css">
    <link rel="icon" type="image/png" href="images/niconico.png">
</head>
<body>
    <% 
        // サーブレットから取得したメッセージリスト
        List<String> messages = (List<String>) request.getAttribute("messages");
    %>

    <div id="home" class="big-bg">
        <div class="centering_parent">
            <div class="title-container">
                <img src="${pageContext.request.contextPath}/images/niconico.png" alt="Niconico" class="logo">
                <h1>Davidの掲示板</h1>
            </div>

            <div class="message-list">
                <% if (messages != null) {
                    for (String message : messages) { %>
                        <div class="message-item"><%= message %></div>
                <%  }
                } %>
            </div>
        </div>   

        <div class="form-container">
            <form action="InputServlet" method="post">
                <label for="username">ユーザー名:</label>
                <input type="text" name="username" id="username" /> 
                <br>
                <label for="userInput">コメント:</label>
                <input type="text" name="userInput" id="userInput" required />
                <br>
                <input type="submit" value="投稿" />
            </form>
        </div> 
    </div>
</body>
<script src="${pageContext.request.contextPath}/js/script.js"></script>
</html>