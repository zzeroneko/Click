package com.example.final_project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
    name = "sizes",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_size_name", columnNames = "name")
    }
)
public class Size {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String name;

  public Size(String name) {
    this.name = name;
  }
}
