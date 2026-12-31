package com.uniserve.maintenance;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.UUID;

/** Image upload handler: JPG/PNG witharai, 5MB wenakan. */
@Service
public class ImageStorageService {
    private static final int MAX_BYTES = 5 * 1024 * 1024;
    private final Path folder;

    public ImageStorageService(@Value("${uniserve.upload-dir:uploads}") String uploadDir) {
        this.folder = Path.of(uploadDir, "maintenance");
    }

    /** multipart/form-data walin ena file eka. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        try {
            return write(file.getBytes());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Frontend eken ena "data:image/...;base64,...." string eka. */
    public String storeDataUrl(String dataUrl) {
        if (dataUrl == null || dataUrl.isBlank()) return null;
        int comma = dataUrl.indexOf(',');
        if (!dataUrl.startsWith("data:image/") || comma < 0) throw badImage();
        try {
            return write(Base64.getDecoder().decode(dataUrl.substring(comma + 1)));
        } catch (IllegalArgumentException e) {
            throw badImage();
        }
    }

    private String write(byte[] bytes) {
        if (bytes.length > MAX_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Image must be 5MB or smaller.");
        }
        // File name eka wishwasa karanne na: athule bytes walin type eka balanawa
        String extension;
        if (startsWith(bytes, 0xFF, 0xD8, 0xFF)) extension = ".jpg";
        else if (startsWith(bytes, 0x89, 0x50, 0x4E, 0x47)) extension = ".png";
        else throw badImage();

        String name = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(folder);
            Files.write(folder.resolve(name), bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return "/uploads/maintenance/" + name;
    }

    private static boolean startsWith(byte[] data, int... signature) {
        if (data.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++) {
            if ((data[i] & 0xFF) != signature[i]) return false;
        }
        return true;
    }

    private static ApiException badImage() {
        return new ApiException(HttpStatus.BAD_REQUEST, "Only JPG or PNG images are allowed.");
    }
}
