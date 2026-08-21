package com.atuan.JobHunter.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.atuan.JobHunter.domain.Resume;
import com.atuan.JobHunter.domain.request.UpdateResumeRequest;
import com.atuan.JobHunter.domain.response.ResFetchResumeDTO;
import com.atuan.JobHunter.domain.response.ResPaginationDTO;
import com.atuan.JobHunter.domain.response.ResumeResponse;
import com.atuan.JobHunter.repository.ResumeRepository;
import com.atuan.JobHunter.util.exceptionHandler.IdInvalidException;
import com.atuan.JobHunter.util.exceptionHandler.NotExistsException;

@Service
public class ResumeService {
    private final ResumeRepository resumeRepository;
    private final UserService userService;
    private final JobService jobService;

    public ResumeService(ResumeRepository resumeRepository, UserService userService, JobService jobService) {
        this.resumeRepository = resumeRepository;
        this.userService = userService;
        this.jobService = jobService;
    }

    public Resume handleGetResumeById(long id) {
        return this.resumeRepository.findById(id)
                .orElseThrow(() -> new NotExistsException("Resume with id " + id + " does not exist"));
    }

    public void handleCreateResume(Resume resume) {
        if (resume.getUser() == null || resume.getJob() == null) {
            throw new IdInvalidException("User and Job must not be null");
        }
        this.userService.handleGetUserById(resume.getUser().getId());
        this.jobService.handleGetJobById(resume.getJob().getId());
        this.resumeRepository.save(resume);
    }

    public Resume handleUpdateResume(UpdateResumeRequest resume, long id) {
        Resume existingResume = this.handleGetResumeById(id);
        existingResume.setStatus(resume.getStatus());
        return this.resumeRepository.save(existingResume);
    }

    public ResumeResponse toResumeResponse(Resume resume) {
        ResumeResponse response = new ResumeResponse();
        response.setId(resume.getId());
        response.setCreatedAt(resume.getCreatedAt());
        response.setCreatedBy(resume.getCreatedBy());
        response.setUpdatedAt(resume.getUpdatedAt());
        response.setUpdatedBy(resume.getUpdatedBy());
        response.setStatus(resume.getStatus());
        response.setEmail(resume.getEmail());
        response.setFilePath(resume.getFilePath());
        return response;
    }

    public ResFetchResumeDTO toResFetchResumeDTO(Resume resume) {
        ResFetchResumeDTO dto = new ResFetchResumeDTO();
        dto.setId(resume.getId());
        dto.setEmail(resume.getEmail());
        dto.setStatus(resume.getStatus());
        dto.setFilePath(resume.getFilePath());
        dto.setCreatedAt(resume.getCreatedAt());
        dto.setCreatedBy(resume.getCreatedBy());
        dto.setUpdatedAt(resume.getUpdatedAt());
        dto.setUpdatedBy(resume.getUpdatedBy());

        ResFetchResumeDTO.User userDto = new ResFetchResumeDTO.User();
        userDto.setId(resume.getUser().getId());
        userDto.setUsername(resume.getUser().getName());
        dto.setUser(userDto);

        if (resume.getJob() != null) {
            ResFetchResumeDTO.Job jobDto = new ResFetchResumeDTO.Job();
            jobDto.setId(resume.getJob().getId());
            jobDto.setName(resume.getJob().getName());
            dto.setJob(jobDto);
        }
        return dto;
    }

    public void handleDeleteResume(long id) {
        this.resumeRepository.deleteById(id);
    }

    public ResFetchResumeDTO fetchResumeById(long id) {
        Resume resume = this.handleGetResumeById(id);
        ResFetchResumeDTO dto = this.toResFetchResumeDTO(resume);
        return dto;
    }

    public ResPaginationDTO fetchAllResumes(Pageable pageable) {
        Page<Resume> resumePage = this.resumeRepository.findAll(pageable);
        List<ResFetchResumeDTO> resumes = resumePage.getContent().stream()
                .map(resume -> this.toResFetchResumeDTO(resume)).toList();
        ResPaginationDTO response = new ResPaginationDTO();
        ResPaginationDTO.Meta meta = new ResPaginationDTO.Meta();
        meta.setCurrentPage(pageable.getPageNumber());
        meta.setLimit(pageable.getPageSize());
        meta.setTotalPage(resumePage.getTotalPages());
        meta.setTotalElements(resumePage.getTotalElements());
        response.setMeta(meta);
        response.setResult(resumes);
        return response;
    }
}