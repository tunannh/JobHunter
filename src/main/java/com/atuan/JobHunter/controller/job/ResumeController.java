package com.atuan.JobHunter.controller.job;

import org.springframework.web.bind.annotation.RestController;

import com.atuan.JobHunter.domain.Resume;
import com.atuan.JobHunter.domain.request.UpdateResumeRequest;
import com.atuan.JobHunter.domain.response.ResFetchResumeDTO;
import com.atuan.JobHunter.domain.response.ResPaginationDTO;
import com.atuan.JobHunter.domain.response.ResumeResponse;
import com.atuan.JobHunter.service.ResumeService;
import com.atuan.JobHunter.util.annotation.ApiMessage;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class ResumeController {
    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/resumes")
    @ApiMessage("Tạo resume thành công")
    public ResponseEntity<ResumeResponse> postCreateResume(@RequestBody Resume resume) {
        this.resumeService.handleCreateResume(resume);
        return ResponseEntity.status(HttpStatus.CREATED).body(this.resumeService.toResumeResponse(resume));
    }

    @PostMapping("/resumes/{id}")
    @ApiMessage("Cập nhật resume thành công")
    public ResponseEntity<ResumeResponse> postUpdateResume(@RequestBody UpdateResumeRequest request,
            @PathVariable("id") long id) {
        Resume updateResumeResponse = this.resumeService.handleUpdateResume(request, id);
        return ResponseEntity.ok(this.resumeService.toResumeResponse(updateResumeResponse));
    }

    @DeleteMapping("/resumes/{id}")
    @ApiMessage("Xóa resume thành công")
    public ResponseEntity<Void> deleteResume(@PathVariable("id") long id) {
        this.resumeService.handleDeleteResume(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/resumes/{id}")
    public ResponseEntity<ResFetchResumeDTO> getResume(@PathVariable("id") long id) {
        ResFetchResumeDTO resume = this.resumeService.fetchResumeById(id);
        return ResponseEntity.ok(resume);
    }

    @GetMapping("/resumes")
    public ResponseEntity<ResPaginationDTO> getAllResumes(Pageable pageable) {
        ResPaginationDTO response = this.resumeService.fetchAllResumes(pageable);
        return ResponseEntity.ok(response);
    }

}
