# PlanMy 🎉

PlanMy is an event-planning app that brings local venues and services together in one place. Users create an event (type, date, location, guests and budget), discover service providers that fit it, book them and keep track of their bookings, budget and conversations.

It started as a university project for the *Entrepreneurship for Computer Scientists* course (VentureLab Business Concept Fribourg, Fall 2026).

▶️ **[Watch the demo video](organisational/demo/planmy_demo.MP4)**

## Features (MVP)
- Sign up, log in and log out
- Create, edit and delete events
- Explore providers and filter them by category
- Provider pages with photos, pricing, rating and capacity
- Book a provider for an event (with a confirmation step, no payments)
- Event overview with booked services and remaining budget
- Conversations with providers

## Repository structure

| Folder | Content |
| --- | --- |
| [`mobile/`](mobile) | Android and iOS app: Kotlin Multiplatform + Compose Multiplatform, Clean Architecture with MVI. See [mobile/README.md](mobile/README.md). |
| [`backend/adonis/planmy-api/`](backend/adonis/planmy-api) | REST API in AdonisJS (TypeScript), PostgreSQL hosted on Supabase. |
| [`backend/express_REST_API/`](backend/express_REST_API) | First version of the API in Express.js (replaced by AdonisJS). |
| [`backend/database_setup/`](backend/database_setup) | Initial database schema. |
| [`organisational/`](organisational) | Course deliverables, API specification and the demo video. |
| [`PlanMy_Puzzle_Celebration_Assets/`](PlanMy_Puzzle_Celebration_Assets) | Logo and brand assets. |

## Getting started

1. **Backend**: in `backend/adonis/planmy-api`, run `npm install` (first time only) and `npm run dev`. The API runs on `http://localhost:3333`. It needs a `.env` file with the database credentials; ask the team for it and never commit it.
2. **Mobile**: see [mobile/README.md](mobile/README.md) for running the app on the Android emulator or the iOS simulator.

## Tech stack
- **Mobile**: Kotlin Multiplatform, Compose Multiplatform, Ktor, Koin, Coil
- **Backend**: AdonisJS, TypeScript, VineJS, Lucid ORM
- **Database**: PostgreSQL on Supabase
- **Design**: Figma

## Team
- Andriana Sima: mobile app
- Marta Visetti: backend

## Project status
Working prototype: the mobile app runs end to end against the backend and the Supabase database. Next steps are real messaging through the backend, real provider photos and testing with potential users. Live demo on February 10, 2027.
