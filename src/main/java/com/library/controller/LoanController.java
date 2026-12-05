package com.library.controller;

import com.library.dto.LoanRequestDTO;
import com.library.dto.LoanResponseDTO;
import com.library.service.CirculationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final CirculationService service;
    public LoanController(CirculationService service) { this.service = service; }

    @GetMapping
    public Page<LoanResponseDTO> getLoans(@RequestParam(defaultValue = "false") boolean activeOnly,
            @PageableDefault(size = 10, sort = "issuedAt,desc") Pageable pageable) {
        return service.getLoans(activeOnly, pageable);
    }

    @PostMapping
    public LoanResponseDTO checkout(@Valid @RequestBody LoanRequestDTO request) { return service.checkout(request); }

    @PutMapping("/{id}/return")
    public LoanResponseDTO returnLoan(@PathVariable long id) { return service.returnLoan(id); }
}
