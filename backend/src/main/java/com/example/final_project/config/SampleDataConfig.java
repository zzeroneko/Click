package com.example.final_project.config;

import com.example.final_project.domain.Category;
import com.example.final_project.domain.Gender;
import com.example.final_project.entity.Color;
import com.example.final_project.entity.Image;
import com.example.final_project.entity.Item;
import com.example.final_project.entity.ProductOption;
import com.example.final_project.entity.Size;
import com.example.final_project.repository.ColorRepository;
import com.example.final_project.repository.ImageRepository;
import com.example.final_project.repository.ItemRepository;
import com.example.final_project.repository.ProductOptionRepository;
import com.example.final_project.repository.SizeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * DB가 비어있을 때만 샘플 상품을 넣어주는 초기 데이터 설정.
 * 처음 실행해도 상품 목록이 비어있지 않도록 하기 위한 용도.
 */
@Configuration
@RequiredArgsConstructor
public class SampleDataConfig {

  private final ItemRepository itemRepository;
  private final ImageRepository imageRepository;
  private final ProductOptionRepository productOptionRepository;
  private final ColorRepository colorRepository;
  private final SizeRepository sizeRepository;

  private static final String MAIN_IMAGE = "/item-image/women-outer.png";
  private static final String DETAIL_IMAGE = "/item-image/women-outer-details/001.png";

  @Bean
  CommandLineRunner initSampleItems() {
    return args -> seed();
  }

  @Transactional
  public void seed() {
    if (itemRepository.count() > 0) {
      return;
    }

    Color black = saveColor("블랙");
    Color ivory = saveColor("아이보리");
    Size s = saveSize("S");
    Size m = saveSize("M");
    Size l = saveSize("L");

    List<Color> colors = List.of(black, ivory);
    List<Size> sizes = List.of(s, m, l);

    createItem("데일리 후드 집업", 49000, Category.OUTERS, Gender.FEMALE, colors, sizes);
    createItem("오버핏 코튼 자켓", 79000, Category.OUTERS, Gender.MALE, colors, sizes);
    createItem("베이직 라운드 티셔츠", 19000, Category.TOPS, Gender.FEMALE, colors, sizes);
    createItem("스트라이프 니트", 45000, Category.TOPS, Gender.MALE, colors, sizes);
    createItem("와이드 데님 팬츠", 55000, Category.BOTTOMS, Gender.FEMALE, colors, sizes);
    createItem("테이퍼드 슬랙스", 47000, Category.BOTTOMS, Gender.MALE, colors, sizes);
  }

  private void createItem(String name, int price, Category category, Gender gender,
                          List<Color> colors, List<Size> sizes) {
    Item item = itemRepository.save(Item.builder()
        .name(name)
        .price(price)
        .category(category)
        .gender(gender)
        .view(0)
        .build());

    // images 테이블은 (item_id, main) 유니크 제약이 있어 상품당 메인/상세 각 1장만 저장 가능
    imageRepository.save(new Image(item, 0, MAIN_IMAGE, true));
    imageRepository.save(new Image(item, 1, DETAIL_IMAGE, false));

    for (Color color : colors) {
      for (Size size : sizes) {
        productOptionRepository.save(new ProductOption(item, color, size, 50));
      }
    }
  }

  private Color saveColor(String name) {
    Color color = new Color();
    color.setName(name);
    return colorRepository.save(color);
  }

  private Size saveSize(String name) {
    return sizeRepository.findByName(name)
        .orElseGet(() -> sizeRepository.save(new Size(name)));
  }
}
