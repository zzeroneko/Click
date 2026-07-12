package com.example.final_project.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Table(name = "colors", uniqueConstraints = {
    @UniqueConstraint(name = "uk_color_name", columnNames = "name")
})
@Entity
public class Color {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;
}
