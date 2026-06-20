package com.atuan.JobHunter.domain.response;

import java.time.Instant;
import java.util.List;

import com.atuan.JobHunter.util.constant.EnumLevel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResCreateJobDTO {
    private long id;

    private String name;
    private String location;
    private int quantity;
    private EnumLevel level;
    private boolean active;
    private Instant startDate;
    private Instant endDate;

    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
    private List<String> skills;
}
