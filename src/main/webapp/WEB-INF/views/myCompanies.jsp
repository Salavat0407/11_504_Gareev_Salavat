<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Мои компании — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Мои компании</h1>

<p>
  <a href="${pageContext.request.contextPath}/employer/company/create">
    Создать компанию
  </a>
</p>

<c:if test="${empty requestScope.companies}">
  <p>Вы пока не добавили ни одной компании.</p>
</c:if>

<c:forEach items="${requestScope.companies}" var="company">
  <article>
    <h2><c:out value="${company.name}"/></h2>

    <p><c:out value="${company.description}"/></p>

    <c:if test="${not empty company.website}">
      <p>
        Сайт:
        <c:out value="${company.website}"/>
      </p>
    </c:if>
  </article>
</c:forEach>

<p>
  <a href="${pageContext.request.contextPath}/home">
    На главную
  </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>