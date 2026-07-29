package com.mutbyeol.app.member;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/member")
public class MemberController {

	private final MemberService memberService;
	private final LoginAuditDao loginAuditDao;

	@Autowired
	public MemberController(MemberService memberService, LoginAuditDao loginAuditDao) {
		this.memberService = memberService;
		this.loginAuditDao = loginAuditDao;
	}

	@RequestMapping(value = "/create", method = RequestMethod.GET)
	public String createForm() {
		return "member/create_account_form";
	}

	@RequestMapping(value = "/create", method = RequestMethod.POST)
	public String createAccount(@RequestParam("email") String email,
			@RequestParam("username") String username,
			@RequestParam("password") String password,
			@RequestParam("displayName") String displayName,
			Model model) {

		MemberCreateResult result = memberService.createMember(email, username, password, displayName);
		if (result != MemberCreateResult.SUCCESS) {
			model.addAttribute("joinError", true);
			model.addAttribute("joinErrorCode", result.name());
			model.addAttribute("email", email);
			model.addAttribute("username", username);
			model.addAttribute("displayName", displayName);
			return "member/create_account_form";
		}

		return "redirect:/home?join=success";
	}

	@RequestMapping(value = "/login", method = RequestMethod.POST)
	public String login(@RequestParam("memberId") String memberId,
			@RequestParam("memberPassword") String memberPassword,
			HttpServletRequest request,
			HttpSession session) {

		MemberVo loginMember = memberService.login(memberId, memberPassword);
		loginAuditDao.insertLoginLog(loginMember == null ? null : loginMember.getMemberId(), memberId,
				loginMember != null, loginMember == null ? "INVALID_CREDENTIALS" : null, getClientIp(request),
				request.getHeader("User-Agent"));

		if (loginMember == null) {
			return "redirect:/home?loginFail=true";
		}

		session.invalidate();
		session = request.getSession(true);
		session.setAttribute("loginMember", loginMember);
		return "redirect:/main?securityNotice=true";
	}

