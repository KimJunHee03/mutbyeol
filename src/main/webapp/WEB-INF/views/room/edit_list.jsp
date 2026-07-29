<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별 Room Edit</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/main.css' />">
</head>
<body>
	<div class="app-shell record-shell">
		<div class="space-layer" aria-hidden="true">
			<div class="space-dust"></div>
			<div class="main-orbit orbit-one"></div>
			<div class="main-planet"></div>
		</div>

		<header class="main-header">
			<div>
				<h1 class="main-title-line">
					&#47943;&#48324;
					<span>EDIT STARS</span>
				</h1>
			</div>
			<nav class="utility-nav" aria-label="상단 메뉴">
				<a class="utility-link" href="<c:url value='/main' />">홈</a>
				<a class="utility-link" href="<c:url value='/member/my' />">마이</a>
				<form class="utility-form" action="<c:url value='/member/logout' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<button class="utility-link" type="submit">로그아웃</button>
				</form>
			</nav>
		</header>

		<main class="record-layout single-form-layout">
			<section class="record-panel room-form-panel">
				<c:if test="${param.updated eq 'true'}">
					<div class="form-alert">별 내용이 수정되었습니다.</div>
				</c:if>
				<c:if test="${param.manageDenied eq 'true'}">
					<div class="form-alert">수정할 수 없는 별입니다.</div>
				</c:if>

				<div class="room-select-head">
					<p class="eyebrow">STAR ARCHIVE</p>
					<h2>진행 중인 별과 완료된 별을 살펴보고 수정합니다.</h2>
				</div>

				<form class="room-search-form" data-room-search-form>
					<label>
						<span>별 이름</span>
						<input type="search" name="keyword" placeholder="찾을 별 이름 입력" autocomplete="off">
					</label>
					<label>
						<span>별 상태</span>
						<select name="status">
							<option value="">전체 상태</option>
							<option value="COORDINATING">성운기</option>
							<option value="CONFIRMED">점화된 별</option>
							<option value="COMPLETED">잔광 기록</option>
							<option value="CANCELLED">취소</option>
						</select>
					</label>
					<label>
						<span>시작일</span>
						<input type="date" name="dateFrom">
					</label>
					<label>
						<span>종료일</span>
						<input type="date" name="dateTo">
					</label>
					<label class="filter-toggle-label">
						<span>필터링</span>
						<input type="checkbox" name="useFilter">
						<em>필터 사용</em>
					</label>
					<div class="room-search-actions">
						<button type="reset">초기화</button>
						<button type="submit" class="apply-search-button">적용</button>
					</div>
				</form>

				<c:choose>
					<c:when test="${empty roomStars}">
						<div class="empty-stars room-edit-empty">
							<strong>수정할 별이 없습니다.</strong>
							<p>별 만들기로 먼저 약속 방을 만들어보세요.</p>
						</div>
					</c:when>
					<c:otherwise>
						<div class="empty-stars room-search-empty" data-search-empty hidden>
							<strong>조건에 맞는 별이 없습니다.</strong>
							<p>검색어를 줄이거나 날짜 범위를 넓혀 다시 찾아보세요.</p>
						</div>
						<div class="room-select-list" data-room-list>
							<c:forEach var="star" items="${roomStars}">
								<c:url var="editUrl" value="/rooms/edit">
									<c:param name="roomId" value="${star.roomId}" />
								</c:url>
								<c:url var="findUrl" value="/stars">
									<c:param name="findRoomId" value="${star.roomId}" />
								</c:url>
								<c:choose>
									<c:when test="${star.recordable}">
										<c:url var="viewUrl" value="/records/edit">
											<c:param name="roomId" value="${star.roomId}" />
										</c:url>
									</c:when>
									<c:otherwise>
										<c:url var="viewUrl" value="/rooms/detail">
											<c:param name="roomId" value="${star.roomId}" />
										</c:url>
									</c:otherwise>
								</c:choose>

								<article class="room-select-card ${star.statusClass}-room ${star.recordable ? 'past-star-card' : ''}"
									data-star-card
									data-title="${fn:escapeXml(star.title)}"
									data-status="${star.effectiveStatus}"
									data-date="${not empty star.displayAtInputText ? fn:substring(star.displayAtInputText, 0, 10) : ''}">
									<a class="room-select-main" href="${editUrl}">
										<span class="room-select-star ${star.statusClass} warmth-${star.warmthLevel}">
											<i class="star-core"></i>
										</span>
										<span>
											<strong><c:out value="${star.title}" /></strong>
											<em>
												<c:choose>
													<c:when test="${empty star.displayAtText}">성운기</c:when>
													<c:otherwise><c:out value="${star.displayAtText}" /></c:otherwise>
												</c:choose>
												· ${star.participantCount}명
											</em>
											<c:if test="${star.recordable}">
												<small class="past-star-note">모이는 날이 지나 잔광 기록 단계로 전환된 별입니다.</small>
											</c:if>
										</span>
									</a>
									<div class="room-select-actions">
										<span class="table-badge ${star.statusClass}-badge">
											<c:choose>
												<c:when test="${star.recordable}">잔광 기록</c:when>
												<c:when test="${star.effectiveStatus eq 'CONFIRMED'}">점화된 별</c:when>
												<c:when test="${star.status eq 'CANCELLED'}">취소</c:when>
												<c:otherwise>성운기</c:otherwise>
											</c:choose>
										</span>
										<a class="find-star-action" href="${findUrl}">별 찾기</a>
										<a class="view-star-action" href="${viewUrl}">
											<c:choose>
												<c:when test="${star.recordable}">기록 보기</c:when>
												<c:otherwise>별 확인</c:otherwise>
											</c:choose>
										</a>
										<a class="primary" href="${editUrl}">방 내용 수정</a>
									</div>
								</article>
							</c:forEach>
						</div>
					</c:otherwise>
				</c:choose>
			</section>
		</main>

		<nav class="bottom-nav" aria-label="하단 내비게이션">
			<a class="nav-item" href="<c:url value='/main' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-home.svg' />" alt="">
				<em>홈</em>
			</a>
			<a class="nav-item" href="<c:url value='/stars' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-stars.svg' />" alt="">
				<em>별들</em>
			</a>
			<a class="nav-item active" href="<c:url value='/rooms/edit' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-edit.svg' />" alt="">
				<em>수정</em>
			</a>
			<a class="nav-item" href="<c:url value='/member/my' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-my.svg' />" alt="">
				<em>마이</em>
			</a>
		</nav>
	</div>
	<script>
		document.addEventListener("DOMContentLoaded", function () {
			var form = document.querySelector("[data-room-search-form]");
			var list = document.querySelector("[data-room-list]");
			if (!form || !list) {
				return;
			}

			var cards = Array.prototype.slice.call(list.querySelectorAll("[data-star-card]"));
			var empty = document.querySelector("[data-search-empty]");
			var keywordInput = form.querySelector("[name='keyword']");
			var statusSelect = form.querySelector("[name='status']");
			var dateFromInput = form.querySelector("[name='dateFrom']");
			var dateToInput = form.querySelector("[name='dateTo']");
			var filterToggle = form.querySelector("[name='useFilter']");

			function normalize(value) {
				return (value || "").trim().toLowerCase();
			}

			function getComparableDate(value) {
				var normalized = (value || "").trim();
				var matched = normalized.match(/^\d{4}-\d{2}-\d{2}/);
				return matched ? matched[0] : "";
			}

			function getFilterValues() {
				var dateFrom = dateFromInput ? dateFromInput.value : "";
				var dateTo = dateToInput ? dateToInput.value : "";

				if (dateFrom && dateTo && dateFrom > dateTo) {
					var temp = dateFrom;
					dateFrom = dateTo;
					dateTo = temp;
				}

				return {
					keyword: normalize(keywordInput ? keywordInput.value : ""),
					status: statusSelect ? statusSelect.value : "",
					dateFrom: dateFrom,
					dateTo: dateTo
				};
			}

			function hasFilterCondition(values) {
				return Boolean(values.keyword || values.status || values.dateFrom || values.dateTo);
			}

			function showAllCards() {
				list.classList.remove("is-filtering");
				cards.forEach(function (card) {
					card.hidden = false;
					card.classList.remove("is-filter-hidden");
					card.style.display = "";
				});
				if (empty) {
					empty.hidden = true;
				}
			}

			function filterCards(enableFromSubmit) {
				var values = getFilterValues();
				var hasCondition = hasFilterCondition(values);
				var visibleCount = 0;

				if (enableFromSubmit && hasCondition && filterToggle) {
					filterToggle.checked = true;
				}

				if (!filterToggle || !filterToggle.checked || !hasCondition) {
					showAllCards();
					return;
				}

				list.classList.remove("is-filtering");

				cards.forEach(function (card) {
					var title = normalize(card.dataset.title);
					var cardStatus = card.dataset.status || "";
					var cardDate = getComparableDate(card.dataset.date);
					var matched = hasCondition;

					if (matched && values.keyword && title.indexOf(values.keyword) === -1) {
						matched = false;
					}
					if (matched && values.status && cardStatus !== values.status) {
						matched = false;
					}
					if (matched && values.dateFrom && (!cardDate || cardDate < values.dateFrom)) {
						matched = false;
					}
					if (matched && values.dateTo && (!cardDate || cardDate > values.dateTo)) {
						matched = false;
					}

					card.hidden = !matched;
					card.classList.toggle("is-filter-hidden", !matched);
					card.style.display = matched ? "" : "none";
					if (matched) {
						visibleCount += 1;
					}
				});

				if (empty) {
					empty.hidden = !hasCondition || visibleCount > 0;
				}
			}

			form.addEventListener("submit", function (event) {
				event.preventDefault();
				filterCards(true);
			});
			if (filterToggle) {
				filterToggle.addEventListener("change", function () {
					filterCards(false);
				});
			}
			[keywordInput, statusSelect, dateFromInput, dateToInput].forEach(function (control) {
				if (!control) {
					return;
				}
				control.addEventListener("change", function () {
					filterCards(false);
				});
			});
			form.addEventListener("reset", function () {
				window.setTimeout(function () {
					if (filterToggle) {
						filterToggle.checked = false;
					}
					showAllCards();
				}, 0);
			});
			showAllCards();
		});
	</script>
</body>
</html>
