package com.walletguardian.service;

import com.walletguardian.common.ApiException;
import com.walletguardian.domain.Notice;
import com.walletguardian.dto.NoticeRequest;
import com.walletguardian.dto.NoticeResponse;
import com.walletguardian.dto.NoticeSummaryResponse;
import com.walletguardian.repository.NoticeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoticeService {
    private final NoticeRepository noticeRepository;

    // 공지사항 목록 조회
    public List<NoticeSummaryResponse> findAll(){
        return noticeRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(NoticeSummaryResponse::new)
                .toList();
    }

    // 공지사항 상세 조회
    public NoticeResponse findById(Long noticeId){
        Notice notice = findNotice(noticeId);

        return new NoticeResponse(notice);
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
