<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Каталог стажировок — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Каталог стажировок</h1>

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
            <c:out value="${internship.description}"/>
        </p>

        <p>
            Статус:
            <ui:status value="${internship.status}"/>
        </p>

        <c:if test="${not empty internship.deadline}">
            <p>
                Последняя дата подачи отклика:
                <c:out value="${internship.deadline}"/>
            </p>
        </c:if>
    </article>

    <hr>
</c:forEach>

<p>
    <a href="${pageContext.request.contextPath}/home">
        На главную
    </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
