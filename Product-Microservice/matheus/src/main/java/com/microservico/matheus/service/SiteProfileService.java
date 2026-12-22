package com.microservico.matheus.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.microservico.matheus.dto.SiteProfileRequest;
import com.microservico.matheus.dto.SiteProfileResponse;
import com.microservico.matheus.model.SiteProfile;
import com.microservico.matheus.repositories.SiteProfileRepository;

@Service
public class SiteProfileService {
    private final SiteProfileRepository repository;
    private final ImagemStorageService imagemStorageService;

    public SiteProfileService(SiteProfileRepository repository, ImagemStorageService imagemStorageService) {
        this.repository = repository;
        this.imagemStorageService = imagemStorageService;
    }

    @Transactional(readOnly = true)
    public SiteProfileResponse obter() {
        return repository.findById(SiteProfile.DEFAULT_ID)
                .map(this::response)
                .orElseGet(() -> response(SiteProfile.defaults()));
    }

    @Transactional
    public SiteProfileResponse atualizar(SiteProfileRequest request, MultipartFile logo, boolean removerLogo) {
        SiteProfile profile = repository.findById(SiteProfile.DEFAULT_ID).orElseGet(SiteProfile::defaults);
        String logoAnterior = profile.getLogoUrl();
        profile.setNomeProduto(request.nomeProduto().trim());
        profile.setSlogan(request.slogan().trim());
        profile.setTituloDestaque(request.tituloDestaque().trim());
        profile.setTextoDestaque(request.textoDestaque().trim());
        profile.setTituloSobre(request.tituloSobre().trim());
        profile.setTextoSobre(request.textoSobre().trim());

        if (logo != null && !logo.isEmpty()) {
            profile.setLogoUrl(imagemStorageService.guardar(logo));
        } else if (removerLogo) {
            profile.setLogoUrl(null);
        }

        SiteProfileResponse saved = response(repository.save(profile));
        if (logoAnterior != null && !logoAnterior.equals(saved.logoUrl())) {
            imagemStorageService.removerUrl(logoAnterior);
        }
        return saved;
    }

    private SiteProfileResponse response(SiteProfile profile) {
        return new SiteProfileResponse(
                profile.getNomeProduto(),
                profile.getSlogan(),
                profile.getTituloDestaque(),
                profile.getTextoDestaque(),
                profile.getTituloSobre(),
                profile.getTextoSobre(),
                profile.getLogoUrl());
    }
}
