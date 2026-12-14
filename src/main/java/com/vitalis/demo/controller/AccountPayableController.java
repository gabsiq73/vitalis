package com.vitalis.demo.controller;

import com.vitalis.demo.dto.request.AccountPayablePaymentRequestDTO;
import com.vitalis.demo.dto.request.AccountPayableRequestDTO;
import com.vitalis.demo.dto.response.AccountPayableResponseDTO;
import com.vitalis.demo.mapper.AccountPayableMapper;
import com.vitalis.demo.model.enums.AccountPayableCategory;
import com.vitalis.demo.service.AccountPayableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/accounts-payable")
@RequiredArgsConstructor
public class AccountPayableController {
    private final AccountPayableService service;
    private final AccountPayableMapper mapper;

    @GetMapping
    public Page<AccountPayableResponseDTO> list(
            @RequestParam(required = false) AccountPayableCategory category,
            @PageableDefault(sort = {"dueDate", "id"}) Pageable pageable) {
        return service.list(category, pageable).map(mapper::toResponseDTO);
    }

    @GetMapping("/open-total")
    public BigDecimal openTotal(@RequestParam AccountPayableCategory category) {
        return service.openTotal(category);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountPayableResponseDTO register(@Valid @RequestBody AccountPayableRequestDTO request) {
        return mapper.toResponseDTO(service.register(request));
    }

    @PutMapping("/{id}/payment")
    public AccountPayableResponseDTO pay(@PathVariable UUID id,
                                         @Valid @RequestBody AccountPayablePaymentRequestDTO request) {
        return mapper.toResponseDTO(service.pay(id, request));
    }
}