	@RequestMapping(value = "/logout", method = RequestMethod.POST)
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/home";
	}

	@RequestMapping(value = "/my", method = RequestMethod.GET)
	public String my(HttpSession session, Model model) {
		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		MemberVo member = memberService.getMember(loginMember.getMemberId());
		if (member == null) {
			session.invalidate();
			return "redirect:/home?loginRequired=true";
		}

		session.setAttribute("loginMember", member);
		model.addAttribute("myMember", member);
		model.addAttribute("avatarInitial", getAvatarInitial(member));
		int usageCount = memberService.getUsageCount(member.getMemberId());
		int temperatureLevel = memberService.getTemperatureLevel(usageCount);
		int distanceLevel = memberService.getDistanceLevel(usageCount);
		model.addAttribute("usageCount", usageCount);
		model.addAttribute("temperatureLevel", temperatureLevel);
		model.addAttribute("temperatureLabel", memberService.getTemperatureLabel(temperatureLevel));
		model.addAttribute("distanceLevel", distanceLevel);
		model.addAttribute("sunStage", memberService.isSunStage(usageCount));
		return "member/my";
	}

	@RequestMapping(value = "/my/profile", method = RequestMethod.POST)
	public String updateProfile(@RequestParam("displayName") String displayName,
			@RequestParam(value = "profileMessage", required = false) String profileMessage,
			@RequestParam(value = "profileImageFile", required = false) MultipartFile profileImageFile,
			HttpSession session) {

		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		MemberVo currentMember = memberService.getMember(loginMember.getMemberId());
		if (currentMember == null) {
			session.invalidate();
			return "redirect:/home?loginRequired=true";
		}

		String profileImageUrl = null;
		if (profileImageFile != null && !profileImageFile.isEmpty()) {
			profileImageUrl = saveProfileImage(profileImageFile, session);
			if (profileImageUrl == null) {
				return "redirect:/member/my?profileImageFail=true";
			}
		}

		MemberVo updatedMember = memberService.updateProfile(loginMember.getMemberId(), displayName, profileMessage,
				profileImageUrl);
		if (updatedMember == null) {
			deleteUploadedProfileImage(profileImageUrl, session);
			return "redirect:/member/my?profileFail=true";
		}

		if (profileImageUrl != null) {
			deleteUploadedProfileImage(currentMember.getProfileImageUrl(), session);
		}

		session.setAttribute("loginMember", updatedMember);
		return "redirect:/member/my?profileUpdated=true";
	}

	@RequestMapping(value = "/my/account", method = RequestMethod.GET)
	public String accountForm(HttpSession session, Model model) {
		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		MemberVo member = memberService.getMember(loginMember.getMemberId());
		if (member == null) {
			session.invalidate();
			return "redirect:/home?loginRequired=true";
		}

		session.setAttribute("loginMember", member);
		model.addAttribute("myMember", member);
		return "member/account_form";
	}

	@RequestMapping(value = "/my/account", method = RequestMethod.POST)
	public String updateAccount(@RequestParam(value = "currentPassword", required = false) String currentPassword,
			@RequestParam("loginId") String loginId,
			@RequestParam(value = "newPassword", required = false) String newPassword,
			@RequestParam(value = "newPasswordConfirm", required = false) String newPasswordConfirm,
			HttpSession session) {

		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		MemberVo updatedMember = memberService.updateAccount(loginMember.getMemberId(), currentPassword, loginId,
				newPassword, newPasswordConfirm);
		if (updatedMember == null) {
			return "redirect:/member/my/account?accountFail=true";
		}

		session.setAttribute("loginMember", updatedMember);
		return "redirect:/member/my?accountUpdated=true";
	}

	@RequestMapping(value = "/my/withdraw", method = RequestMethod.POST)
	public String withdraw(@RequestParam("confirmText") String confirmText, HttpSession session) {
		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		if (!"탈퇴".equals(confirmText == null ? "" : confirmText.trim())) {
			return "redirect:/member/my?withdrawFail=true";
		}

		boolean withdrawn = memberService.withdraw(loginMember.getMemberId());
		session.invalidate();
		return withdrawn ? "redirect:/home?withdrawn=true" : "redirect:/home?withdrawFail=true";
	}

	private String getAvatarInitial(MemberVo member) {
		String name = member.getMemberName();
		if (name == null || name.trim().isEmpty()) {
			name = member.getUsername();
		}
		if (name == null || name.trim().isEmpty()) {
			return "T";
		}
		return name.trim().substring(0, 1).toUpperCase();
	}

	private String getClientIp(HttpServletRequest request) {
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.trim().isEmpty()) {
			return forwardedFor.split(",")[0].trim();
		}

		String realIp = request.getHeader("X-Real-IP");
		if (realIp != null && !realIp.trim().isEmpty()) {
			return realIp.trim();
		}

		return request.getRemoteAddr();
	}

	private String saveProfileImage(MultipartFile profileImageFile, HttpSession session) {
		String contentType = profileImageFile.getContentType();
		if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
			return null;
		}

		String extension = getImageExtension(profileImageFile.getOriginalFilename(), contentType);
		String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
		File uploadDirectory = ProfileImageStorage.getProfileDirectory(session, null);
		if (uploadDirectory == null) {
			return null;
		}

		if (!uploadDirectory.exists() && !uploadDirectory.mkdirs()) {
			return null;
		}

		try {
			profileImageFile.transferTo(new File(uploadDirectory, fileName));
			return ProfileImageStorage.buildPublicProfileUrl(fileName);
		} catch (IOException | IllegalStateException e) {
			return null;
		}
	}

	private String getImageExtension(String originalFilename, String contentType) {
		if (originalFilename != null) {
			String lowerName = originalFilename.toLowerCase(Locale.ROOT);
			int dotIndex = lowerName.lastIndexOf('.');
			if (dotIndex >= 0) {
				String extension = lowerName.substring(dotIndex);
				if (".jpg".equals(extension) || ".jpeg".equals(extension) || ".png".equals(extension)
						|| ".gif".equals(extension) || ".webp".equals(extension)) {
					return extension;
				}
			}
		}
		if ("image/png".equalsIgnoreCase(contentType)) {
			return ".png";
		}
		if ("image/gif".equalsIgnoreCase(contentType)) {
			return ".gif";
		}
		if ("image/webp".equalsIgnoreCase(contentType)) {
			return ".webp";
		}
		return ".jpg";
	}

	private void deleteUploadedProfileImage(String profileImageUrl, HttpSession session) {
		String fileName = ProfileImageStorage.getProfileFileName(profileImageUrl);
		if (fileName == null) {
			return;
		}
		File uploadDirectory = ProfileImageStorage.getProfileDirectory(session, profileImageUrl);
		if (uploadDirectory == null) {
			return;
		}
		try {
			File base = uploadDirectory.getCanonicalFile();
			File target = new File(base, fileName).getCanonicalFile();
			if (target.getParentFile() != null && base.equals(target.getParentFile())) {
				target.delete();
			}
		} catch (IOException e) {
			return;
		}
	}

}
