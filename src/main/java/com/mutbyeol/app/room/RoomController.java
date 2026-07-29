package com.mutbyeol.app.room;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.mutbyeol.app.member.MemberVo;
import com.mutbyeol.app.room.DeleteVoteService.DeleteVoteResult;

@Controller
@RequestMapping("/rooms")
public class RoomController {

	private final RoomService roomService;
	private final ScheduleCandidateService scheduleCandidateService;
	private final DeleteVoteService deleteVoteService;

	@Autowired
	public RoomController(RoomService roomService, ScheduleCandidateService scheduleCandidateService,
			DeleteVoteService deleteVoteService) {
		this.roomService = roomService;
		this.scheduleCandidateService = scheduleCandidateService;
		this.deleteVoteService = deleteVoteService;
	}

	@RequestMapping(value = "/create", method = RequestMethod.GET)
	public String createForm(HttpSession session) {
		if (getLoginMember(session) == null) {
			return "redirect:/home?loginRequired=true";
		}
		return "room/create_form";
	}

	@RequestMapping(value = "/create", method = RequestMethod.POST)
	public String create(@RequestParam("title") String title,
			@RequestParam(value = "description", required = false) String description,
			@RequestParam(value = "placeName", required = false) String placeName,
			@RequestParam(value = "meetingAt", required = false) String meetingAt,
			@RequestParam(value = "candidateStartAt", required = false) String[] candidateStartAt,
			HttpSession session,
			Model model) {

		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		long roomId = roomService.createRoom(loginMember.getMemberId(), title, description,
				placeName, null, null);
		if (roomId <= 0) {
			model.addAttribute("roomError", true);
			model.addAttribute("title", title);
			model.addAttribute("description", description);
			model.addAttribute("placeName", placeName);
			model.addAttribute("meetingAt", meetingAt);
			return "room/create_form";
		}
		return "redirect:/rooms/detail?roomId=" + roomId;
	}

	@RequestMapping(value = "/join", method = RequestMethod.POST)
	public String join(@RequestParam("roomCode") String roomCode, HttpSession session) {
		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		String normalizedRoomCode = normalizeRoomCode(roomCode);
		if (normalizedRoomCode == null) {
			return "redirect:/main?joinFail=true";
		}
		Long roomId = roomService.joinRoom(loginMember.getMemberId(), normalizedRoomCode);
		return roomId == null ? "redirect:/main?joinFail=true" : "redirect:/rooms/detail?roomId=" + roomId;
	}

	@RequestMapping(value = "/invite", method = RequestMethod.GET)
	public String invite(@RequestParam("code") String roomCode, HttpSession session, Model model) {
		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		String normalizedRoomCode = normalizeRoomCode(roomCode);
		if (normalizedRoomCode == null) {
			return "redirect:/main?joinFail=true";
		}
		model.addAttribute("roomCode", normalizedRoomCode);
		return "room/invite_confirm";
	}

	@RequestMapping(value = "/detail", method = RequestMethod.GET)
	public String detail(@RequestParam("roomId") long roomId,
			HttpServletRequest request,
			HttpSession session,
			Model model) {

		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		RoomStarVo roomStar = roomService.getRoomStar(roomId, loginMember.getMemberId());
		if (roomStar == null) {
			return "redirect:/main?recordAccessDenied=true";
		}

		String inviteUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
				+ request.getContextPath() + "/rooms/invite?code=" + roomStar.getRoomCode();

		model.addAttribute("roomStar", roomStar);
		model.addAttribute("inviteUrl", inviteUrl);
		model.addAttribute("canManage", roomService.canManageRoom(roomId, loginMember.getMemberId()));
		model.addAttribute("participants", roomService.getRoomParticipants(roomId, loginMember.getMemberId()));
		model.addAttribute("candidates", scheduleCandidateService.getCandidates(roomId, loginMember.getMemberId()));
		model.addAttribute("myAvailableDateValues",
				scheduleCandidateService.getMyAvailableDateValues(roomId, loginMember.getMemberId()));
		model.addAttribute("deleteVoteSummary", deleteVoteService.getSummary(roomId, loginMember.getMemberId()));
		return "room/detail";
	}

	@RequestMapping(value = "/participants/remove", method = RequestMethod.POST)
	public String removeParticipant(@RequestParam("roomId") long roomId,
			@RequestParam("participantId") long participantId,
			HttpSession session) {

		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		boolean removed = roomService.removeParticipant(loginMember.getMemberId(), roomId, participantId);
		return removed ? "redirect:/rooms/detail?roomId=" + roomId + "&participantRemoved=true"
				: "redirect:/rooms/detail?roomId=" + roomId + "&participantRemoveFail=true";
	}

