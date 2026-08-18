package com.atuan.JobHunter.controller.job;

import org.springframework.web.bind.annotation.RestController;

import com.atuan.JobHunter.domain.Job;
import com.atuan.JobHunter.domain.response.ResCreateJobDTO;
import com.atuan.JobHunter.domain.response.ResPaginationDTO;
import com.atuan.JobHunter.service.JobService;
import com.atuan.JobHunter.util.annotation.ApiMessage;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class JobController {
    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping("/jobs")
    @ApiMessage("Tạo job thành công")
    public ResponseEntity<ResCreateJobDTO> postCreateJob(@RequestBody @Valid Job newJob) {
        Job savedJob = this.jobService.handleSaveJob(newJob);
        ResCreateJobDTO resCreateJobDTO = this.jobService.handleResponseCreateJob(savedJob);
        return ResponseEntity.status(201).body(resCreateJobDTO);
    }

    @PutMapping("/jobs/{id}")
    @ApiMessage("Cập nhật job thành công")
    public ResponseEntity<ResCreateJobDTO> postUpdateJob(@RequestBody @Valid Job newJob, @PathVariable("id") long id) {
        Job updatedJob = this.jobService.handleUpdateJob(newJob, id);
        ResCreateJobDTO resCreateJobDTO = this.jobService.handleResponseCreateJob(updatedJob);
        return ResponseEntity.status(201).body(resCreateJobDTO);
    }

    @GetMapping("/jobs/{id}")
    @ApiMessage("Lấy job theo id")
    public ResponseEntity<Job> getJob(@PathVariable("id") long id) {
        return ResponseEntity.ok(this.jobService.handleGetJobById(id));
    }

    @GetMapping("/jobs")
    @ApiMessage("Lấy tất cả job")
    public ResponseEntity<ResPaginationDTO> getAllJob(Pageable pageable) {
        ResPaginationDTO res = this.jobService.handleGetAllJob(pageable);
        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/jobs/{id}")
    @ApiMessage("Xóa job thành công")
    public ResponseEntity<Void> deleteJob(@PathVariable("id") long id) {
        this.jobService.handleDeleteJob(id);
        return ResponseEntity.ok(null);
    }
}