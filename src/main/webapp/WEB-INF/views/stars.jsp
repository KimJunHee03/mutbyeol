<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>&#47943;&#48324; Stars</title>
	<link rel="icon" type="image/svg+xml" href="<c:url value='/resources/images/favicon.svg' />">
	<link rel="stylesheet" href="<c:url value='/resources/css/main.css' />">
</head>
<body>
	<div class="app-shell galaxy-shell">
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
					<span>STAR FIELD</span>
				</h1>
			</div>
			<nav class="utility-nav" aria-label="&#49345;&#45800; &#47700;&#45684;">
				<a class="utility-link" href="<c:url value='/rooms/create' />">&#48324; &#47564;&#46308;&#44592;</a>
				<a class="utility-link" href="<c:url value='/main' />">&#54856;</a>
				<a class="utility-link" href="<c:url value='/member/my' />">&#47560;&#51060;</a>
				<form class="utility-form" action="<c:url value='/member/logout' />" method="post">
					<input type="hidden" name="${csrfParameterName}" value="${csrfToken}">
					<button class="utility-link" type="submit">&#47196;&#44536;&#50500;&#50883;</button>
				</form>
			</nav>
		</header>

		<main class="galaxy-layout">
			<section class="galaxy-hero">
				<div class="section-heading">
					<div>
						<p class="eyebrow">RELATION GALAXY</p>
						<h2>&#51088;&#51452; &#47564;&#45212; &#49324;&#46988;&#46308; &#44225;&#51004;&#47196; &#48324;&#46308;&#51060; &#47784;&#51077;&#45768;&#45796;</h2>
					</div>
					<div class="galaxy-tools" aria-label="&#48324; &#48176;&#52824; &#46020;&#44396;">
						<span class="status-chip">&#48324; ${starCount}</span>
						<c:if test="${not empty roomStars}">
							<button type="button" class="galaxy-layout-button" data-layout-edit>&#48176;&#52824; &#49688;&#51221;</button>
							<button type="button" class="galaxy-layout-button save" data-layout-save hidden>&#51200;&#51109;</button>
							<button type="button" class="galaxy-layout-button reset" data-layout-reset hidden>&#52488;&#44592;&#54868;</button>
						</c:if>
					</div>
				</div>

				<c:choose>
					<c:when test="${empty roomStars and not sunStage}">
						<div class="empty-stars galaxy-empty">
							<div class="empty-orbit" aria-hidden="true"></div>
							<strong>&#50500;&#51649; &#48372;&#50668;&#51460; &#48324;&#51060; &#50630;&#49845;&#45768;&#45796;.</strong>
							<p>&#47700;&#51064;&#50640;&#49436; &#48324;&#51012; &#47564;&#46308;&#44256; &#54632;&#44760; &#44032;&#45733;&#54620; &#45216;&#51012; &#47582;&#52628;&#47732; &#51060;&#44275;&#50640; &#51088;&#50672;&#49828;&#47101;&#44172; &#49939;&#51077;&#45768;&#45796;.</p>
						</div>
					</c:when>
					<c:otherwise>
						<div class="galaxy-canvas" aria-label="&#44288;&#44228;&#48324; &#51648;&#46020;">
							<div class="milky-way-band" aria-hidden="true"></div>
							<svg class="galaxy-links" aria-hidden="true"></svg>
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
								<a class="galaxy-star ${star.galaxyPositionClass} ${star.clusterClass} warmth-${star.warmthLevel} ${star.statusClass}${param.findRoomId eq star.roomId ? ' is-found' : ''}"
									href="${starHref}"
									data-room-id="${star.roomId}"
									data-relation-id="${star.dominantRelationId}"
									data-relation-ids="${star.relationMemberIds}"
									data-relation-name="${fn:escapeXml(star.dominantRelationName)}"
									data-relation-names="${fn:escapeXml(star.relationMemberNames)}"
									data-sequence="${star.positionIndex}"
									aria-label="${fn:escapeXml(star.title)} &#48372;&#44592;">
									<span class="galaxy-star-core"></span>
									<span class="galaxy-star-label">
										<strong><c:out value="${star.title}" /></strong>
										<c:choose>
											<c:when test="${not empty star.dominantRelationName}">
												<em><c:out value="${star.dominantRelationName}" /> &#183; ${star.relationMeetCount}&#48264; &#54632;&#44760;</em>
											</c:when>
											<c:otherwise>
												<em>&#45208;&#51032; &#48324;</em>
											</c:otherwise>
										</c:choose>
									</span>
								</a>
							</c:forEach>
							<c:if test="${sunStage}">
								<a class="galaxy-star galaxy-sun-star galaxy-pos-sun"
									href="<c:url value='/member/my' />"
									data-room-id="sun-easter-egg"
									data-relation-id="0"
									data-relation-ids=""
									data-relation-name="&#53468;&#50577;"
									data-relation-names="&#53468;&#50577;"
									data-sequence="999"
									aria-label="&#53468;&#50577; &#48372;&#44592;">
									<span class="galaxy-star-core"></span>
									<span class="galaxy-star-label">
										<strong>&#53468;&#50577;</strong>
										<em>&#51060;&#49828;&#53552;&#50640;&#44536;</em>
									</span>
								</a>
							</c:if>
						</div>
					</c:otherwise>
				</c:choose>

				<div class="legend-row galaxy-legend">
					<span class="legend-item" role="button" tabindex="0">
						<i class="legend-dot pending-dot"></i>&#49457;&#50868;&#44592;
						<small class="legend-tip">&#50500;&#51649; &#47784;&#51060;&#45716; &#45216;&#51012; &#54632;&#44760; &#47582;&#52628;&#45716; &#51473;&#51064; &#48324;&#51077;&#45768;&#45796;.</small>
					</span>
					<span class="legend-item" role="button" tabindex="0">
						<i class="legend-dot active-dot"></i>&#51216;&#54868;&#46108; &#48324;
						<small class="legend-tip">&#49892;&#51228;&#47196; &#47784;&#51060;&#45716; &#45216;&#51060; &#54869;&#51221;&#46108; &#48324;&#51077;&#45768;&#45796;.</small>
					</span>
					<span class="legend-item" role="button" tabindex="0">
						<i class="legend-dot warmth-dot"></i>&#46384;&#46319;&#54620; &#48324;
						<small class="legend-tip">&#44057;&#51008; &#49324;&#46988;&#46308;&#44284; &#51088;&#51452; &#47564;&#45216;&#49688;&#47197; &#48324;&#51060; &#51008;&#51008;&#54616;&#44172; &#48521;&#50612;&#51665;&#45768;&#45796;.</small>
					</span>
				</div>
			</section>
		</main>

		<nav class="bottom-nav" aria-label="&#54616;&#45800; &#45236;&#48708;&#44172;&#51060;&#49496;">
			<a class="nav-item" href="<c:url value='/main' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-home.svg' />" alt="">
				<em>&#54856;</em>
			</a>
			<a class="nav-item active" href="<c:url value='/stars' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-stars.svg' />" alt="">
				<em>&#48324;&#46308;</em>
			</a>
			<a class="nav-item" href="<c:url value='/rooms/edit' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-edit.svg' />" alt="">
				<em>&#49688;&#51221;</em>
			</a>
			<a class="nav-item" href="<c:url value='/member/my' />">
				<img class="nav-icon-img" src="<c:url value='/resources/images/icons/nav-my.svg' />" alt="">
				<em>&#47560;&#51060;</em>
			</a>
		</nav>
	</div>

	<script>
		document.addEventListener("DOMContentLoaded", function () {
			var canvas = document.querySelector(".galaxy-canvas");
			var svg = document.querySelector(".galaxy-links");
			if (!canvas || !svg) {
				return;
			}

			var storageKey = "mutbyeol.galaxy.layout.v1.${sessionScope.loginMember.memberId}";
			var editButton = document.querySelector("[data-layout-edit]");
			var saveButton = document.querySelector("[data-layout-save]");
			var resetButton = document.querySelector("[data-layout-reset]");
			var isEditing = false;
			var draggedStar = null;
			var activePointerId = null;

			function readSavedLayout() {
				try {
					return JSON.parse(localStorage.getItem(storageKey) || "{}");
				} catch (error) {
					return {};
				}
			}

			function writeSavedLayout(layout) {
				try {
					localStorage.setItem(storageKey, JSON.stringify(layout));
				} catch (error) {
					return;
				}
			}

			function applySavedLayout() {
				var layout = readSavedLayout();
				document.querySelectorAll(".galaxy-star").forEach(function (star) {
					var roomId = star.getAttribute("data-room-id");
					if (!roomId || !layout[roomId]) {
						return;
					}
					star.style.left = layout[roomId].left + "%";
					star.style.top = layout[roomId].top + "%";
				});
			}

			function getStarPercent(star) {
				var bounds = canvas.getBoundingClientRect();
				var rect = star.getBoundingClientRect();
				return {
					left: ((rect.left - bounds.left) / bounds.width) * 100,
					top: ((rect.top - bounds.top) / bounds.height) * 100
				};
			}

			function saveCurrentLayout() {
				var layout = {};
				document.querySelectorAll(".galaxy-star").forEach(function (star) {
					var roomId = star.getAttribute("data-room-id");
					if (!roomId) {
						return;
					}
					var percent = getStarPercent(star);
					layout[roomId] = {
						left: Math.round(percent.left * 10) / 10,
						top: Math.round(percent.top * 10) / 10
					};
				});
				writeSavedLayout(layout);
			}

			function setEditing(nextEditing) {
				isEditing = nextEditing;
				canvas.classList.toggle("is-editing", isEditing);
				if (editButton) {
					editButton.hidden = isEditing;
				}
				if (saveButton) {
					saveButton.hidden = !isEditing;
				}
				if (resetButton) {
					resetButton.hidden = !isEditing;
				}
			}

			function drawLinks() {
				var bounds = canvas.getBoundingClientRect();
				svg.setAttribute("viewBox", "0 0 " + bounds.width + " " + bounds.height);
				svg.innerHTML = "";

				var groups = {};
				document.querySelectorAll(".galaxy-star").forEach(function (star) {
					var relationIds = (star.getAttribute("data-relation-ids") || star.getAttribute("data-relation-id") || "")
						.split(",")
						.map(function (id) { return id.trim(); })
						.filter(function (id, index, ids) {
							return id && id !== "0" && ids.indexOf(id) === index;
						});
					relationIds.forEach(function (relationId) {
						if (!groups[relationId]) {
							groups[relationId] = [];
						}
						groups[relationId].push(star);
					});
				});

				var drawnPairs = {};
				Object.keys(groups).forEach(function (relationId) {
					var stars = groups[relationId].sort(function (a, b) {
						return Number(a.getAttribute("data-sequence")) - Number(b.getAttribute("data-sequence"));
					});
					if (stars.length < 2) {
						return;
					}

					for (var i = 0; i < stars.length - 1; i++) {
						var fromRoomId = stars[i].getAttribute("href");
						var toRoomId = stars[i + 1].getAttribute("href");
						var pairKey = [fromRoomId, toRoomId].sort().join("|");
						if (drawnPairs[pairKey]) {
							continue;
						}
						drawnPairs[pairKey] = true;
						var from = stars[i].getBoundingClientRect();
						var to = stars[i + 1].getBoundingClientRect();
						var line = document.createElementNS("http://www.w3.org/2000/svg", "line");
						line.setAttribute("x1", from.left + from.width / 2 - bounds.left);
						line.setAttribute("y1", from.top + from.height / 2 - bounds.top);
						line.setAttribute("x2", to.left + to.width / 2 - bounds.left);
						line.setAttribute("y2", to.top + to.height / 2 - bounds.top);
						line.setAttribute("class", "galaxy-link-line");
						svg.appendChild(line);
					}
				});
			}

			function moveStar(star, clientX, clientY) {
				var bounds = canvas.getBoundingClientRect();
				var starWidth = star.offsetWidth;
				var starHeight = star.offsetHeight;
				var left = ((clientX - bounds.left - starWidth / 2) / bounds.width) * 100;
				var top = ((clientY - bounds.top - starHeight / 2) / bounds.height) * 100;
				var maxLeft = 100 - (starWidth / bounds.width) * 100;
				var maxTop = 100 - (starHeight / bounds.height) * 100;
				left = Math.max(1, Math.min(maxLeft - 1, left));
				top = Math.max(1, Math.min(maxTop - 1, top));
				star.style.left = left + "%";
				star.style.top = top + "%";
				drawLinks();
			}

			applySavedLayout();
			drawLinks();
			window.addEventListener("resize", drawLinks);

			if (editButton) {
				editButton.addEventListener("click", function () {
					setEditing(!isEditing);
				});
			}
			if (saveButton) {
				saveButton.addEventListener("click", function () {
					saveCurrentLayout();
					setEditing(false);
				});
			}
			if (resetButton) {
				resetButton.addEventListener("click", function () {
					if (!window.confirm("\uC800\uC7A5\uB41C \uBCC4 \uBC30\uCE58\uB97C \uCD08\uAE30\uD654\uD560\uAE4C\uC694?")) {
						return;
					}
					try {
						localStorage.removeItem(storageKey);
					} catch (error) {
						return;
					}
					document.querySelectorAll(".galaxy-star").forEach(function (star) {
						star.style.left = "";
						star.style.top = "";
					});
					drawLinks();
					setEditing(false);
				});
			}

			document.querySelectorAll(".galaxy-star").forEach(function (star) {
				star.addEventListener("click", function (event) {
					if (isEditing) {
						event.preventDefault();
					}
				});
				star.addEventListener("pointerdown", function (event) {
					if (!isEditing) {
						return;
					}
					event.preventDefault();
					draggedStar = star;
					activePointerId = event.pointerId;
					star.classList.add("is-dragging");
					star.setPointerCapture(event.pointerId);
					moveStar(star, event.clientX, event.clientY);
				});
				star.addEventListener("pointermove", function (event) {
					if (!draggedStar || draggedStar !== star || event.pointerId !== activePointerId) {
						return;
					}
					moveStar(star, event.clientX, event.clientY);
				});
				star.addEventListener("pointerup", function (event) {
					if (draggedStar === star && event.pointerId === activePointerId) {
						star.classList.remove("is-dragging");
						draggedStar = null;
						activePointerId = null;
					}
				});
				star.addEventListener("pointercancel", function () {
					star.classList.remove("is-dragging");
					draggedStar = null;
					activePointerId = null;
				});
			});

			var foundStar = document.querySelector(".galaxy-star.is-found");
			if (foundStar) {
				foundStar.classList.add("is-finding");
				window.setTimeout(function () {
					foundStar.classList.remove("is-finding");
					foundStar.classList.remove("is-found");
				}, 4300);
			}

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
		});
	</script>
</body>
</html>
