package com.example.final_project.controller;

import com.example.final_project.domain.Category;
import com.example.final_project.domain.Gender;
import com.example.final_project.entity.Image;
import com.example.final_project.entity.Item;
import com.example.final_project.repository.ImageRepository;
import com.example.final_project.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

/**
 * 사용자 프론트에서 로그인 없이 조회하는 상품 API
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ItemApiController {

  private final ItemService itemService;
  private final ImageRepository imageRepository;

  @GetMapping("/categories")
  public List<NamedResponse> getCategories() {
    return List.of(new NamedResponse(1L, "outers"),
        new NamedResponse(2L, "tops"),
        new NamedResponse(3L, "bottoms"));
  }

  @GetMapping("/genders")
  public List<NamedResponse> getGenders() {
    return List.of(new NamedResponse(1L, "women"),
        new NamedResponse(2L, "men"));
  }

  @GetMapping("/items")
  public List<ItemResponse> getItems(@RequestParam(required = false) String category,
                                     @RequestParam(required = false) String gender,
                                     @RequestParam(required = false) String search,
                                     @RequestParam(required = false, defaultValue = "latest") String sort,
                                     @RequestParam(required = false, defaultValue = "0") int page,
                                     @RequestParam(required = false, defaultValue = "12") int size) {
    Gender genderFilter = parseGender(gender);
    // 프론트에서 category 자리에 성별 값이 오는 경우도 있어 함께 처리
    if (genderFilter == null) {
      genderFilter = parseGender(category);
    }
    Category categoryFilter = parseCategory(category);

    List<Item> items = itemService.getAllItems();

    final Gender g = genderFilter;
    final Category c = categoryFilter;
    List<ItemResponse> result = items.stream()
        .filter(item -> g == null || item.getGender() == g)
        .filter(item -> c == null || item.getCategory() == c)
        .filter(item -> search == null || search.isBlank()
            || item.getName().toLowerCase().contains(search.toLowerCase()))
        .sorted(comparatorOf(sort))
        .map(this::toListResponse)
        .toList();

    int from = Math.min(page * size, result.size());
    int to = Math.min(from + size, result.size());
    return result.subList(from, to);
  }

  @GetMapping("/items/{id}")
  public ResponseEntity<ItemDetailResponse> getItem(@PathVariable Long id) {
    return itemService.getItemById(id)
        .map(this::toDetailResponse)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  private Gender parseGender(String value) {
    if (value == null) return null;
    return switch (value.toLowerCase()) {
      case "women", "female", "f" -> Gender.FEMALE;
      case "men", "male", "m" -> Gender.MALE;
      default -> null;
    };
  }

  private Category parseCategory(String value) {
    if (value == null) return null;
    return switch (value.toLowerCase()) {
      case "outers", "outer" -> Category.OUTERS;
      case "tops", "top" -> Category.TOPS;
      case "bottoms", "bottom" -> Category.BOTTOMS;
      default -> null;
    };
  }

  private Comparator<Item> comparatorOf(String sort) {
    return switch (sort == null ? "latest" : sort) {
      case "price" -> Comparator.comparingInt(Item::getPrice);
      case "view" -> Comparator.comparingInt(Item::getView).reversed();
      default -> Comparator.comparing(Item::getId).reversed(); // 최신순
    };
  }

  private ItemResponse toListResponse(Item item) {
    List<Image> images = imageRepository.findByItem_Id(item.getId());
    List<String> mainUrls = images.stream()
        .filter(Image::isMain)
        .map(Image::getUrl)
        .toList();
    return new ItemResponse(item.getId(), item.getName(), item.getPrice(),
        item.getView(), mainUrls);
  }

  private ItemDetailResponse toDetailResponse(Item item) {
    List<Image> images = imageRepository.findByItem_Id(item.getId());
    List<String> mainUrls = images.stream().filter(Image::isMain).map(Image::getUrl).toList();
    List<String> detailUrls = images.stream().filter(img -> !img.isMain()).map(Image::getUrl).toList();

    List<OptionResponse> options = item.getProductOptions().stream()
        .map(po -> new OptionResponse(
            po.getItem().getId() + "-" + po.getColor().getId() + "-" + po.getSize().getId(),
            po.getColor().getId(),
            po.getSize().getId(),
            po.getColor().getName(),
            po.getSize().getName(),
            po.getStock()))
        .toList();

    return new ItemDetailResponse(item.getId(), item.getName(), item.getPrice(),
        item.getView(), mainUrls, detailUrls, options);
  }

  public record ItemResponse(Long id, String name, int price, int view,
                             List<String> mainImageUrls) {
  }

  public record ItemDetailResponse(Long id, String name, int price, int view,
                                   List<String> mainImageUrls, List<String> detailImageUrls,
                                   List<OptionResponse> productOptions) {
  }

  public record OptionResponse(String d_no, Long colorId, Long sizeId,
                               String colorName, String sizeName, int stock) {
  }

  public record NamedResponse(Long id, String name) {
  }
}
