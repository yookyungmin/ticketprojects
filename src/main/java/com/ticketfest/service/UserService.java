package com.ticketfest.service;

import com.ticketfest.model.User;
import com.ticketfest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 사용자 서비스 클래스
 * 사용자 관련 비즈니스 로직 처리
 *
 * @author TicketFest Team
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * 전체 사용자 목록 조회
     *
     * @return 사용자 목록
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * ID로 사용자 조회
     *
     * @param id 사용자 ID
     * @return 사용자 정보
     */
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    /**
     * 이메일로 사용자 조회
     *
     * @param email 사용자 이메일
     * @return 사용자 정보
     */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * 제공자 정보로 사용자 조회 (OAuth 로그인 시 사용)
     *
     * @param provider OAuth 제공자
     * @param providerId 제공자의 사용자 ID
     * @return 사용자 정보
     */
    public Optional<User> getUserByProvider(String provider, String providerId) {
        return userRepository.findByProviderAndProviderId(provider, providerId);
    }

    /**
     * 사용자 등록
     *
     * @param user 사용자 정보
     * @return 등록된 사용자 정보
     */
    @Transactional
    public User createUser(User user) {
        return userRepository.save(user);
    }

    /**
     * 사용자 정보 수정
     *
     * @param id 사용자 ID
     * @param user 수정할 사용자 정보
     * @return 수정된 사용자 정보
     */
    @Transactional
    public User updateUser(Long id, User user) {
        User existingUser = userRepository.findById(id).orElse(null);
        if (existingUser == null) {
            return null;
        }
        existingUser.setName(user.getName());
        existingUser.setProfileImage(user.getProfileImage());
        return userRepository.save(existingUser);
    }

    /**
     * 사용자 삭제
     *
     * @param id 사용자 ID
     */
    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    /**
     * OAuth 로그인 시 사용자 생성 또는 조회
     *
     * @param provider OAuth 제공자
     * @param providerId 제공자의 사용자 ID
     * @param email 사용자 이메일
     * @param name 사용자 이름
     * @param profileImage 프로필 이미지 URL
     * @return 사용자 정보
     */
    @Transactional
    public User createOrGetOAuthUser(String provider, String providerId, String email, String name, String profileImage) {
        Optional<User> existingUser = getUserByProvider(provider, providerId);
        if (existingUser.isPresent()) {
            return existingUser.get();
        }

        User newUser = User.builder()
                .email(email)
                .name(name)
                .provider(provider)
                .providerId(providerId)
                .profileImage(profileImage)
                .role("USER")
                .build();

        return userRepository.save(newUser);
    }
}
