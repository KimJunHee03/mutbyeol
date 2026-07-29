package com.mutbyeol.app.room;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;

public class RoomStarVo {

	private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

	private long roomId;
	private String roomCode;
	private String title;
	private String description;
	private String placeName;
	private String status;
	private Timestamp confirmedAt;
	private String displayAtText;
	private String displayAtInputText;
	private int participantCount;
	private int warmthScore;
	private int recordCount;
	private int positionIndex;
	private int clusterIndex;
	private long dominantRelationId;
	private String dominantRelationName;
	private int relationMeetCount;
	private String relationMemberIds;
	private String relationMemberNames;

	public long getRoomId() {
		return roomId;
	}

	public void setRoomId(long roomId) {
		this.roomId = roomId;
	}

	public String getRoomCode() {
		return roomCode;
	}

	public void setRoomCode(String roomCode) {
		this.roomCode = roomCode;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getPlaceName() {
		return placeName;
	}

	public void setPlaceName(String placeName) {
		this.placeName = placeName;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Timestamp getConfirmedAt() {
		return confirmedAt;
	}

	public void setConfirmedAt(Timestamp confirmedAt) {
		this.confirmedAt = confirmedAt;
	}

	public String getDisplayAtText() {
		return displayAtText;
	}

	public void setDisplayAtText(String displayAtText) {
		this.displayAtText = displayAtText;
	}

	public String getDisplayAtInputText() {
		return displayAtInputText;
	}

	public void setDisplayAtInputText(String displayAtInputText) {
		this.displayAtInputText = displayAtInputText;
	}

	public int getParticipantCount() {
		return participantCount;
	}

	public void setParticipantCount(int participantCount) {
		this.participantCount = participantCount;
	}

	public int getWarmthScore() {
		return warmthScore;
	}

	public void setWarmthScore(int warmthScore) {
		this.warmthScore = warmthScore;
	}

	public int getRecordCount() {
		return recordCount;
	}

	public void setRecordCount(int recordCount) {
		this.recordCount = recordCount;
	}

	public int getPositionIndex() {
		return positionIndex;
	}

	public void setPositionIndex(int positionIndex) {
		this.positionIndex = positionIndex;
	}

	public int getClusterIndex() {
		return clusterIndex;
	}

	public void setClusterIndex(int clusterIndex) {
		this.clusterIndex = clusterIndex;
	}

	public long getDominantRelationId() {
		return dominantRelationId;
	}

	public void setDominantRelationId(long dominantRelationId) {
		this.dominantRelationId = dominantRelationId;
	}

	public String getDominantRelationName() {
		return dominantRelationName;
	}

	public void setDominantRelationName(String dominantRelationName) {
		this.dominantRelationName = dominantRelationName;
	}

	public int getRelationMeetCount() {
		return relationMeetCount;
	}

	public void setRelationMeetCount(int relationMeetCount) {
		this.relationMeetCount = relationMeetCount;
	}

	public String getRelationMemberIds() {
		return relationMemberIds;
	}

	public void setRelationMemberIds(String relationMemberIds) {
		this.relationMemberIds = relationMemberIds;
	}

	public String getRelationMemberNames() {
		return relationMemberNames;
	}

	public void setRelationMemberNames(String relationMemberNames) {
		this.relationMemberNames = relationMemberNames;
	}

	public String getEffectiveStatus() {
		if ("CANCELLED".equals(status)) {
			return "CANCELLED";
		}
		if (isPastConfirmed()) {
			return "COMPLETED";
		}
		if (confirmedAt != null || "CONFIRMED".equals(status) || "COMPLETED".equals(status)) {
			return "CONFIRMED";
		}
		return "COORDINATING";
	}

	public boolean isPastConfirmed() {
		if (confirmedAt == null) {
			return false;
		}

		LocalDate meetingDate = confirmedAt.toInstant().atZone(SERVICE_ZONE).toLocalDate();
		LocalDate today = LocalDate.now(SERVICE_ZONE);
		return meetingDate.isBefore(today);
	}

	public boolean isRecordable() {
		return isPastConfirmed();
	}

	public String getStatusClass() {
		String effectiveStatus = getEffectiveStatus();
		if ("COMPLETED".equals(effectiveStatus)) {
			return "completed";
		}
		if ("CONFIRMED".equals(effectiveStatus)) {
			return "active";
		}
		if ("CANCELLED".equals(effectiveStatus)) {
			return "cancelled";
		}
		return "pending";
	}

	public String getPositionClass() {
		return "star-pos-" + positionIndex;
	}

	public String getGalaxyPositionClass() {
		return "galaxy-pos-" + positionIndex;
	}

	public String getClusterClass() {
		return "cluster-" + clusterIndex;
	}

	public int getWarmthLevel() {
		if (warmthScore <= 1) {
			return 0;
		}
		return Math.min(warmthScore - 1, 4);
	}

	public boolean isHasRecord() {
		return recordCount > 0;
	}

}
