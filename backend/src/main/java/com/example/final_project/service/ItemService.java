package com.example.final_project.service;

import com.example.final_project.DTO.ItemDTO;
import com.example.final_project.entity.Color;
import com.example.final_project.entity.Item;
import com.example.final_project.entity.ProductOption;
import com.example.final_project.entity.Size;
import com.example.final_project.repository.ItemRepository;
import com.example.final_project.repository.ProductOptionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ItemService {

  private final ItemRepository itemRepository;
  private final ProductOptionRepository productOptionRepository;
  private final ColorService colorService;
  private final SizeService sizeService;
  private final FileService fileService;

  public List<Item> getAllItems() {
    return itemRepository.findAll();
  }

  public Optional<Item> getItemById(Long id) {
    return itemRepository.findByIdWithDetails(id);
  }

  @Transactional
  public Item createItem(Item item, List<ItemDTO.ProductOptionDTO> productOptions) throws IOException {
    Item saved = itemRepository.save(item);
    saveProductOptions(saved, productOptions);
    return saved;
  }

  @Transactional
  public Item updateItem(Item item, List<ItemDTO.ProductOptionDTO> productOptions) throws IOException {

    productOptionRepository.deleteByItemId(item.getId());

    Item updated = itemRepository.save(item);
    saveProductOptions(updated, productOptions);
    return updated;
  }

  private void saveProductOptions(Item item, List<ItemDTO.ProductOptionDTO> productOptions) {
    if (productOptions == null || productOptions.isEmpty()) return;

    for (ItemDTO.ProductOptionDTO dto : productOptions) {
      Color color = colorService.getColorById((dto.getColor().getId()))
          .orElseThrow(() -> new RuntimeException("해당 ID의 색상 없음: " + dto.getColor().getId()));
      Size size = sizeService.getSizeById(dto.getSizeId())
          .orElseThrow(() -> new RuntimeException("해당 ID의 사이즈 없음: " + dto.getSizeId()));

      ProductOption option = new ProductOption(item, color, size, dto.getStock());
      productOptionRepository.save(option);
    }
  }


  private List<String> uploadIfNotEmpty(List<MultipartFile> files) throws IOException {
    return isNotEmpty(files) ? fileService.uploadFiles(files) : new ArrayList<>();
  }

  private boolean isNotEmpty(List<?> list) {
    return list != null && !list.isEmpty();
  }

  @Transactional
  public void deleteItem(Long id) {
    itemRepository.deleteById(id);
  }
}
