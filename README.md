# Melodia 🎵

Aplikasi pemutar musik Android berbasis **Kotlin** dan **Jetpack Compose**. Sumber musik dari **iTunes Search API** (preview 30 detik resmi dari Apple, tanpa API key).

## Fitur

- **Home** — rekomendasi lagu, playlist pilihan, dan semua lagu dari iTunes API
- **Search** — pencarian lagu/artis realtime + jelajah kategori
- **Library** — kelola playlist dan lagu favorit (tersimpan lokal via Room)
- **Player** — Now Playing dengan queue, seek, play/pause, next/previous
- **Mini Player** — kontrol cepat dari bottom bar
- **Responsif** — layout adaptif portrait/landscape (NavigationRail di landscape)

## Teknologi

| Layer | Teknologi |
|---|---|
| UI | Jetpack Compose (Material 3) |
| Playback | MediaPlayer + ViewModel state |
| Network | Retrofit + Gson |
| Local DB | Room (playlist, favorit) |
| Image | Coil |

## Struktur

```
app/src/main/java/com/dawiya/melodia/
├── data/          # model, dummy, local (Room), remote (Retrofit), repository
├── player/        # PlayerViewModel (state playback)
└── ui/
    ├── components/  # komponen reusable (MiniPlayer, card, dll)
    ├── navigation/  # Scaffold + bottom nav / navigation rail
    ├── screens/     # Home, Search, Library, NowPlaying, dll
    ├── theme/       # warna, tipografi, tema
    └── viewmodel/    # Home, Search, Library ViewModel
```

## Build

Buka di Android Studio, atau via CLI:

```
./gradlew assembleDebug
```

## Catatan

Semua preview lagu adalah sample 30 detik resmi dari Apple iTunes Search API.
