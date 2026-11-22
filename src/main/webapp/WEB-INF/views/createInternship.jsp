<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Создание стажировки — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Создание стажировки</h1>

<p>
    <c:out value="${requestScope.errorMessage}"/>
</p>

<c:choose>
    <c:when test="${empty requestScope.companies}">
        <p>Для публикации стажировки сначала создайте компанию.</p>

        <a href="${pageContext.request.contextPath}/employer/company/create">
            Создать компанию
        </a>
    </c:when>

    <c:otherwise>
        <form action="${pageContext.request.contextPath}/employer/internship/create"
              method="post">

            <p>
                <label for="company">Компания</label>
                <select id="company" name="companyId" required>
                    <option value="">Выберите компанию</option>

                    <c:forEach items="${requestScope.companies}"
                               var="company">
                        <option value="${company.id}">
                            <c:out value="${company.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </p>

            <p>
                <label for="category">Категория</label>
                <select id="category" name="categoryId" required>
                    <option value="">Выберите категорию</option>

                    <c:forEach items="${requestScope.categories}"
                               var="category">
                        <option value="${category.id}">
                            <c:out value="${category.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </p>

            <p>
                <label for="title">Название стажировки</label>
                <input id="title"
                       name="title"
                       type="text"
                       maxlength="200"
                       value="<c:out value='${requestScope.form.title}'/>"
                       required>
            </p>

            <p>
                <label for="description">Описание</label>
                <textarea id="description"
                          name="description"
                          rows="8"
                          cols="50"
                          required><c:out value="${requestScope.form.description}"/></textarea>
            </p>

            <p>
                <label for="deadline">Последняя дата подачи отклика</label>
                <input id="deadline"
                       name="deadline"
                       type="date"
                       value="<c:out value='${requestScope.form.deadline}'/>">
            </p>

            <button type="submit">Опубликовать стажировку</button>

        </form>
    </c:otherwise>
</c:choose>

<p>
    <a href="${pageContext.request.contextPath}/home">
        На главную
    </a>
</p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