	@RequestMapping(value = "/delete-vote", method = RequestMethod.POST)
	public String deleteVote(@RequestParam("roomId") long roomId,
			@RequestParam("vote") String vote,
			HttpSession session) {

		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		DeleteVoteResult result = deleteVoteService.vote(roomId, loginMember.getMemberId(), vote);
		if (result == DeleteVoteResult.DELETED) {
			return "redirect:/main?roomDeleted=true";
		}
		if (result == DeleteVoteResult.KEPT) {
			return "redirect:/rooms/detail?roomId=" + roomId + "&deleteVoteKept=true";
		}
		return result == DeleteVoteResult.SAVED ? "redirect:/rooms/detail?roomId=" + roomId + "&deleteVoteSaved=true"
				: "redirect:/rooms/detail?roomId=" + roomId + "&candidateFail=true";
	}

	@RequestMapping(value = "/candidates/create", method = RequestMethod.POST)
	public String addCandidate(@RequestParam("roomId") long roomId,
			@RequestParam("candidateStartAt") String candidateStartAt,
			@RequestParam(value = "candidateEndAt", required = false) String candidateEndAt,
			HttpSession session) {

		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		boolean created = scheduleCandidateService.addCandidate(roomId, loginMember.getMemberId(),
				candidateStartAt, candidateEndAt);
		return created ? "redirect:/rooms/detail?roomId=" + roomId : "redirect:/rooms/detail?roomId=" + roomId + "&candidateFail=true";
	}

	@RequestMapping(value = "/availability/save", method = RequestMethod.POST)
	public String saveAvailability(@RequestParam("roomId") long roomId,
			@RequestParam(value = "candidateStartAt", required = false) String[] candidateStartAt,
			HttpSession session) {

		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		boolean saved = scheduleCandidateService.saveAvailabilityDates(roomId, loginMember.getMemberId(), candidateStartAt);
		return saved ? "redirect:/rooms/detail?roomId=" + roomId + "&availabilitySaved=true"
				: "redirect:/rooms/detail?roomId=" + roomId + "&candidateFail=true";
	}

	@RequestMapping(value = "/meeting-time/confirm", method = RequestMethod.POST)
	public String confirmMeetingTime(@RequestParam("roomId") long roomId,
			@RequestParam("candidateId") long candidateId,
			HttpSession session) {

		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		boolean confirmed = roomService.confirmMeetingTime(loginMember.getMemberId(), roomId, candidateId);
		return confirmed ? "redirect:/rooms/detail?roomId=" + roomId + "&meetingConfirmed=true"
				: "redirect:/rooms/detail?roomId=" + roomId + "&manageDenied=true";
	}

	@RequestMapping(value = "/edit", method = RequestMethod.GET, params = "!roomId")
	public String editList(HttpSession session, Model model) {
		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		model.addAttribute("roomStars", roomService.getRoomStars(loginMember.getMemberId()));
		return "room/edit_list";
	}

	@RequestMapping(value = "/edit", method = RequestMethod.GET, params = "roomId")
	public String editForm(@RequestParam("roomId") long roomId, HttpSession session, Model model) {
		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		RoomStarVo roomStar = roomService.getRoomStar(roomId, loginMember.getMemberId());
		if (roomStar == null || !roomService.canManageRoom(roomId, loginMember.getMemberId())) {
			return "redirect:/rooms/edit?manageDenied=true";
		}

		model.addAttribute("roomStar", roomStar);
		return "room/edit_form";
	}

	@RequestMapping(value = "/update", method = RequestMethod.POST)
	public String update(@RequestParam("roomId") long roomId,
			@RequestParam("title") String title,
			@RequestParam(value = "description", required = false) String description,
			@RequestParam(value = "placeName", required = false) String placeName,
			@RequestParam(value = "meetingAt", required = false) String meetingAt,
			@RequestParam("status") String status,
			HttpSession session) {

		MemberVo loginMember = getLoginMember(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		boolean updated = roomService.updateRoom(loginMember.getMemberId(), roomId, title, description,
				placeName, meetingAt, status);
		return updated ? "redirect:/rooms/edit?updated=true" : "redirect:/rooms/edit?manageDenied=true";
	}

	private MemberVo getLoginMember(HttpSession session) {
		return (MemberVo) session.getAttribute("loginMember");
	}

	private String normalizeRoomCode(String roomCode) {
		if (roomCode == null) {
			return null;
		}
		String normalized = roomCode.trim();
		if (normalized.isEmpty() || normalized.length() > 12) {
			return null;
		}
		return normalized;
	}

}
