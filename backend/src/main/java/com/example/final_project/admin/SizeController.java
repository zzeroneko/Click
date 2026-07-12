package com.example.final_project.admin;

import com.example.final_project.entity.Size;
import com.example.final_project.service.SizeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/size")
public class SizeController {

  private final SizeService sizeService;

  @GetMapping
  public List<Size> getAllSizes() {
    return sizeService.getAllSizes();
  }

  @PostMapping
  public ResponseEntity<?> createSize(@RequestBody Map<String, String> body) {
    try {
      String sizeName = body.get("name");
      if (sizeName == null || sizeName.trim().isEmpty()) {
        return ResponseEntity.badRequest().body("Size name is required");
      }

      String trimmedName = sizeName.trim();
      if (sizeService.existsByName(trimmedName)) {
        return ResponseEntity.badRequest().body("Size already exists");
      }

      Size size = new Size(sizeName);
      Size saved = sizeService.createSize(size);
      return ResponseEntity.ok(saved);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    } catch (Exception e) {
      return ResponseEntity.internalServerError().body("Error creating size: " + e.getMessage());
    }
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> deleteSize(@PathVariable Long id) {
    try {
      sizeService.deleteSize(id);
      return ResponseEntity.ok().body("Size deleted successfully");
    } catch (Exception e) {
      return ResponseEntity.internalServerError().body("Error deleting size: " + e.getMessage());
    }
  }
}
