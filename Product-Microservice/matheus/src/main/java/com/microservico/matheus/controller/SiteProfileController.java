package com.microservico.matheus.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.microservico.matheus.dto.SiteProfileResponse;
import com.microservico.matheus.service.SiteProfileService;

@RestController
@RequestMapping("/api/site-profile")
@Profile({"admin", "storefront", "internal"})
public class SiteProfileController {
    private final SiteProfileService siteProfileService;

    public SiteProfileController(SiteProfileService siteProfileService) {
        this.siteProfileService = siteProfileService;
    }

    @GetMapping
    public SiteProfileResponse obter() {
        return siteProfileService.obter();
    }
}
