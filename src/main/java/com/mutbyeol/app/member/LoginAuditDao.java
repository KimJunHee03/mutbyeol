package com.mutbyeol.app.member;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LoginAuditDao {

	private static final Logger logger = LoggerFactory.getLogger(LoginAuditDao.class);

	private final JdbcTemplate jdbcTemplate;
	private volatile boolean loginLogTableReady;

	@Autowired
	public LoginAuditDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public void insertLoginLog(Long memberId, String loginIdentifier, boolean success, String failureReason,
			String ipAddress, String userAgent) {
		String sql = "insert into login_logs "
				+ "(member_id, login_identifier, success, failure_reason, ip_address, user_agent) "
				+ "values (?, ?, ?, ?, ?, ?)";

		try {
			jdbcTemplate.update(sql, memberId, limit(loginIdentifier, 255), success, limit(failureReason, 50),
					limit(ipAddress, 64), limit(userAgent, 512));
		} catch (DataAccessException e) {
			ensureLoginLogTable();
			try {
				jdbcTemplate.update(sql, memberId, limit(loginIdentifier, 255), success, limit(failureReason, 50),
						limit(ipAddress, 64), limit(userAgent, 512));
			} catch (DataAccessException retryFailure) {
				logger.warn("Failed to write login audit log.", retryFailure);
			}
		}
	}

	private void ensureLoginLogTable() {
		if (loginLogTableReady) {
			return;
		}
		try {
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
			loginLogTableReady = true;
		} catch (DataAccessException e) {
			loginLogTableReady = false;
		}
	}

	private String limit(String value, int maxLength) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		if (trimmed.length() <= maxLength) {
			return trimmed;
		}
		return trimmed.substring(0, maxLength);
	}

}
