<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="home-intro">
    <div>
        <p class="section-label">Первый опыт работы</p>

        <h1>Стажировки и офферы<br>для студентов</h1>

        <p class="home-description">
            Выбирайте стажировки, отправляйте резюме
            и следите за ответами работодателей.
        </p>

        <div class="home-actions">
            <c:choose>
                <c:when test="${sessionScope.authenticated}">
                    <a class="action-link"
                       href="${pageContext.request.contextPath}/internships">
                        Смотреть стажировки
                    </a>
                </c:when>

                <c:otherwise>
                    <a class="action-link"
                       href="${pageContext.request.contextPath}/signUp">
                        Зарегистрироваться
                    </a>

                    <a href="${pageContext.request.contextPath}/signIn">
                        Уже есть аккаунт
                    </a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <aside class="home-guide">
        <h2>Как найти стажировку</h2>

        <ol>
            <li>Добавьте резюме в формате PDF.</li>
            <li>Выберите стажировку в каталоге.</li>
            <li>Отправьте отклик и следите за его статусом.</li>
        </ol>
    </aside>
</section>

<section class="home-roles">
    <div>
        <h2>Студентам</h2>
        <p>
            Храните резюме и отправляйте отклики.
            Ответы работодателей доступны в разделе «Мои отклики».
        </p>
    </div>

    <div>
        <h2>Работодателям</h2>
        <p>
            Добавьте компанию и опубликуйте стажировку.
            Просматривайте резюме кандидатов и отвечайте на отклики.
        </p>
    </div>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
