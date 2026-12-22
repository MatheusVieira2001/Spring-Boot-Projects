package com.microservico.matheus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import com.microservico.matheus.dto.SiteProfileRequest;
import com.microservico.matheus.model.SiteProfile;
import com.microservico.matheus.repositories.SiteProfileRepository;
import com.microservico.matheus.service.ImagemStorageService;
import com.microservico.matheus.service.SiteProfileService;

class SiteProfileServiceTest {
    private SiteProfileRepository repository;
    private ImagemStorageService imageStorage;
    private SiteProfileService service;

    @BeforeEach
    void setUp() {
        repository = mock(SiteProfileRepository.class);
        imageStorage = mock(ImagemStorageService.class);
        service = new SiteProfileService(repository, imageStorage);
    }

    @Test
    void returnsVieiraFoodDefaultsUntilProfileIsSaved() {
        when(repository.findById(SiteProfile.DEFAULT_ID)).thenReturn(Optional.empty());

        var profile = service.obter();

        assertThat(profile.nomeProduto()).isEqualTo("VieiraFood");
        assertThat(profile.logoUrl()).isNull();
    }

    @Test
    void savesEditedBrandingAndUploadedLogo() {
        when(repository.findById(SiteProfile.DEFAULT_ID)).thenReturn(Optional.empty());
        when(imageStorage.guardar(any())).thenReturn("/media/logo.png");
        when(repository.save(any(SiteProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = new SiteProfileRequest("Casa da Massa", "FEITO NA HORA", "Seu jantar favorito",
                "Escolha no cardápio.", "Nossa cozinha", "Feita com ingredientes frescos.");
        var logo = new MockMultipartFile("logo", "logo.png", "image/png", new byte[] { 1, 2, 3 });

        var updated = service.atualizar(request, logo, false);

        assertThat(updated.nomeProduto()).isEqualTo("Casa da Massa");
        assertThat(updated.logoUrl()).isEqualTo("/media/logo.png");
        verify(repository).save(any(SiteProfile.class));
        verify(imageStorage).guardar(logo);
    }
}
