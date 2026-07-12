package com.example.final_project.admin;

import com.example.final_project.entity.Color;
import com.example.final_project.service.ColorService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/color")
public class ColorController {

  private static final Logger logger = LoggerFactory.getLogger(ColorController.class);

  private final ColorService colorService;

  @GetMapping
  public List<Color> getAllColors() {
    return colorService.getAllColors();
  }

  @PostMapping
  public ResponseEntity<?> createColor(@RequestBody Map<String, String> request) {
    try {
      logger.info("Received color creation request: {}", request);
      String colorName = request.get("colorName").trim();
      if (colorName.isEmpty()) {
        return ResponseEntity.badRequest().body("Color name is required");
      }

      Color color = new Color();
      color.setName(colorName);

      Color savedColor = colorService.createColor(color);
      logger.info("Color created successfully: {}", savedColor);
      return ResponseEntity.ok(savedColor);
    } catch (IllegalArgumentException e) {
      logger.error("Error creating color: {}", e.getMessage());
      return ResponseEntity.badRequest().body(e.getMessage());
    } catch (Exception e) {
      logger.error("Unexpected error creating color", e);
      return ResponseEntity.internalServerError().body("Error creating color: " + e.getMessage());
    }
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> deleteColor(@PathVariable Long id) {
    try {
      colorService.deleteColor(id);
      return ResponseEntity.ok().body("Color deleted successfully");
    } catch (Exception e) {
      logger.error("Error deleting color with id {}: {}", id, e.getMessage());
      return ResponseEntity.internalServerError().body("Error deleting color: " + e.getMessage());
    }
  }
}
