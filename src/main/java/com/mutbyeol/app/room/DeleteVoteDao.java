package com.mutbyeol.app.room;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class DeleteVoteDao {

	private final JdbcTemplate jdbcTemplate;

	@Autowired
	public DeleteVoteDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public DeleteVoteSummaryVo selectSummary(long roomId, long memberId) {
		String sql = "select "
				+ "coalesce(sum(case when vote = 'AGREE' then 1 else 0 end), 0) as agree_count, "
				+ "coalesce(sum(case when vote = 'DISAGREE' then 1 else 0 end), 0) as disagree_count, "
				+ "count(vote_id) as voted_count, "
				+ "(select count(*) from room_participants where room_id = ? and member_id is not null) as total_participants, "
				+ "(select vote from room_delete_votes where room_id = ? and member_id = ?) as my_vote "
				+ "from room_delete_votes where room_id = ?";
		return jdbcTemplate.queryForObject(sql, new DeleteVoteSummaryRowMapper(), roomId, roomId, memberId, roomId);
	}

	public int upsertVote(long roomId, long memberId, String vote) {
		String sql = "insert into room_delete_votes (room_id, member_id, vote) "
				+ "values (?, ?, ?) "
				+ "on conflict (room_id, member_id) do update set vote = excluded.vote, voted_at = now()";
		return jdbcTemplate.update(sql, roomId, memberId, vote);
	}

	private static class DeleteVoteSummaryRowMapper implements RowMapper<DeleteVoteSummaryVo> {

		@Override
		public DeleteVoteSummaryVo mapRow(ResultSet rs, int rowNum) throws SQLException {
			DeleteVoteSummaryVo summary = new DeleteVoteSummaryVo();
			summary.setAgreeCount(rs.getInt("agree_count"));
			summary.setDisagreeCount(rs.getInt("disagree_count"));
			summary.setVotedCount(rs.getInt("voted_count"));
			summary.setTotalParticipants(rs.getInt("total_participants"));
			summary.setMyVote(rs.getString("my_vote"));
			return summary;
		}

	}

}
