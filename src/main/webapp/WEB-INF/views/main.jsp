<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>&#47943;&#48324; Main</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/main.css' />">
</head>
<body>
	<div class="app-shell">
		<div class="space-layer" aria-hidden="true">
			<div class="space-dust"></div>
			<div class="main-orbit orbit-one"></div>
			<div class="main-orbit orbit-two"></div>
			<div class="main-planet"></div>
		</div>

		<header class="main-header">
			<div>
				<h1 class="main-title-line">
					&#47943;&#48324;
					<span>MY UNIVERSE</span>
				</h1>
			</div>
			<nav class="utility-nav" aria-label="&#49345;&#45800; &#47700;&#45684;">
				<c:choose>
					<c:when test="${not empty sessionScope.loginMember}">
						<a class="utility-link" href="<c:url value='/main' />">&#54856;</a>
						<a class="utility-link" href="<c:url value='/member/my' />">&#47560;&#51060;</a>
						<form class="utility-form" action="<c:url value='/member/logout' />" method="post">
							<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
							<button class="utility-link" type="submit">&#47196;&#44536;&#50500;&#50883;</button>
						</form>
					</c:when>
					<c:otherwise>
						<a class="utility-link" href="<c:url value='/home' />">&#47196;&#44536;&#51064;</a>
					</c:otherwise>
				</c:choose>
			</nav>
		</header>

		<c:if test="${param.recordAccessDenied eq 'true'}">
			<div class="page-alert">&#51217;&#44540;&#54624; &#49688; &#50630;&#45716; &#48324;&#51077;&#45768;&#45796;.</div>
		</c:if>
		<c:if test="${param.joinFail eq 'true'}">
			<div class="page-alert">방 코드를 다시 확인해 주세요.</div>
		</c:if>
		<c:if test="${param.roomDeleted eq 'true'}">
			<div class="page-alert">모든 참여자가 동의해 별이 삭제되었습니다.</div>
		</c:if>
		<c:if test="${param.adminDenied eq 'true'}">
			<div class="page-alert">관리자 권한이 필요한 페이지입니다.</div>
		</c:if>
		<c:if test="${param.securityNotice eq 'true'}">
			<div class="modal-flow security-notice-modal is-open" id="securityNoticeModal" role="dialog" aria-modal="true" aria-labelledby="securityNoticeTitle">
				<div class="modal-backdrop" data-security-notice-close></div>
				<section class="modal-card security-notice-card">
					<p class="eyebrow">PROJECT NOTICE</p>
					<h2 id="securityNoticeTitle">개발용 서비스 안내</h2>
					<p>
						현재 뭇별은 학습과 구현 확인을 위한 개발 단계이며, 실제 서비스 수준의 보안 기능이 탑재되어 있지 않습니다.
					</p>
					<ul class="security-notice-list">
						<li>실제 데이터나 민감한 개인정보를 입력하지 말아 주세요.</li>
						<li>실제 약속 장소, 실명, 연락처처럼 식별 가능한 정보 입력은 자제해 주세요.</li>
						<li>평소 사용하는 ID와 비밀번호를 그대로 사용하지 말아 주세요.</li>
					</ul>
					<div class="modal-actions">
						<button type="button" data-security-notice-close>확인했습니다</button>
					</div>
				</section>
			</div>
		</c:if>

		<main class="main-grid">
			<section class="sky-card" aria-label="가까운 별들">
				<div class="section-heading">
					<div>
						<p class="eyebrow">NEARBY STARS</p>
						<h2>가까운 별들</h2>
					</div>
					<span class="status-chip">&#48324; ${starCount}</span>
				</div>

				<c:choose>
					<c:when test="${empty roomStars}">
						<div class="empty-stars">
							<div class="empty-orbit" aria-hidden="true"></div>
							<strong>가까운 일정의 별이 없습니다.</strong>
							<p>오늘을 기준으로 앞뒤 1주일 안의 약속이 생기면 이곳에 떠오릅니다.</p>
						</div>
					</c:when>
					<c:otherwise>
						<div class="star-map data-star-map">
							<c:forEach var="star" items="${roomStars}">
								<c:choose>
									<c:when test="${star.recordable}">
										<c:url var="starHref" value="/records/edit">
											<c:param name="roomId" value="${star.roomId}" />
										</c:url>
									</c:when>
									<c:otherwise>
										<c:url var="starHref" value="/rooms/detail">
											<c:param name="roomId" value="${star.roomId}" />
										</c:url>
									</c:otherwise>
								</c:choose>
								<a class="schedule-star ${star.positionClass} ${star.statusClass} warmth-${star.warmthLevel}"
									href="${starHref}"
									aria-label="${fn:escapeXml(star.title)} 보기">
									<span class="star-core"></span>
									<span class="star-label">
										<c:out value="${star.title}" />
										<c:if test="${star.hasRecord}">
											<i>기록 있음</i>
										</c:if>
									</span>
								</a>
							</c:forEach>
						</div>
					</c:otherwise>
				</c:choose>

				<div class="legend-row">
					<span class="legend-item" role="button" tabindex="0">
						<i class="legend-dot active-dot"></i>점화된 별
						<small class="legend-tip">실제로 모이는 날이 확정된 별입니다.</small>
					</span>
					<span class="legend-item" role="button" tabindex="0">
						<i class="legend-dot pending-dot"></i>성운기
						<small class="legend-tip">아직 모이는 날을 함께 맞추는 중인 별입니다.</small>
					</span>
					<span class="legend-item" role="button" tabindex="0">
						<i class="legend-dot warmth-dot"></i>따듯한 별
						<small class="legend-tip">같은 사람들과 자주 만날수록 별이 은은하게 붉어집니다.</small>
					</span>
				</div>
			</section>

			<section class="action-panel" aria-label="별 관리">
				<div class="section-heading">
					<div>
						<p class="eyebrow">ROOM FLOW</p>
						<h2>별의 흐름을 이어가기</h2>
					</div>
				</div>

				<div class="action-list">
					<a class="action-button create" href="<c:url value='/rooms/create' />">
						<span class="action-icon action-icon-image-wrap"><img class="action-icon-img" src="<c:url value='/resources/images/icons/action-create.png' />" alt=""></span>
						<span>
							<strong>별의 탄생</strong>
							<em>방 만들기</em>
						</span>
						<i class="arrow-mark"></i>
					</a>

					<a class="action-button edit" href="<c:url value='/rooms/edit' />">
						<span class="action-icon action-icon-image-wrap"><img class="action-icon-img" src="<c:url value='/resources/images/icons/action-edit.png' />" alt=""></span>
						<span>
							<strong>별의 변화</strong>
							<em>방 내용 수정하기</em>
						</span>
						<i class="arrow-mark"></i>
					</a>

					<a class="action-button join" href="#joinRoomModal">
						<span class="action-icon action-icon-image-wrap"><img class="action-icon-img" src="<c:url value='/resources/images/icons/action-join.png' />" alt=""></span>
						<span>
							<strong>별의 합류</strong>
							<em>방 들어가기</em>
						</span>
						<i class="arrow-mark"></i>
					</a>
				</div>
			</section>
		</main>

		<nav class="bottom-nav" aria-label="하단 내비게이션">
			<a class="nav-item active" href="<c:url value='/main' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-home.svg' />" alt="">
				<em>홈</em>
			</a>
			<a class="nav-item" href="<c:url value='/stars' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-stars.svg' />" alt="">
				<em>별들</em>
			</a>
			<a class="nav-item" href="<c:url value='/rooms/edit' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-edit.svg' />" alt="">
				<em>수정</em>
			</a>
			<a class="nav-item" href="<c:url value='/member/my' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-my.svg' />" alt="">
				<em>마이</em>
			</a>
		</nav>

		<div class="modal-flow" id="joinRoomModal" role="dialog" aria-labelledby="joinRoomTitle">
			<a class="modal-backdrop" href="#"></a>
			<section class="modal-card">
				<h2 id="joinRoomTitle">방 코드로 별 합류</h2>
				<form action="<c:url value='/rooms/join' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<label for="roomCode">초대 코드</label>
					<input id="roomCode" type="text" name="roomCode" maxlength="12" autocomplete="off" required>
					<div class="modal-actions">
						<a href="#">닫기</a>
						<button type="submit">참여하기</button>
					</div>
				</form>
			</section>
		</div>
	</div>
	<script>
		document.addEventListener("DOMContentLoaded", function () {
			var noticeModal = document.getElementById("securityNoticeModal");
			if (!noticeModal) {
				return;
			}
			noticeModal.querySelectorAll("[data-security-notice-close]").forEach(function (closeButton) {
				closeButton.addEventListener("click", function () {
					noticeModal.classList.remove("is-open");
				});
			});
		});

		document.addEventListener("click", function (event) {
			var item = event.target.closest(".legend-item");
			document.querySelectorAll(".legend-item.is-open").forEach(function (openedItem) {
				if (openedItem !== item) {
					openedItem.classList.remove("is-open");
				}
			});
			if (item) {
				item.classList.toggle("is-open");
			}
		});
	</script>
</body>
</html>
