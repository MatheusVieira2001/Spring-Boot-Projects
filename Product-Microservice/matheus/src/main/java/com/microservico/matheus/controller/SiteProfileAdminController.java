package com.microservico.matheus.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.microservico.matheus.dto.SiteProfileRequest;
import com.microservico.matheus.dto.SiteProfileResponse;
import com.microservico.matheus.service.SiteProfileService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/site-profile")
@Profile("admin")
@Validated
public class SiteProfileAdminController {
    private final SiteProfileService siteProfileService;

    public SiteProfileAdminController(SiteProfileService siteProfileService) {
        this.siteProfileService = siteProfileService;
    }

    @GetMapping
    public SiteProfileResponse obter() {
        return siteProfileService.obter();
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SiteProfileResponse atualizar(
            @RequestPart("perfil") @Valid SiteProfileRequest request,
            @RequestPart(value = "logo", required = false) MultipartFile logo,
            @RequestParam(defaultValue = "false") boolean removerLogo) {
        return siteProfileService.atualizar(request, logo, removerLogo);
    }
}
