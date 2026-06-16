package com.atuan.JobHunter.domain.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
public class ResponseLoginDTO {
    private String access_token;
    private DataUserLogin dataUser;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public class DataUserLogin {
        private long id;
        private String name;
        private String email;
    }
}
