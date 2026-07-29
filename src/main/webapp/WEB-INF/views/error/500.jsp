<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>잠시 흐름이 끊겼습니다 - 뭇별</title>
	<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/resources/images/favicon.svg">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
</head>
<body>
	<main class="app-shell error-shell">
		<section class="error-panel">
			<p class="eyebrow">SERVER ERROR</p>
			<h1>500 ERROR</h1>
			<p>전송한 데이터와 파일의 제한 범위를 초과하였습니다.</p>
			<a class="soft-action" href="${pageContext.request.contextPath}/main">메인으로</a>
		</section>
	</main>
</body>
</html>
