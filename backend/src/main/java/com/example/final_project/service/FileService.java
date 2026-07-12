package com.example.final_project.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class FileService {

  private static final Map<String, String> ALLOWED_IMAGE_TYPES = Map.of(
      ".jpg", "image/jpeg",
      ".jpeg", "image/jpeg",
      ".png", "image/png",
      ".gif", "image/gif",
      ".webp", "image/webp"
  );

  private final Path uploadPath;
  private final long maxFileSize;

  public FileService(
      @Value("${file.upload-dir}") String uploadDir,
      @Value("${file.upload.max-size:5MB}") DataSize maxFileSize
  ) {
    this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
    this.maxFileSize = maxFileSize.toBytes();
    if (this.maxFileSize < 1) {
      throw new IllegalArgumentException("Upload max size must be positive");
    }
  }

  public String uploadFile(MultipartFile file) throws IOException {
    if (file == null || file.isEmpty()) {
      return null;
    }

    String extension = validateMetadata(file);
    byte[] content = file.getBytes();
    if (content.length == 0 || content.length > maxFileSize) {
      throw new IllegalArgumentException("파일 크기가 허용 범위를 벗어났습니다.");
    }
    if (!hasExpectedSignature(content, extension)) {
      throw new IllegalArgumentException("파일 내용이 이미지 형식과 일치하지 않습니다.");
    }

    Files.createDirectories(uploadPath);
    String storedFilename = UUID.randomUUID() + extension;
    Path target = uploadPath.resolve(storedFilename).normalize();
    if (!target.startsWith(uploadPath)) {
      throw new SecurityException("허용되지 않은 저장 경로입니다.");
    }

    try {
      Files.write(target, content, StandardOpenOption.CREATE_NEW);
    } catch (IOException exception) {
      Files.deleteIfExists(target);
      throw exception;
    }

    return "/uploads/" + storedFilename;
  }

  public List<String> uploadFiles(List<MultipartFile> files) throws IOException {
    List<String> fileUrls = new ArrayList<>();
    if (files == null || files.isEmpty()) {
      return fileUrls;
    }

    for (MultipartFile file : files) {
      String fileUrl = uploadFile(file);
      if (fileUrl != null) {
        fileUrls.add(fileUrl);
      }
    }
    return fileUrls;
  }

  private String validateMetadata(MultipartFile file) {
    if (file.getSize() > maxFileSize) {
      throw new IllegalArgumentException("파일 크기가 허용 범위를 벗어났습니다.");
    }

    String originalFilename = file.getOriginalFilename();
    if (originalFilename == null || originalFilename.isBlank()) {
      throw new IllegalArgumentException("파일 이름이 존재하지 않습니다.");
    }
    if (originalFilename.length() > 255
        || originalFilename.contains("/")
        || originalFilename.contains("\\")
        || originalFilename.chars().anyMatch(Character::isISOControl)) {
      throw new IllegalArgumentException("허용되지 않은 파일 이름입니다.");
    }

    int dotIndex = originalFilename.lastIndexOf('.');
    if (dotIndex < 1 || dotIndex == originalFilename.length() - 1) {
      throw new IllegalArgumentException("이미지 파일 확장자가 필요합니다.");
    }

    String extension = originalFilename.substring(dotIndex).toLowerCase(Locale.ROOT);
    String expectedContentType = ALLOWED_IMAGE_TYPES.get(extension);
    if (expectedContentType == null) {
      throw new IllegalArgumentException("지원하지 않는 이미지 확장자입니다.");
    }

    String contentType = file.getContentType();
    if (contentType == null
        || !expectedContentType.equals(contentType.toLowerCase(Locale.ROOT))) {
      throw new IllegalArgumentException("이미지 MIME 형식과 확장자가 일치하지 않습니다.");
    }

    return extension;
  }

  private boolean hasExpectedSignature(byte[] content, String extension) {
    return switch (extension) {
      case ".jpg", ".jpeg" -> startsWith(content, 0xff, 0xd8, 0xff);
      case ".png" -> startsWith(content, 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a);
      case ".gif" -> startsWithAscii(content, "GIF87a") || startsWithAscii(content, "GIF89a");
      case ".webp" -> startsWithAscii(content, "RIFF")
          && content.length >= 12
          && asciiAt(content, 8, "WEBP");
      default -> false;
    };
  }

  private boolean startsWith(byte[] content, int... expected) {
    if (content.length < expected.length) {
      return false;
    }
    for (int index = 0; index < expected.length; index++) {
      if ((content[index] & 0xff) != expected[index]) {
        return false;
      }
    }
    return true;
  }

  private boolean startsWithAscii(byte[] content, String expected) {
    return asciiAt(content, 0, expected);
  }

  private boolean asciiAt(byte[] content, int offset, String expected) {
    if (content.length < offset + expected.length()) {
      return false;
    }
    for (int index = 0; index < expected.length(); index++) {
      if (content[offset + index] != (byte) expected.charAt(index)) {
        return false;
      }
    }
    return true;
  }
}
