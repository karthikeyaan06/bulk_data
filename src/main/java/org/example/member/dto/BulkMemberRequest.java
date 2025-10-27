package org.example.member.dto;

import lombok.Data;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

@Data
public class BulkMemberRequest {

    @NotNull(message = "The 'members' list cannot be null.")
    @Size(min = 1, message = "At least one member must be provided for a bulk operation.")
    @Valid
    private List<MemberRequest> members;
}