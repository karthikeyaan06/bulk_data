package org.example.member.service;

import org.example.member.model.Member;
import org.example.member.repository.MemberRepository;
import org.example.member.dto.MemberRequest;
import org.example.member.dto.BulkMemberRequest;
import org.example.member.dto.MemberCreationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class MemberService {

    private final MemberRepository repo;

    public MemberService(MemberRepository repo) {
        this.repo = repo;
    }

    public Page<Member> getAllMembersPaged(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public List<Member> getAllMembers() {
        return repo.findAll();
    }


    public Optional<Member> getMemberById(Long id) {
        return repo.findById(id);
    }

    public Member createMember(MemberRequest req) {
        if (repo.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists: " + req.getEmail());
        }
        if (repo.existsByPhone(req.getPhone())) {
            throw new RuntimeException("Phone number already exists: " + req.getPhone());
        }

        Member m = new Member();
        m.setName(req.getName());
        m.setEmail(req.getEmail());
        m.setPhone(req.getPhone());
        m.setJoinDate(LocalDateTime.now());
        m.setStatus("ACTIVE");
        return repo.save(m);
    }

    public Member updateMember(Long id, MemberRequest req) {
        Member m = repo.findById(id).orElseThrow(() -> new RuntimeException("Member not found"));

        if (!m.getEmail().equals(req.getEmail()) && repo.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists for another member: " + req.getEmail());
        }
        if (!m.getPhone().equals(req.getPhone()) && repo.existsByPhone(req.getPhone())) {
            throw new RuntimeException("Phone number already exists for another member: " + req.getPhone());
        }

        m.setName(req.getName());
        m.setEmail(req.getEmail());
        m.setPhone(req.getPhone());
        return repo.save(m);
    }

    public void deleteMember(Long id) {
        repo.deleteById(id);
    }

    public List<MemberCreationResponse> createMembersBulk(BulkMemberRequest bulkRequest) {
        List<MemberCreationResponse> responses = new ArrayList<>();
        Set<String> emailsInBatch = new HashSet<>();
        Set<String> phonesInBatch = new HashSet<>();

        for (MemberRequest req : bulkRequest.getMembers()) {
            String email = req.getEmail();
            String phone = req.getPhone();

            // 1. Check for Duplicate email within the current request batch
            if (emailsInBatch.contains(email)) {
                responses.add(MemberCreationResponse.builder()
                        .name(req.getName())
                        .email(email)
                        .success(false)
                        .message("Validation Error: Duplicate email found within the same bulk request.")
                        .build());
                continue;
            }
            emailsInBatch.add(email);

            // 2. Check for Duplicate phone number within the current request batch
            if (phonesInBatch.contains(phone)) {
                responses.add(MemberCreationResponse.builder()
                        .name(req.getName())
                        .email(email)
                        .success(false)
                        .message("Validation Error: Duplicate phone number found within the same bulk request.")
                        .build());
                continue;
            }
            phonesInBatch.add(phone);

            // 3. Check Email existence in the database
            if (repo.existsByEmail(email)) {
                responses.add(MemberCreationResponse.builder()
                        .name(req.getName())
                        .email(email)
                        .success(false)
                        .message("Uniqueness Error: Email already exists in the system.")
                        .build());
                continue;
            }

            // 4. Check Phone existence in the database
            if (repo.existsByPhone(phone)) {
                responses.add(MemberCreationResponse.builder()
                        .name(req.getName())
                        .email(email)
                        .success(false)
                        .message("Uniqueness Error: Phone number already exists in the system.")
                        .build());
                continue;
            }

            // 5. Success: Create the member
            try {
                Member member = new Member();
                member.setName(req.getName());
                member.setEmail(req.getEmail());
                member.setPhone(req.getPhone());
                member.setJoinDate(LocalDateTime.now());
                member.setStatus("ACTIVE");

                Member savedMember = repo.save(member);

                responses.add(MemberCreationResponse.builder()
                        .name(savedMember.getName())
                        .email(savedMember.getEmail())
                        .success(true)
                        .message("Member created successfully.")
                        .id(savedMember.getId())
                        .build());

            } catch (Exception e) {
                responses.add(MemberCreationResponse.builder()
                        .name(req.getName())
                        .email(email)
                        .success(false)
                        .message("Internal Server Error: Could not save member. Details: " + e.getMessage())
                        .build());
            }
        }

        return responses;
    }
}