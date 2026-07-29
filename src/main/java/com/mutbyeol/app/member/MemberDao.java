package com.mutbyeol.app.member;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class MemberDao {

	private final JdbcTemplate jdbcTemplate;
	private volatile boolean profileImageColumnReady;

	@Autowired
	public MemberDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public int insertMember(String email, String username, String passwordHash, String displayName) {
		String sql = "insert into members (email, username, password_hash, display_name) values (?, ?, ?, ?)";
		return jdbcTemplate.update(sql, email, username, passwordHash, displayName);
	}

	public boolean existsByEmailOrUsername(String email, String username) {
		String sql = "select count(*) from members where email = ? or username = ?";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email, username);
		return count != null && count > 0;
	}

	public boolean existsByUsernameExceptMember(String username, long memberId) {
		String sql = "select count(*) from members where username = ? and member_id <> ?";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username, memberId);
		return count != null && count > 0;
	}

	public boolean existsByLoginIdExceptMember(String loginId, long memberId) {
		String sql = "select count(*) from members "
				+ "where (lower(email) = lower(?) or username = ?) and member_id <> ?";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, loginId, loginId, memberId);
		return count != null && count > 0;
	}

	public MemberVo selectByLoginId(String loginId) {
		ensureMemberOperationalColumns();
		String sql = "select member_id, email, username, password_hash, display_name, profile_message, profile_image_url, "
				+ "account_status, admin_role, created_at, updated_at "
				+ "from members where lower(email) = lower(?) or username = ?";
		String fallbackSql = "select member_id, email, username, password_hash, display_name, profile_message, created_at, updated_at "
				+ "from members where lower(email) = lower(?) or username = ?";

		try {
			return jdbcTemplate.queryForObject(sql, new MemberRowMapper(true), loginId, loginId);
		} catch (EmptyResultDataAccessException e) {
			return null;
		} catch (BadSqlGrammarException e) {
			ensureProfileImageColumn();
			try {
				return jdbcTemplate.queryForObject(sql, new MemberRowMapper(true), loginId, loginId);
			} catch (EmptyResultDataAccessException retryEmpty) {
				return null;
			} catch (BadSqlGrammarException retryFailure) {
				return selectMemberWithoutProfileImage(fallbackSql, loginId, loginId);
			}
		}
	}

	public MemberVo selectByMemberId(long memberId) {
		ensureMemberOperationalColumns();
		String sql = "select member_id, email, username, password_hash, display_name, profile_message, profile_image_url, "
				+ "account_status, admin_role, created_at, updated_at "
				+ "from members where member_id = ?";
		String fallbackSql = "select member_id, email, username, password_hash, display_name, profile_message, created_at, updated_at "
				+ "from members where member_id = ?";

		try {
			return jdbcTemplate.queryForObject(sql, new MemberRowMapper(true), memberId);
		} catch (EmptyResultDataAccessException e) {
			return null;
		} catch (BadSqlGrammarException e) {
			ensureProfileImageColumn();
			try {
				return jdbcTemplate.queryForObject(sql, new MemberRowMapper(true), memberId);
			} catch (EmptyResultDataAccessException retryEmpty) {
				return null;
			} catch (BadSqlGrammarException retryFailure) {
				return selectMemberWithoutProfileImage(fallbackSql, memberId);
			}
		}
	}

	public int countJoinedRooms(long memberId) {
		String sql = "select count(*) from room_participants where member_id = ?";
		Integer count = jdbcTemplate.queryForObject(sql, Integer.class, memberId);
		return count == null ? 0 : count;
	}

	public int updateProfile(long memberId, String displayName, String profileMessage) {
		String sql = "update members set display_name = ?, profile_message = ?, updated_at = now() "
				+ "where member_id = ?";
		return jdbcTemplate.update(sql, displayName, profileMessage, memberId);
	}

	public int updateProfile(long memberId, String displayName, String profileMessage, String profileImageUrl) {
		String sql = "update members set display_name = ?, profile_message = ?, profile_image_url = ?, updated_at = now() "
				+ "where member_id = ?";
		try {
			return jdbcTemplate.update(sql, displayName, profileMessage, profileImageUrl, memberId);
		} catch (BadSqlGrammarException e) {
			ensureProfileImageColumn();
			try {
				return jdbcTemplate.update(sql, displayName, profileMessage, profileImageUrl, memberId);
			} catch (BadSqlGrammarException retryFailure) {
				return 0;
			}
		}
	}

	public int updateUsername(long memberId, String username) {
		String sql = "update members set username = ?, updated_at = now() where member_id = ?";
		return jdbcTemplate.update(sql, username, memberId);
	}

	public int updateLoginId(long memberId, String loginId) {
		String sql = "update members set email = ?, updated_at = now() where member_id = ?";
		return jdbcTemplate.update(sql, loginId, memberId);
	}

	public int updatePassword(long memberId, String passwordHash) {
		String sql = "update members set password_hash = ?, updated_at = now() where member_id = ?";
		return jdbcTemplate.update(sql, passwordHash, memberId);
	}

	public int deleteMember(long memberId) {
		String sql = "delete from members where member_id = ?";
		return jdbcTemplate.update(sql, memberId);
	}

	private MemberVo selectMemberWithoutProfileImage(String sql, Object... args) {
		try {
			return jdbcTemplate.queryForObject(sql, new MemberRowMapper(false), args);
		} catch (EmptyResultDataAccessException e) {
			return null;
		}
	}

	private void ensureProfileImageColumn() {
		if (profileImageColumnReady) {
			return;
		}
		try {
			jdbcTemplate.execute("alter table members add column if not exists profile_image_url text");
			profileImageColumnReady = true;
		} catch (DataAccessException e) {
			profileImageColumnReady = false;
		}
	}

	private void ensureMemberOperationalColumns() {
		try {
			jdbcTemplate.execute("alter table members add column if not exists account_status varchar(20) not null default 'ACTIVE'");
			jdbcTemplate.execute("alter table members add column if not exists admin_role varchar(20) not null default 'USER'");
			jdbcTemplate.update("update members set account_status = 'ACTIVE' where account_status is null");
			jdbcTemplate.update("update members set admin_role = 'USER' where admin_role is null");
		} catch (DataAccessException e) {
			// Older local schemas can still log in through the fallback mapper.
		}
	}

	private static class MemberRowMapper implements RowMapper<MemberVo> {

		private final boolean includeProfileImage;

		MemberRowMapper(boolean includeProfileImage) {
			this.includeProfileImage = includeProfileImage;
		}

		@Override
		public MemberVo mapRow(ResultSet rs, int rowNum) throws SQLException {
			MemberVo member = new MemberVo();
			member.setMemberId(rs.getLong("member_id"));
			member.setEmail(rs.getString("email"));
			member.setUsername(rs.getString("username"));
			member.setPasswordHash(rs.getString("password_hash"));
			member.setMemberName(rs.getString("display_name"));
			member.setProfileMessage(rs.getString("profile_message"));
			if (includeProfileImage) {
				member.setProfileImageUrl(rs.getString("profile_image_url"));
				member.setAccountStatus(rs.getString("account_status"));
				member.setAdminRole(rs.getString("admin_role"));
			} else {
				member.setAccountStatus("ACTIVE");
				member.setAdminRole("USER");
			}
			member.setCreatedAt(rs.getTimestamp("created_at"));
			member.setUpdatedAt(rs.getTimestamp("updated_at"));
			return member;
		}

	}

}
