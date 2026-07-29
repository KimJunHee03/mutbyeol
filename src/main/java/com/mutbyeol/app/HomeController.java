package com.mutbyeol.app;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.mutbyeol.app.member.MemberService;
import com.mutbyeol.app.member.MemberVo;
import com.mutbyeol.app.room.RoomService;
import com.mutbyeol.app.room.RoomStarVo;

@Controller
public class HomeController {

	private final RoomService roomService;
	private final MemberService memberService;

	@Autowired
	public HomeController(RoomService roomService, MemberService memberService) {
		this.roomService = roomService;
		this.memberService = memberService;
	}

	@RequestMapping(value = {"/", "/home"}, method = RequestMethod.GET)
	public String home() {
		return "home";
	}

	@RequestMapping(value = "/main", method = RequestMethod.GET)
	public String main(HttpSession session, Model model) {
		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		List<RoomStarVo> roomStars = roomService.getMainRoomStars(loginMember.getMemberId());
		model.addAttribute("roomStars", roomStars);
		model.addAttribute("starCount", roomStars.size());
		return "main";
	}

	@RequestMapping(value = "/stars", method = RequestMethod.GET)
	public String stars(HttpSession session, Model model) {
		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		List<RoomStarVo> roomStars = roomService.getGalaxyStars(loginMember.getMemberId());
		int usageCount = memberService.getUsageCount(loginMember.getMemberId());
		model.addAttribute("roomStars", roomStars);
		model.addAttribute("starCount", roomStars.size());
		model.addAttribute("sunStage", memberService.isSunStage(usageCount));
		return "stars";
	}

}
