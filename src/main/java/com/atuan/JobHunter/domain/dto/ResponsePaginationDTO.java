package com.atuan.JobHunter.domain.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponsePaginationDTO {
    private Meta meta;
    private Object result;
}
