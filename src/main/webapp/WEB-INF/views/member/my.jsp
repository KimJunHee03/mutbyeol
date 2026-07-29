<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별 My Page</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/main.css' />">
</head>
<body>
	<div class="app-shell my-shell">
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
					<span>MY ACCOUNT</span>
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

		<c:if test="${param.profileUpdated eq 'true'}">
			<div class="page-alert">프로필 정보가 저장되었습니다.</div>
		</c:if>
		<c:if test="${param.profileFail eq 'true'}">
			<div class="page-alert">닉네임과 상태 메시지 입력값을 다시 확인해 주세요.</div>
		</c:if>
		<c:if test="${param.profileImageFail eq 'true'}">
			<div class="page-alert">프로필 사진은 5MB 이하의 이미지 파일만 업로드할 수 있습니다.</div>
		</c:if>
		<c:if test="${param.accountUpdated eq 'true'}">
			<div class="page-alert">ID/PW 정보가 저장되었습니다.</div>
		</c:if>
		<c:if test="${param.withdrawFail eq 'true'}">
			<div class="page-alert">회원탈퇴를 진행하려면 확인 문구를 정확히 입력해 주세요.</div>
		</c:if>

		<main class="my-layout">
			<section class="my-profile-card">
				<div class="profile-photo${empty myMember.profileImageUrl ? '' : ' has-image'}">
					<c:choose>
						<c:when test="${empty myMember.profileImageUrl}">
							<span><c:out value="${avatarInitial}" /></span>
						</c:when>
						<c:otherwise>
							<c:url var="profileImageSrc" value="${myMember.profileImageUrl}" />
							<img src="${profileImageSrc}" alt="프로필 사진">
						</c:otherwise>
					</c:choose>
				</div>
				<div class="my-profile-copy">
					<p class="eyebrow">PROFILE</p>
					<h2><c:out value="${myMember.memberName}" /></h2>
					<p>
						<c:choose>
							<c:when test="${empty myMember.profileMessage}">
								아직 남긴 소개가 없습니다.
							</c:when>
							<c:otherwise><c:out value="${myMember.profileMessage}" /></c:otherwise>
						</c:choose>
					</p>
					<c:choose>
						<c:when test="${usageCount ge 20}">
							<c:set var="distanceLevel" value="8" />
						</c:when>
						<c:when test="${usageCount ge 14}">
							<c:set var="distanceLevel" value="7" />
						</c:when>
						<c:when test="${usageCount ge 10}">
							<c:set var="distanceLevel" value="6" />
						</c:when>
						<c:when test="${usageCount ge 7}">
							<c:set var="distanceLevel" value="5" />
						</c:when>
						<c:when test="${usageCount ge 5}">
							<c:set var="distanceLevel" value="4" />
						</c:when>
						<c:when test="${usageCount ge 3}">
							<c:set var="distanceLevel" value="3" />
						</c:when>
						<c:when test="${usageCount ge 2}">
							<c:set var="distanceLevel" value="2" />
						</c:when>
						<c:when test="${usageCount ge 1}">
							<c:set var="distanceLevel" value="1" />
						</c:when>
					</c:choose>
					<c:set var="orbitRange" value="해왕성 30.1 AU · 천왕성 19.2 AU · 토성 9.6 AU · 목성 5.2 AU · 화성 1.5 AU · 지구 1.0 AU · 금성 0.72 AU · 수성 0.39 AU" />
					<c:if test="${sunStage}">
						<c:set var="orbitRange" value="${orbitRange} · 태양 0 AU" />
					</c:if>
					<div class="profile-temperature temperature-${distanceLevel}" aria-label="나의 궤도">
						<div class="temperature-head">
							<span>나의 궤도</span>
							<strong class="temperature-current" tabindex="0"
								data-range="${orbitRange}">
								<c:choose>
									<c:when test="${distanceLevel ge 8}">태양에 닿았습니다</c:when>
									<c:when test="${distanceLevel eq 7}">태양까지 0.39 AU</c:when>
									<c:when test="${distanceLevel eq 6}">태양까지 0.72 AU</c:when>
									<c:when test="${distanceLevel eq 5}">태양까지 1.0 AU</c:when>
									<c:when test="${distanceLevel eq 4}">태양까지 1.5 AU</c:when>
									<c:when test="${distanceLevel eq 3}">태양까지 5.2 AU</c:when>
									<c:when test="${distanceLevel eq 2}">태양까지 9.6 AU</c:when>
									<c:when test="${distanceLevel eq 1}">태양까지 19.2 AU</c:when>
									<c:otherwise>태양까지 30.1 AU</c:otherwise>
								</c:choose>
							</strong>
						</div>
						<div class="temperature-bar" aria-hidden="true">
							<span class="temperature-fill"></span>
							<span class="temperature-marker"></span>
						</div>
						<div class="temperature-meta">
							<em>
								<c:choose>
									<c:when test="${sunStage}">태양 단계가 열렸습니다</c:when>
									<c:when test="${usageCount ge 14}">태양까지 ${20 - usageCount}회 남음</c:when>
									<c:when test="${usageCount ge 10}">다음 궤도까지 ${14 - usageCount}회 남음</c:when>
									<c:when test="${usageCount ge 7}">다음 궤도까지 ${10 - usageCount}회 남음</c:when>
									<c:when test="${usageCount ge 5}">다음 궤도까지 ${7 - usageCount}회 남음</c:when>
									<c:when test="${usageCount ge 3}">다음 궤도까지 ${5 - usageCount}회 남음</c:when>
									<c:when test="${usageCount ge 2}">다음 궤도까지 ${3 - usageCount}회 남음</c:when>
									<c:when test="${usageCount ge 1}">다음 궤도까지 ${2 - usageCount}회 남음</c:when>
									<c:otherwise>다음 궤도까지 1회 남음</c:otherwise>
								</c:choose>
							</em>
						</div>
					</div>
				</div>
				<div class="planet-stage-panel distance-stage-panel${sunStage ? ' solar-stage-panel' : ''}" aria-label="궤도 단계표">
					<strong>궤도 단계표</strong>
					<ol>
						<li class="${distanceLevel eq 0 ? 'active' : ''}">
							<span>해왕성</span>
							<em>30.1 AU</em>
						</li>
						<li class="${distanceLevel eq 1 ? 'active' : ''}">
							<span>천왕성</span>
							<em>19.2 AU</em>
						</li>
						<li class="${distanceLevel eq 2 ? 'active' : ''}">
							<span>토성</span>
							<em>9.6 AU</em>
						</li>
						<li class="${distanceLevel eq 3 ? 'active' : ''}">
							<span>목성</span>
							<em>5.2 AU</em>
						</li>
						<li class="${distanceLevel eq 4 ? 'active' : ''}">
							<span>화성</span>
							<em>1.5 AU</em>
						</li>
						<li class="${distanceLevel eq 5 ? 'active' : ''}">
							<span>지구</span>
							<em>1.0 AU</em>
						</li>
						<li class="${distanceLevel eq 6 ? 'active' : ''}">
							<span>금성</span>
							<em>0.72 AU</em>
						</li>
						<li class="${distanceLevel eq 7 ? 'active' : ''}">
							<span>수성</span>
							<em>0.39 AU</em>
						</li>
						<c:if test="${sunStage}">
							<li class="${distanceLevel ge 8 ? 'active sun-stage' : 'sun-stage'}">
								<span>태양</span>
							</li>
						</c:if>
					</ol>
				</div>
			</section>

			<section class="my-panel settings-panel">
				<div class="section-heading">
					<div>
						<p class="eyebrow">PRIVATE INFO</p>
						<h2>계정 설정</h2>
					</div>
				</div>
				<div class="my-setting-list">
					<div class="setting-row">
						<span>
							<strong>프로필 수정</strong>
							<em>닉네임과 상태 메시지를 변경합니다.</em>
						</span>
						<a class="soft-action" href="#profileEditModal">수정하기</a>
					</div>
					<div class="setting-row">
						<span>
							<strong>ID/PW 변경</strong>
							<em>로그인에 사용하는 ID와 비밀번호를 변경합니다.</em>
						</span>
						<a class="soft-action" href="<c:url value='/member/my/account' />">변경하기</a>
					</div>
					<div class="setting-row danger-setting-row">
						<span>
							<strong>회원탈퇴</strong>
							<em>계정과 관련된 정보를 삭제되며 되돌릴 수 없습니다.</em>
						</span>
						<a class="soft-action danger-action" href="#withdrawModal">진행하기</a>
					</div>
				</div>
			</section>

			<section class="my-panel info-panel">
				<div class="section-heading">
					<div>
						<p class="eyebrow">ABOUT MUTBYEOL</p>
						<h2>서비스 정보</h2>
					</div>
				</div>
				<div class="info-link-list">
					<a class="info-link-card" href="#serviceInfoModal">
						<span>
							<strong>뭇별 소개</strong>
							<em>별의 무리처럼 약속과 기록을 모으는 서비스입니다.</em>
						</span>
						<i>보기</i>
					</a>
					<a class="info-link-card" href="#developerInfoModal">
						<span>
							<strong>개발자 정보</strong>
							<em>프로젝트 제작 목적과 구현 범위를 확인합니다.</em>
						</span>
						<i>보기</i>
					</a>
					<a class="info-link-card" href="#featureInfoModal">
						<span>
							<strong>기능 안내</strong>
							<em>기능별 안내는 현재 준비 중입니다.</em>
						</span>
						<i>보기</i>
					</a>
				</div>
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
			<a class="nav-item" href="<c:url value='/rooms/edit' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-edit.svg' />" alt="">
				<em>수정</em>
			</a>
			<a class="nav-item active" href="<c:url value='/member/my' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-my.svg' />" alt="">
				<em>마이</em>
			</a>
		</nav>

		<div class="modal-flow" id="profileEditModal" role="dialog" aria-labelledby="profileEditTitle">
			<a class="modal-backdrop" href="#"></a>
			<section class="modal-card profile-modal-card">
				<h2 id="profileEditTitle">프로필 수정</h2>
				<c:url var="profileUpdateUrl" value="/member/my/profile">
					<c:param name="${csrfParameterName}" value="${csrfToken}" />
				</c:url>
				<form class="my-form" action="${profileUpdateUrl}" method="post" enctype="multipart/form-data">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<label for="displayName">닉네임</label>
					<input id="displayName" type="text" name="displayName" maxlength="50" value="${fn:escapeXml(myMember.memberName)}" required>

					<label for="profileMessage">상태 메시지</label>
					<textarea id="profileMessage" name="profileMessage" maxlength="120" rows="4" placeholder="나의 우주에 남길 짧은 문장"><c:out value="${myMember.profileMessage}" /></textarea>

					<label for="profileImageFile">프로필 사진</label>
					<div class="profile-upload-field">
						<input id="profileImageFile" type="file" name="profileImageFile" accept="image/*">
						<p>이미지를 선택하면 기존 프로필 사진을 대체합니다. 최대 20MB까지 업로드할 수 있습니다.</p>
					</div>

					<div class="modal-actions">
						<a href="#">닫기</a>
						<button type="submit">저장하기</button>
					</div>
				</form>
			</section>
		</div>

		<div class="modal-flow" id="serviceInfoModal" role="dialog" aria-labelledby="serviceInfoTitle">
			<a class="modal-backdrop" href="#"></a>
			<section class="modal-card profile-modal-card">
				<p class="eyebrow">SERVICE</p>
				<h2 id="serviceInfoTitle">뭇별 소개</h2>
				<p class="modal-info-copy">
					뭇별은 순우리말로 별의 무리를 뜻합니다. 친구들과 가능한 날을 함께 고르고,
					확정된 약속은 하나의 별처럼 남겨 기록하는 일정 아카이브 서비스입니다.
				</p>
				<p class="modal-info-copy">
					학습(개발/정보보안)을 위해 보안 기능을 구현하는 단계이며, 실제 개인정보 입력은 권장하지 않습니다.
				</p>
				<div class="modal-actions">
					<a href="#">닫기</a>
				</div>
			</section>
		</div>

		<div class="modal-flow" id="withdrawModal" role="dialog" aria-labelledby="withdrawTitle">
			<a class="modal-backdrop" href="#"></a>
			<section class="modal-card profile-modal-card">
				<p class="eyebrow">ACCOUNT</p>
				<h2 id="withdrawTitle">회원탈퇴</h2>
				<p class="danger-copy">탈퇴는 되돌릴 수 없습니다. 계속하려면 아래 입력칸에 <strong>확인했습니다</strong>를 입력해 주세요.</p>
				<form class="withdraw-form" action="<c:url value='/member/my/withdraw' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<input type="text" name="confirmText" autocomplete="off" placeholder="확인했습니다">
					<div class="modal-actions">
						<a href="#">닫기</a>
						<button type="submit">회원탈퇴</button>
					</div>
				</form>
			</section>
		</div>

		<div class="modal-flow" id="developerInfoModal" role="dialog" aria-labelledby="developerInfoTitle">
			<a class="modal-backdrop" href="#"></a>
			<section class="modal-card profile-modal-card">
				<p class="eyebrow">DEVELOPER</p>
				<h2 id="developerInfoTitle">개발 정보</h2>
				<p class="modal-info-copy">
					뭇별은 Spring MVC, JSP, Supabase, Ubuntu, Oracle VM을 기반으로 제작 운영되고있습니다.
					웹 서비스 구현부터 서버 운영, 배포, 보안까지 직접 경험하고 학습하기 위해 제작되었습니다.
				</p>
				<div class="developer-note">
					<strong>개발자 정보</strong>
					<p class="modal-info-copy">
						정보보안학과 3학년 재학중 / 기타 정보 비공개
					</p>
				</div>
				<div class="modal-actions">
					<a href="#">닫기</a>
				</div>
			</section>
		</div>

		<div class="modal-flow" id="featureInfoModal" role="dialog" aria-labelledby="featureInfoTitle">
			<a class="modal-backdrop" href="#"></a>
			<section class="modal-card profile-modal-card feature-modal-card">
				<p class="eyebrow">FEATURES</p>
				<h2 id="featureInfoTitle">기능 안내</h2>
				<p class="modal-info-copy">
					뭇별은 약속을 하나의 별로 만들고, 함께 가능한 날을 맞춘 뒤,
					그날의 기억을 기록으로 남기는 서비스입니다.
				</p>
				<div class="feature-guide">
					<div class="developer-note">
						<strong>01 · 별 만들기</strong>
						<span>홈의 별 만들기에서 약속 이름을 입력해 새로운 약속 방을 만듭니다. 날짜는 방을 만든 뒤 참여자들과 함께 정합니다.</span>
					</div>
					<div class="developer-note">
						<strong>02 · 초대하고 합류하기</strong>
						<span>약속 방의 초대 링크나 코드를 친구에게 공유하세요. 친구는 링크를 열거나 홈에서 코드를 입력해 별에 합류할 수 있습니다.</span>
					</div>
					<div class="developer-note">
						<strong>03 · 함께 가능한 날 맞추기</strong>
						<span>각자 가능한 날짜를 캘린더에서 선택하면 겹치는 날이 모입니다. 방을 만든 사람은 가장 많이 겹친 날을 확인해 약속을 확정합니다.</span>
					</div>
					<div class="developer-note">
						<strong>04 · 약속을 기록으로 남기기</strong>
						<span>모이는 날이 지나면 감정, 약속 일기, 사진, 영상 링크를 남길 수 있습니다. 내 기록을 먼저 저장하면 다른 참여자의 기록도 함께 볼 수 있습니다.</span>
					</div>
					<div class="developer-note">
						<strong>05 · 별들로 관계 살펴보기</strong>
						<span>별들에서는 함께한 사람들과 약속이 관계 은하처럼 모입니다. 별 배치를 수정하고 저장해 나만의 관계 지도를 만들 수 있습니다.</span>
					</div>
					<div class="developer-note">
						<strong>06 · 수정에서 한눈에 관리하기</strong>
						<span>수정 메뉴에서 별 이름, 상태, 날짜로 약속을 찾고 방 내용 수정이나 기록 보기를 이어갈 수 있습니다.</span>
					</div>
				</div>
				<div class="modal-actions">
					<a href="#">닫기</a>
				</div>
			</section>
		</div>
	</div>
	<script>
		document.addEventListener("DOMContentLoaded", function () {
			var alertBox = document.querySelector(".my-shell .page-alert");
			if (!alertBox) {
				return;
			}

			window.setTimeout(function () {
				alertBox.classList.add("is-hiding");
			}, 2600);

			window.setTimeout(function () {
				alertBox.remove();
			}, 3200);
		});
	</script>
</body>
</html>
