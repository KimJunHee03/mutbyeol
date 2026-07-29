package com.mutbyeol.app.record;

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
public class MemoryRecordDao {

	private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");
	private final JdbcTemplate jdbcTemplate;

	@Autowired
	public MemoryRecordDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public MemoryRecordVo selectLatest(long roomId, long writerMemberId) {
		String sql = "select mr.record_id, mr.room_id, mr.writer_member_id, "
				+ "coalesce(m.display_name, '탈퇴한 사용자') as writer_name, "
				+ "mr.emotion, mr.memo, mr.image_url, mr.video_url, mr.recorded_at "
				+ "from memory_records mr "
				+ "left join members m on m.member_id = mr.writer_member_id "
				+ "where mr.room_id = ? and mr.writer_member_id = ? "
				+ "order by mr.recorded_at desc "
				+ "limit 1";
		List<MemoryRecordVo> records = jdbcTemplate.query(sql, new MemoryRecordRowMapper(), roomId, writerMemberId);
		return records.isEmpty() ? null : records.get(0);
	}

	public List<MemoryRecordVo> selectOtherRecords(long roomId, long writerMemberId) {
		String sql = "select mr.record_id, mr.room_id, mr.writer_member_id, "
				+ "coalesce(m.display_name, '탈퇴한 사용자') as writer_name, "
				+ "mr.emotion, mr.memo, mr.image_url, mr.video_url, mr.recorded_at "
				+ "from memory_records mr "
				+ "left join members m on m.member_id = mr.writer_member_id "
				+ "where mr.room_id = ? and mr.writer_member_id <> ? "
				+ "order by mr.recorded_at desc";
		return jdbcTemplate.query(sql, new MemoryRecordRowMapper(), roomId, writerMemberId);
	}

	public int insertRecord(long roomId, long writerMemberId, String emotion, String memo, String imageUrl,
			String videoUrl) {
		String sql = "insert into memory_records (room_id, writer_member_id, emotion, memo, image_url, video_url) "
				+ "values (?, ?, ?, ?, ?, ?)";
		return jdbcTemplate.update(sql, roomId, writerMemberId, emotion, memo, imageUrl, videoUrl);
	}

	public int updateRecord(long recordId, long writerMemberId, String emotion, String memo, String imageUrl,
			String videoUrl) {
		String sql = "update memory_records "
				+ "set emotion = ?, memo = ?, image_url = ?, video_url = ?, recorded_at = now() "
				+ "where record_id = ? and writer_member_id = ?";
		return jdbcTemplate.update(sql, emotion, memo, imageUrl, videoUrl, recordId, writerMemberId);
	}

	private static class MemoryRecordRowMapper implements RowMapper<MemoryRecordVo> {

		@Override
		public MemoryRecordVo mapRow(ResultSet rs, int rowNum) throws SQLException {
			MemoryRecordVo record = new MemoryRecordVo();
			record.setRecordId(rs.getLong("record_id"));
			record.setRoomId(rs.getLong("room_id"));
			record.setWriterMemberId(rs.getLong("writer_member_id"));
			record.setWriterName(rs.getString("writer_name"));
			record.setEmotion(rs.getString("emotion"));
			record.setMemo(rs.getString("memo"));
			record.setImageUrl(rs.getString("image_url"));
			record.setVideoUrl(rs.getString("video_url"));
			Timestamp recordedAt = rs.getTimestamp("recorded_at");
			record.setRecordedAt(recordedAt);
			record.setRecordedAtText(formatDateTime(recordedAt));
			return record;
		}

		private String formatDateTime(Timestamp timestamp) {
			if (timestamp == null) {
				return "";
			}
			return timestamp.toLocalDateTime().format(DATE_TIME_FORMAT);
		}

	}

}
