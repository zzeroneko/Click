package com.example.final_project.service;

import com.example.final_project.entity.Size;
import com.example.final_project.repository.SizeRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class SizeService {

  private final SizeRepository sizeRepository;

  public List<Size> getAllSizes() {
    return sizeRepository.findAll();
  }

  public Optional<Size> getSizeById(Long id) {
    return sizeRepository.findById(id);
  }

  public boolean existsByName(String name) {
    return sizeRepository.existsByNameIgnoreCase(name);
  }

  public Size createSize(Size size) {
    return sizeRepository.save(size);
  }

  public void deleteSize(Long id) {
    sizeRepository.deleteById(id);
  }
} 