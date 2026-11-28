package com.example.model

enum class MediaCategory(val label: String) {
  ALL("Tout"),
  FILM("Films"),
  SERIE("Séries"),
  ANIME("Animés"),
  TV_DIRECT("Chaînes TV"),
  SPORT("Sport"),
}

data class Episode(
  val number: Int,
  val title: String,
  val duration: String,
  val videoUrl: String,
)

data class MediaItem(
  val id: String,
  val title: String,
  val category: MediaCategory,
  val genres: List<String>,
  val year: Int,
  val rating: Float,
  val durationOrSeasons: String,
  val synopsis: String,
  val videoUrl: String,
  val isLive: Boolean = false,
  val badge: String = "HD",
  val episodes: List<Episode> = emptyList(),
  val colorGradientStart: Long = 0xFF1D2336,
  val colorGradientEnd: Long = 0xFF0E121E,
  val tagHero: String = "",
)
