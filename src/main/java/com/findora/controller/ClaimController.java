package com.findora.controller;

import com.findora.dto.ClaimRequest;
import com.findora.dto.ClaimResponse;
import com.findora.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submit(@Valid @RequestBody ClaimRequest request, Authentication authentication) {
        return claimService.submit(authentication.getName(), request);
    }

    @GetMapping("/mine")
    public List<ClaimResponse> mine(Authentication authentication) {
        return claimService.myClaims(authentication.getName());
    }
}
