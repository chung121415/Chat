package com.example.webthoitrang.DTO.Response;

import com.example.webthoitrang.Entity.Account;
import lombok.Data;

@Data
public class LoginResponse {
    private Integer id;
    private String code;
    private String email;
    private String fullName;
    private Integer roleId;
    private String token;

    public LoginResponse(Account account, String jwtToken) { 
        this.id = account.getId();
        this.code = account.getCode();
        this.email = account.getEmail();
        this.fullName = account.getFullName();
        this.roleId = account.getRoleId();
        this.token = jwtToken;
    }
}