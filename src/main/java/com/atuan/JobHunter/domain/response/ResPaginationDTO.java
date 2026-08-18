package com.atuan.JobHunter.domain.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResPaginationDTO {
    private Meta meta;
    private Object result;

    @Getter
    @Setter
    public static class Meta {
        private int currentPage;
        private int limit;
        private int totalPage;
        private long totalElements;
    }
}
