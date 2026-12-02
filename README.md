# Melodia 🎵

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

- **Home** — rekomendasi lagu, playlist pilihan, dan semua lagu dari iTunes API
- **Search** — pencarian lagu/artis realtime + jelajah kategori
- **Library** — kelola playlist dan lagu favorit (tersimpan lokal via Room)
- **Player** — Now Playing dengan queue, seek, play/pause, next/previous
- **Mini Player** — kontrol cepat dari bottom bar
- **Responsif** — layout adaptif portrait/landscape (NavigationRail di landscape)
- **Multi Bahasa** — Indonesia & English, otomatis ikut bahasa perangkat
- **Dark/Light Mode** — otomatis ikut mode tampilan perangkat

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
├── data/          # model, dummy, local (Room), remote (Retrofit), repository
├── player/        # PlayerViewModel (state playback)
└── ui/
    ├── components/  # komponen reusable (MiniPlayer, card, dll)
    ├── navigation/  # Scaffold + bottom nav / navigation rail
    ├── screens/     # Home, Search, Library, NowPlaying, dll
    ├── theme/       # warna, tipografi, tema (dark & light)
    └── viewmodel/   # Home, Search, Library ViewModel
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

Cara ganti bahasa: **Pengaturan HP → Bahasa & Input → Bahasa → pilih English / Indonesia**

Implementasi menggunakan Android string resources:
- `res/values/strings.xml` — Bahasa Indonesia (default)
- `res/values-en/strings.xml` — English

Semua teks UI menggunakan `stringResource(R.string.xxx)` sehingga Android secara otomatis memilih bahasa yang sesuai tanpa perlu restart aplikasi.

## Responsivitas

- Portrait: NavigationBar di bawah + MiniPlayer
- Landscape: NavigationRail di sisi kiri, header compact, grid 3 kolom
- Status bar menggunakan `WindowInsets` (`statusBarsPadding`), bukan padding hardcoded

## Catatan

Semua preview lagu adalah sample 30 detik resmi dari Apple iTunes Search API.

## Lisensi

Project ini dibuat untuk keperluan pembelajaran. Semua data musik berasal dari iTunes Search API milik Apple.

