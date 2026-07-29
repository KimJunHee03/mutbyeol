package com.mutbyeol.app.admin;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mutbyeol.app.common.RuntimeConfig;
import com.mutbyeol.app.member.MemberVo;

@Service
public class AdminService {

	private final AdminDao adminDao;

	@Autowired
	public AdminService(AdminDao adminDao) {
		this.adminDao = adminDao;
	}

	public boolean isAdmin(MemberVo member) {
		if (member == null) {
			return false;
		}
		if ("ADMIN".equals(member.getAdminRole()) || "OPERATOR".equals(member.getAdminRole())) {
			return true;
		}

		String configuredIds = RuntimeConfig.get("mutbyeol.admin.ids", "MUTBYEOL_ADMIN_IDS", "admin,1");
		Set<String> adminIds = new HashSet<>();
		Arrays.stream(configuredIds.split(","))
				.map(String::trim)
				.filter(value -> !value.isEmpty())
				.map(value -> value.toLowerCase(Locale.ROOT))
				.forEach(adminIds::add);

		return adminIds.contains(String.valueOf(member.getMemberId()))
				|| contains(adminIds, member.getEmail())
				|| contains(adminIds, member.getUsername())
				|| contains(adminIds, member.getMemberName());
	}

	public Map<String, Object> getSummary() {
		return adminDao.selectSummary();
	}

	public List<Map<String, Object>> getMembers() {
		return adminDao.selectMembers();
	}

	public List<Map<String, Object>> getRooms() {
		return adminDao.selectRooms();
	}

	public List<Map<String, Object>> getRecentLoginLogs() {
		return adminDao.selectRecentLoginLogs();
	}

	public boolean updateMemberStatus(long adminMemberId, long memberId, String accountStatus) {
		String safeStatus = normalizeMemberStatus(accountStatus);
		if (safeStatus == null || adminMemberId == memberId) {
			return false;
		}
		return adminDao.updateMemberStatus(memberId, safeStatus) == 1;
	}

	public boolean updateMemberRole(long adminMemberId, long memberId, String adminRole) {
		String safeRole = normalizeAdminRole(adminRole);
		if (safeRole == null || adminMemberId == memberId) {
			return false;
		}
		return adminDao.updateMemberRole(memberId, safeRole) == 1;
	}

	public boolean updateRoomStatus(long roomId, String status) {
		String safeStatus = normalizeRoomStatus(status);
		return safeStatus != null && adminDao.updateRoomStatus(roomId, safeStatus) == 1;
	}

	public boolean deleteRoom(long roomId) {
		return adminDao.deleteRoom(roomId) == 1;
	}

	private String normalizeMemberStatus(String status) {
		if (status == null) {
			return null;
		}
		String normalized = status.trim().toUpperCase(Locale.ROOT);
		return "ACTIVE".equals(normalized) || "SUSPENDED".equals(normalized) || "BLOCKED".equals(normalized)
				? normalized
				: null;
	}

	private String normalizeAdminRole(String role) {
		if (role == null) {
			return null;
		}
		String normalized = role.trim().toUpperCase(Locale.ROOT);
		return "USER".equals(normalized) || "OPERATOR".equals(normalized) || "ADMIN".equals(normalized)
				? normalized
				: null;
	}

	private String normalizeRoomStatus(String status) {
		if (status == null) {
			return null;
		}
		String normalized = status.trim().toUpperCase(Locale.ROOT);
		return "COORDINATING".equals(normalized) || "CONFIRMED".equals(normalized)
				|| "COMPLETED".equals(normalized) || "CANCELLED".equals(normalized)
				? normalized
				: null;
	}

	private boolean contains(Set<String> adminIds, String value) {
		return value != null && adminIds.contains(value.trim().toLowerCase(Locale.ROOT));
	}

}
