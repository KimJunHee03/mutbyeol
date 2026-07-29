<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>&#47943;&#48324; Room</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/main.css' />">
	<script defer src="<c:url value='/resources/js/room-calendar.js' />"></script>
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
				<p class="eyebrow">MEETING ROOM</p>
				<h1><c:out value="${roomStar.title}" /></h1>
			</div>
			<nav class="utility-nav room-detail-nav" aria-label="상단 메뉴">
				<c:url var="recordUrl" value="/records/edit">
					<c:param name="roomId" value="${roomStar.roomId}" />
				</c:url>
				<a class="utility-link" href="${recordUrl}">&#48324;&#44592;&#47197;</a>
				<a class="utility-link" href="<c:url value='/main' />">&#54856;</a>
				<a class="utility-link" href="<c:url value='/member/my' />">&#47560;&#51060;</a>
				<form class="utility-form" action="<c:url value='/member/logout' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<button class="utility-link" type="submit">&#47196;&#44536;&#50500;&#50883;</button>
				</form>
			</nav>
		</header>

		<main class="room-detail-layout">
			<section class="record-hero room-summary-panel">
				<span class="record-star warmth-${roomStar.warmthLevel}"><i></i></span>
				<p class="eyebrow">MEETING TIME</p>
				<h2>
					<c:choose>
						<c:when test="${empty roomStar.displayAtText}">아직 정해지지 않음</c:when>
						<c:otherwise><c:out value="${roomStar.displayAtText}" /></c:otherwise>
					</c:choose>
				</h2>
				<dl>
					<div>
						<dt>장소</dt>
						<dd>
							<c:choose>
								<c:when test="${empty roomStar.placeName}">미정</c:when>
								<c:otherwise><c:out value="${roomStar.placeName}" /></c:otherwise>
							</c:choose>
						</dd>
					</div>
					<div>
						<dt>참여자</dt>
						<dd>${roomStar.participantCount}명</dd>
					</div>
					<div>
						<dt>상태</dt>
						<dd>
							<c:choose>
								<c:when test="${roomStar.recordable}">기록 단계</c:when>
								<c:when test="${roomStar.effectiveStatus eq 'CONFIRMED'}">확정된 별</c:when>
								<c:when test="${roomStar.status eq 'CANCELLED'}">삭제됨</c:when>
								<c:otherwise>조율 중</c:otherwise>
							</c:choose>
						</dd>
					</div>
				</dl>
				<div class="delete-vote-box summary-delete-vote">
					<div>
						<p class="eyebrow">ANONYMOUS VOTE</p>
						<h3>별을 삭제할까요?</h3>
						<p>모든 참여자가 동의하면 별이 삭제됩니다. 익명 투표로 진행되며, 모두 투표하면 결과에 따라 삭제 또는 유지됩니다.</p>
					</div>
					<div class="delete-vote-counts">
						<span>찬성 ${deleteVoteSummary.agreeCount}</span>
						<span>반대 ${deleteVoteSummary.disagreeCount}</span>
						<span>투표 ${deleteVoteSummary.votedCount} / ${deleteVoteSummary.totalParticipants}</span>
					</div>
					<form class="delete-vote-actions" action="<c:url value='/rooms/delete-vote' />" method="post">
						<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
						<input type="hidden" name="roomId" value="${roomStar.roomId}">
						<c:choose>
							<c:when test="${deleteVoteSummary.myVote eq 'AGREE'}">
								<button type="submit" name="vote" value="AGREE" class="selected">삭제 찬성</button>
							</c:when>
							<c:otherwise>
								<button type="submit" name="vote" value="AGREE">삭제 찬성</button>
							</c:otherwise>
						</c:choose>
						<c:choose>
							<c:when test="${deleteVoteSummary.myVote eq 'DISAGREE'}">
								<button type="submit" name="vote" value="DISAGREE" class="selected">삭제 반대</button>
							</c:when>
							<c:otherwise>
								<button type="submit" name="vote" value="DISAGREE">삭제 반대</button>
							</c:otherwise>
						</c:choose>
					</form>
				</div>
			</section>

			<section class="record-panel invite-panel">
				<c:if test="${param.availabilitySaved eq 'true'}">
					<div class="form-alert">가능한 날이 저장되었습니다.</div>
				</c:if>
				<c:if test="${param.meetingConfirmed eq 'true'}">
					<div class="form-alert">모이는 날이 확정되었습니다.</div>
				</c:if>
				<c:if test="${param.recordNotReady eq 'true'}">
					<div class="form-alert">아직 기록 단계가 아닙니다. 모이는 날이 지나면 기록할 수 있습니다.</div>
				</c:if>
				<c:if test="${param.candidateFail eq 'true'}">
					<div class="form-alert">후보 날짜를 선택해주세요.</div>
				</c:if>
				<c:if test="${param.deleteVoteSaved eq 'true'}">
					<div class="form-alert">삭제 투표가 저장되었습니다.</div>
				</c:if>
				<c:if test="${param.deleteVoteKept eq 'true'}">
					<div class="form-alert">삭제 동의가 모이지 않아 별을 유지합니다.</div>
				</c:if>
				<c:if test="${param.participantRemoved eq 'true'}">
					<div class="form-alert">참여자를 내보냈습니다.</div>
				</c:if>
				<c:if test="${param.participantRemoveFail eq 'true'}">
					<div class="form-alert">참여자를 내보내지 못했습니다.</div>
				</c:if>

				<div class="invite-box">
					<div>
						<p class="eyebrow">INVITE</p>
						<h2>초대</h2>
						<p>초대 링크를 공유하면 친구가 바로 별에 합류할 수 있습니다.</p>
					</div>
					<div class="invite-code"><c:out value="${roomStar.roomCode}" /></div>
				</div>
				<label for="inviteUrl">초대 링크</label>
				<input id="inviteUrl" class="copy-input" type="text" value="${fn:escapeXml(inviteUrl)}" readonly>

				<div class="participant-box">
					<div class="room-select-head">
						<p class="eyebrow">CREW</p>
						<h2>함께 있는 사람</h2>
					</div>
					<div class="participant-list">
						<c:forEach var="participant" items="${participants}">
							<article class="participant-card">
								<div class="participant-avatar"><c:out value="${participant.avatarInitial}" /></div>
								<div>
									<strong>
										<c:out value="${participant.displayName}" />
										<c:if test="${participant.me}">
											<span>나</span>
										</c:if>
									</strong>
									<em><c:out value="${participant.roleText}" /> · <c:out value="${participant.joinedAtText}" /></em>
								</div>
								<c:if test="${canManage and not participant.owner and not participant.me}">
									<form action="<c:url value='/rooms/participants/remove' />" method="post"
										onsubmit="return confirm('선택한 참여자를 내보낼까요? 이 작업은 참여자에게 알림 없이 진행됩니다.');">
										<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
										<input type="hidden" name="roomId" value="${roomStar.roomId}">
										<input type="hidden" name="participantId" value="${participant.participantId}">
										<button type="submit">내보내기</button>
									</form>
								</c:if>
							</article>
						</c:forEach>
					</div>
				</div>

				<div class="likely-days">
					<div class="room-select-head">
						<p class="eyebrow">MATCHED DAYS</p>
						<h2>함께 가능한 날</h2>
					</div>

					<c:choose>
						<c:when test="${empty candidates}">
							<div class="empty-table-cell likely-empty">아직 함께 고른 날짜가 없습니다.</div>
						</c:when>
						<c:otherwise>
							<div class="mutbyeol-calendar matched-calendar" data-calendar data-mode="readonly">
								<div class="calendar-top">
									<button type="button" data-calendar-prev aria-label="이전 달">&lt;</button>
									<strong data-calendar-title></strong>
									<button type="button" data-calendar-next aria-label="다음 달">&gt;</button>
								</div>
								<div class="calendar-weekdays" data-calendar-weekdays></div>
								<div class="calendar-days" data-calendar-days></div>
								<div class="candidate-calendar-data" hidden>
									<c:forEach var="candidate" items="${candidates}">
										<span data-candidate-marker
											data-date="${candidate.startAtInputText}"
											data-available="${candidate.availableCount}"
											data-total="${candidate.totalParticipants}"
											data-recommended="${candidate.recommended}"
											data-can-confirm="${candidate.recommended and canManage}"
											data-form-id="confirmCandidate${candidate.candidateId}"></span>
									</c:forEach>
								</div>
							</div>
							<div class="candidate-calendar-help">
								<c:if test="${canManage}">
									<em>캘린더에서 가장 많이 겹친 날을 눌러 확정하세요.</em>
								</c:if>
								<c:if test="${not canManage}">
									<em>참여자들이 함께 가능한 날을 고르면 이곳에 표시됩니다.</em>
								</c:if>
							</div>
						</c:otherwise>
					</c:choose>
				</div>

				<c:forEach var="candidate" items="${candidates}">
					<c:if test="${candidate.recommended and canManage}">
						<form id="confirmCandidate${candidate.candidateId}" action="<c:url value='/rooms/meeting-time/confirm' />" method="post">
							<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
							<input type="hidden" name="roomId" value="${roomStar.roomId}">
							<input type="hidden" name="candidateId" value="${candidate.candidateId}">
						</form>
					</c:if>
				</c:forEach>

				<form action="<c:url value='/rooms/availability/save' />" method="post" class="record-form vote-calendar-form">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<input type="hidden" name="roomId" value="${roomStar.roomId}">
					<label>내가 가능한 날 선택</label>
					<div id="voteHiddenList" data-name="candidateStartAt">
						<c:forEach var="dateValue" items="${myAvailableDateValues}">
							<input type="hidden" name="candidateStartAt" value="${fn:escapeXml(dateValue)}">
						</c:forEach>
					</div>
					<div class="calendar-collapsible">
						<button class="calendar-toggle" type="button" data-calendar-toggle data-empty-text="가능한 날 선택" aria-expanded="false">
							<span>가능한 날 선택</span>
							<i></i>
						</button>
						<div class="calendar-panel" data-calendar-panel>
							<div class="mutbyeol-calendar compact-calendar" data-calendar data-mode="multi" data-target="#voteHiddenList">
								<div class="calendar-top">
									<button type="button" data-calendar-prev aria-label="이전 달">&lt;</button>
									<strong data-calendar-title></strong>
									<button type="button" data-calendar-next aria-label="다음 달">&gt;</button>
								</div>
								<div class="calendar-weekdays" data-calendar-weekdays></div>
								<div class="calendar-days" data-calendar-days></div>
								<div class="calendar-selected-list" data-calendar-selected-list></div>
							</div>
						</div>
					</div>
					<p class="field-help">이 방에서 내가 가능한 날짜를 고릅니다. 기존 선택을 바꾸면 함께 가능한 날도 다시 계산됩니다.</p>
					<div class="record-actions">
						<button type="submit">저장하기</button>
					</div>
				</form>

				<div class="delete-vote-box mobile-delete-vote">
					<div>
						<p class="eyebrow">ANONYMOUS VOTE</p>
						<h3>별을 삭제할까요?</h3>
						<p>모든 참여자가 동의하면 별이 삭제됩니다. 익명 투표로 진행되며, 모두 투표하면 결과에 따라 삭제 또는 유지됩니다.</p>
					</div>
					<div class="delete-vote-counts">
						<span>찬성 ${deleteVoteSummary.agreeCount}</span>
						<span>반대 ${deleteVoteSummary.disagreeCount}</span>
						<span>투표 ${deleteVoteSummary.votedCount} / ${deleteVoteSummary.totalParticipants}</span>
					</div>
					<form class="delete-vote-actions" action="<c:url value='/rooms/delete-vote' />" method="post">
						<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
						<input type="hidden" name="roomId" value="${roomStar.roomId}">
						<c:choose>
							<c:when test="${deleteVoteSummary.myVote eq 'AGREE'}">
								<button type="submit" name="vote" value="AGREE" class="selected">삭제 찬성</button>
							</c:when>
							<c:otherwise>
								<button type="submit" name="vote" value="AGREE">삭제 찬성</button>
							</c:otherwise>
						</c:choose>
						<c:choose>
							<c:when test="${deleteVoteSummary.myVote eq 'DISAGREE'}">
								<button type="submit" name="vote" value="DISAGREE" class="selected">삭제 반대</button>
							</c:when>
							<c:otherwise>
								<button type="submit" name="vote" value="DISAGREE">삭제 반대</button>
							</c:otherwise>
						</c:choose>
					</form>
				</div>
			</section>
		</main>

		<nav class="bottom-nav" aria-label="하단 내비게이션">
			<a class="nav-item" href="<c:url value='/main' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-home.svg' />" alt="">
				<em>홈</em>
			</a>
			<a class="nav-item active" href="<c:url value='/stars' />">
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
	</div>
</body>
</html>
