package com.mutbyeol.app.record;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryRecordVo {

	private long recordId;
	private long roomId;
	private long writerMemberId;
	private String writerName;
	private String emotion;
	private String memo;
	private String imageUrl;
	private String videoUrl;
	private String recordedAtText;
	private Timestamp recordedAt;

	public long getRecordId() {
		return recordId;
	}

	public void setRecordId(long recordId) {
		this.recordId = recordId;
	}

	public long getRoomId() {
		return roomId;
	}

	public void setRoomId(long roomId) {
		this.roomId = roomId;
	}

	public long getWriterMemberId() {
		return writerMemberId;
	}

	public void setWriterMemberId(long writerMemberId) {
		this.writerMemberId = writerMemberId;
	}

	public String getWriterName() {
		return writerName;
	}

	public void setWriterName(String writerName) {
		this.writerName = writerName;
	}

	public String getEmotion() {
		return emotion;
	}

	public void setEmotion(String emotion) {
		this.emotion = emotion;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public List<String> getImageUrls() {
		if (imageUrl == null || imageUrl.trim().isEmpty()) {
			return Collections.emptyList();
		}
		String[] values = imageUrl.split("\\|");
		List<String> imageUrls = new ArrayList<>();
		for (String value : values) {
			String trimmed = value == null ? "" : value.trim();
			if (!trimmed.isEmpty()) {
				imageUrls.add(trimmed);
			}
		}
		return imageUrls;
	}

	public String getVideoUrl() {
		return videoUrl;
	}

	public void setVideoUrl(String videoUrl) {
		this.videoUrl = videoUrl;
	}

	public String getRecordedAtText() {
		return recordedAtText;
	}

	public void setRecordedAtText(String recordedAtText) {
		this.recordedAtText = recordedAtText;
	}

	public Timestamp getRecordedAt() {
		return recordedAt;
	}

	public void setRecordedAt(Timestamp recordedAt) {
		this.recordedAt = recordedAt;
	}

}
