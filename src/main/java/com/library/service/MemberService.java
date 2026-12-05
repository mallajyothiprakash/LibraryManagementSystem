package com.library.service;

import com.library.dto.MemberRequestDTO;
import com.library.dto.MemberResponseDTO;
import com.library.entity.Member;
import com.library.exception.MemberNotFoundException;
import com.library.exception.BookConflictException;
import com.library.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class MemberService {
    private final MemberRepository repository;

    public MemberService(MemberRepository repository) { this.repository = repository; }

    public Page<MemberResponseDTO> getMembers(String search, Pageable pageable) {
        Page<Member> members = search == null || search.isBlank()
                ? repository.findAll(pageable)
                : repository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        search.trim(), search.trim(), pageable);
        return members.map(this::toResponse);
    }

    public MemberResponseDTO create(MemberRequestDTO request) {
        String email = blankToNull(request.getEmail());
        if (email != null && repository.existsByEmailIgnoreCase(email)) {
            throw new BookConflictException("A member with this email address already exists.");
        }
        Member member = new Member(request.getFullName().trim(), email, blankToNull(request.getPhone()));
        return toResponse(repository.save(member));
    }

    public MemberResponseDTO get(long id) {
        return repository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new MemberNotFoundException("Member with ID " + id + " not found"));
    }

    private MemberResponseDTO toResponse(Member member) {
        return new MemberResponseDTO(member.getId(), member.getFullName(), member.getEmail(),
                member.getPhone(), member.isActive(), member.getCreatedAt());
    }

    private String blankToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
