# Melodia ðŸŽµ

Aplikasi pemutar musik Android berbasis **Kotlin** dan **Jetpack Compose**. Sumber musik dari **iTunes Search API** (preview 30 detik resmi dari Apple, tanpa API key).

## Screenshots

| Home | Search | Library |
|:---:|:---:|:---:|
| ![Home](screenshots/home.jpeg) | ![Search](screenshots/search.jpeg) | ![Library](screenshots/library.jpeg) |

| Now Playing | Playlist Detail | Settings |
|:---:|:---:|:---:|
| ![Now Playing](screenshots/now_playing.jpeg) | ![Playlist](screenshots/playlist_detail.jpeg) | ![Settings](screenshots/settings.jpeg) |

| Home (Light) | Search (Light) | Landscape |
|:---:|:---:|:---:|
| ![Home Light](screenshots/home_light.jpeg) | ![Search Light](screenshots/search_light.jpeg) | ![Landscape](screenshots/landscape.jpeg) |

## Fitur

- **Home** â€” rekomendasi lagu, playlist pilihan, dan semua lagu dari iTunes API
- **Search** â€” pencarian lagu/artis realtime + jelajah kategori
- **Library** â€” kelola playlist dan lagu favorit (tersimpan lokal via Room)
- **Player** â€” Now Playing dengan queue, seek, play/pause, next/previous
- **Mini Player** â€” kontrol cepat dari bottom bar
- **Responsif** â€” layout adaptif portrait/landscape (NavigationRail di landscape)
- **Multi Bahasa** â€” Indonesia & English, otomatis ikut bahasa perangkat
- **Dark/Light Mode** â€” otomatis ikut mode tampilan perangkat

## Teknologi

| Layer | Teknologi |
|---|---|
| UI | Jetpack Compose (Material 3) |
| Playback | ExoPlayer (Media3) + ViewModel |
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
    â”œâ”€â”€ theme/       # warna, tipografi, tema (dark & light)
    â””â”€â”€ viewmodel/   # Home, Search, Library ViewModel
```

## Build

Buka di Android Studio, atau via CLI:

```
./gradlew assembleDebug
```

## Multi Bahasa

Aplikasi mendukung **Bahasa Indonesia** dan **English** secara otomatis mengikuti bahasa perangkat.

| Bahasa perangkat | Tampilan aplikasi |
|---|---|
| Bahasa Indonesia | Semua teks tampil dalam Bahasa Indonesia |
| English | Semua teks tampil dalam Bahasa Inggris |
| Bahasa lain | Fallback ke Bahasa Indonesia (default) |

Cara ganti bahasa: **Pengaturan HP â†’ Bahasa & Input â†’ Bahasa â†’ pilih English / Indonesia**

Implementasi menggunakan Android string resources:
- `res/values/strings.xml` â€” Bahasa Indonesia (default)
- `res/values-en/strings.xml` â€” English

Semua teks UI menggunakan `stringResource(R.string.xxx)` sehingga Android secara otomatis memilih bahasa yang sesuai tanpa perlu restart aplikasi.

## Responsivitas

- Portrait: NavigationBar di bawah + MiniPlayer
- Landscape: NavigationRail di sisi kiri, header compact, grid 3 kolom
- Status bar menggunakan `WindowInsets` (`statusBarsPadding`), bukan padding hardcoded

## Catatan

Semua preview lagu adalah sample 30 detik resmi dari Apple iTunes Search API.

## Lisensi

Project ini dibuat untuk keperluan pembelajaran. Semua data musik berasal dari iTunes Search API milik Apple.


