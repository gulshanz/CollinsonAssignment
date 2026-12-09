# City Activity Weather Ranker

Native Android application built in **Kotlin** using **Jetpack Compose** and **MVI (Model-View-Intent)** architecture. Ranks 4 activities (**Skiing**, **Surfing**, **Outdoor Sightseeing**, **Indoor Sightseeing**) over the next 7 days based on Open-Meteo forecast data.

---

### a. Project Overview
Users search for a city via Open-Meteo Geocoding API and receive a ranked list of activities for the next 7 days based on real-time weather metrics fetched from Open-Meteo Forecast API.

### b. Platform & Tooling Choices
- **UI & Language**: Jetpack Compose (Material 3) | Kotlin 2.1 / Coroutines & Flow
- **Architecture**: MVI + Clean Architecture
- **Dependency Injection**: Koin 3.5 (Lightweight, pure Kotlin DI)
- **Networking & Cache**: Retrofit 2 + OkHttp 4 | Room Database 2.6 (`@Upsert`)
- **Testing**: JUnit 4, MockK, Turbine, `kotlinx-coroutines-test`

### c. Architecture & Technical Decisions
- **MVI Contract**: Immutable state (`WeatherUiState`), reactive actions (`WeatherIntent`), and one-shot events (`WeatherUiEvent` via `Channel(Channel.BUFFERED)`).
- **Clean Layers**: Data sources (`CityLocalDataSource`, `WeatherRemoteDataSource`), Repositories, Use Cases (`GetActivityRankingsUseCase`), and ViewModel.

### d. How to Build & Run
```bash
./gradlew assembleDebug
```

### e. Testing Strategy & How to Run Tests
```bash
./gradlew testDebugUnitTest
```
- `ActivityScorerTest`: Tests scoring engine rules across snowy, rainy, sunny, and stormy weather scenarios.
- `WeatherViewModelTest`: Tests MVI state flows (`OnCitySelected`, `OnRefresh`, offline mode fallback) using `Turbine`.

### f. API Usage Notes
- **Geocoding API**: `https://geocoding-api.open-meteo.com/v1/search?name={query}`
- **Forecast API**: `https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,snowfall_sum,wind_speed_10m_max&timezone=auto`

### g. Activity Recommendation Logic (0–100% Score)
- **Skiing**: Favorable in cold weather (<= 2°C), fresh snowfall (> 0cm), and moderate wind (< 30 km/h). Rain or temperatures > 12°C caps the score at 25%.
- **Surfing**: Favorable in warm weather (20°C - 30°C), coastal breezes (12 - 35 km/h), and clear/partly cloudy skies.
- **Outdoor Sightseeing**: Favorable in clear/partly cloudy skies, mild temperatures (18°C - 26°C), zero rain (0mm), and light wind.
- **Indoor Sightseeing**: Baseline 75% score; gains bonus (+15 to +30 points) during rain (> 2mm), snow, storms, or extreme heat/cold.

### h. Assumptions Made
- **3-Hour Cache TTL**: Forecast cache in Room strikes an optimal balance between freshness and network bandwidth.
- **Indoor Resilience**: Indoor activities act as a high-scoring fallback during bad outdoor weather.

### i. Trade-Offs and Omissions
- **Scoring Model**: Used rule-based weighted formulas over complex meteorological physics models.
- **UI Focus**: Focused on state management, architecture, testability, and offline support over GIS map integration.

### j. Production-Readiness Notes
- Real-time `ConnectivityManager` network observer.
- Proguard / R8 rules for release shrink.
- Crashlytics & Timber structured logging.

### l. AI Usage Disclosure
- AI tools were utilized for initial project scaffolding, task orchestration, and documentation formatting. All architecture, state flows, scoring formulas, and test assertions were verified through build execution and unit testing.
