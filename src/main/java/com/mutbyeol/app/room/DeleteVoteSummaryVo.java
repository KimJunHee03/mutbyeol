package com.mutbyeol.app.room;

public class DeleteVoteSummaryVo {

	private int agreeCount;
	private int disagreeCount;
	private int votedCount;
	private int totalParticipants;
	private String myVote;

	public int getAgreeCount() {
		return agreeCount;
	}

	public void setAgreeCount(int agreeCount) {
		this.agreeCount = agreeCount;
	}

	public int getDisagreeCount() {
		return disagreeCount;
	}

	public void setDisagreeCount(int disagreeCount) {
		this.disagreeCount = disagreeCount;
	}

	public int getVotedCount() {
		return votedCount;
	}

	public void setVotedCount(int votedCount) {
		this.votedCount = votedCount;
	}

	public int getTotalParticipants() {
		return totalParticipants;
	}

	public void setTotalParticipants(int totalParticipants) {
		this.totalParticipants = totalParticipants;
	}

	public String getMyVote() {
		return myVote;
	}

	public void setMyVote(String myVote) {
		this.myVote = myVote;
	}

	public boolean isAllVoted() {
		return totalParticipants > 0 && votedCount >= totalParticipants;
	}

}
