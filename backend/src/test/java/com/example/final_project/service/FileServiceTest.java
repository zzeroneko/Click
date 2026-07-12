package com.example.final_project.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.unit.DataSize;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileServiceTest {

  @TempDir
  private Path uploadDirectory;

  @Test
  void storesValidatedImageWithRandomizedFilename() throws Exception {
    FileService service = new FileService(uploadDirectory.toString(), DataSize.ofKilobytes(1));
    MockMultipartFile image = new MockMultipartFile(
        "file",
        "profile.png",
        "image/png",
        pngBytes()
    );

    String url = service.uploadFile(image);
    String filename = url.substring("/uploads/".length());

    assertThat(filename).endsWith(".png").doesNotContain("profile");
    assertThat(Files.readAllBytes(uploadDirectory.resolve(filename))).isEqualTo(pngBytes());
  }

  @Test
  void rejectsTraversalFilename() {
    FileService service = new FileService(uploadDirectory.toString(), DataSize.ofKilobytes(1));
    MockMultipartFile image = new MockMultipartFile(
        "file",
        "../profile.png",
        "image/png",
        pngBytes()
    );

    assertThatThrownBy(() -> service.uploadFile(image))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("파일 이름");
  }

  @Test
  void rejectsMismatchedMimeTypeAndSignature() {
    FileService service = new FileService(uploadDirectory.toString(), DataSize.ofKilobytes(1));
    MockMultipartFile wrongMime = new MockMultipartFile(
        "file",
        "profile.png",
        "image/jpeg",
        pngBytes()
    );
    MockMultipartFile wrongSignature = new MockMultipartFile(
        "file",
        "profile.png",
        "image/png",
        "not-an-image".getBytes()
    );

    assertThatThrownBy(() -> service.uploadFile(wrongMime))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("MIME");
    assertThatThrownBy(() -> service.uploadFile(wrongSignature))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("파일 내용");
  }

  @Test
  void rejectsOversizedImage() {
    FileService service = new FileService(uploadDirectory.toString(), DataSize.ofBytes(8));
    MockMultipartFile image = new MockMultipartFile(
        "file",
        "profile.png",
        "image/png",
        pngBytes()
    );

    assertThatThrownBy(() -> service.uploadFile(image))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("파일 크기");
  }

  private byte[] pngBytes() {
    return new byte[]{
        (byte) 0x89, 0x50, 0x4e, 0x47,
        0x0d, 0x0a, 0x1a, 0x0a,
        0x00, 0x00, 0x00, 0x00
    };
  }
}
