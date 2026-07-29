package com.mutbyeol.app.room;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

public class RoomParticipantVo {

	private static final DateTimeFormatter JOINED_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd");

	private long participantId;
	private long roomId;
	private long memberId;
	private String displayName;
	private String username;
	private String role;
	private Timestamp joinedAt;
	private boolean me;

	public long getParticipantId() {
		return participantId;
	}

	public void setParticipantId(long participantId) {
		this.participantId = participantId;
	}

	public long getRoomId() {
		return roomId;
	}

	public void setRoomId(long roomId) {
		this.roomId = roomId;
	}

	public long getMemberId() {
		return memberId;
	}

	public void setMemberId(long memberId) {
		this.memberId = memberId;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public Timestamp getJoinedAt() {
		return joinedAt;
	}

	public void setJoinedAt(Timestamp joinedAt) {
		this.joinedAt = joinedAt;
	}

	public boolean isMe() {
		return me;
	}

	public void setMe(boolean me) {
		this.me = me;
	}

	public boolean isOwner() {
		return "OWNER".equals(role);
	}

	public String getRoleText() {
		if (isOwner()) {
			return "\uBC29\uC7A5";
		}
		if ("GUEST".equals(role)) {
			return "\uAC8C\uC2A4\uD2B8";
		}
		return "\uCC38\uC5EC\uC790";
	}

	public String getAvatarInitial() {
		String name = displayName;
		if (name == null || name.trim().isEmpty()) {
			name = username;
		}
		if (name == null || name.trim().isEmpty()) {
			return "\uD2C8";
		}
		return name.trim().substring(0, 1).toUpperCase();
	}

	public String getJoinedAtText() {
		if (joinedAt == null) {
			return "";
		}
		return joinedAt.toLocalDateTime().format(JOINED_FORMAT);
	}

}
