<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>


<c:set var="pageTitle" value="Админка — стажировки"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Управление стажировками</h1>

<p>
  <c:out value="${requestScope.adminMessage}"/>
</p>

<p>
  <a href="${pageContext.request.contextPath}/admin/users">
    Пользователи
  </a>
</p>

<c:if test="${empty requestScope.internships}">
  <p>Стажировки пока не опубликованы.</p>
</c:if>

<c:forEach items="${requestScope.internships}" var="internship">
  <article>
    <h2>
      <a href="${pageContext.request.contextPath}/internship?id=${internship.id}">
        <c:out value="${internship.title}"/>
      </a>
    </h2>

    <p>
      ID автора:
      <c:out value="${internship.authorId}"/>
    </p>

    <p>
      Статус:
      <ui:status value="${internship.status}"/>
    </p>

    <form action="${pageContext.request.contextPath}/admin/internships"
          method="post">

      <input type="hidden"
             name="id"
             value="${internship.id}">

      <c:choose>
        <c:when test="${internship.status eq 'OPEN'}">
          <button type="submit"
                  name="status"
                  value="CLOSED">
            Закрыть приём откликов
          </button>
        </c:when>

        <c:otherwise>
          <button type="submit"
                  name="status"
                  value="OPEN">
            Открыть приём откликов
          </button>
        </c:otherwise>
      </c:choose>
    </form>
  </article>

  <hr>
</c:forEach>

<p>
  <a href="${pageContext.request.contextPath}/home">
    На главную
  </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>