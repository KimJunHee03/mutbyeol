package com.mutbyeol.app.record;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.mutbyeol.app.member.MemberVo;
import com.mutbyeol.app.room.RoomService;
import com.mutbyeol.app.room.RoomStarVo;

@Controller
@RequestMapping("/records")
public class MemoryRecordController {

	private final MemoryRecordService memoryRecordService;
	private final RoomService roomService;

	@Autowired
	public MemoryRecordController(MemoryRecordService memoryRecordService, RoomService roomService) {
		this.memoryRecordService = memoryRecordService;
		this.roomService = roomService;
	}

	@RequestMapping(value = "/edit", method = RequestMethod.GET)
	public String edit(@RequestParam("roomId") long roomId, HttpSession session, Model model) {
		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		RoomStarVo roomStar = roomService.getRoomStar(roomId, loginMember.getMemberId());
		if (roomStar == null) {
			return "redirect:/main?recordAccessDenied=true";
		}
		if (!roomStar.isRecordable()) {
			return "redirect:/rooms/detail?roomId=" + roomId + "&recordNotReady=true";
		}

		MemoryRecordVo memoryRecord = memoryRecordService.getLatestRecord(roomId, loginMember.getMemberId());
		model.addAttribute("roomStar", roomStar);
		model.addAttribute("memoryRecord", memoryRecord);
		model.addAttribute("canManage", roomService.canManageRoom(roomId, loginMember.getMemberId()));
		model.addAttribute("recordUnlocked", memoryRecord != null);
		model.addAttribute("otherRecords",
				memoryRecordService.getOtherRecordsIfUnlocked(roomId, loginMember.getMemberId()));
		return "record/edit_form";
	}

	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String save(@RequestParam("roomId") long roomId,
			@RequestParam(value = "emotion", required = false) String emotion,
			@RequestParam(value = "memo", required = false) String memo,
			@RequestParam(value = "existingImageUrl", required = false) String existingImageUrl,
			@RequestParam(value = "imageFiles", required = false) MultipartFile[] imageFiles,
			@RequestParam(value = "videoUrl", required = false) String videoUrl,
			HttpSession session) {

		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		RoomStarVo roomStar = roomService.getRoomStar(roomId, loginMember.getMemberId());
		if (roomStar == null) {
			return "redirect:/main?recordAccessDenied=true";
		}
		if (!roomStar.isRecordable()) {
			return "redirect:/rooms/detail?roomId=" + roomId + "&recordNotReady=true";
		}

		List<String> imageUrls = splitImageUrls(existingImageUrl);
		if (hasImageFiles(imageFiles)) {
			List<String> uploadedImageUrls = saveImageFiles(imageFiles, session);
			if (uploadedImageUrls == null) {
				return "redirect:/records/edit?roomId=" + roomId + "&imageUploadFail=true&edit=true";
			}
			imageUrls.addAll(uploadedImageUrls);
		}
		String imageUrl = imageUrls.isEmpty() ? null : String.join("|", imageUrls);

		boolean saved = memoryRecordService.saveRecord(roomId, loginMember.getMemberId(), emotion, memo, imageUrl,
				videoUrl);
		if (!saved) {
			return "redirect:/records/edit?roomId=" + roomId + "&recordRequired=true";
		}
		return "redirect:/records/edit?roomId=" + roomId + "&saved=true";
	}

	private List<String> splitImageUrls(String imageUrl) {
		List<String> imageUrls = new ArrayList<>();
		if (imageUrl == null || imageUrl.trim().isEmpty()) {
			return imageUrls;
		}
		String[] values = imageUrl.split("\\|");
		for (String value : values) {
			String trimmed = value == null ? "" : value.trim();
			if (!trimmed.isEmpty() && UploadStorage.getRecordFileName(trimmed) != null) {
				imageUrls.add(trimmed);
			}
		}
		return imageUrls;
	}

	@RequestMapping(value = "/images/delete", method = RequestMethod.POST)
	public String deleteImage(@RequestParam("roomId") long roomId,
			@RequestParam("imageUrl") String imageUrl,
			HttpSession session) {

		MemberVo loginMember = (MemberVo) session.getAttribute("loginMember");
		if (loginMember == null) {
			return "redirect:/home?loginRequired=true";
		}

		RoomStarVo roomStar = roomService.getRoomStar(roomId, loginMember.getMemberId());
		if (roomStar == null) {
			return "redirect:/main?recordAccessDenied=true";
		}
		if (!roomStar.isRecordable()) {
			return "redirect:/rooms/detail?roomId=" + roomId + "&recordNotReady=true";
		}

		boolean removed = memoryRecordService.removeImage(roomId, loginMember.getMemberId(), imageUrl);
		if (!removed) {
			return "redirect:/records/edit?roomId=" + roomId + "&edit=true&imageDeleteFail=true";
		}
		deleteUploadedImage(imageUrl, session);
		return "redirect:/records/edit?roomId=" + roomId + "&edit=true&imageDeleted=true";
	}

	private boolean hasImageFiles(MultipartFile[] imageFiles) {
		if (imageFiles == null) {
			return false;
		}
		for (MultipartFile imageFile : imageFiles) {
			if (imageFile != null && !imageFile.isEmpty()) {
				return true;
			}
		}
		return false;
	}

	private List<String> saveImageFiles(MultipartFile[] imageFiles, HttpSession session) {
		List<String> imageUrls = new ArrayList<>();
		for (MultipartFile imageFile : imageFiles) {
			if (imageFile == null || imageFile.isEmpty()) {
				continue;
			}
			String imageUrl = saveImageFile(imageFile, session);
			if (imageUrl == null) {
				return null;
			}
			imageUrls.add(imageUrl);
		}
		return imageUrls.isEmpty() ? null : imageUrls;
	}

	private String saveImageFile(MultipartFile imageFile, HttpSession session) {
		String contentType = imageFile.getContentType();
		if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
			return null;
		}

		String extension = getImageExtension(imageFile.getOriginalFilename(), contentType);
		String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
		File uploadDirectory = UploadStorage.getRecordDirectory(session, null);
		if (uploadDirectory == null) {
			return null;
		}

		if (!uploadDirectory.exists() && !uploadDirectory.mkdirs()) {
			return null;
		}

		try {
			imageFile.transferTo(new File(uploadDirectory, fileName));
			return UploadStorage.buildPublicRecordUrl(fileName);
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

	private void deleteUploadedImage(String imageUrl, HttpSession session) {
		String fileName = UploadStorage.getRecordFileName(imageUrl);
		if (fileName == null) {
			return;
		}
		File uploadDirectory = UploadStorage.getRecordDirectory(session, imageUrl);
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
