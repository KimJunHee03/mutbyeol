package com.mutbyeol.app.room;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ScheduleCandidateService {

	private final ScheduleCandidateDao scheduleCandidateDao;
	private final RoomDao roomDao;

	@Autowired
	public ScheduleCandidateService(ScheduleCandidateDao scheduleCandidateDao, RoomDao roomDao) {
		this.scheduleCandidateDao = scheduleCandidateDao;
		this.roomDao = roomDao;
	}

	public List<ScheduleCandidateVo> getCandidates(long roomId, long memberId) {
		if (!roomDao.canAccessRoom(roomId, memberId)) {
			return java.util.Collections.emptyList();
		}
		return scheduleCandidateDao.selectLikelyCandidates(roomId, memberId);
	}

	public List<String> getMyAvailableDateValues(long roomId, long memberId) {
		if (!roomDao.canAccessRoom(roomId, memberId)) {
			return java.util.Collections.emptyList();
		}
		return scheduleCandidateDao.selectMyAvailableDateValues(roomId, memberId);
	}

	public boolean addCandidate(long roomId, long memberId, String startAtText, String endAtText) {
		if (!roomDao.canAccessRoom(roomId, memberId)) {
			return false;
		}

		Timestamp startAt = parseDateTime(startAtText);
		Timestamp endAt = parseDateTime(endAtText);
		if (startAt == null) {
			return false;
		}
		if (endAt == null) {
			endAt = Timestamp.valueOf(startAt.toLocalDateTime().plusHours(2));
		}
		if (!endAt.after(startAt)) {
			return false;
		}
		return scheduleCandidateDao.insertCandidate(roomId, startAt, endAt, memberId) == 1;
	}

	public void addInitialCandidates(long roomId, long memberId, String[] candidateStartTimes) {
		if (candidateStartTimes == null) {
			return;
		}

		for (String candidateStartTime : candidateStartTimes) {
			Timestamp startAt = parseDateTime(candidateStartTime);
			if (startAt != null) {
				Timestamp endAt = Timestamp.valueOf(startAt.toLocalDateTime().plusHours(2));
				scheduleCandidateDao.insertCandidate(roomId, startAt, endAt, memberId);
			}
		}
	}

	public boolean saveAvailability(long roomId, long memberId, long[] candidateIds) {
		if (!roomDao.canAccessRoom(roomId, memberId)) {
			return false;
		}

		Long participantId = scheduleCandidateDao.selectParticipantId(roomId, memberId);
		if (participantId == null) {
			return false;
		}

		scheduleCandidateDao.deleteAvailability(roomId, participantId);
		if (candidateIds == null) {
			return true;
		}

		for (long candidateId : candidateIds) {
			scheduleCandidateDao.insertAvailability(roomId, candidateId, participantId);
		}
		return true;
	}

	public boolean saveAvailabilityDates(long roomId, long memberId, String[] candidateStartTimes) {
		if (!roomDao.canAccessRoom(roomId, memberId)) {
			return false;
		}

		Long participantId = scheduleCandidateDao.selectParticipantId(roomId, memberId);
		if (participantId == null) {
			return false;
		}

		scheduleCandidateDao.deleteAvailability(roomId, participantId);
		if (candidateStartTimes == null) {
			return true;
		}

		for (String candidateStartTime : candidateStartTimes) {
			Timestamp startAt = parseDateTime(candidateStartTime);
			if (startAt == null) {
				continue;
			}

			Long candidateId = scheduleCandidateDao.selectCandidateIdByDate(roomId, startAt);
			if (candidateId == null) {
				Timestamp endAt = Timestamp.valueOf(startAt.toLocalDateTime().plusHours(2));
				if (scheduleCandidateDao.insertCandidate(roomId, startAt, endAt, memberId) != 1) {
					continue;
				}
				candidateId = scheduleCandidateDao.selectCandidateIdByDate(roomId, startAt);
			}

			if (candidateId != null) {
				scheduleCandidateDao.insertAvailability(roomId, candidateId, participantId);
			}
		}
		return true;
	}

	public Timestamp getCandidateStartAt(long roomId, long candidateId) {
		return scheduleCandidateDao.selectCandidateStartAt(roomId, candidateId);
	}

	private Timestamp parseDateTime(String value) {
		if (value == null || value.trim().isEmpty()) {
			return null;
		}
		try {
			return Timestamp.valueOf(LocalDateTime.parse(value.trim()));
		} catch (DateTimeParseException e) {
			return null;
		}
	}

}
