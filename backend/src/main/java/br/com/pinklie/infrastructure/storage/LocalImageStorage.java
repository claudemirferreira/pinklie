package br.com.pinklie.infrastructure.storage;

import br.com.pinklie.application.exception.InvalidImageException;
import br.com.pinklie.domain.storage.ImageStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Component
public class LocalImageStorage implements ImageStorage {

    private static final Set<String> TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/svg+xml");

    private final Path directory;

    public LocalImageStorage(@Value("${pinklie.uploads.dir:uploads}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath();
    }

    @Override
    public String store(String originalFilename, String contentType, byte[] content) {
        if (content == null || content.length == 0) {
            throw new InvalidImageException("Envie um arquivo de imagem");
        }
        String type = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        if (!TYPES.contains(type)) {
            throw new InvalidImageException("Formato de imagem inválido");
        }
        String extension = extension(originalFilename, type);
        String filename = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(directory);
            Files.write(directory.resolve(filename), content);
        } catch (IOException exception) {
            throw new InvalidImageException("Não foi possível gravar a imagem");
        }
        return "/uploads/" + filename;
    }

    private String extension(String originalFilename, String contentType) {
        if (originalFilename != null && originalFilename.contains(".")) {
            String ext = originalFilename.substring(originalFilename.lastIndexOf('.')).toLowerCase(Locale.ROOT);
            if (ext.matches("\\.(jpg|jpeg|png|webp|svg)")) {
                return ext;
            }
        }
        return switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/svg+xml" -> ".svg";
            default -> ".jpg";
        };
    }
}
