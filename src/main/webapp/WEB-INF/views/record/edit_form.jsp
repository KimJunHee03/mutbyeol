<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>뭇별 Record</title>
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
				<p class="eyebrow">STAR RECORD</p>
				<h1>별 기록하기</h1>
			</div>
			<nav class="utility-nav" aria-label="상단 메뉴">
				<c:if test="${canManage}">
					<c:url var="roomEditHeaderUrl" value="/rooms/edit">
						<c:param name="roomId" value="${roomStar.roomId}" />
					</c:url>
					<a class="utility-link" href="${roomEditHeaderUrl}">확정 날짜 수정</a>
				</c:if>
				<a class="utility-link" href="<c:url value='/main' />">홈</a>
				<a class="utility-link" href="<c:url value='/member/my' />">마이</a>
				<form class="utility-form" action="<c:url value='/member/logout' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<button class="utility-link" type="submit">로그아웃</button>
				</form>
			</nav>
		</header>

		<main class="record-layout">
			<section class="record-hero">
				<span class="record-star warmth-${roomStar.warmthLevel}"><i></i></span>
				<p class="eyebrow">CONFIRMED STAR</p>
				<h2><c:out value="${roomStar.title}" /></h2>
				<dl>
					<div>
						<dt>날짜</dt>
						<dd>
							<c:choose>
								<c:when test="${empty roomStar.displayAtText}">미정</c:when>
								<c:otherwise><c:out value="${roomStar.displayAtText}" /></c:otherwise>
							</c:choose>
						</dd>
					</div>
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
						<dt>참여</dt>
						<dd>${roomStar.participantCount}명</dd>
					</div>
				</dl>

				<c:if test="${canManage}">
					<c:url var="roomEditHeroUrl" value="/rooms/edit">
						<c:param name="roomId" value="${roomStar.roomId}" />
					</c:url>
					<a class="hero-edit-link" href="${roomEditHeroUrl}">확정 날짜 수정</a>
				</c:if>
			</section>

			<section class="record-panel">
				<c:if test="${param.saved eq 'true'}">
					<div class="form-alert">내 별 기록이 저장되었습니다. 이제 다른 참여자의 기록을 볼 수 있어요.</div>
				</c:if>
				<c:if test="${param.recordRequired eq 'true'}">
					<div class="form-alert">감정, 일기, 사진, 영상 중 하나 이상을 기록해 주세요.</div>
				</c:if>
				<c:if test="${param.imageUploadFail eq 'true'}">
					<div class="form-alert">이미지 파일만 업로드할 수 있습니다.</div>
				</c:if>
				<c:if test="${param.imageDeleted eq 'true'}">
					<div class="form-alert">선택한 사진이 삭제되었습니다.</div>
				</c:if>
				<c:if test="${param.imageDeleteFail eq 'true'}">
					<div class="form-alert">사진을 삭제하지 못했습니다.</div>
				</c:if>

				<c:if test="${empty memoryRecord or param.edit eq 'true' or param.recordRequired eq 'true'}">
					<c:if test="${not empty memoryRecord.imageUrls}">
						<div class="record-edit-images" aria-label="현재 업로드된 사진">
							<c:forEach var="imageUrl" items="${memoryRecord.imageUrls}" varStatus="imageStatus">
								<c:if test="${fn:startsWith(imageUrl, '/uploads/records/') or fn:startsWith(imageUrl, '/resources/uploads/records/')}">
									<c:url var="editRecordImageUrl" value="${imageUrl}" />
									<form class="record-edit-image" action="<c:url value='/records/images/delete' />" method="post"
										onsubmit="return confirm('이 사진을 기록에서 삭제할까요?');">
										<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
										<input type="hidden" name="roomId" value="${roomStar.roomId}">
										<input type="hidden" name="imageUrl" value="${fn:escapeXml(imageUrl)}">
										<img src="${editRecordImageUrl}" alt="수정할 기록 사진 ${imageStatus.count}">
										<button type="submit">삭제</button>
									</form>
								</c:if>
							</c:forEach>
						</div>
						<p class="field-help">사진을 삭제하면 확인 후 바로 기록에서 빠집니다. 새 사진을 선택하면 기존 사진 뒤에 추가됩니다.</p>
					</c:if>
					<c:url var="recordSaveUrl" value="/records/save">
						<c:param name="${csrfParameterName}" value="${csrfToken}" />
					</c:url>
					<form action="${recordSaveUrl}" method="post" class="record-form record-entry-form" enctype="multipart/form-data">
						<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
						<input type="hidden" name="roomId" value="${roomStar.roomId}">
						<input type="hidden" name="existingImageUrl" value="${fn:escapeXml(memoryRecord.imageUrl)}">

						<label for="emotion">제목</label>
						<input id="emotion" type="text" name="emotion" maxlength="30"
							placeholder="예: 오래 기억하고 싶은 저녁"
							value="${fn:escapeXml(memoryRecord.emotion)}">

						<label for="memo">약속 일기</label>
						<textarea id="memo" name="memo" rows="8" maxlength="2000"
							placeholder="함께 보낸 시간과 기억하고 싶은 장면을 적어보세요."><c:out value="${memoryRecord.memo}" /></textarea>

						<label for="imageFiles">사진 업로드</label>
						<input id="imageFiles" type="file" name="imageFiles" accept="image/*" multiple>

						<label for="videoUrl">영상 URL</label>
						<input id="videoUrl" type="url" name="videoUrl" maxlength="500"
							placeholder="영상 링크를 붙여 넣어 주세요."
							value="${fn:escapeXml(memoryRecord.videoUrl)}">

						<div class="record-actions">
							<a href="<c:url value='/main' />">메인으로</a>
							<button type="submit">
								<c:choose>
									<c:when test="${empty memoryRecord}">기록 저장</c:when>
									<c:otherwise>수정 저장</c:otherwise>
								</c:choose>
							</button>
						</div>
					</form>
				</c:if>

				<div class="record-community">
					<div class="room-select-head">
						<p class="eyebrow">SHARED RECORDS</p>
						<h2>함께 남긴 기록</h2>
					</div>

					<c:choose>
						<c:when test="${not recordUnlocked}">
							<div class="record-lock-box">
								<strong>내 기록을 먼저 남겨야 열립니다.</strong>
								<p>각자 자신의 시간을 기록한 뒤에만 다른 참여자의 일기, 사진, 영상을 확인할 수 있어요.</p>
							</div>
						</c:when>
						<c:otherwise>
							<div class="shared-record-list">
								<article class="shared-record-card my-record-card">
									<div class="shared-record-head">
										<strong>내 기록</strong>
										<span><c:out value="${memoryRecord.recordedAtText}" /></span>
									</div>
									<c:if test="${not empty memoryRecord.emotion}">
										<p class="shared-emotion"><c:out value="${memoryRecord.emotion}" /></p>
									</c:if>
									<c:if test="${not empty memoryRecord.memo}">
										<p class="shared-memo"><c:out value="${memoryRecord.memo}" /></p>
									</c:if>
									<div class="shared-media-links">
										<c:forEach var="imageUrl" items="${memoryRecord.imageUrls}" varStatus="imageStatus">
											<c:if test="${fn:startsWith(imageUrl, '/uploads/records/') or fn:startsWith(imageUrl, '/resources/uploads/records/')}">
												<c:url var="myRecordImageUrl" value="${imageUrl}" />
												<a class="shared-image-preview" href="${myRecordImageUrl}" target="_blank" rel="noopener noreferrer">
													<img src="${myRecordImageUrl}" alt="내 기록 사진 ${imageStatus.count}">
												</a>
											</c:if>
										</c:forEach>
										<c:if test="${not empty memoryRecord.videoUrl}">
											<c:if test="${fn:startsWith(memoryRecord.videoUrl, 'http://') or fn:startsWith(memoryRecord.videoUrl, 'https://')}">
												<a href="${fn:escapeXml(memoryRecord.videoUrl)}" target="_blank" rel="noopener noreferrer">영상 보기</a>
											</c:if>
										</c:if>
									</div>
									<div class="record-card-actions">
										<c:url var="recordEditUrl" value="/records/edit">
											<c:param name="roomId" value="${roomStar.roomId}" />
											<c:param name="edit" value="true" />
										</c:url>
										<a href="${recordEditUrl}">기록 수정하기</a>
									</div>
								</article>
								<c:if test="${empty otherRecords}">
									<div class="record-lock-box">
										<strong>아직 공개된 다른 기록이 없습니다.</strong>
										<p>다른 참여자가 자기 기록을 남기면 이곳에 차분히 쌓입니다.</p>
									</div>
								</c:if>
								<c:forEach var="record" items="${otherRecords}">
									<article class="shared-record-card">
										<div class="shared-record-head">
											<strong><c:out value="${record.writerName}" /></strong>
											<span><c:out value="${record.recordedAtText}" /></span>
										</div>
										<c:if test="${not empty record.emotion}">
											<p class="shared-emotion"><c:out value="${record.emotion}" /></p>
										</c:if>
										<c:if test="${not empty record.memo}">
											<p class="shared-memo"><c:out value="${record.memo}" /></p>
										</c:if>
										<div class="shared-media-links">
											<c:forEach var="imageUrl" items="${record.imageUrls}" varStatus="imageStatus">
												<c:if test="${fn:startsWith(imageUrl, '/uploads/records/') or fn:startsWith(imageUrl, '/resources/uploads/records/')}">
													<c:url var="otherRecordImageUrl" value="${imageUrl}" />
													<a class="shared-image-preview" href="${otherRecordImageUrl}" target="_blank" rel="noopener noreferrer">
														<img src="${otherRecordImageUrl}" alt="${fn:escapeXml(record.writerName)} 기록 사진 ${imageStatus.count}">
													</a>
												</c:if>
											</c:forEach>
											<c:if test="${not empty record.videoUrl}">
												<c:if test="${fn:startsWith(record.videoUrl, 'http://') or fn:startsWith(record.videoUrl, 'https://')}">
													<a href="${fn:escapeXml(record.videoUrl)}" target="_blank" rel="noopener noreferrer">영상 보기</a>
												</c:if>
											</c:if>
										</div>
									</article>
								</c:forEach>
							</div>
						</c:otherwise>
					</c:choose>
				</div>
			</section>
		</main>
	</div>
</body>
</html>
