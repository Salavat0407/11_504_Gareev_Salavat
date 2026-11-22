<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Мои резюме — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Мои резюме</h1>

<p>
    <a href="${pageContext.request.contextPath}/student/resume/create">
        Добавить резюме
    </a>
</p>

<c:if test="${empty requestScope.resumes}">
    <p>Вы пока не добавили ни одного резюме.</p>
</c:if>

<c:forEach items="${requestScope.resumes}" var="resume">
    <article>
        <h2>
            <c:out value="${resume.title}"/>
        </h2>

        <p>
            <a href="${pageContext.request.contextPath}/student/resume/file?id=${resume.id}"
               target="_blank"
               rel="noopener">
                Открыть PDF
            </a>
        </p>
    </article>

    <hr>
</c:forEach>

<p>
    <a href="${pageContext.request.contextPath}/home">
        На главную
    </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
