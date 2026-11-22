<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Регистрация — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Регистрация</h1>

<p>
    <c:out value="${requestScope.errorMessage}"/>
</p>
<form action="${pageContext.request.contextPath}/signUp"
      method="post">

    <p>
        <label for="name">Имя</label>
        <input id="name"
               name="name"
               type="text"
               maxlength="100"
               required>
    </p>

    <p>
        <label for="email">Email</label>
        <input id="email"
               name="email"
               type="email"
               maxlength="255"
               required>
    </p>

    <p>
        <label for="password">Пароль</label>
        <input id="password"
               name="password"
               type="password"
               required>
    </p>

    <p>
        <label for="role">Тип аккаунта</label>

        <select id="role" name="role" required>
            <option value="STUDENT">Студент</option>
            <option value="EMPLOYER">Работодатель</option>
        </select>
    </p>
    <button type="submit">Зарегистрироваться</button>
</form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
