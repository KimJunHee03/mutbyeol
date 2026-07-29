package com.mutbyeol.app.admin;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.mutbyeol.app.member.MemberVo;

@Controller
@RequestMapping(AdminController.ADMIN_PATH)
public class AdminController {

	public static final String ADMIN_PATH = "/otteriscute";

	private final AdminService adminService;
	private final AdminActionLogDao adminActionLogDao;

	@Autowired
	public AdminController(AdminService adminService, AdminActionLogDao adminActionLogDao) {
		this.adminService = adminService;
		this.adminActionLogDao = adminActionLogDao;
	}

	@RequestMapping(method = RequestMethod.GET)
	public String dashboard(HttpSession session, HttpServletRequest request, Model model) {
		MemberVo loginMember = requireAdmin(session);
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}
		logAdminAction(loginMember, "ADMIN_DASHBOARD_VIEW", "ADMIN", "dashboard", "SUCCESS", request);

		model.addAttribute("summary", adminService.getSummary());
		model.addAttribute("members", adminService.getMembers());
		model.addAttribute("rooms", adminService.getRooms());
		model.addAttribute("recentLoginLogs", adminService.getRecentLoginLogs());
		return "admin/dashboard";
	}

	@RequestMapping(value = "/members/status", method = RequestMethod.POST)
	public String updateMemberStatus(@RequestParam("memberId") long memberId,
			@RequestParam("accountStatus") String accountStatus,
			HttpSession session,
			HttpServletRequest request) {
		MemberVo admin = requireAdmin(session);
		if (admin == null) {
			return "redirect:/home?loginRequired=true";
		}
		boolean updated = adminService.updateMemberStatus(admin.getMemberId(), memberId, accountStatus);
		logAdminAction(admin, "MEMBER_STATUS_UPDATE", "MEMBER", String.valueOf(memberId),
				updated ? "SUCCESS" : "FAIL", request);
		return "redirect:" + ADMIN_PATH + "?" + (updated ? "memberUpdated=true" : "adminActionFailed=true");
	}

	@RequestMapping(value = "/members/role", method = RequestMethod.POST)
	public String updateMemberRole(@RequestParam("memberId") long memberId,
			@RequestParam("adminRole") String adminRole,
			HttpSession session,
			HttpServletRequest request) {
		MemberVo admin = requireAdmin(session);
		if (admin == null) {
			return "redirect:/home?loginRequired=true";
		}
		boolean updated = adminService.updateMemberRole(admin.getMemberId(), memberId, adminRole);
		logAdminAction(admin, "MEMBER_ROLE_UPDATE", "MEMBER", String.valueOf(memberId),
				updated ? "SUCCESS" : "FAIL", request);
		return "redirect:" + ADMIN_PATH + "?" + (updated ? "memberUpdated=true" : "adminActionFailed=true");
	}

	@RequestMapping(value = "/rooms/status", method = RequestMethod.POST)
	public String updateRoomStatus(@RequestParam("roomId") long roomId,
			@RequestParam("status") String status,
			HttpSession session,
			HttpServletRequest request) {
		MemberVo admin = requireAdmin(session);
		if (admin == null) {
			return "redirect:/home?loginRequired=true";
		}
		boolean updated = adminService.updateRoomStatus(roomId, status);
		logAdminAction(admin, "ROOM_STATUS_UPDATE", "ROOM", String.valueOf(roomId),
				updated ? "SUCCESS" : "FAIL", request);
		return "redirect:" + ADMIN_PATH + "?" + (updated ? "roomUpdated=true" : "adminActionFailed=true");
	}

	@RequestMapping(value = "/rooms/delete", method = RequestMethod.POST)
	public String deleteRoom(@RequestParam("roomId") long roomId,
			HttpSession session,
			HttpServletRequest request) {
		MemberVo admin = requireAdmin(session);
		if (admin == null) {
			return "redirect:/home?loginRequired=true";
		}
		boolean deleted = adminService.deleteRoom(roomId);
		logAdminAction(admin, "ROOM_DELETE", "ROOM", String.valueOf(roomId), deleted ? "SUCCESS" : "FAIL",
				request);
		return "redirect:" + ADMIN_PATH + "?" + (deleted ? "roomDeleted=true" : "adminActionFailed=true");
	}

	private MemberVo requireAdmin(HttpSession session) {
		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		return adminService.isAdmin(loginMember) ? loginMember : null;
	}

	private void logAdminAction(MemberVo admin, String action, String targetType, String targetId, String result,
			HttpServletRequest request) {
		adminActionLogDao.insertLog(admin == null ? null : admin.getMemberId(), action, targetType, targetId, result,
				getClientIp(request), request.getHeader("User-Agent"));
	}

	private String getClientIp(HttpServletRequest request) {
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.trim().isEmpty()) {
			return forwardedFor.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

}
