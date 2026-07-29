package com.mutbyeol.app.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminActionLogDao {

	private static final Logger logger = LoggerFactory.getLogger(AdminActionLogDao.class);

	private final JdbcTemplate jdbcTemplate;
	private volatile boolean tableReady;

	public AdminActionLogDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public void insertLog(Long actorMemberId, String action, String targetType, String targetId, String result,
			String ipAddress, String userAgent) {
		ensureTable();
		String sql = "insert into admin_action_logs "
				+ "(actor_member_id, action, target_type, target_id, result, ip_address, user_agent) "
				+ "values (?, ?, ?, ?, ?, ?, ?)";
		try {
			jdbcTemplate.update(sql, actorMemberId, limit(action, 80), limit(targetType, 40), limit(targetId, 80),
					limit(result, 20), limit(ipAddress, 64), limit(userAgent, 512));
		} catch (DataAccessException e) {
			logger.warn("adminAction actor=" + actorMemberId
					+ " action=" + action
					+ " targetType=" + targetType
					+ " targetId=" + targetId
					+ " result=" + result
					+ " ip=" + ipAddress, e);
		}
	}

	private void ensureTable() {
		if (tableReady) {
			return;
		}
		try {
			jdbcTemplate.execute("create table if not exists admin_action_logs ("
					+ "admin_action_log_id bigserial primary key, "
					+ "actor_member_id bigint references members(member_id) on delete set null, "
					+ "action varchar(80) not null, "
					+ "target_type varchar(40), "
					+ "target_id varchar(80), "
					+ "result varchar(20), "
					+ "ip_address varchar(64), "
					+ "user_agent varchar(512), "
					+ "created_at timestamptz not null default now())");
			jdbcTemplate.execute("create index if not exists idx_admin_action_logs_actor on admin_action_logs(actor_member_id)");
			jdbcTemplate.execute("create index if not exists idx_admin_action_logs_created_at on admin_action_logs(created_at desc)");
			tableReady = true;
		} catch (DataAccessException e) {
			tableReady = false;
		}
	}

	private String limit(String value, int maxLength) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
	}

}
