package com.poissonnerie.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class ProduitImageStorageService {

    @Value("${app.upload.produits:uploads/produits}")
    private String uploadProduitsDir;

    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        Path dir = Path.of(uploadProduitsDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);

        String original = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "image");
        String ext = StringUtils.getFilenameExtension(original);
        String name = UUID.randomUUID().toString() + (StringUtils.hasText(ext) ? "." + ext : "");

        Path target = dir.resolve(name);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/produits/" + name;
    }
}
