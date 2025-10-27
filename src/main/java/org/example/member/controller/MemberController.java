package org.example.member.controller;

import org.example.member.model.Member;
import org.example.member.dto.MemberRequest;
import org.example.member.dto.BulkMemberRequest;
import org.example.member.dto.MemberCreationResponse;
import org.example.member.service.MemberService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/members")
public class MemberController {

    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @GetMapping
    public Page<Member> getAllMembersPaged(@PageableDefault(size = 5) Pageable pageable) {
        return service.getAllMembersPaged(pageable);
    }

    @GetMapping("/{id}")
    public Optional<Member> getMemberById(@PathVariable Long id) {
        return service.getMemberById(id);
    }

    @PostMapping
    public Member createMember(@Valid @RequestBody MemberRequest req) {
        return service.createMember(req);
    }

    @PutMapping("/{id}")
    public Member updateMember(@PathVariable Long id, @Valid @RequestBody MemberRequest req) {
        return service.updateMember(id, req);
    }

    @DeleteMapping("/{id}")
    public void deleteMember(@PathVariable Long id) {
        service.deleteMember(id);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<MemberCreationResponse>> createMembersBulk(
            @Valid @RequestBody BulkMemberRequest bulkReq) {

        List<MemberCreationResponse> results = service.createMembersBulk(bulkReq);
        return ResponseEntity.ok(results);
    }
}