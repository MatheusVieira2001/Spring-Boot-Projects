package com.microservico.matheus.service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ImagemStorageService {
    private static final long MAX_IMAGE_PIXELS = 20_000_000L;
    private final Path directory;

    public ImagemStorageService(@Value("${delivery.media-directory:/app/media}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public String guardar(MultipartFile imagem) {
        if (imagem == null || imagem.isEmpty()) {
            return null;
        }
        if (imagem.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "A imagem deve ter no máximo 5 MB.");
        }
        String contentType = imagem.getContentType();
        if (!"image/jpeg".equalsIgnoreCase(contentType) && !"image/png".equalsIgnoreCase(contentType)) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Envie uma imagem JPEG ou PNG.");
        }

        try (InputStream input = imagem.getInputStream();
             ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) {
                throw invalidImage();
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw invalidImage();
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || (long) width * height > MAX_IMAGE_PIXELS) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A imagem tem dimensões inválidas ou muito grandes.");
                }
                String detectedFormat = reader.getFormatName().toLowerCase(Locale.ROOT);
                String extension = switch (detectedFormat) {
                    case "jpeg", "jpg" -> "jpg";
                    case "png" -> "png";
                    default -> throw invalidImage();
                };
                reader.read(0);
                String filename = UUID.randomUUID() + "." + extension;
                Files.createDirectories(directory);
                Path target = resolve(filename);
                imagem.transferTo(target);
                return "/media/" + filename;
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não foi possível ler a imagem enviada.", exception);
        }
    }

    public Path caminho(String filename) {
        if (!StringUtils.hasText(filename) || !filename.matches("[0-9a-fA-F-]{36}\\.(jpg|png)")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return resolve(filename);
    }

    public void removerUrl(String imageUrl) {
        if (!StringUtils.hasText(imageUrl) || !imageUrl.startsWith("/media/")) {
            return;
        }
        try {
            Files.deleteIfExists(caminho(imageUrl.substring("/media/".length())));
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível remover a imagem substituída.", exception);
        }
    }

    private Path resolve(String filename) {
        Path target = directory.resolve(filename).normalize();
        if (!target.startsWith(directory)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome de arquivo inválido.");
        }
        return target;
    }

    private ResponseStatusException invalidImage() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "O arquivo enviado não é uma imagem JPEG ou PNG válida.");
    }
}
