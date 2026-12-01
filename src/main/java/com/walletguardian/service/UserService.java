package com.walletguardian.service;

import com.walletguardian.domain.User;
import com.walletguardian.dto.SignupForm;
import com.walletguardian.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
    }

    @Transactional
    public void signup(SignupForm form) {
        if (form.getUsername() == null || form.getUsername().isBlank()
                || form.getPassword() == null || form.getPassword().isBlank()
                || form.getNickname() == null || form.getNickname().isBlank()) {
            throw new IllegalArgumentException("모든 항목을 입력해 주세요.");
        }

        if (userRepository.existsByLoginId(form.getUsername().trim())) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        String encodedPassword = passwordEncoder.encode(form.getPassword());
        User user = new User(form.getUsername().trim(), encodedPassword, form.getNickname().trim());
        userRepository.save(user);
    }

    @Transactional
    public boolean updateProfile(Long userId, String nickname, String newPassword) {
        User user = getUser(userId);

        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("닉네임을 입력해 주세요.");
        }
        user.updateNickname(nickname.trim());

        boolean passwordChanged = false;
        if (newPassword != null && !newPassword.isBlank()) {
            user.updatePassword(passwordEncoder.encode(newPassword));
            passwordChanged = true;
        }

        return passwordChanged;
    }
}
