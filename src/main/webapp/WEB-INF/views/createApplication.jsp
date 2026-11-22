<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>


<c:set var="pageTitle" value="Отправка отклика — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Отправка отклика</h1>

<h2>
    <c:out value="${requestScope.internship.title}"/>
</h2>

<p>
    <c:out value="${requestScope.errorMessage}"/>
</p>

<c:choose>
    <c:when test="${empty requestScope.resumes}">
        <p>Для отправки отклика сначала добавьте резюме.</p>

        <a href="${pageContext.request.contextPath}/student/resume/create">
            Добавить резюме
        </a>
    </c:when>

    <c:otherwise>
        <form action="${pageContext.request.contextPath}/student/application/create"
              method="post">

            <input type="hidden"
                   name="internshipId"
                   value="${requestScope.internship.id}">

            <p>
                <label for="resume">Резюме</label>

                <select id="resume" name="resumeId" required>
                    <option value="">Выберите резюме</option>

                    <c:forEach items="${requestScope.resumes}" var="resume">
                        <option value="${resume.id}">
                            <c:out value="${resume.title}"/>
                        </option>
                    </c:forEach>
                </select>
            </p>

            <button type="submit">Отправить отклик</button>
        </form>
    </c:otherwise>
</c:choose>

<p>
    <a href="${pageContext.request.contextPath}/internship?id=${requestScope.internship.id}">
        Вернуться к стажировке
    </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
