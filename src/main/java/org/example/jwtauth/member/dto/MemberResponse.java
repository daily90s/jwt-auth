package org.example.jwtauth.member.dto;

public class MemberResponse {

    private String email;
    private String role;


    public MemberResponse(String email, String role) {
        this.email = email;
        this.role = role;
    }


    public String getEmail() {
        return email;
    }


    public String getRole() {
        return role;
    }
}