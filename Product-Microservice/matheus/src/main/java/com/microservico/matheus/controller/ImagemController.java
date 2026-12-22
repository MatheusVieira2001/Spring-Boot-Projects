package com.microservico.matheus.controller;

import java.nio.file.Files;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.microservico.matheus.service.ImagemStorageService;

@RestController
public class ImagemController {
    private final ImagemStorageService imagemStorageService;

    public ImagemController(ImagemStorageService imagemStorageService) {
        this.imagemStorageService = imagemStorageService;
    }

    @GetMapping("/media/{filename}")
    public ResponseEntity<Resource> servirImagem(@PathVariable String filename) {
        var path = imagemStorageService.caminho(filename);
        if (!Files.isRegularFile(path)) {
            return ResponseEntity.notFound().build();
        }
        MediaType type = filename.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(type)
                .cacheControl(CacheControl.maxAge(java.time.Duration.ofDays(30)).cachePublic().immutable())
                .header("X-Content-Type-Options", "nosniff")
                .body(new FileSystemResource(path));
    }
}
