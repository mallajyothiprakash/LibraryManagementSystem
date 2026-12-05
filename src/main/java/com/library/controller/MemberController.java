package com.library.controller;

import com.library.dto.MemberRequestDTO;
import com.library.dto.MemberResponseDTO;
import com.library.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService service;
    public MemberController(MemberService service) { this.service = service; }

    @GetMapping
    public Page<MemberResponseDTO> getMembers(@RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "fullName") Pageable pageable) {
        return service.getMembers(search, pageable);
    }

    @GetMapping("/{id}")
    public MemberResponseDTO getMember(@PathVariable long id) { return service.get(id); }

    @PostMapping
    public MemberResponseDTO create(@Valid @RequestBody MemberRequestDTO request) { return service.create(request); }
}
