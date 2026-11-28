package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.Episode
import com.example.model.MediaCategory
import com.example.model.MediaItem

class MediaRepository(context: Context) {

  private val prefs: SharedPreferences =
    context.getSharedPreferences("riflix_user_data", Context.MODE_PRIVATE)

  private val catalog: List<MediaItem> = listOf(
    // Featured Hero Movie
    MediaItem(
      id = "m1",
      title = "Tears of Steel: Renaissance",
      category = MediaCategory.FILM,
      genres = listOf("Science-Fiction", "Action", "Cyberpunk"),
      year = 2025,
      rating = 4.9f,
      durationOrSeasons = "1h 58m",
      synopsis = "Dans un futur dystopique à Amsterdam, un groupe de scientifiques et de guerriers tente de sauver la Terre d'une armée de robots sentients en reprogrammant le cœur holographique d'une ancienne cité.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
      badge = "4K HDR",
      colorGradientStart = 0xFF8B0000,
      colorGradientEnd = 0xFF140303,
      tagHero = "N°1 EN FRANCE AUJOURD'HUI",
    ),

    // Films
    MediaItem(
      id = "m2",
      title = "Big Buck Bunny: L'Aventure",
      category = MediaCategory.FILM,
      genres = listOf("Animation", "Aventure", "Comédie"),
      year = 2024,
      rating = 4.7f,
      durationOrSeasons = "1h 35m",
      synopsis = "Un lapin géant et pacifique voit la quiétude de sa forêt troublée par un trio de rongeurs malicieux. Une fable drôle et émouvante pour toute la famille.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
      badge = "4K",
      colorGradientStart = 0xFF1B4D3E,
      colorGradientEnd = 0xFF0B1F19,
    ),
    MediaItem(
      id = "m3",
      title = "Sintel: La Quête du Dragon",
      category = MediaCategory.FILM,
      genres = listOf("Fantasy", "Aventure", "Drame"),
      year = 2024,
      rating = 4.8f,
      durationOrSeasons = "2h 10m",
      synopsis = "Une jeune guerrière solitaire parcourt des déserts arides et des pics enneigés à la recherche d'un bébé dragon kidnappé qu'elle a autrefois sauvé et élevé.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
      badge = "HD 1080p",
      colorGradientStart = 0xFF5B2C6F,
      colorGradientEnd = 0xFF1D0E24,
    ),
    MediaItem(
      id = "m4",
      title = "Elephants Dream: Le Labyrinthe",
      category = MediaCategory.FILM,
      genres = listOf("Mystère", "Sci-Fi", "Surréaliste"),
      year = 2023,
      rating = 4.5f,
      durationOrSeasons = "1h 45m",
      synopsis = "Deux voyageurs explorent les entrailles infinies d'une immense machine vivante où chaque couloir modifie leurs souvenirs et leur perception de la réalité.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
      badge = "HD",
      colorGradientStart = 0xFF1A365D,
      colorGradientEnd = 0xFF0A1626,
    ),
    MediaItem(
      id = "m5",
      title = "For Bigger Blazes",
      category = MediaCategory.FILM,
      genres = listOf("Action", "Thriller", "Espionnage"),
      year = 2024,
      rating = 4.6f,
      durationOrSeasons = "2h 05m",
      synopsis = "Une équipe de forces spéciales internationales infiltrée sous couverture doit déjouer une attaque cybernétique d'envergure mondiale menaçant les réseaux énergétiques.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
      badge = "4K",
      colorGradientStart = 0xFF7B241C,
      colorGradientEnd = 0xFF280B09,
    ),

    // Séries
    MediaItem(
      id = "s1",
      title = "Chroniques Cyber: Neo-Paris",
      category = MediaCategory.SERIE,
      genres = listOf("Série TV", "Sci-Fi", "Thriller"),
      year = 2025,
      rating = 4.9f,
      durationOrSeasons = "Saison 1 (8 Épisodes)",
      synopsis = "En 2088, une enquêtrice de la division cybercriminelle traque un syndicat clandestin qui pirate les implants neuronaux des citoyens les plus influents de Neo-Paris.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
      badge = "NOUVEAU",
      colorGradientStart = 0xFF1F618D,
      colorGradientEnd = 0xFF0B2333,
      episodes = listOf(
        Episode(1, "Éveil Synthétique", "52m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"),
        Episode(2, "Le Réseau Fantôme", "48m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"),
        Episode(3, "Protocoles Interdits", "55m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"),
        Episode(4, "La Faille d'Argon", "50m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"),
      ),
    ),
    MediaItem(
      id = "s2",
      title = "Les Gardiens de la Nébuleuse",
      category = MediaCategory.SERIE,
      genres = listOf("Série TV", "Space Opera", "Aventure"),
      year = 2024,
      rating = 4.7f,
      durationOrSeasons = "2 Saisons",
      synopsis = "L'équipage d'un cargo stellaire indépendant découvre un artefact ancien aux confins de la galaxie, déclenchant une guerre entre trois empires stellaires.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
      badge = "POPULAIRE",
      colorGradientStart = 0xFF4A235A,
      colorGradientEnd = 0xFF190C1F,
      episodes = listOf(
        Episode(1, "Sillage Obscur", "45m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"),
        Episode(2, "La Station Alpha", "47m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"),
        Episode(3, "Cœur de Pulsar", "53m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"),
      ),
    ),

    // Animés
    MediaItem(
      id = "a1",
      title = "Shinobi: L'Honneur des Ombres",
      category = MediaCategory.ANIME,
      genres = listOf("Animé", "Combat", "Arts Martiaux"),
      year = 2025,
      rating = 4.9f,
      durationOrSeasons = "Saison 1 (12 Épisodes)",
      synopsis = "Après la destruction de son village, un jeune prodige du clan des Ombres doit maîtriser les techniques secrètes des 7 éléments pour restaurer la paix féodale.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyBlazes.mp4",
      badge = "VOSTFR & VF",
      colorGradientStart = 0xFF922B21,
      colorGradientEnd = 0xFF2E0E0B,
      episodes = listOf(
        Episode(1, "Le Premier Souffle", "24m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyBlazes.mp4"),
        Episode(2, "La Lame Écarlate", "24m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
        Episode(3, "L'Épreuve du Sanctuaire", "24m", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"),
      ),
    ),
    MediaItem(
      id = "a2",
      title = "Tokyo Mech Valkyrie",
      category = MediaCategory.ANIME,
      genres = listOf("Animé", "Mecha", "Sci-Fi"),
      year = 2024,
      rating = 4.6f,
      durationOrSeasons = "1 Saison",
      synopsis = "Une brigade de pilotes d'armures géantes défend Tokyo contre d'immenses créatures extraterrestres surgies des abysses océaniques.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
      badge = "HD",
      colorGradientStart = 0xFF1B2631,
      colorGradientEnd = 0xFF0D1318,
    ),

    // Chaînes TV en Direct
    MediaItem(
      id = "tv1",
      title = "France 24 Info Direct",
      category = MediaCategory.TV_DIRECT,
      genres = listOf("Actualités", "Monde", "Direct"),
      year = 2026,
      rating = 4.8f,
      durationOrSeasons = "Direct 24/7",
      synopsis = "Toute l'actualité internationale en direct, reportages exclusifs, débats et analyses approfondies par les correspondants mondiaux de France 24.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
      isLive = true,
      badge = "DIRECT",
      colorGradientStart = 0xFF003366,
      colorGradientEnd = 0xFF001122,
    ),
    MediaItem(
      id = "tv2",
      title = "Euronews Live News",
      category = MediaCategory.TV_DIRECT,
      genres = listOf("Europe", "Politique", "Économie"),
      year = 2026,
      rating = 4.6f,
      durationOrSeasons = "Direct Continu",
      synopsis = "L'actualité européenne et globale minute par minute. Reportages au cœur des capitales et éclairages sur les enjeux contemporains.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
      isLive = true,
      badge = "DIRECT",
      colorGradientStart = 0xFF0B5345,
      colorGradientEnd = 0xFF041D18,
    ),
    MediaItem(
      id = "tv3",
      title = "NASA TV: Vue Spatiale",
      category = MediaCategory.TV_DIRECT,
      genres = listOf("Espace", "Sciences", "Astronomie"),
      year = 2026,
      rating = 4.9f,
      durationOrSeasons = "Flux HD Live",
      synopsis = "Direct depuis la Station Spatiale Internationale (ISS), lancements de missions de fusées et explorations martiennes en direct haute résolution.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
      isLive = true,
      badge = "DIRECT",
      colorGradientStart = 0xFF111E38,
      colorGradientEnd = 0xFF070C16,
    ),

    // Sport
    MediaItem(
      id = "sp1",
      title = "Grand Prix & Sports Extrêmes",
      category = MediaCategory.SPORT,
      genres = listOf("Sport", "Moteur", "Adrénaline"),
      year = 2026,
      rating = 4.8f,
      durationOrSeasons = "Replay HD",
      synopsis = "Les moments forts des plus grandes compétitions de sports extrêmes, cascades vertigineuses, descentes VTT et vitesse extrême.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
      badge = "4K 60FPS",
      colorGradientStart = 0xFF78281F,
      colorGradientEnd = 0xFF270D0A,
    ),
    MediaItem(
      id = "sp2",
      title = "Stade Riflix: Match du Soir",
      category = MediaCategory.SPORT,
      genres = listOf("Football", "Compétition", "Direct"),
      year = 2026,
      rating = 4.7f,
      durationOrSeasons = "90 min",
      synopsis = "Retransmission intégrale et analyse des temps forts, buts spectaculaires et statistiques exclusives de la soirée football.",
      videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
      isLive = true,
      badge = "DIRECT",
      colorGradientStart = 0xFF145A32,
      colorGradientEnd = 0xFF071E11,
    )
  )

  fun getFeaturedItem(): MediaItem = catalog.first()

  fun getAllItems(): List<MediaItem> = catalog

  fun getByCategory(category: MediaCategory): List<MediaItem> {
    if (category == MediaCategory.ALL) return catalog
    return catalog.filter { it.category == category }
  }

  fun getLiveChannels(): List<MediaItem> {
    return catalog.filter { it.isLive || it.category == MediaCategory.TV_DIRECT }
  }

  fun getTrending(): List<MediaItem> {
    return catalog.filter { it.rating >= 4.7f }
  }

  fun getById(id: String): MediaItem? {
    return catalog.find { it.id == id }
  }

  fun search(query: String, category: MediaCategory = MediaCategory.ALL): List<MediaItem> {
    val q = query.trim().lowercase()
    val base = if (category == MediaCategory.ALL) catalog else catalog.filter { it.category == category }
    if (q.isEmpty()) return base
    return base.filter { item ->
      item.title.lowercase().contains(q) ||
        item.genres.any { it.lowercase().contains(q) } ||
        item.synopsis.lowercase().contains(q)
    }
  }

  fun isFavorite(id: String): Boolean {
    val set = prefs.getStringSet("favorites", emptySet()) ?: emptySet()
    return set.contains(id)
  }

  fun toggleFavorite(id: String): Boolean {
    val current = (prefs.getStringSet("favorites", emptySet()) ?: emptySet()).toMutableSet()
    val isNowFav = if (current.contains(id)) {
      current.remove(id)
      false
    } else {
      current.add(id)
      true
    }
    prefs.edit().putStringSet("favorites", current).apply()
    return isNowFav
  }

  fun getFavorites(): List<MediaItem> {
    val set = prefs.getStringSet("favorites", emptySet()) ?: emptySet()
    return catalog.filter { set.contains(it.id) }
  }

  fun saveWatchProgress(id: String, positionMs: Int) {
    prefs.edit().putInt("progress_$id", positionMs).apply()
  }

  fun getWatchProgress(id: String): Int {
    return prefs.getInt("progress_$id", 0)
  }
}
