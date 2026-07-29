<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별 Admin</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/main.css' />">
</head>
<body>
	<div class="app-shell admin-shell">
		<div class="space-layer" aria-hidden="true">
			<div class="space-dust"></div>
			<div class="main-orbit orbit-one"></div>
			<div class="main-orbit orbit-two"></div>
			<div class="main-planet"></div>
		</div>

		<header class="main-header">
			<div>
				<h1 class="main-title-line">
					뭇별
					<span>ADMIN CONSOLE</span>
				</h1>
			</div>
			<nav class="utility-nav" aria-label="관리자 상단 메뉴">
				<a class="utility-link" href="<c:url value='/main' />">홈</a>
				<a class="utility-link" href="<c:url value='/member/my' />">마이</a>
				<form class="utility-form" action="<c:url value='/member/logout' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<button class="utility-link" type="submit">로그아웃</button>
				</form>
			</nav>
		</header>

		<main class="admin-layout">
			<section class="admin-hero">
				<p class="eyebrow">OPERATIONS</p>
				<h2>서비스 운영 현황</h2>
				<p>로그인 기록, 사용자 상태, 운영자 권한, 별의 강제 종료와 삭제를 한 화면에서 관리합니다.</p>
			</section>

			<c:if test="${param.memberUpdated eq 'true'}">
				<div class="page-alert">사용자 정보가 반영되었습니다.</div>
			</c:if>
			<c:if test="${param.roomUpdated eq 'true'}">
				<div class="page-alert">별 상태가 변경되었습니다.</div>
			</c:if>
			<c:if test="${param.roomDeleted eq 'true'}">
				<div class="page-alert">별이 삭제되었습니다.</div>
			</c:if>
			<c:if test="${param.adminActionFailed eq 'true'}">
				<div class="page-alert error">요청을 처리하지 못했습니다. 본인 권한 변경이나 잘못된 상태값은 제한됩니다.</div>
			</c:if>

			<section class="admin-stat-grid" aria-label="관리 지표">
				<div class="admin-stat-card"><span>전체 회원</span><strong><c:out value="${summary['memberCount']}" /></strong></div>
				<div class="admin-stat-card"><span>활성 회원</span><strong><c:out value="${summary['activeMemberCount']}" /></strong></div>
				<div class="admin-stat-card warning"><span>제한 회원</span><strong><c:out value="${summary['blockedMemberCount']}" /></strong></div>
				<div class="admin-stat-card"><span>운영 권한</span><strong><c:out value="${summary['adminMemberCount']}" /></strong></div>
				<div class="admin-stat-card"><span>전체 별</span><strong><c:out value="${summary['roomCount']}" /></strong></div>
				<div class="admin-stat-card"><span>완료 별</span><strong><c:out value="${summary['completedRoomCount']}" /></strong></div>
				<div class="admin-stat-card warning"><span>오늘 실패</span><strong><c:out value="${summary['todayLoginFailCount']}" /></strong></div>
			</section>

			<section class="admin-panel">
				<div class="section-heading">
					<div>
						<p class="eyebrow">LOGIN AUDIT</p>
						<h2>로그인 로그</h2>
					</div>
				</div>
				<div class="admin-table-wrap">
					<table class="admin-table">
						<thead>
							<tr>
								<th>결과</th>
								<th>입력 ID</th>
								<th>회원</th>
								<th>IP</th>
								<th>시각</th>
								<th>브라우저</th>
							</tr>
						</thead>
						<tbody>
							<c:choose>
								<c:when test="${empty recentLoginLogs}">
									<tr><td colspan="6" class="empty-cell">아직 표시할 로그인 로그가 없습니다.</td></tr>
								</c:when>
								<c:otherwise>
									<c:forEach var="log" items="${recentLoginLogs}">
										<tr>
											<td>
												<c:choose>
													<c:when test="${log['success']}"><span class="admin-badge success">성공</span></c:when>
													<c:otherwise><span class="admin-badge danger">실패</span></c:otherwise>
												</c:choose>
											</td>
											<td><c:out value="${log['login_identifier']}" /></td>
											<td><c:out value="${log['member_name']}" /></td>
											<td><c:out value="${log['ip_address']}" /></td>
											<td><c:out value="${log['created_at']}" /></td>
											<td class="truncate-cell"><c:out value="${log['user_agent']}" /></td>
										</tr>
									</c:forEach>
								</c:otherwise>
							</c:choose>
						</tbody>
					</table>
				</div>
			</section>

			<section class="admin-panel">
				<div class="section-heading">
					<div>
						<p class="eyebrow">MEMBER CONTROL</p>
						<h2>사용자 관리</h2>
					</div>
				</div>
				<div class="admin-table-wrap">
					<table class="admin-table admin-control-table">
						<thead>
							<tr>
								<th>ID</th>
								<th>사용자</th>
								<th>상태</th>
								<th>권한</th>
								<th>참여</th>
								<th>최근 로그인</th>
								<th>상태 변경</th>
								<th>권한 변경</th>
							</tr>
						</thead>
						<tbody>
							<c:choose>
								<c:when test="${empty members}">
									<tr><td colspan="8" class="empty-cell">사용자 데이터가 없습니다.</td></tr>
								</c:when>
								<c:otherwise>
									<c:forEach var="member" items="${members}">
										<tr>
											<td>#<c:out value="${member['member_id']}" /></td>
											<td>
												<strong><c:out value="${member['display_name']}" /></strong>
												<em><c:out value="${member['username']}" /> · <c:out value="${member['email']}" /></em>
											</td>
											<td><span class="admin-badge neutral"><c:out value="${member['account_status']}" /></span></td>
											<td><span class="admin-badge neutral"><c:out value="${member['admin_role']}" /></span></td>
											<td><c:out value="${member['joined_room_count']}" /></td>
											<td><c:out value="${member['last_login_at']}" /></td>
											<td>
												<form class="admin-inline-form" action="<c:url value='/ops/orbit-7f3a-console/members/status' />" method="post">
													<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
													<input type="hidden" name="memberId" value="${member['member_id']}">
													<select name="accountStatus">
														<c:choose>
															<c:when test="${member['account_status'] eq 'ACTIVE'}"><option value="ACTIVE" selected="selected">활성</option></c:when>
															<c:otherwise><option value="ACTIVE">활성</option></c:otherwise>
														</c:choose>
														<c:choose>
															<c:when test="${member['account_status'] eq 'SUSPENDED'}"><option value="SUSPENDED" selected="selected">정지</option></c:when>
															<c:otherwise><option value="SUSPENDED">정지</option></c:otherwise>
														</c:choose>
														<c:choose>
															<c:when test="${member['account_status'] eq 'BLOCKED'}"><option value="BLOCKED" selected="selected">차단</option></c:when>
															<c:otherwise><option value="BLOCKED">차단</option></c:otherwise>
														</c:choose>
													</select>
													<button type="submit">저장</button>
												</form>
											</td>
											<td>
												<form class="admin-inline-form" action="<c:url value='/ops/orbit-7f3a-console/members/role' />" method="post">
													<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
													<input type="hidden" name="memberId" value="${member['member_id']}">
													<select name="adminRole">
														<c:choose>
															<c:when test="${member['admin_role'] eq 'USER'}"><option value="USER" selected="selected">일반</option></c:when>
															<c:otherwise><option value="USER">일반</option></c:otherwise>
														</c:choose>
														<c:choose>
															<c:when test="${member['admin_role'] eq 'OPERATOR'}"><option value="OPERATOR" selected="selected">운영자</option></c:when>
															<c:otherwise><option value="OPERATOR">운영자</option></c:otherwise>
														</c:choose>
														<c:choose>
															<c:when test="${member['admin_role'] eq 'ADMIN'}"><option value="ADMIN" selected="selected">관리자</option></c:when>
															<c:otherwise><option value="ADMIN">관리자</option></c:otherwise>
														</c:choose>
													</select>
													<button type="submit">저장</button>
												</form>
											</td>
										</tr>
									</c:forEach>
								</c:otherwise>
							</c:choose>
						</tbody>
					</table>
				</div>
			</section>

			<section class="admin-panel">
				<div class="section-heading">
					<div>
						<p class="eyebrow">STAR CONTROL</p>
						<h2>별 관리</h2>
					</div>
				</div>
				<div class="admin-table-wrap">
					<table class="admin-table admin-control-table">
						<thead>
							<tr>
								<th>별</th>
								<th>방장</th>
								<th>상태</th>
								<th>모이는 날</th>
								<th>참여</th>
								<th>기록</th>
								<th>강제 종료</th>
								<th>삭제</th>
							</tr>
						</thead>
						<tbody>
							<c:choose>
								<c:when test="${empty rooms}">
									<tr><td colspan="8" class="empty-cell">별 데이터가 없습니다.</td></tr>
								</c:when>
								<c:otherwise>
									<c:forEach var="room" items="${rooms}">
										<tr>
											<td>
												<c:url var="roomDetailUrl" value="/rooms/detail">
													<c:param name="roomId" value="${room['room_id']}" />
												</c:url>
												<a class="admin-room-link" href="${roomDetailUrl}">
													<strong><c:out value="${room['title']}" /></strong>
													<em><c:out value="${room['room_code']}" /></em>
												</a>
											</td>
											<td><c:out value="${room['owner_name']}" /></td>
											<td><span class="admin-badge neutral"><c:out value="${room['status']}" /></span></td>
											<td><c:out value="${room['confirmed_at']}" /></td>
											<td><c:out value="${room['participant_count']}" /></td>
											<td><c:out value="${room['record_count']}" /></td>
											<td>
												<form class="admin-inline-form" action="<c:url value='/ops/orbit-7f3a-console/rooms/status' />" method="post">
													<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
													<input type="hidden" name="roomId" value="${room['room_id']}">
													<select name="status">
														<c:choose>
															<c:when test="${room['status'] eq 'COORDINATING'}"><option value="COORDINATING" selected="selected">조율 중</option></c:when>
															<c:otherwise><option value="COORDINATING">조율 중</option></c:otherwise>
														</c:choose>
														<c:choose>
															<c:when test="${room['status'] eq 'CONFIRMED'}"><option value="CONFIRMED" selected="selected">확정</option></c:when>
															<c:otherwise><option value="CONFIRMED">확정</option></c:otherwise>
														</c:choose>
														<c:choose>
															<c:when test="${room['status'] eq 'COMPLETED'}"><option value="COMPLETED" selected="selected">완료</option></c:when>
															<c:otherwise><option value="COMPLETED">완료</option></c:otherwise>
														</c:choose>
														<c:choose>
															<c:when test="${room['status'] eq 'CANCELLED'}"><option value="CANCELLED" selected="selected">취소</option></c:when>
															<c:otherwise><option value="CANCELLED">취소</option></c:otherwise>
														</c:choose>
													</select>
													<button type="submit">저장</button>
												</form>
											</td>
											<td>
												<form class="admin-inline-form" action="<c:url value='/ops/orbit-7f3a-console/rooms/delete' />" method="post"
													onsubmit="return confirm('이 별과 관련된 참여자, 후보 날짜, 기록이 함께 삭제됩니다. 계속할까요?');">
													<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
													<input type="hidden" name="roomId" value="${room['room_id']}">
													<button class="danger-admin-button" type="submit">삭제</button>
												</form>
											</td>
										</tr>
									</c:forEach>
								</c:otherwise>
							</c:choose>
						</tbody>
					</table>
				</div>
			</section>
		</main>
	</div>
</body>
</html>
