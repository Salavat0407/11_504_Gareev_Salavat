<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Стажировка — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>
    <c:out value="${requestScope.internship.title}"/>
</h1>

<p>
    <c:out value="${requestScope.applicationSuccess}"/>
</p>

<p>
    Компания:
    <c:out value="${requestScope.company.name}"/>
</p>

<p>
    Категория:
    <c:out value="${requestScope.category.name}"/>
</p>

<h2>Описание</h2>

<p>
    <c:out value="${requestScope.internship.description}"/>
</p>

<p>
    Статус:
    <ui:status value="${requestScope.internship.status}"/>
</p>

<c:if test="${not empty requestScope.internship.deadline}">
    <p>
        Последняя дата подачи отклика:
        <c:out value="${requestScope.internship.deadline}"/>
    </p>
</c:if>

<c:if test="${sessionScope.authenticated
              and sessionScope.role eq 'STUDENT'
              and requestScope.internship.status eq 'OPEN'}">
    <p>
        <a href="${pageContext.request.contextPath}/student/application/create?internshipId=${requestScope.internship.id}">
            Откликнуться
        </a>
    </p>
</c:if>

<p>
    <a href="${pageContext.request.contextPath}/internships">
        Вернуться в каталог
    </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
