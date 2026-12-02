package com.walletguardian.service;

import com.walletguardian.common.ApiException;
import com.walletguardian.domain.Notice;
import com.walletguardian.domain.User;
import com.walletguardian.dto.NoticeRequest;
import com.walletguardian.dto.NoticeResponse;
import com.walletguardian.dto.NoticeSummaryResponse;
import com.walletguardian.repository.NoticeRepository;
import com.walletguardian.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoticeService {
    private final NoticeRepository noticeRepository;
    private final UserRepository userRepository;

    // 공지사항 목록 조회
    public List<NoticeSummaryResponse> findAll(){
        List<Notice> notices = noticeRepository.findAllByOrderByCreatedAtDesc();

        // 공지사항 작성자 조회
        List<Long> adminIds = notices.stream()
                .map(Notice::getAdminId)
                .distinct()
                .toList();

        Map<Long, String> writers = userRepository.findAllById(adminIds)
                .stream()
                .collect(Collectors.toMap(User::getUserId, User::getLoginId));

        return notices.stream()
                .map(notice -> new NoticeSummaryResponse(
                        notice,
                        writers.getOrDefault(notice.getAdminId(), "-")
                ))
                .toList();
    }

    // 공지사항 상세 조회
    public NoticeResponse findById(Long noticeId){
        Notice notice = findNotice(noticeId);

        // 공지사항 작성자 조회
        String writer = userRepository.findById(notice.getAdminId())
                .map(User::getLoginId)
                .orElse("-");

        return new NoticeResponse(notice, writer);
    }

    // 공지사항 등록
    @Transactional
    public Long create(Long adminId, NoticeRequest request){
        Notice notice = new Notice(adminId, request.getTitle(), request.getContent());

        return noticeRepository.save(notice).getNoticeId();
    }

    // 공지사항 수정
    @Transactional
    public void update(Long noticeId, NoticeRequest request){
        Notice notice = findNotice(noticeId);
        notice.update(request.getTitle(), request.getContent());
    }

    // 공지사항 삭제
    @Transactional
    public void delete(Long noticeId){
        Notice notice = findNotice(noticeId);
        noticeRepository.delete(notice);
    }

    // 공지사항 유무 확인
    private Notice findNotice(Long noticeId){
        return noticeRepository.findById(noticeId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "NOT_FOUND",
                        "공지사항을 찾을 수 없습니다."));
    }
}