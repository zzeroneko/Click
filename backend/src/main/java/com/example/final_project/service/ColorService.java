package com.example.final_project.service;

import com.example.final_project.entity.Color;
import com.example.final_project.repository.ColorRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ColorService {

  private final ColorRepository colorRepository;

  public List<Color> getAllColors() {
    return colorRepository.findAll();
  }

  public Optional<Color> getColorById(Long id) {
    return colorRepository.findById(id);
  }

  public List<Color> getColorsByIds(List<Long> ids) {
    return colorRepository.findAllById(ids);
  }

  public Color createColor(Color color) {
    if (colorRepository.existsByName(color.getName())) {
      throw new IllegalArgumentException("이미 존재하는 색상입니다.");
    }
    return colorRepository.save(color);
  }

  public void deleteColor(Long id) {
    colorRepository.deleteById(id);
  }
}
