package com.atuan.JobHunter.domain.response;

import java.time.Instant;

import com.atuan.JobHunter.util.constant.EnumResumeStatus;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResumeResponse {
    private long id;
    private String email;
    @Enumerated(EnumType.STRING)
    private EnumResumeStatus status;
    private String filePath;

    private Instant createdAt;
    private String createdBy;

    private Instant updatedAt;
    private String updatedBy;

}
