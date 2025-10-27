package org.example.member.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberCreationResponse {
    private String name;
    private String email;
    private boolean success;
    private String message;
    private Long id;
}