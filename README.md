# Loan Management App

A mobile-first loan tracking app built with React, Vite, and Firebase. It helps you record loans, track repayments, review overdue balances, and manage archived records from a simple dashboard.

This repository is now the separate mobile workspace for the future native Android and iOS apps. The current React app remains in the repo as the product reference while native builds are added step by step.

## Native Mobile Direction

- Android: Kotlin, Jetpack Compose, Firebase Android SDK
- iOS: Swift, SwiftUI, Firebase iOS SDK
- Shared backend: Firebase Authentication and Firestore

Planning document:

[docs/MOBILE_APP_BLUEPRINT.md](docs/MOBILE_APP_BLUEPRINT.md)

Android setup notes:

[docs/ANDROID_SETUP.md](docs/ANDROID_SETUP.md)

## Android Native Project

The Android project starts here:

```text
android/
```

Current native foundation:

- Kotlin Android project shell
- Jetpack Compose and Material 3
- Sign-in, welcome, dashboard, and portfolio scaffolding
- Compact native loan cards
- Loan model and status/payment calculation logic
- Firebase dependencies prepared for the next step

## Live App

[https://loan-management-app-ca579.web.app](https://loan-management-app-ca579.web.app)

## Features

- Mobile-first dashboard with portfolio, insights, archive, and settings views
- Add, edit, extend, settle, and archive loans
- Search and filter borrowers quickly
- Consistent repayment and overdue status handling
- Safer date-only handling for due dates and payment dates
- Currency-aware summaries instead of mixed-currency totals
- Firebase Authentication and Firestore-backed data storage

## Tech Stack

- React 19
- Vite 5
- Firebase Hosting
- Firestore
- Firebase Authentication

## Local Development

```bash
npm install
npm run dev
```

## Production Build

```bash
npm run build
```

## Firebase Deployment

```bash
npx firebase-tools deploy --only hosting,firestore:rules,firestore:indexes
```
