<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Мои отклики — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Мои отклики</h1>

<c:if test="${empty requestScope.applications}">
    <p>Вы пока не отправили ни одного отклика.</p>
</c:if>

<c:forEach items="${requestScope.applications}" var="application">
    <article>
        <h2>
            <a href="${pageContext.request.contextPath}/internship?id=${application.internshipId}">
                <c:out value="${requestScope.internships[application.internshipId].title}"/>
            </a>
        </h2>

        <p>
            Дата отправки:
            <c:out value="${application.appliedAt}"/>
        </p>

        <p>
            Статус:
            <ui:status value="${application.status}"/>
        </p>

        <p>
            <a href="${pageContext.request.contextPath}/student/resume/file?id=${application.resumeId}"
               target="_blank"
               rel="noopener">
                Открыть отправленное резюме
            </a>
        </p>
    </article>

    <hr>
</c:forEach>

<p>
    <a href="${pageContext.request.contextPath}/internships">
        Каталог стажировок
    </a>
</p>

<p>
    <a href="${pageContext.request.contextPath}/home">
        На главную
    </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>