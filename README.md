# cashback-tracker
Tracks cashback for your credit cards. Register the cards in your wallet, then pick where
you're shopping to see which card earns the most cashback for that purchase.

## Features
- **Onboarding**: pick the credit cards you own (searchable, grouped by issuer). The selection
  is saved with DataStore and can be edited later from the wallet screen.
- **Wallet**: a scrollable list of your cards, each with its currently active cashback offers
  (rate, cap, end date, and whether it needs activation). Expired or future offers are hidden.
- **Best card for a category**: choose Grocery, Dining, Gas, and so on, and the cards are
  re-ranked by effective rate, with the winner highlighted.

## Stack
Kotlin, Jetpack Compose (Material 3), AndroidX Lifecycle and DataStore, kotlinx.serialization.
AGP 9.4, Gradle 9.8, compileSdk 37, minSdk 26.

## Project layout
```
app/src/main/
  assets/catalog.json        Bundled cards + issuer offers (sample data)
  java/.../data/             Models, catalog repository, owned-cards repository
  java/.../domain/           CashbackRanker – picks the best card for a category
  java/.../ui/onboarding/    Card selection screen
  java/.../ui/home/          Wallet + offers screen
```

## Offer data
Card issuers don't publish a public offers API, so offers ship in `catalog.json`. The rates
follow each card's public earning structure, but rotating-category quarters are **sample
data**. To use live data, implement `CardCatalogRepository` against your own backend.
`CatalogTest` checks the JSON for broken references and bad dates.

## Build
```
./gradlew testDebugUnitTest assembleDebug
```
Requires JDK 21+ (Android Studio's bundled JBR works).
