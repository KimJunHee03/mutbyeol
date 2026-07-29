package com.mutbyeol.app.admin;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminDao {

	private final JdbcTemplate jdbcTemplate;

	@Autowired
	public AdminDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public Map<String, Object> selectSummary() {
		ensureAdminSchema();
		Map<String, Object> summary = new HashMap<>();
		summary.put("memberCount", count("select count(*) from members"));
		summary.put("activeMemberCount", count("select count(*) from members where account_status = 'ACTIVE'"));
		summary.put("blockedMemberCount",
				count("select count(*) from members where account_status in ('SUSPENDED', 'BLOCKED')"));
		summary.put("adminMemberCount", count("select count(*) from members where admin_role in ('ADMIN', 'OPERATOR')"));
		summary.put("roomCount", count("select count(*) from rooms"));
		summary.put("confirmedRoomCount", count("select count(*) from rooms where status = 'CONFIRMED'"));
		summary.put("completedRoomCount", count("select count(*) from rooms where status = 'COMPLETED'"));
		summary.put("recordCount", count("select count(*) from memory_records"));
		summary.put("todayLoginSuccessCount",
				count("select count(*) from login_logs where success = true and created_at >= current_date"));
		summary.put("todayLoginFailCount",
				count("select count(*) from login_logs where success = false and created_at >= current_date"));
		return summary;
	}

	public List<Map<String, Object>> selectMembers() {
		ensureAdminSchema();
		String sql = "select m.member_id, m.email, m.username, m.display_name, m.account_status, m.admin_role, "
				+ "m.created_at, m.updated_at, "
				+ "(select count(*) from room_participants rp where rp.member_id = m.member_id) as joined_room_count, "
				+ "(select max(ll.created_at) from login_logs ll where ll.member_id = m.member_id and ll.success = true) as last_login_at "
				+ "from members m order by m.created_at desc, m.member_id desc limit 80";
		return query(sql);
	}

	public List<Map<String, Object>> selectRooms() {
		ensureAdminSchema();
		String sql = "select r.room_id, r.room_code, r.title, r.status, r.confirmed_at, r.created_at, "
				+ "coalesce(m.display_name, m.username, 'unknown') as owner_name, "
				+ "(select count(*) from room_participants rp where rp.room_id = r.room_id and rp.member_id is not null) as participant_count, "
				+ "(select count(*) from memory_records mr where mr.room_id = r.room_id) as record_count "
				+ "from rooms r "
				+ "left join members m on m.member_id = r.owner_member_id "
				+ "order by r.created_at desc, r.room_id desc limit 80";
		return query(sql);
	}

	public List<Map<String, Object>> selectRecentLoginLogs() {
		ensureAdminSchema();
		String sql = "select ll.login_log_id, ll.login_identifier, ll.success, ll.failure_reason, "
				+ "ll.ip_address, ll.user_agent, ll.created_at, "
				+ "coalesce(m.display_name, m.username, '-') as member_name "
				+ "from login_logs ll "
				+ "left join members m on m.member_id = ll.member_id "
				+ "order by ll.created_at desc limit 40";
		return query(sql);
	}

	public int updateMemberStatus(long memberId, String accountStatus) {
		ensureAdminSchema();
		String sql = "update members set account_status = ?, updated_at = now() where member_id = ?";
		return update(sql, accountStatus, memberId);
	}

	public int updateMemberRole(long memberId, String adminRole) {
		ensureAdminSchema();
		String sql = "update members set admin_role = ?, updated_at = now() where member_id = ?";
		return update(sql, adminRole, memberId);
	}

	public int updateRoomStatus(long roomId, String status) {
		ensureAdminSchema();
		String sql = "update rooms set status = ?, updated_at = now() where room_id = ?";
		return update(sql, status, roomId);
	}

	public int deleteRoom(long roomId) {
		ensureAdminSchema();
		String sql = "delete from rooms where room_id = ?";
		return update(sql, roomId);
	}

	private int count(String sql) {
		try {
			Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
			return count == null ? 0 : count;
		} catch (DataAccessException e) {
			return 0;
		}
	}

	private List<Map<String, Object>> query(String sql) {
		try {
			return jdbcTemplate.queryForList(sql);
		} catch (DataAccessException e) {
			return Collections.emptyList();
		}
	}

	private int update(String sql, Object... args) {
		try {
			return jdbcTemplate.update(sql, args);
		} catch (DataAccessException e) {
			return 0;
		}
	}

	private void ensureAdminSchema() {
		try {
			jdbcTemplate.execute("alter table members add column if not exists account_status varchar(20) not null default 'ACTIVE'");
			jdbcTemplate.execute("alter table members add column if not exists admin_role varchar(20) not null default 'USER'");
			jdbcTemplate.update("update members set account_status = 'ACTIVE' where account_status is null");
			jdbcTemplate.update("update members set admin_role = 'USER' where admin_role is null");
			jdbcTemplate.execute("create table if not exists login_logs ("
					+ "login_log_id bigserial primary key, "
					+ "member_id bigint references members(member_id) on delete set null, "
					+ "login_identifier varchar(255), "
					+ "success boolean not null, "
					+ "failure_reason varchar(50), "
					+ "ip_address varchar(64), "
					+ "user_agent varchar(512), "
					+ "created_at timestamptz not null default now())");
			jdbcTemplate.execute("create index if not exists idx_login_logs_member_id on login_logs(member_id)");
			jdbcTemplate.execute("create index if not exists idx_login_logs_created_at on login_logs(created_at desc)");
			jdbcTemplate.execute("create index if not exists idx_login_logs_ip_address on login_logs(ip_address)");
		} catch (DataAccessException e) {
			// Keep the dashboard readable even if an old database user cannot run DDL.
		}
	}

}
