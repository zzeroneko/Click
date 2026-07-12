package com.example.final_project.controller;

import com.example.final_project.DTO.SaleDTO;
import com.example.final_project.service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sale")
public class SaleController {

  private final SaleService saleService;

  @GetMapping
  public ResponseEntity<List<SaleDTO>> getAllSales() {
    List<SaleDTO> sales = saleService.getAllSales();
    return ResponseEntity.ok(sales);
  }

  @GetMapping("/active")
  public ResponseEntity<List<SaleDTO>> getActiveSales() {
    List<SaleDTO> sales = saleService.getActiveSales();
    return ResponseEntity.ok(sales);
  }

  @GetMapping("/item/{itemId}")
  public ResponseEntity<SaleDTO> getSaleByItemId(@PathVariable Long itemId) {
    Optional<SaleDTO> sale = saleService.getSaleByItemId(itemId);
    return sale.map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping("/item/{itemId}")
  public ResponseEntity<SaleDTO> createSale(@PathVariable Long itemId,
                                            @RequestParam Integer discountRate) {
    try {
      SaleDTO sale = saleService.createSale(itemId, discountRate);
      return ResponseEntity.ok(sale);
    } catch (RuntimeException e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @PutMapping("/item/{itemId}")
  public ResponseEntity<SaleDTO> updateSale(@PathVariable Long itemId,
                                            @RequestParam Integer discountRate) {
    try {
      SaleDTO sale = saleService.updateSale(itemId, discountRate);
      return ResponseEntity.ok(sale);
    } catch (RuntimeException e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @DeleteMapping("/item/{itemId}")
  public ResponseEntity<Void> deleteSale(@PathVariable Long itemId) {
    saleService.deleteSale(itemId);
    return ResponseEntity.ok().build();
  }

  @PatchMapping("/item/{itemId}/toggle")
  public ResponseEntity<Void> toggleSaleActive(@PathVariable Long itemId,
                                               @RequestParam boolean active) {
    saleService.toggleSaleActive(itemId, active);
    return ResponseEntity.ok().build();
  }
} 