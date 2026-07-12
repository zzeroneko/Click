package com.example.final_project.entity;

import com.example.final_project.domain.BaseTimeEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;

@Entity
@Getter
public class Review extends BaseTimeEntity {

  @Id
  private Long review_id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "item_id", nullable = false)
  private Item item;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "member_id", nullable = false)
  private Member member;

  private String comment;

  @Min(1)
  @Max(10)
  @Column(nullable = false)
  private int rating; // 1 ~ 10


}