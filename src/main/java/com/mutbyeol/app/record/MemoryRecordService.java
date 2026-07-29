package com.mutbyeol.app.record;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mutbyeol.app.room.RoomService;

@Service
public class MemoryRecordService {

	private final MemoryRecordDao memoryRecordDao;
	private final RoomService roomService;

	@Autowired
	public MemoryRecordService(MemoryRecordDao memoryRecordDao, RoomService roomService) {
		this.memoryRecordDao = memoryRecordDao;
		this.roomService = roomService;
	}

	public MemoryRecordVo getLatestRecord(long roomId, long memberId) {
		if (!roomService.canAccessRoom(roomId, memberId)) {
			return null;
		}
		return memoryRecordDao.selectLatest(roomId, memberId);
	}

	public List<MemoryRecordVo> getOtherRecordsIfUnlocked(long roomId, long memberId) {
		if (!roomService.canAccessRoom(roomId, memberId)) {
			return Collections.emptyList();
		}
		if (memoryRecordDao.selectLatest(roomId, memberId) == null) {
			return Collections.emptyList();
		}
		return memoryRecordDao.selectOtherRecords(roomId, memberId);
	}

	public boolean saveRecord(long roomId, long memberId, String emotion, String memo, String imageUrl,
			String videoUrl) {
		if (!roomService.canAccessRoom(roomId, memberId)) {
			return false;
		}

		String safeEmotion = normalize(emotion, 30);
		String safeMemo = normalize(memo, 2000);
		String safeImageUrl = normalize(imageUrl, 4000);
		String safeVideoUrl = normalizeHttpUrl(videoUrl, 500);
		if (safeEmotion == null && safeMemo == null && safeImageUrl == null && safeVideoUrl == null) {
			return false;
		}

		MemoryRecordVo record = memoryRecordDao.selectLatest(roomId, memberId);

		if (record == null) {
			return memoryRecordDao.insertRecord(roomId, memberId, safeEmotion, safeMemo, safeImageUrl,
					safeVideoUrl) == 1;
		}
		return memoryRecordDao.updateRecord(record.getRecordId(), memberId, safeEmotion, safeMemo, safeImageUrl,
				safeVideoUrl) == 1;
	}

	public boolean removeImage(long roomId, long memberId, String imageUrl) {
		if (!roomService.canAccessRoom(roomId, memberId) || isBlank(imageUrl)) {
			return false;
		}

		MemoryRecordVo record = memoryRecordDao.selectLatest(roomId, memberId);
		if (record == null) {
			return false;
		}

		List<String> remainingImageUrls = new ArrayList<>();
		boolean removed = false;
		for (String currentImageUrl : record.getImageUrls()) {
			if (imageUrl.equals(currentImageUrl)) {
				removed = true;
				continue;
			}
			remainingImageUrls.add(currentImageUrl);
		}
		if (!removed) {
			return false;
		}

		String nextImageUrl = remainingImageUrls.isEmpty() ? null : String.join("|", remainingImageUrls);
		return memoryRecordDao.updateRecord(record.getRecordId(), memberId, record.getEmotion(), record.getMemo(),
				nextImageUrl, record.getVideoUrl()) == 1;
	}

	private String normalize(String value, int maxLength) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		if (trimmed.isEmpty()) {
			return null;
		}
		if (trimmed.length() > maxLength) {
			return trimmed.substring(0, maxLength);
		}
		return trimmed;
	}

	private String normalizeHttpUrl(String value, int maxLength) {
		String normalized = normalize(value, maxLength);
		if (normalized == null) {
			return null;
		}
		try {
			URI uri = new URI(normalized);
			String scheme = uri.getScheme();
			if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
				return null;
			}
			if (uri.getHost() == null || uri.getHost().trim().isEmpty()) {
				return null;
			}
			return normalized;
		} catch (URISyntaxException ex) {
			return null;
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

}
