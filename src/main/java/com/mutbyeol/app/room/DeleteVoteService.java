package com.mutbyeol.app.room;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeleteVoteService {

	public enum DeleteVoteResult {
		SAVED,
		DELETED,
		KEPT,
		DENIED
	}

	private final DeleteVoteDao deleteVoteDao;
	private final RoomDao roomDao;

	@Autowired
	public DeleteVoteService(DeleteVoteDao deleteVoteDao, RoomDao roomDao) {
		this.deleteVoteDao = deleteVoteDao;
		this.roomDao = roomDao;
	}

	public DeleteVoteSummaryVo getSummary(long roomId, long memberId) {
		if (!roomDao.canAccessRoom(roomId, memberId)) {
			return new DeleteVoteSummaryVo();
		}
		return deleteVoteDao.selectSummary(roomId, memberId);
	}

	public DeleteVoteResult vote(long roomId, long memberId, String vote) {
		if (!roomDao.canAccessRoom(roomId, memberId)) {
			return DeleteVoteResult.DENIED;
		}
		if (!"AGREE".equals(vote) && !"DISAGREE".equals(vote)) {
			return DeleteVoteResult.DENIED;
		}
		if (deleteVoteDao.upsertVote(roomId, memberId, vote) != 1) {
			return DeleteVoteResult.DENIED;
		}

		DeleteVoteSummaryVo summary = deleteVoteDao.selectSummary(roomId, memberId);
		if (!summary.isAllVoted()) {
			return DeleteVoteResult.SAVED;
		}
		if (summary.getAgreeCount() == summary.getTotalParticipants()) {
			return roomDao.deleteRoom(roomId) == 1 ? DeleteVoteResult.DELETED : DeleteVoteResult.DENIED;
		}
		return DeleteVoteResult.KEPT;
	}

}
