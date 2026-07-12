package com.example.final_project.admin;

import com.example.final_project.DTO.ItemDTO;
import com.example.final_project.entity.Item;
import com.example.final_project.service.ItemService;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/item")
public class ItemController {

  private static final Logger logger = LoggerFactory.getLogger(ItemController.class);
  private final ItemService itemService;
  private final Gson gson = new Gson();

  // 🟢 ITEM API

  @GetMapping
  public List<ItemDTO> getAllItems() {
    return itemService.getAllItems().stream()
        .map(ItemDTO::toDTO)
        .collect(Collectors.toList());
  }

  @GetMapping("/{id}")
  public ResponseEntity<ItemDTO> getItemById(@PathVariable Long id) {
    return itemService.getItemById(id)
        .map(ItemDTO::toDTO)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<?> createItem(@RequestPart("item") String itemJson,
                                      @RequestPart(value = "mainImages", required = false) List<MultipartFile> mainImages,
                                      @RequestPart(value = "detailImages", required = false) List<MultipartFile> detailImages) {
    try {
      ItemDTO itemDTO = parseItemDTO(itemJson);
      Item item = toEntity(itemDTO);
      Item created = itemService.createItem(item, itemDTO.getProductOptions());
      return ResponseEntity.status(HttpStatus.CREATED).body(ItemDTO.toDTO(created));
    } catch (Exception e) {
      logger.error("Error creating item", e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
    }
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> updateItem(@PathVariable Long id,
                                      @RequestPart("item") String itemJson,
                                      @RequestPart(value = "mainImages", required = false) List<MultipartFile> mainImages,
                                      @RequestPart(value = "detailImages", required = false) List<MultipartFile> detailImages) {
    try {
      ItemDTO dto = parseItemDTO(itemJson);
      Item item = itemService.getItemById(id).orElseThrow(() -> new RuntimeException("Item not found"));
      applyDTOToItem(item, dto);

      Item updated = itemService.updateItem(item, dto.getProductOptions());
      return ResponseEntity.ok(ItemDTO.toDTO(updated));
    } catch (Exception e) {
      logger.error("Error updating item", e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
    }
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> deleteItem(@PathVariable Long id) {
    try {
      itemService.deleteItem(id);
      return ResponseEntity.ok("Item deleted successfully");
    } catch (Exception e) {
      logger.error("Error deleting item", e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
    }
  }

  // 🔧 내부 헬퍼 메서드 및 DTO

  private ItemDTO parseItemDTO(String json) {
    try {
      return gson.fromJson(json, ItemDTO.class);
    } catch (Exception e) {
      throw new IllegalArgumentException("Failed to parse ItemDTO from JSON: " + e.getMessage(), e);
    }
  }

  private Item toEntity(ItemDTO dto) {
    if (dto.getCategory() == null) {
      throw new IllegalArgumentException("Category is missing");
    }
    if (dto.getGender() == null) {
      throw new IllegalArgumentException("Gender is missing");
    }

    return dto.toEntity(dto.getCategory(), dto.getGender(), new ArrayList<>());
  }

  private void applyDTOToItem(Item item, ItemDTO dto) {
    item.update(dto);
    item.updateCategoryAndGender(dto.getCategory(), dto.getGender());
  }
}