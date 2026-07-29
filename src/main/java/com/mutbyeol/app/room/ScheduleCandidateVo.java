package com.mutbyeol.app.room;

public class ScheduleCandidateVo {

	private long candidateId;
	private long roomId;
	private String startAtText;
	private String startAtInputText;
	private String endAtText;
	private int availableCount;
	private int totalParticipants;
	private boolean myAvailable;
	private boolean recommended;

	public long getCandidateId() {
		return candidateId;
	}

	public void setCandidateId(long candidateId) {
		this.candidateId = candidateId;
	}

	public long getRoomId() {
		return roomId;
	}

	public void setRoomId(long roomId) {
		this.roomId = roomId;
	}

	public String getStartAtText() {
		return startAtText;
	}

	public void setStartAtText(String startAtText) {
		this.startAtText = startAtText;
	}

	public String getStartAtInputText() {
		return startAtInputText;
	}

	public void setStartAtInputText(String startAtInputText) {
		this.startAtInputText = startAtInputText;
	}

	public String getEndAtText() {
		return endAtText;
	}

	public void setEndAtText(String endAtText) {
		this.endAtText = endAtText;
	}

	public int getAvailableCount() {
		return availableCount;
	}

	public void setAvailableCount(int availableCount) {
		this.availableCount = availableCount;
	}

	public int getTotalParticipants() {
		return totalParticipants;
	}

	public void setTotalParticipants(int totalParticipants) {
		this.totalParticipants = totalParticipants;
	}

	public boolean isMyAvailable() {
		return myAvailable;
	}

	public void setMyAvailable(boolean myAvailable) {
		this.myAvailable = myAvailable;
	}

	public boolean isRecommended() {
		return recommended;
	}

	public void setRecommended(boolean recommended) {
		this.recommended = recommended;
	}

}
