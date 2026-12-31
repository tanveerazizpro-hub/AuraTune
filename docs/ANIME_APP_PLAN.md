# Anime App — Product and Technical Plan

## Goal
Build an original, premium-feeling Android anime discovery, watchlist, and playback app. The design may take broad inspiration from modern anime catalogue apps, but branding, layouts, code, and assets will be original.

## Core features
- Discover anime and browse curated categories.
- Search titles and view synopsis, genres, studios, and artwork.
- Track Watching, Completed, Plan to Watch, and Dropped lists.
- Track episode progress and resume position.
- Show airing information where reliable data is available.
- Play videos from the user's own library.
- Integrate licensed streaming providers only through their permitted APIs, links, or playback methods. No DRM bypass, scraping of protected streams, or unauthorised redistribution.

## Initial stack
- Kotlin + Jetpack Compose.
- Single-module Android app initially.
- Navigation Compose for screen navigation.
- Coil for artwork loading.
- AniList GraphQL API for catalogue metadata, subject to its API rules.
- Room for local watchlist and progress.
- AndroidX Media3 for playback of user-owned/local media.
- Keep the first milestone buildable without accounts or paid services.

## Milestones
1. Android project foundation and premium dark UI shell.
2. Home/discovery screen with sample data and navigation.
3. AniList-powered search and anime details.
4. Local watchlist and episode progress with Room.
5. Local video library and Media3 player.
6. Review lawful provider integrations and add only supported options.

## First milestone
A cloud-buildable Android app that opens to an original dark-themed home screen with bottom navigation and sample anime cards. No streaming catalogue is bundled.

## Working rules
- Build in small, verifiable steps.
- Preserve the existing AuraTune music project files until the repository is intentionally reorganised.
- Do not claim a build passed unless a build result is observed.
