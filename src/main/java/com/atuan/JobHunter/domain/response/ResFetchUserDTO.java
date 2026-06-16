package com.atuan.JobHunter.domain.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResFetchUserDTO {
    private long id;
    private String name;
    private String email;
    private int age;

    private String gender;
    private String address;

    private Instant createdAt;
    private String createdBy;

    private Instant updatedAt;
    private String updatedBy;

    private ResCompanyForUser company;
}
