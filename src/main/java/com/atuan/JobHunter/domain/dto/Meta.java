package com.atuan.JobHunter.domain.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Meta {
    private int currentPage;
    private int limit;
    private int totalPage;
    private long totalElements;
}
