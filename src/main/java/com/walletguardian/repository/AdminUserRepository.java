package com.walletguardian.repository;

import com.walletguardian.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdminUserRepository extends JpaRepository<User, Long> {

    // 회원 목록 조회 및 검색
    @Query(
            value = """
                    SELECT * FROM users
                    WHERE (:status IS NULL OR status = :status)
                    AND (
                        :keyword IS NULL
                        OR login_id LIKE CONCAT('%', :keyword, '%')
                        OR nickname LIKE CONCAT('%', :keyword, '%')
                    )
                    ORDER BY user_id DESC
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM users
                    WHERE (:status IS NULL OR status = :status)
                    AND (
                        :keyword IS NULL
                        OR login_id LIKE CONCAT('%', :keyword, '%')
                        OR nickname LIKE CONCAT('%', :keyword, '%')
                    )
                    """,
            nativeQuery = true
    )
    Page<User> findUsers(
            @Param("status") String status,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // 회원 상태 변경
    @Modifying
    @Query(
            value = """
                    UPDATE users
                    SET status = :status,
                        updated_at = CURRENT_TIMESTAMP
                    WHERE user_id = :userId
                    AND role = 'MEMBER'
                    """,
            nativeQuery = true
    )
    int updateStatus(
            @Param("userId") Long userId,
            @Param("status") String status
    );
}