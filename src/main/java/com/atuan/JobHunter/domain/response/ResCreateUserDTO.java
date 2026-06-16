package com.atuan.JobHunter.domain.response;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResCreateUserDTO {
    private long id;
    private String name;
    private String email;
    private int age;
    private String gender;
    private String address;
    private Instant createdAt;
    private String createdBy;
    private ResCompanyForUser company;
}
