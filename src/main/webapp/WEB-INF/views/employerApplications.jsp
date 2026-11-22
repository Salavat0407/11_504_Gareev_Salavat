<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Отклики на стажировку — StudentCareer"/>

<%@ include file="/WEB-INF/views/common/header.jspf" %>

<script src="https://code.jquery.com/jquery-3.5.1.js"
        integrity="sha256-QWo7LDvxbWT2tbbQ97B53yJnYU3WhH/C8ycbRAkjPDc="
        crossorigin="anonymous"></script>
<h1>Отклики на стажировку</h1>

<h2>
    <c:out value="${requestScope.internship.title}"/>
</h2>

<c:if test="${empty requestScope.applications}">
    <p>На эту стажировку пока никто не откликнулся.</p>
</c:if>

<c:forEach items="${requestScope.applications}" var="application">
    <article class="application-card">
        <h3>
            <c:out value="${requestScope.resumes[application.resumeId].title}"/>
        </h3>

        <p>
            <a href="${pageContext.request.contextPath}/employer/application/resume?id=${application.id}"
               target="_blank"
               rel="noopener">
                Открыть PDF резюме
            </a>
        </p>

        <p>
            ID студента:
            <c:out value="${application.userId}"/>
        </p>

        <p>
            Дата отправки:
            <c:out value="${application.appliedAt}"/>
        </p>

        <p>
            Статус:
            <span class="application-status">
        <ui:status value="${application.status}"/></span>
        </p>

        <p>
            <button type="button"
                    onclick="changeStatus(this, ${application.id}, 'ACCEPTED')">
                Принять
            </button>

            <button type="button"
                    onclick="changeStatus(this, ${application.id}, 'REJECTED')">
                Отклонить
            </button>
        </p>

        <p class="application-message" aria-live="polite"></p>
    </article>

    <hr>
</c:forEach>

<p>
    <a href="${pageContext.request.contextPath}/employer/internships">
        Мои стажировки
    </a>
</p>

<script>
    function changeStatus(button, applicationId, status) {
        const card = $(button).closest('.application-card');
        const buttons = card.find('button');
        const message = card.find('.application-message');

        buttons.prop('disabled', true);
        message.text('Сохраняем...');

        $.ajax({
            type: 'POST',
            url: '${pageContext.request.contextPath}/employer/application/status',

            data: {
                applicationId: applicationId,
                status: status
            },

            dataType: 'text',

            success: function (response) {
                const savedStatus = response.trim();

                if (savedStatus !== 'ACCEPTED'
                    && savedStatus !== 'REJECTED') {
                    message.text(
                        'Не удалось подтвердить сохранение. Обновите страницу и проверьте вход.'
                    );
                    return;
                }

                const statusText = savedStatus === 'ACCEPTED'
                    ? 'Принят'
                    : 'Отклонён';

                card.find('.application-status').text(statusText);
                message.text('Статус сохранён.');
            },

            error: function (xhr) {
                if (xhr.status === 400) {
                    message.text(xhr.responseText);
                } else {
                    message.text(
                        'Не удалось изменить статус. Проверьте вход и повторите попытку.'
                    );
                }
            },

            complete: function () {
                buttons.prop('disabled', false);
            }
        });
    }
</script>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
