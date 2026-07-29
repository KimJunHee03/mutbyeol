package com.mutbyeol.app.room;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RoomDao {

	private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy.MM.dd");
	private static final DateTimeFormatter DATE_TIME_INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
	private final JdbcTemplate jdbcTemplate;

	@Autowired
	public RoomDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<RoomStarVo> selectRoomStars(long memberId) {
		return selectRoomStars(memberId, "", 64);
	}

	public List<RoomStarVo> selectMainRoomStars(long memberId) {
		String dateFilter = "where coalesce(r.confirmed_at, r.created_at) >= current_date - interval '7 days' "
				+ "and coalesce(r.confirmed_at, r.created_at) < current_date + interval '8 days' ";
		return selectRoomStars(memberId, dateFilter, 6);
	}

	private List<RoomStarVo> selectRoomStars(long memberId, String dateFilter, int limit) {
		String sql = "with my_rooms as ( "
				+ "select room_id from room_participants where member_id = ? "
				+ "union "
				+ "select room_id from rooms where owner_member_id = ? "
				+ "), co_counts as ( "
				+ "select rp.member_id, count(distinct rp.room_id) as meet_count "
				+ "from room_participants rp "
				+ "join my_rooms mr on mr.room_id = rp.room_id "
				+ "where rp.member_id is not null and rp.member_id <> ? "
				+ "group by rp.member_id "
				+ "), room_heat as ( "
				+ "select rp.room_id, coalesce(max(cc.meet_count), 0) as warmth_score "
				+ "from room_participants rp "
				+ "left join co_counts cc on cc.member_id = rp.member_id "
				+ "group by rp.room_id "
				+ "), room_relation as ( "
				+ "select distinct on (rp.room_id) rp.room_id, rp.member_id as dominant_relation_id, "
				+ "m.display_name as dominant_relation_name, coalesce(cc.meet_count, 0) as relation_meet_count "
				+ "from room_participants rp "
				+ "left join co_counts cc on cc.member_id = rp.member_id "
				+ "left join members m on m.member_id = rp.member_id "
				+ "where rp.member_id is not null and rp.member_id <> ? "
				+ "order by rp.room_id, coalesce(cc.meet_count, 0) desc, rp.member_id asc "
				+ "), room_relation_members as ( "
				+ "select rp.room_id, "
				+ "string_agg(rp.member_id::text, ',' order by rp.member_id) as relation_member_ids, "
				+ "string_agg(coalesce(m.display_name, m.username, '이름 없는 참여자'), ' · ' order by rp.member_id) as relation_member_names "
				+ "from room_participants rp "
				+ "left join members m on m.member_id = rp.member_id "
				+ "where rp.member_id is not null and rp.member_id <> ? "
				+ "group by rp.room_id "
				+ "), room_records as ( "
				+ "select room_id, count(*) as record_count "
				+ "from memory_records "
				+ "where writer_member_id = ? "
				+ "group by room_id "
				+ ") "
				+ "select r.room_id, r.room_code, r.title, r.description, r.place_name, r.status, "
				+ "r.confirmed_at as display_at, "
				+ "count(rp.participant_id) as participant_count, "
				+ "coalesce(rh.warmth_score, 0) as warmth_score, "
				+ "coalesce(rr.record_count, 0) as record_count, "
				+ "coalesce(rel.dominant_relation_id, 0) as dominant_relation_id, "
				+ "coalesce(rel.dominant_relation_name, '') as dominant_relation_name, "
				+ "coalesce(rel.relation_meet_count, 0) as relation_meet_count, "
				+ "coalesce(relm.relation_member_ids, '') as relation_member_ids, "
				+ "coalesce(relm.relation_member_names, '') as relation_member_names "
				+ "from rooms r "
				+ "join my_rooms mr on mr.room_id = r.room_id "
				+ "left join room_participants rp on rp.room_id = r.room_id "
				+ "left join room_heat rh on rh.room_id = r.room_id "
				+ "left join room_relation rel on rel.room_id = r.room_id "
				+ "left join room_relation_members relm on relm.room_id = r.room_id "
				+ "left join room_records rr on rr.room_id = r.room_id "
				+ dateFilter
				+ "group by r.room_id, rh.warmth_score, rr.record_count, rel.dominant_relation_id, "
				+ "rel.dominant_relation_name, rel.relation_meet_count, relm.relation_member_ids, relm.relation_member_names "
				+ "order by coalesce(r.confirmed_at, r.created_at) desc "
				+ "limit " + limit;

		List<RoomStarVo> roomStars = jdbcTemplate.query(sql, new RoomStarRowMapper(), memberId, memberId, memberId,
				memberId, memberId, memberId);
		for (int i = 0; i < roomStars.size(); i++) {
			roomStars.get(i).setPositionIndex(i % 6);
		}
		return roomStars;
	}

	public List<RoomStarVo> selectGalaxyStars(long memberId) {
		String sql = "with my_rooms as ( "
				+ "select room_id from room_participants where member_id = ? "
				+ "union "
				+ "select room_id from rooms where owner_member_id = ? "
				+ "), co_counts as ( "
				+ "select rp.member_id, count(distinct rp.room_id) as meet_count "
				+ "from room_participants rp "
				+ "join my_rooms mr on mr.room_id = rp.room_id "
				+ "where rp.member_id is not null and rp.member_id <> ? "
				+ "group by rp.member_id "
				+ "), room_heat as ( "
				+ "select rp.room_id, coalesce(max(cc.meet_count), 0) as warmth_score "
				+ "from room_participants rp "
				+ "left join co_counts cc on cc.member_id = rp.member_id "
				+ "group by rp.room_id "
				+ "), room_relation as ( "
				+ "select distinct on (rp.room_id) rp.room_id, rp.member_id as dominant_relation_id, "
				+ "m.display_name as dominant_relation_name, coalesce(cc.meet_count, 0) as relation_meet_count "
				+ "from room_participants rp "
				+ "left join co_counts cc on cc.member_id = rp.member_id "
				+ "left join members m on m.member_id = rp.member_id "
				+ "where rp.member_id is not null and rp.member_id <> ? "
				+ "order by rp.room_id, coalesce(cc.meet_count, 0) desc, rp.member_id asc "
				+ "), room_relation_members as ( "
				+ "select rp.room_id, "
				+ "string_agg(rp.member_id::text, ',' order by rp.member_id) as relation_member_ids, "
				+ "string_agg(coalesce(m.display_name, m.username, '이름 없는 참여자'), ' · ' order by rp.member_id) as relation_member_names "
				+ "from room_participants rp "
				+ "left join members m on m.member_id = rp.member_id "
				+ "where rp.member_id is not null and rp.member_id <> ? "
				+ "group by rp.room_id "
				+ "), room_records as ( "
				+ "select room_id, count(*) as record_count "
				+ "from memory_records "
				+ "where writer_member_id = ? "
				+ "group by room_id "
				+ ") "
				+ "select r.room_id, r.room_code, r.title, r.description, r.place_name, r.status, "
				+ "r.confirmed_at as display_at, "
				+ "count(rp.participant_id) as participant_count, "
				+ "coalesce(rh.warmth_score, 0) as warmth_score, "
				+ "coalesce(rr.record_count, 0) as record_count, "
				+ "coalesce(rel.dominant_relation_id, 0) as dominant_relation_id, "
				+ "coalesce(rel.dominant_relation_name, '') as dominant_relation_name, "
				+ "coalesce(rel.relation_meet_count, 0) as relation_meet_count, "
				+ "coalesce(relm.relation_member_ids, '') as relation_member_ids, "
				+ "coalesce(relm.relation_member_names, '') as relation_member_names "
				+ "from rooms r "
				+ "join my_rooms mr on mr.room_id = r.room_id "
				+ "left join room_participants rp on rp.room_id = r.room_id "
				+ "left join room_heat rh on rh.room_id = r.room_id "
				+ "left join room_relation rel on rel.room_id = r.room_id "
				+ "left join room_relation_members relm on relm.room_id = r.room_id "
				+ "left join room_records rr on rr.room_id = r.room_id "
				+ "group by r.room_id, rh.warmth_score, rr.record_count, rel.dominant_relation_id, "
				+ "rel.dominant_relation_name, rel.relation_meet_count, relm.relation_member_ids, relm.relation_member_names "
				+ "order by coalesce(rh.warmth_score, 0) desc, coalesce(r.confirmed_at, r.created_at) desc "
				+ "limit 64";

		List<RoomStarVo> roomStars = jdbcTemplate.query(sql, new RoomStarRowMapper(), memberId, memberId, memberId,
				memberId, memberId, memberId);
		assignGalaxyPositions(roomStars);
		return roomStars;
	}

	public RoomStarVo selectRoomStar(long roomId, long memberId) {
		String sql = "select r.room_id, r.room_code, r.title, r.description, r.place_name, r.status, "
				+ "r.confirmed_at as display_at, "
				+ "(select count(*) from room_participants where room_id = r.room_id) as participant_count, "
				+ "0 as warmth_score, "
				+ "(select count(*) from memory_records where room_id = r.room_id and writer_member_id = ?) as record_count, "
				+ "0 as dominant_relation_id, '' as dominant_relation_name, 0 as relation_meet_count, "
				+ "'' as relation_member_ids, '' as relation_member_names "
				+ "from rooms r "
				+ "where r.room_id = ? "
				+ "and (r.owner_member_id = ? "
				+ "or exists (select 1 from room_participants rp where rp.room_id = r.room_id and rp.member_id = ?))";

		List<RoomStarVo> rooms = jdbcTemplate.query(sql, new RoomStarRowMapper(), memberId, roomId, memberId, memberId);
		return rooms.isEmpty() ? null : rooms.get(0);
	}

	public boolean canAccessRoom(long roomId, long memberId) {
		String sql = "select count(*) from rooms r "
				+ "where r.room_id = ? "
				+ "and (r.owner_member_id = ? "
				+ "or exists (select 1 from room_participants rp where rp.room_id = r.room_id and rp.member_id = ?))";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, roomId, memberId, memberId);
		return count != null && count > 0;
	}

	public boolean canManageRoom(long roomId, long memberId) {
		String sql = "select count(*) from rooms where room_id = ? and owner_member_id = ?";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, roomId, memberId);
		return count != null && count > 0;
	}

	public List<RoomParticipantVo> selectRoomParticipants(long roomId, long viewerMemberId) {
		String sql = "select rp.participant_id, rp.room_id, coalesce(rp.member_id, 0) as member_id, "
				+ "coalesce(m.display_name, rp.guest_name, '이름 없는 참여자') as display_name, "
				+ "coalesce(m.username, '') as username, rp.role, rp.joined_at, "
				+ "case when rp.member_id = ? then true else false end as is_me "
				+ "from room_participants rp "
				+ "left join members m on m.member_id = rp.member_id "
				+ "where rp.room_id = ? "
				+ "order by case when rp.role = 'OWNER' then 0 else 1 end, rp.joined_at asc, rp.participant_id asc";
		return jdbcTemplate.query(sql, new RoomParticipantRowMapper(), viewerMemberId, roomId);
	}

	public Long selectRemovableParticipantMemberId(long roomId, long participantId, long ownerMemberId) {
		String sql = "select rp.member_id "
				+ "from room_participants rp "
				+ "join rooms r on r.room_id = rp.room_id "
				+ "where rp.room_id = ? "
				+ "and rp.participant_id = ? "
				+ "and r.owner_member_id = ? "
				+ "and rp.role <> 'OWNER' "
				+ "and (rp.member_id is null or rp.member_id <> ?)";
		List<Long> memberIds = jdbcTemplate.query(sql, (rs, rowNum) -> {
			long memberId = rs.getLong("member_id");
			return rs.wasNull() ? null : memberId;
		}, roomId, participantId, ownerMemberId, ownerMemberId);
		return memberIds.isEmpty() ? null : memberIds.get(0);
	}

	public int deleteParticipant(long roomId, long participantId, long ownerMemberId) {
		String sql = "delete from room_participants rp "
				+ "using rooms r "
				+ "where rp.room_id = r.room_id "
				+ "and rp.room_id = ? "
				+ "and rp.participant_id = ? "
				+ "and r.owner_member_id = ? "
				+ "and rp.role <> 'OWNER' "
				+ "and (rp.member_id is null or rp.member_id <> ?)";
		return jdbcTemplate.update(sql, roomId, participantId, ownerMemberId, ownerMemberId);
	}

	public int deleteRoomDeleteVote(long roomId, long memberId) {
		String sql = "delete from room_delete_votes where room_id = ? and member_id = ?";
		return jdbcTemplate.update(sql, roomId, memberId);
	}

	public boolean existsRoomCode(String roomCode) {
		String sql = "select count(*) from rooms where room_code = ?";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, roomCode);
		return count != null && count > 0;
	}

	public Long selectRecentlyCreatedRoomId(long ownerMemberId, String title) {
		String sql = "select room_id from rooms "
				+ "where owner_member_id = ? "
				+ "and title = ? "
				+ "and created_at >= now() - interval '10 seconds' "
				+ "order by created_at desc "
				+ "limit 1";
		List<Long> roomIds = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("room_id"), ownerMemberId, title);
		return roomIds.isEmpty() ? null : roomIds.get(0);
	}

	public long insertRoom(long ownerMemberId, String roomCode, String title, String description,
			String placeName, Timestamp confirmedAt, String status) {
		String sql = "insert into rooms "
				+ "(room_code, owner_member_id, title, description, place_name, confirmed_at, status) "
				+ "values (?, ?, ?, ?, ?, ?, ?)";
		KeyHolder keyHolder = new GeneratedKeyHolder();

		jdbcTemplate.update((PreparedStatementCreator) connection -> {
			java.sql.PreparedStatement ps = connection.prepareStatement(sql, new String[] {"room_id"});
			ps.setString(1, roomCode);
			ps.setLong(2, ownerMemberId);
			ps.setString(3, title);
			ps.setString(4, description);
			ps.setString(5, placeName);
			ps.setTimestamp(6, confirmedAt);
			ps.setString(7, status);
			return ps;
		}, keyHolder);

		Number key = keyHolder.getKey();
		return key == null ? 0L : key.longValue();
	}

	public int insertParticipant(long roomId, long memberId, String role) {
		String sql = "insert into room_participants (room_id, member_id, role) values (?, ?, ?)";
		return jdbcTemplate.update(sql, roomId, memberId, role);
	}

	public boolean existsParticipant(long roomId, long memberId) {
		String sql = "select count(*) from room_participants where room_id = ? and member_id = ?";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, roomId, memberId);
		return count != null && count > 0;
	}

	public Long selectRoomIdByCode(String roomCode) {
		String sql = "select room_id from rooms where room_code = ?";
		List<Long> roomIds = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("room_id"), roomCode);
		return roomIds.isEmpty() ? null : roomIds.get(0);
	}

	public int updateRoom(long roomId, long ownerMemberId, String title, String description,
			String placeName, Timestamp confirmedAt, String status) {
		String sql = "update rooms "
				+ "set title = ?, description = ?, place_name = ?, confirmed_at = ?, status = ?, updated_at = now() "
				+ "where room_id = ? and owner_member_id = ?";
		return jdbcTemplate.update(sql, title, description, placeName, confirmedAt, status, roomId, ownerMemberId);
	}

	public int confirmMeetingTime(long roomId, long ownerMemberId, Timestamp meetingAt) {
		String sql = "update rooms "
				+ "set confirmed_at = ?, status = 'CONFIRMED', updated_at = now() "
				+ "where room_id = ? and owner_member_id = ?";
		return jdbcTemplate.update(sql, meetingAt, roomId, ownerMemberId);
	}

	public int deleteRoom(long roomId) {
		String sql = "delete from rooms where room_id = ?";
		return jdbcTemplate.update(sql, roomId);
	}

	private void assignGalaxyPositions(List<RoomStarVo> roomStars) {
		Map<Long, Integer> clusterIndexes = new HashMap<>();
		int nextCluster = 0;
		int[] clusterCounts = new int[6];

		for (RoomStarVo star : roomStars) {
			long relationId = star.getDominantRelationId();
			int clusterIndex;
			if (relationId <= 0) {
				clusterIndex = 4;
			} else if (clusterIndexes.containsKey(relationId)) {
				clusterIndex = clusterIndexes.get(relationId);
			} else {
				clusterIndex = nextCluster % 4;
				clusterIndexes.put(relationId, clusterIndex);
				nextCluster++;
			}

			int sequence = clusterCounts[clusterIndex]++;
			star.setClusterIndex(clusterIndex);
			star.setPositionIndex((clusterIndex * 8 + sequence) % 40);
		}
	}

	private static class RoomStarRowMapper implements RowMapper<RoomStarVo> {

		@Override
		public RoomStarVo mapRow(ResultSet rs, int rowNum) throws SQLException {
			RoomStarVo roomStar = new RoomStarVo();
			roomStar.setRoomId(rs.getLong("room_id"));
			roomStar.setRoomCode(rs.getString("room_code"));
			roomStar.setTitle(rs.getString("title"));
			roomStar.setDescription(rs.getString("description"));
			roomStar.setPlaceName(rs.getString("place_name"));
			roomStar.setStatus(rs.getString("status"));
			Timestamp displayAt = rs.getTimestamp("display_at");
			roomStar.setConfirmedAt(displayAt);
			roomStar.setDisplayAtText(formatDateTime(displayAt));
			roomStar.setDisplayAtInputText(formatDateTimeInput(displayAt));
			roomStar.setParticipantCount(rs.getInt("participant_count"));
			roomStar.setWarmthScore(rs.getInt("warmth_score"));
			roomStar.setRecordCount(rs.getInt("record_count"));
			roomStar.setDominantRelationId(rs.getLong("dominant_relation_id"));
			roomStar.setDominantRelationName(rs.getString("dominant_relation_name"));
			roomStar.setRelationMeetCount(rs.getInt("relation_meet_count"));
			roomStar.setRelationMemberIds(rs.getString("relation_member_ids"));
			roomStar.setRelationMemberNames(rs.getString("relation_member_names"));
			return roomStar;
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

	private static class RoomParticipantRowMapper implements RowMapper<RoomParticipantVo> {

		@Override
		public RoomParticipantVo mapRow(ResultSet rs, int rowNum) throws SQLException {
			RoomParticipantVo participant = new RoomParticipantVo();
			participant.setParticipantId(rs.getLong("participant_id"));
			participant.setRoomId(rs.getLong("room_id"));
			participant.setMemberId(rs.getLong("member_id"));
			participant.setDisplayName(rs.getString("display_name"));
			participant.setUsername(rs.getString("username"));
			participant.setRole(rs.getString("role"));
			participant.setJoinedAt(rs.getTimestamp("joined_at"));
			participant.setMe(rs.getBoolean("is_me"));
			return participant;
		}

	}

}
