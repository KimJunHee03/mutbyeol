(function () {
	var weekdays = ["\uC77C", "\uC6D4", "\uD654", "\uC218", "\uBAA9", "\uAE08", "\uD1A0"];
	var defaultTime = "12:00";

	function pad(value) {
		return String(value).padStart(2, "0");
	}

	function toDateKey(date) {
		return date.getFullYear() + "-" + pad(date.getMonth() + 1) + "-" + pad(date.getDate()) + "T" + defaultTime;
	}

	function parseDateKey(value) {
		if (!value) {
			return null;
		}
		var parsed = new Date(value);
		return isNaN(parsed.getTime()) ? null : parsed;
	}

	function formatKorean(value) {
		var parsed = parseDateKey(value);
		if (!parsed) {
			return "";
		}
		return (parsed.getMonth() + 1) + "\uC6D4 " + parsed.getDate() + "\uC77C "
			+ weekdays[parsed.getDay()] + "\uC694\uC77C";
	}

	function setMonthTitle(calendar, monthDate) {
		var title = calendar.querySelector("[data-calendar-title]");
		if (title) {
			title.textContent = monthDate.getFullYear() + "\uB144 " + (monthDate.getMonth() + 1) + "\uC6D4";
		}
	}

	function renderWeekdays(calendar) {
		var container = calendar.querySelector("[data-calendar-weekdays]");
		if (!container || container.children.length > 0) {
			return;
		}
		weekdays.forEach(function (day) {
			var item = document.createElement("span");
			item.textContent = day;
			container.appendChild(item);
		});
	}

	function renderSelected(calendar, state) {
		var singleText = calendar.querySelector("[data-calendar-selected]");
		var list = calendar.querySelector("[data-calendar-selected-list]");
		var toggle = calendar.closest(".calendar-collapsible") ? calendar.closest(".calendar-collapsible").querySelector("[data-calendar-toggle]") : null;

		if (state.mode === "single" && singleText) {
			singleText.textContent = state.selected ? formatKorean(state.selected) : "\uC120\uD0DD\uB41C \uB0A0\uC9DC\uAC00 \uC5C6\uC2B5\uB2C8\uB2E4.";
		}

		if (state.mode === "single" && toggle) {
			toggle.querySelector("span").textContent = state.selected ? formatKorean(state.selected) : toggle.dataset.emptyText;
		}

		if (state.mode === "multi" && list) {
			list.innerHTML = "";
			Array.from(state.selectedSet).sort().forEach(function (value) {
				var chip = document.createElement("span");
				chip.className = "calendar-chip";
				chip.textContent = formatKorean(value);
				list.appendChild(chip);
			});
			if (state.selectedSet.size === 0) {
				var empty = document.createElement("span");
				empty.className = "calendar-empty-chip";
				empty.textContent = "\uC120\uD0DD\uB41C \uD6C4\uBCF4 \uB0A0\uC9DC\uAC00 \uC5C6\uC2B5\uB2C8\uB2E4.";
				list.appendChild(empty);
			}
		}

		if (state.mode === "multi" && toggle) {
			toggle.querySelector("span").textContent = state.selectedSet.size > 0
				? state.selectedSet.size + "\uAC1C \uB0A0\uC9DC \uC120\uD0DD\uB428"
				: toggle.dataset.emptyText;
		}
	}

	function readCandidates(calendar) {
		var candidates = {};
		calendar.querySelectorAll("[data-candidate-marker]").forEach(function (marker) {
			if (!marker.dataset.date) {
				return;
			}
			candidates[marker.dataset.date.slice(0, 10)] = {
				available: marker.dataset.available || "0",
				total: marker.dataset.total || "0",
				recommended: marker.dataset.recommended === "true",
				canConfirm: marker.dataset.canConfirm === "true",
				formId: marker.dataset.formId || ""
			};
		});
		return candidates;
	}

	function confirmCandidateDate(candidate, value) {
		var form = document.getElementById(candidate.formId);
		if (!form) {
			return;
		}
		var message = formatKorean(value) + "\uC744(\uB97C) \uC2E4\uC81C\uB85C \uBAA8\uC774\uB294 \uB0A0\uB85C \uD655\uC815\uD560\uAE4C\uC694?";
		if (!window.confirm(message)) {
			return;
		}
		if (form.requestSubmit) {
			form.requestSubmit();
		} else {
			form.submit();
		}
	}

	function renderCandidateDay(button, candidate, value) {
		button.classList.add("candidate-day");
		if (candidate.recommended) {
			button.classList.add("recommended-day");
		}
		if (candidate.canConfirm && candidate.formId) {
			button.classList.add("confirmable-day");
			button.setAttribute("role", "button");
			button.setAttribute("tabindex", "0");
			button.setAttribute("title", "\uC774 \uB0A0\uC744 \uD655\uC815\uD558\uAE30");
		}

		var meta = document.createElement("span");
		meta.className = "candidate-day-meta";
		meta.textContent = candidate.available + "/" + candidate.total + "\uBA85";
		button.appendChild(meta);

		if (candidate.recommended) {
			var badge = document.createElement("span");
			badge.className = "candidate-day-badge";
			badge.textContent = candidate.canConfirm ? "\uC120\uD0DD" : "\uCD5C\uC801";
			button.appendChild(badge);
		}

		if (candidate.canConfirm && candidate.formId) {
			button.addEventListener("click", function () {
				confirmCandidateDate(candidate, value);
			});
			button.addEventListener("keydown", function (event) {
				if (event.key === "Enter" || event.key === " ") {
					event.preventDefault();
					confirmCandidateDate(candidate, value);
				}
			});
		}
	}

	function syncHidden(calendar, state) {
		if (state.mode === "single") {
			var target = document.querySelector(calendar.dataset.target);
			if (target) {
				target.value = state.selected || "";
			}
			return;
		}

		var holder = document.querySelector(calendar.dataset.target);
		if (!holder) {
			return;
		}
		holder.innerHTML = "";
		Array.from(state.selectedSet).sort().forEach(function (value) {
			var input = document.createElement("input");
			input.type = "hidden";
			input.name = holder.dataset.name;
			input.value = value;
			holder.appendChild(input);
		});
	}

	function renderDays(calendar, state) {
		var days = calendar.querySelector("[data-calendar-days]");
		if (!days) {
			return;
		}
		days.innerHTML = "";
		setMonthTitle(calendar, state.monthDate);

		var year = state.monthDate.getFullYear();
		var month = state.monthDate.getMonth();
		var firstDay = new Date(year, month, 1).getDay();
		var lastDate = new Date(year, month + 1, 0).getDate();

		for (var blank = 0; blank < firstDay; blank++) {
			var spacer = document.createElement("span");
			spacer.className = "calendar-day blank";
			days.appendChild(spacer);
		}

		for (var day = 1; day <= lastDate; day++) {
			var date = new Date(year, month, day);
			var value = toDateKey(date);
			var button = document.createElement(state.mode === "readonly" ? "div" : "button");
			if (state.mode !== "readonly") {
				button.type = "button";
			}
			button.className = "calendar-day";
			var dayNumber = document.createElement("span");
			dayNumber.className = "calendar-day-number";
			dayNumber.textContent = day;
			button.appendChild(dayNumber);
			button.dataset.date = value;

			if (state.mode === "single" && state.selected && state.selected.slice(0, 10) === value.slice(0, 10)) {
				button.classList.add("selected");
			}
			if (state.mode === "multi" && state.selectedSet.has(value)) {
				button.classList.add("selected");
			}

			if (state.candidates && state.candidates[value.slice(0, 10)]) {
				renderCandidateDay(button, state.candidates[value.slice(0, 10)], value);
			}

			if (state.mode !== "readonly") {
				button.addEventListener("click", function () {
					var selectedDate = new Date(this.dataset.date);
					var selectedValue = toDateKey(selectedDate);
					if (state.mode === "single") {
						state.selected = selectedValue;
					} else if (state.selectedSet.has(selectedValue)) {
						state.selectedSet.delete(selectedValue);
					} else {
						state.selectedSet.add(selectedValue);
					}
					syncHidden(calendar, state);
					renderSelected(calendar, state);
					renderDays(calendar, state);
				});
			}
			days.appendChild(button);
		}
	}

	function initToggle(calendar) {
		var wrapper = calendar.closest(".calendar-collapsible");
		if (!wrapper) {
			return;
		}
		var toggle = wrapper.querySelector("[data-calendar-toggle]");
		var panel = wrapper.querySelector("[data-calendar-panel]");
		if (!toggle || !panel) {
			return;
		}
		panel.hidden = true;
		toggle.addEventListener("click", function () {
			var opened = wrapper.classList.toggle("is-open");
			panel.hidden = !opened;
			toggle.setAttribute("aria-expanded", opened ? "true" : "false");
		});
	}

	function initCalendar(calendar) {
		var mode = calendar.dataset.mode || "single";
		var initial = "";
		var selectedSet = new Set();
		var target = calendar.dataset.target ? document.querySelector(calendar.dataset.target) : null;
		var candidates = readCandidates(calendar);

		if (mode === "single" && target) {
			initial = target.value;
		}
		if (mode === "multi" && target) {
			target.querySelectorAll("input[type='hidden']").forEach(function (input) {
				if (input.value) {
					selectedSet.add(input.value);
				}
			});
			if (selectedSet.size > 0) {
				initial = Array.from(selectedSet).sort()[0];
			}
		}
		if (mode === "readonly") {
			var candidateDates = Object.keys(candidates).sort();
			if (candidateDates.length > 0) {
				initial = candidateDates[0] + "T" + defaultTime;
			}
		}

		var initialDate = parseDateKey(initial) || new Date();
		var state = {
			mode: mode,
			selected: initial || "",
			selectedSet: selectedSet,
			monthDate: new Date(initialDate.getFullYear(), initialDate.getMonth(), 1),
			candidates: candidates
		};

		renderWeekdays(calendar);
		renderSelected(calendar, state);
		renderDays(calendar, state);
		initToggle(calendar);

		var prev = calendar.querySelector("[data-calendar-prev]");
		var next = calendar.querySelector("[data-calendar-next]");
		if (prev) {
			prev.addEventListener("click", function () {
				state.monthDate.setMonth(state.monthDate.getMonth() - 1);
				renderDays(calendar, state);
			});
		}
		if (next) {
			next.addEventListener("click", function () {
				state.monthDate.setMonth(state.monthDate.getMonth() + 1);
				renderDays(calendar, state);
			});
		}
	}

	document.addEventListener("DOMContentLoaded", function () {
		document.querySelectorAll("[data-calendar]").forEach(initCalendar);
	});
})();
