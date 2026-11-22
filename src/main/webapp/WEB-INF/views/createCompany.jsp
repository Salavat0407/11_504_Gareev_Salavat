<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Создание компании — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Создание компании</h1>

<p>
    <c:out value="${requestScope.errorMessage}"/>
</p>

<form action="${pageContext.request.contextPath}/employer/company/create"
      method="post">

    <p>
        <label for="company-name">Название компании</label>
        <input id="company-name"
               name="name"
               type="text"
               maxlength="150"
               required>
    </p>

    <p>
        <label for="company-description">Описание</label>
        <textarea id="company-description"
                  name="description"
                  rows="5"
                  cols="40"></textarea>
    </p>

    <p>
        <label for="company-website">Сайт компании</label>
        <input id="company-website"
               name="website"
               type="url"
               maxlength="255"
               placeholder="https://example.com">
    </p>

    <button type="submit">Создать компанию</button>

</form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
