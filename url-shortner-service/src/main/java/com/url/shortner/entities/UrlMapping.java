package com.url.shortner.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
    name = "url_mapping",
    indexes = {
      @Index(name = "idx_id", columnList = "id"),
      @Index(name = "idx_short_code", columnList = "short_code"),
      @Index(name = "idx_long_url", columnList = "long_url")
    }
)
public class UrlMapping {
   @Id
   private Long id;

   @Column(name = "short_code", nullable = false, unique = true)
   private String shortCode;

   @Column(name = "long_url", columnDefinition = "TEXT", nullable = false, unique = true)
   private String longUrl;
}
