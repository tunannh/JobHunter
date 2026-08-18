package com.atuan.JobHunter.domain.response;

import java.time.Instant;

import com.atuan.JobHunter.util.constant.EnumResumeStatus;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
public class ResFetchResumeDTO {
    private long id;
    private String email;
    @Enumerated(EnumType.STRING)
    private EnumResumeStatus status;
    private String filePath;

    private Instant createdAt;
    private String createdBy;

    private Instant updatedAt;
    private String updatedBy;

    private User user;
    private Job job;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class User {
        private long id;
        private String username;
    };

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Job {
        private Long id;
        private String name;
    }
}
