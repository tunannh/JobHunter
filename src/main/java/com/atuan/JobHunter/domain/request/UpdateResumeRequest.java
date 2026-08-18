package com.atuan.JobHunter.domain.request;

import com.atuan.JobHunter.util.constant.EnumResumeStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateResumeRequest {
    private EnumResumeStatus status;
}
