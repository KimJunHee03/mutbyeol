package com.mutbyeol.app.room;

import java.util.List;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RoomService {

	private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

	private final RoomDao roomDao;
	private final ScheduleCandidateService scheduleCandidateService;

	@Autowired
	public RoomService(RoomDao roomDao, ScheduleCandidateService scheduleCandidateService) {
		this.roomDao = roomDao;
		this.scheduleCandidateService = scheduleCandidateService;
	}

	public List<RoomStarVo> getRoomStars(long memberId) {
		return roomDao.selectRoomStars(memberId);
	}

	public List<RoomStarVo> getMainRoomStars(long memberId) {
		return roomDao.selectMainRoomStars(memberId);
	}

	public List<RoomStarVo> getGalaxyStars(long memberId) {
		return roomDao.selectGalaxyStars(memberId);
	}

	public RoomStarVo getRoomStar(long roomId, long memberId) {
		return roomDao.selectRoomStar(roomId, memberId);
	}

	public boolean canAccessRoom(long roomId, long memberId) {
		return roomDao.canAccessRoom(roomId, memberId);
	}

	public boolean canManageRoom(long roomId, long memberId) {
		return roomDao.canManageRoom(roomId, memberId);
	}

	public List<RoomParticipantVo> getRoomParticipants(long roomId, long memberId) {
		if (!roomDao.canAccessRoom(roomId, memberId)) {
			return java.util.Collections.emptyList();
		}
		return roomDao.selectRoomParticipants(roomId, memberId);
	}

	public long createRoom(long ownerMemberId, String title, String description,
			String placeName, String meetingAtText, String[] candidateStartTimes) {
		String safeTitle = normalize(title, 100);
		if (safeTitle == null) {
			return 0L;
		}

		Long recentRoomId = roomDao.selectRecentlyCreatedRoomId(ownerMemberId, safeTitle);
		if (recentRoomId != null) {
			return recentRoomId;
		}

		Timestamp meetingAt = parseDateTime(meetingAtText);
		String status = meetingAt == null ? "COORDINATING" : "CONFIRMED";
		long roomId = roomDao.insertRoom(ownerMemberId, createRoomCode(), safeTitle,
				normalize(description, 2000), normalize(placeName, 120), meetingAt, status);

		if (roomId <= 0) {
			return 0L;
		}
		if (roomDao.insertParticipant(roomId, ownerMemberId, "OWNER") != 1) {
			return 0L;
		}
		scheduleCandidateService.addInitialCandidates(roomId, ownerMemberId, candidateStartTimes);
		return roomId;
	}

	public Long joinRoom(long memberId, String roomCode) {
		String safeRoomCode = normalize(roomCode, 12);
		if (safeRoomCode == null) {
			return null;
		}

		Long roomId = roomDao.selectRoomIdByCode(safeRoomCode.toUpperCase());
		if (roomId == null) {
			return null;
		}
		if (!roomDao.existsParticipant(roomId, memberId)) {
			roomDao.insertParticipant(roomId, memberId, "MEMBER");
		}
		return roomId;
	}

	public boolean updateRoom(long ownerMemberId, long roomId, String title, String description,
			String placeName, String confirmedAtText, String status) {
		if (!roomDao.canManageRoom(roomId, ownerMemberId)) {
			return false;
		}

		String safeTitle = normalize(title, 100);
		String safeStatus = normalizeStatus(status);
		if (safeTitle == null || safeStatus == null) {
			return false;
		}

		Timestamp confirmedAt = parseDateTime(confirmedAtText);
		if (("CONFIRMED".equals(safeStatus) || "COMPLETED".equals(safeStatus)) && confirmedAt == null) {
			safeStatus = "COORDINATING";
		}
		if ("COMPLETED".equals(safeStatus) && confirmedAt != null && !isPastDate(confirmedAt)) {
			safeStatus = "CONFIRMED";
		}

		return roomDao.updateRoom(roomId, ownerMemberId, safeTitle, normalize(description, 2000),
				normalize(placeName, 120), confirmedAt, safeStatus) == 1;
	}

	public boolean confirmMeetingTime(long ownerMemberId, long roomId, long candidateId) {
		if (!roomDao.canManageRoom(roomId, ownerMemberId)) {
			return false;
		}

		Timestamp meetingAt = scheduleCandidateService.getCandidateStartAt(roomId, candidateId);
		if (meetingAt == null) {
			return false;
		}
		return roomDao.confirmMeetingTime(roomId, ownerMemberId, meetingAt) == 1;
	}

	public boolean removeParticipant(long ownerMemberId, long roomId, long participantId) {
		if (!roomDao.canManageRoom(roomId, ownerMemberId)) {
			return false;
		}

		Long targetMemberId = roomDao.selectRemovableParticipantMemberId(roomId, participantId, ownerMemberId);
		int deleted = roomDao.deleteParticipant(roomId, participantId, ownerMemberId);
		if (deleted == 1 && targetMemberId != null) {
			roomDao.deleteRoomDeleteVote(roomId, targetMemberId);
		}
		return deleted == 1;
	}

	private String createRoomCode() {
		for (int i = 0; i < 5; i++) {
			String roomCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
			if (!roomDao.existsRoomCode(roomCode)) {
				return roomCode;
			}
		}
		return UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
	}

	private Timestamp parseDateTime(String value) {
		String normalized = normalize(value, 20);
		if (normalized == null) {
			return null;
		}
		try {
			return Timestamp.valueOf(LocalDateTime.parse(normalized));
		} catch (DateTimeParseException e) {
			return null;
		}
	}

	private boolean isPastDate(Timestamp timestamp) {
		LocalDate meetingDate = timestamp.toInstant().atZone(SERVICE_ZONE).toLocalDate();
		LocalDate today = LocalDate.now(SERVICE_ZONE);
		return meetingDate.isBefore(today);
	}

	private String normalizeStatus(String status) {
		String normalized = normalize(status, 20);
		if ("COORDINATING".equals(normalized) || "CONFIRMED".equals(normalized)
				|| "COMPLETED".equals(normalized) || "CANCELLED".equals(normalized)) {
			return normalized;
		}
		return null;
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

}
