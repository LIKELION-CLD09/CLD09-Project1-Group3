package com.walletguardian.repository;

import com.walletguardian.domain.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    // 공지사항 최신순 조회
    List<Notice> findAllByOrderByCreatedAtDesc();
}
