package com.mutbyeol.app.member;

import java.text.Normalizer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class MemberService {

	public static final int SUN_STAGE_USAGE_COUNT = 20;

	private final MemberDao memberDao;
	private final BCryptPasswordEncoder passwordEncoder;

	@Autowired
	public MemberService(MemberDao memberDao) {
		this.memberDao = memberDao;
		this.passwordEncoder = new BCryptPasswordEncoder();
	}

	public MemberCreateResult createMember(String email, String username, String password, String displayName) {
		if (isBlank(email) || isBlank(username) || isBlank(password) || isBlank(displayName)) {
			return MemberCreateResult.REQUIRED;
		}

		String normalizedEmail = normalizeWidth(email).trim().toLowerCase();
		String normalizedUsername = normalizeWidth(username).trim();
		String normalizedDisplayName = normalizeWidth(displayName).trim();

		if (normalizedEmail.length() > 255) {
			return MemberCreateResult.INVALID_EMAIL;
		}

		if (normalizedUsername.length() > 50) {
			return MemberCreateResult.INVALID_USERNAME;
		}

		if (password.length() < 4 || password.length() > 72) {
			return MemberCreateResult.INVALID_PASSWORD;
		}

		if (normalizedDisplayName.length() > 50) {
			return MemberCreateResult.INVALID_DISPLAY_NAME;
		}

		if (memberDao.existsByEmailOrUsername(normalizedEmail, normalizedUsername)) {
			return MemberCreateResult.DUPLICATED;
		}

		String passwordHash = passwordEncoder.encode(password);
		return memberDao.insertMember(normalizedEmail, normalizedUsername, passwordHash, normalizedDisplayName) == 1
				? MemberCreateResult.SUCCESS
				: MemberCreateResult.REQUIRED;
	}

	public MemberVo login(String loginId, String password) {
		if (isBlank(loginId) || isBlank(password)) {
			return null;
		}

		String normalizedLoginId = normalizeWidth(loginId).trim();
		if (normalizedLoginId.length() > 255 || password.length() > 72) {
			return null;
		}

		MemberVo member = memberDao.selectByLoginId(normalizedLoginId);
		if (member == null || !passwordEncoder.matches(password, member.getPasswordHash())) {
			return null;
		}
		if (member.getAccountStatus() != null && !"ACTIVE".equals(member.getAccountStatus())) {
			return null;
		}

		member.setPasswordHash(null);
		return member;
	}

	public MemberVo getMember(long memberId) {
		MemberVo member = memberDao.selectByMemberId(memberId);
		if (member != null) {
			member.setPasswordHash(null);
		}
		return member;
	}

	public int getUsageCount(long memberId) {
		return memberDao.countJoinedRooms(memberId);
	}

	public int getDistanceLevel(int usageCount) {
		if (usageCount >= SUN_STAGE_USAGE_COUNT) {
			return 8;
		}
		if (usageCount >= 14) {
			return 7;
		}
		if (usageCount >= 10) {
			return 6;
		}
		if (usageCount >= 7) {
			return 5;
		}
		if (usageCount >= 5) {
			return 4;
		}
		if (usageCount >= 3) {
			return 3;
		}
		if (usageCount >= 2) {
			return 2;
		}
		if (usageCount >= 1) {
			return 1;
		}
		return 0;
	}

	public boolean isSunStage(int usageCount) {
		return usageCount >= SUN_STAGE_USAGE_COUNT;
	}

	public int getTemperatureLevel(int usageCount) {
		if (usageCount >= 10) {
			return 4;
		}
		if (usageCount >= 5) {
			return 3;
		}
		if (usageCount >= 2) {
			return 2;
		}
		if (usageCount >= 1) {
			return 1;
		}
		return 0;
	}

	public String getTemperatureLabel(int temperatureLevel) {
		switch (temperatureLevel) {
		case 4:
			return "\uD604\uC7AC 464\u00B0C";
		case 3:
			return "\uD604\uC7AC 15\u00B0C";
		case 2:
			return "\uD604\uC7AC -65\u00B0C";
		case 1:
			return "\uD604\uC7AC -140\u00B0C";
		default:
			return "\uD604\uC7AC -200\u00B0C";
		}
	}

	public MemberVo updateProfile(long memberId, String displayName, String profileMessage) {
		return updateProfile(memberId, displayName, profileMessage, null);
	}

	public MemberVo updateProfile(long memberId, String displayName, String profileMessage, String profileImageUrl) {
		if (isBlank(displayName)) {
			return null;
		}

		String normalizedDisplayName = normalizeWidth(displayName).trim();
		String normalizedProfileMessage = profileMessage == null ? "" : normalizeWidth(profileMessage).trim();

		String normalizedProfileImageUrl = profileImageUrl == null ? null : profileImageUrl.trim();

		if (normalizedDisplayName.length() > 50 || normalizedProfileMessage.length() > 120
				|| (normalizedProfileImageUrl != null && normalizedProfileImageUrl.length() > 255)) {
			return null;
		}

		int updated = normalizedProfileImageUrl == null
				? memberDao.updateProfile(memberId, normalizedDisplayName, normalizedProfileMessage)
				: memberDao.updateProfile(memberId, normalizedDisplayName, normalizedProfileMessage,
						normalizedProfileImageUrl);
		if (updated != 1) {
			return null;
		}

		return getMember(memberId);
	}

	public MemberVo updateAccount(long memberId, String currentPassword, String loginId,
			String newPassword, String newPasswordConfirm) {
		if (isBlank(currentPassword) || isBlank(loginId)) {
			return null;
		}

		MemberVo currentMember = memberDao.selectByMemberId(memberId);
		if (currentMember == null || !passwordEncoder.matches(currentPassword, currentMember.getPasswordHash())) {
			return null;
		}

		String normalizedLoginId = normalizeWidth(loginId).trim().toLowerCase();
		String normalizedNewPassword = newPassword == null ? "" : normalizeWidth(newPassword).trim();
		String normalizedNewPasswordConfirm = newPasswordConfirm == null ? ""
				: normalizeWidth(newPasswordConfirm).trim();

		if (normalizedLoginId.length() > 255) {
			return null;
		}

		if (memberDao.existsByLoginIdExceptMember(normalizedLoginId, memberId)) {
			return null;
		}

		boolean changePassword = !normalizedNewPassword.isEmpty() || !normalizedNewPasswordConfirm.isEmpty();
		if (changePassword) {
			if (!normalizedNewPassword.equals(normalizedNewPasswordConfirm)) {
				return null;
			}
			if (normalizedNewPassword.length() < 4 || normalizedNewPassword.length() > 72) {
				return null;
			}
		}

		int updated = memberDao.updateLoginId(memberId, normalizedLoginId);
		if (updated != 1) {
			return null;
		}

		if (changePassword) {
			String passwordHash = passwordEncoder.encode(normalizedNewPassword);
			if (memberDao.updatePassword(memberId, passwordHash) != 1) {
				return null;
			}
		}

		return getMember(memberId);
	}

	public boolean withdraw(long memberId) {
		return memberDao.deleteMember(memberId) == 1;
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private String normalizeWidth(String value) {
		return Normalizer.normalize(value, Normalizer.Form.NFKC);
	}

}
