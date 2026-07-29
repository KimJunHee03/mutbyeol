package com.mutbyeol.app.room;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ScheduleCandidateDao {

	private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd");
	private static final DateTimeFormatter DATE_TIME_INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
	private final JdbcTemplate jdbcTemplate;

	@Autowired
	public ScheduleCandidateDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public int insertCandidate(long roomId, Timestamp startAt, Timestamp endAt, long createdBy) {
		String sql = "insert into schedule_candidates (room_id, start_at, end_at, created_by) values (?, ?, ?, ?)";
		return jdbcTemplate.update(sql, roomId, startAt, endAt, createdBy);
	}

	public Long selectCandidateIdByDate(long roomId, Timestamp startAt) {
		String sql = "select candidate_id from schedule_candidates "
				+ "where room_id = ? and start_at::date = cast(? as date) "
				+ "order by candidate_id asc "
				+ "limit 1";
		List<Long> candidateIds = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("candidate_id"),
				roomId, startAt.toLocalDateTime().toLocalDate().toString());
		return candidateIds.isEmpty() ? null : candidateIds.get(0);
	}

	public List<ScheduleCandidateVo> selectCandidates(long roomId, long memberId) {
		String sql = "select sc.candidate_id, sc.room_id, sc.start_at, sc.end_at, "
				+ "count(pat.available_id) filter (where pat.is_available = true) as available_count, "
				+ "(select count(*) from room_participants rp where rp.room_id = sc.room_id and rp.member_id is not null) as total_participants, "
				+ "exists ( "
				+ "select 1 from participant_available_times mine "
				+ "join room_participants rp2 on rp2.participant_id = mine.participant_id "
				+ "where mine.candidate_id = sc.candidate_id and rp2.member_id = ? and mine.is_available = true "
				+ ") as my_available "
				+ "from schedule_candidates sc "
				+ "left join participant_available_times pat on pat.candidate_id = sc.candidate_id "
				+ "where sc.room_id = ? "
				+ "group by sc.candidate_id "
				+ "order by available_count desc, sc.start_at asc";

		List<ScheduleCandidateVo> candidates = jdbcTemplate.query(sql, new ScheduleCandidateRowMapper(), memberId, roomId);
		markTopCandidates(candidates);
		return candidates;
	}

	public List<ScheduleCandidateVo> selectLikelyCandidates(long roomId, long memberId) {
		String sql = "select sc.candidate_id, sc.room_id, sc.start_at, sc.end_at, "
				+ "count(pat.available_id) filter (where pat.is_available = true) as available_count, "
				+ "(select count(*) from room_participants rp where rp.room_id = sc.room_id and rp.member_id is not null) as total_participants, "
				+ "exists ( "
				+ "select 1 from participant_available_times mine "
				+ "join room_participants rp2 on rp2.participant_id = mine.participant_id "
				+ "where mine.candidate_id = sc.candidate_id and rp2.member_id = ? and mine.is_available = true "
				+ ") as my_available "
				+ "from schedule_candidates sc "
				+ "left join participant_available_times pat on pat.candidate_id = sc.candidate_id "
				+ "where sc.room_id = ? "
				+ "group by sc.candidate_id "
				+ "having count(pat.available_id) filter (where pat.is_available = true) > 0 "
				+ "order by available_count desc, sc.start_at asc";

		List<ScheduleCandidateVo> candidates = jdbcTemplate.query(sql, new ScheduleCandidateRowMapper(), memberId, roomId);
		markTopCandidates(candidates);
		return candidates;
	}

	private void markTopCandidates(List<ScheduleCandidateVo> candidates) {
		if (candidates.isEmpty()) {
			return;
		}

		int topAvailableCount = candidates.get(0).getAvailableCount();
		for (ScheduleCandidateVo candidate : candidates) {
			candidate.setRecommended(candidate.getAvailableCount() == topAvailableCount);
		}
	}

	public List<String> selectMyAvailableDateValues(long roomId, long memberId) {
		String sql = "select to_char(sc.start_at, 'YYYY-MM-DD\"T\"HH24:MI') as date_value "
				+ "from schedule_candidates sc "
				+ "join participant_available_times pat on pat.candidate_id = sc.candidate_id and pat.is_available = true "
				+ "join room_participants rp on rp.participant_id = pat.participant_id "
				+ "where sc.room_id = ? and rp.member_id = ? "
				+ "order by sc.start_at asc";
		return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("date_value"), roomId, memberId);
	}

	public Long selectParticipantId(long roomId, long memberId) {
		String sql = "select participant_id from room_participants where room_id = ? and member_id = ?";
		List<Long> participantIds = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("participant_id"), roomId, memberId);
		return participantIds.isEmpty() ? null : participantIds.get(0);
	}

	public int deleteAvailability(long roomId, long participantId) {
		String sql = "delete from participant_available_times "
				+ "where participant_id = ? "
				+ "and candidate_id in (select candidate_id from schedule_candidates where room_id = ?)";
		return jdbcTemplate.update(sql, participantId, roomId);
	}

	public int insertAvailability(long roomId, long candidateId, long participantId) {
		String sql = "insert into participant_available_times (candidate_id, participant_id, is_available) "
				+ "select candidate_id, ?, true from schedule_candidates where room_id = ? and candidate_id = ? "
				+ "on conflict (candidate_id, participant_id) do update set is_available = true";
		return jdbcTemplate.update(sql, participantId, roomId, candidateId);
	}

	public Timestamp selectCandidateStartAt(long roomId, long candidateId) {
		String sql = "select start_at from schedule_candidates where room_id = ? and candidate_id = ?";
		List<Timestamp> startTimes = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getTimestamp("start_at"), roomId, candidateId);
		return startTimes.isEmpty() ? null : startTimes.get(0);
	}

	private static class ScheduleCandidateRowMapper implements RowMapper<ScheduleCandidateVo> {

		@Override
		public ScheduleCandidateVo mapRow(ResultSet rs, int rowNum) throws SQLException {
			ScheduleCandidateVo candidate = new ScheduleCandidateVo();
			candidate.setCandidateId(rs.getLong("candidate_id"));
			candidate.setRoomId(rs.getLong("room_id"));
			candidate.setStartAtText(formatDateTime(rs.getTimestamp("start_at")));
			candidate.setStartAtInputText(formatDateTimeInput(rs.getTimestamp("start_at")));
			candidate.setEndAtText(formatDateTime(rs.getTimestamp("end_at")));
			candidate.setAvailableCount(rs.getInt("available_count"));
			candidate.setTotalParticipants(rs.getInt("total_participants"));
			candidate.setMyAvailable(rs.getBoolean("my_available"));
			return candidate;
		}

		private String formatDateTime(Timestamp timestamp) {
			if (timestamp == null) {
				return "";
			}
			return timestamp.toLocalDateTime().format(DATE_TIME_FORMAT);
		}

		private String formatDateTimeInput(Timestamp timestamp) {
			if (timestamp == null) {
				return "";
			}
			return timestamp.toLocalDateTime().format(DATE_TIME_INPUT_FORMAT);
		}

	}

}
