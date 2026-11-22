<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>


<c:set var="pageTitle" value="Мои стажировки — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Мои стажировки</h1>
<p>
    <c:out value="${requestScope.deleteError}"/>
</p>
<p>
    <a href="${pageContext.request.contextPath}/employer/internship/create">
        Создать стажировку
    </a>
</p>

<c:if test="${empty requestScope.internships}">
    <p>Вы пока не опубликовали ни одной стажировки.</p>
</c:if>

<c:forEach items="${requestScope.internships}" var="internship">
    <article>
        <h2>
            <c:out value="${internship.title}"/>
        </h2>

        <p>
            <c:out value="${internship.description}"/>
        </p>

        <p>
            <a href="${pageContext.request.contextPath}/employer/internship/edit?id=${internship.id}">
                Редактировать
            </a>
        </p>

        <p>
            <a href="${pageContext.request.contextPath}/employer/applications?internshipId=${internship.id}">
                Посмотреть отклики
            </a>
        </p>

        <form action="${pageContext.request.contextPath}/employer/internship/delete"
              method="post">

            <input type="hidden"
                   name="id"
                   value="${internship.id}">

            <button type="submit">Удалить</button>
        </form>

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
