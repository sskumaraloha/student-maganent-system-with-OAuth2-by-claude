package com.studentmgmt.service.impl;

import com.studentmgmt.common.PageResponse;
import com.studentmgmt.constant.AppConstants;
import com.studentmgmt.dto.request.SubjectRequest;
import com.studentmgmt.dto.response.SubjectResponse;
import com.studentmgmt.entity.Subject;
import com.studentmgmt.exception.DuplicateResourceException;
import com.studentmgmt.exception.EntityNotFoundException;
import com.studentmgmt.mapper.SubjectMapper;
import com.studentmgmt.repository.SubjectRepository;
import com.studentmgmt.service.SubjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectMapper subjectMapper;

    @Override
    @Transactional
    @CacheEvict(value = AppConstants.CACHE_SUBJECTS, allEntries = true)
    public SubjectResponse createSubject(SubjectRequest request) {
        if (subjectRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("Subject", "code", request.code());
        }
        Subject subject = subjectMapper.toEntity(request);
        subject = subjectRepository.save(subject);
        log.info("Subject created: {}", subject.getCode());
        return subjectMapper.toResponse(subject);
    }

    @Override
    @Transactional
    @CacheEvict(value = AppConstants.CACHE_SUBJECTS, allEntries = true)
    public SubjectResponse updateSubject(UUID id, SubjectRequest request) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Subject", id));
        subjectMapper.updateEntityFromRequest(request, subject);
        subject = subjectRepository.save(subject);
        return subjectMapper.toResponse(subject);
    }

    @Override
    @Transactional(readOnly = true)
    public SubjectResponse getSubjectById(UUID id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Subject", id));
        return subjectMapper.toResponse(subject);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(AppConstants.CACHE_SUBJECTS)
    public List<SubjectResponse> getAllSubjects() {
        return subjectRepository.findAll().stream()
                .map(subjectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SubjectResponse> getAllSubjectsPaged(Pageable pageable) {
        Page<SubjectResponse> page = subjectRepository.findAll(pageable)
                .map(subjectMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional
    @CacheEvict(value = AppConstants.CACHE_SUBJECTS, allEntries = true)
    public void deleteSubject(UUID id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Subject", id));
        subjectRepository.delete(subject);
        log.info("Subject deleted: {}", subject.getCode());
    }
}
