package com.example.final_project.service;

import com.example.final_project.DTO.SaleDTO;
import com.example.final_project.entity.Item;
import com.example.final_project.entity.Sale;
import com.example.final_project.repository.ItemRepository;
import com.example.final_project.repository.SaleRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class SaleService {

  private final SaleRepository saleRepository;
  private final ItemRepository itemRepository;

  @Transactional(readOnly = true)
  public List<SaleDTO> getAllSales() {
    return saleRepository.findAll().stream()
        .map(SaleDTO::from)
        .collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public List<SaleDTO> getActiveSales() {
    return saleRepository.findActiveSalesWithItems().stream()
        .map(SaleDTO::from)
        .collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public Optional<SaleDTO> getSaleByItemId(Long itemId) {
    return saleRepository.findByItemIdAndActiveTrue(itemId)
        .map(SaleDTO::from);
  }

  public SaleDTO createSale(Long itemId, Integer discountRate) {
    Item item = getItemOrThrow(itemId);

    // 기존 세일이 있으면 삭제 (동일 아이템에 중복 방지)
    saleRepository.findByItemId(itemId).ifPresent(saleRepository::delete);

    Sale sale = Sale.create(item, discountRate);
    return SaleDTO.from(saleRepository.save(sale));
  }

  public SaleDTO updateSale(Long itemId, Integer discountRate) {
    Item item = getItemOrThrow(itemId);

    return saleRepository.findByItemId(itemId)
        .map(sale -> {
          sale.updateDiscount(discountRate);
          return SaleDTO.from(sale);
        })
        .orElseGet(() -> createSale(itemId, discountRate));
  }

  public void deleteSale(Long itemId) {
    saleRepository.findByItemId(itemId)
        .ifPresent(saleRepository::delete);
  }

  public void toggleSaleActive(Long itemId, boolean active) {
    Sale sale = getSaleOrThrow(itemId);
    sale.changeActive(active);
  }

  // =================== 헬퍼 메서드 ===================

  private Item getItemOrThrow(Long itemId) {
    return itemRepository.findById(itemId)
        .orElseThrow(() -> new IllegalArgumentException("Item with id " + itemId + " not found"));
  }

  private Sale getSaleOrThrow(Long itemId) {
    return saleRepository.findByItemId(itemId)
        .orElseThrow(() -> new IllegalArgumentException("Sale for item id " + itemId + " not found"));
  }
}
