# Melodia ðŸŽµ

Aplikasi pemutar musik Android berbasis **Kotlin** dan **Jetpack Compose**. Sumber musik dari **iTunes Search API** (preview 30 detik resmi dari Apple, tanpa API key).

## Screenshots

| Home | Search | Library |
|:---:|:---:|:---:|
| ![Home](screenshots/home.png) | ![Search](screenshots/search.png) | ![Library](screenshots/library.png) |

| Now Playing | Playlist Detail | Settings |
|:---:|:---:|:---:|
| ![Now Playing](screenshots/now_playing.png) | ![Playlist](screenshots/playlist_detail.png) | ![Settings](screenshots/settings.png) |

| Home (Light) | Search (Light) | Landscape |
|:---:|:---:|:---:|
| ![Home Light](screenshots/home_light.png) | ![Search Light](screenshots/search_light.png) | ![Landscape](screenshots/landscape.png) |

## Fitur

- **Home** â€” rekomendasi lagu, playlist pilihan, dan semua lagu dari iTunes API
- **Search** â€” pencarian lagu/artis realtime + jelajah kategori
- **Library** â€” kelola playlist dan lagu favorit (tersimpan lokal via Room)
- **Player** â€” Now Playing dengan queue, seek, play/pause, next/previous
- **Mini Player** â€” kontrol cepat dari bottom bar
- **Responsif** â€” layout adaptif portrait/landscape (NavigationRail di landscape)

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
â”œâ”€â”€ data/          # model, dummy, local (Room), remote (Retrofit), repository
â”œâ”€â”€ player/        # PlayerViewModel (state playback)
â””â”€â”€ ui/
    â”œâ”€â”€ components/  # komponen reusable (MiniPlayer, card, dll)
    â”œâ”€â”€ navigation/  # Scaffold + bottom nav / navigation rail
    â”œâ”€â”€ screens/     # Home, Search, Library, NowPlaying, dll
    â”œâ”€â”€ theme/       # warna, tipografi, tema
    â””â”€â”€ viewmodel/    # Home, Search, Library ViewModel
```

## Build

Buka di Android Studio, atau via CLI:

```
./gradlew assembleDebug
```

## Catatan

Semua preview lagu adalah sample 30 detik resmi dari Apple iTunes Search API.

## Responsivitas

- Portrait: NavigationBar di bawah + MiniPlayer
- Landscape: NavigationRail di sisi kiri, header compact, grid 3 kolom
- Status bar pakai WindowInsets (statusBarsPadding), bukan padding hardcoded
