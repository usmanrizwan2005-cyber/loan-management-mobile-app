# Loan Manager Mobile App Blueprint

This document defines the professional Android and iOS direction for Loan Manager before native development begins. The current React/Firebase web app remains the product reference, but the mobile apps should be rebuilt as native experiences.

## Product Goal

Loan Manager should feel like a private, fast, mobile-first lending workspace for people who personally track money they have given to borrowers.

The mobile app should make these jobs simple:

- Add a loan quickly with borrower, phone, amount, currency, taken date, optional due date, and note.
- See only important information on the loan card: borrower name, amount, taken date, and status.
- Tap a loan to see the full details, payment history, note, phone, balance, due date, and actions.
- Record full or partial repayments without confusion.
- Extend due dates and preserve the original agreement history.
- Archive loans safely, restore them later, or delete them permanently.
- Keep data private per signed-in user and synced across devices with Firebase.

## Recommended Native Strategy

Build two native apps that share the same Firebase backend:

- Android: Kotlin, Jetpack Compose, Firebase Android SDK.
- iOS: Swift, SwiftUI, Firebase iOS SDK.

Android should be built first because the current machine is Windows and Android development can be done locally. iOS should be built after the Android product flow is stable, because final iOS builds require macOS and Xcode.

The React web app should remain separate. It can continue to be deployed as the web version while the native mobile app evolves in this repo.

## Current Web App Features To Preserve

- Google sign-in.
- Continue/welcome screen after sign-in.
- Portfolio loan list.
- Compact front loan cards.
- Status labels: Pending, Late, Paid, Paid on time, Paid late.
- Search by borrower name or phone.
- Filters: All loans, Pending, On time, Late, Paid.
- Add loan form.
- Phone book/contact picker support.
- Pakistan phone defaults with country selector.
- Currency selector, defaulting to PKR.
- No due date option.
- Optional note field.
- Loan details screen.
- Full payment and partial payment recording.
- Balance adjustment support during edit.
- Due date extension history.
- Archive, restore, and permanent delete.
- Insights by currency and repayment state.
- Settings with clean light/dark mode.
- Mobile back behavior that closes forms/modals before leaving Portfolio.

## Primary User Flow

1. User opens app.
2. If not signed in, user sees a professional Google sign-in screen.
3. After sign-in, user sees the Continue screen.
4. User taps Continue and lands on Portfolio.
5. User can add a loan, search loans, filter loans, or open details.
6. Tapping a compact loan card opens full loan details.
7. Loan details allow recording payment, extending due date, editing, or archiving.
8. Bottom navigation lets user move between Portfolio, Insights, Archive, and Settings.

## Navigation Model

Mobile navigation should use native patterns:

- Bottom navigation for Portfolio, Insights, Archive, Settings.
- Floating or top action for Add loan.
- Native back button behavior:
  - If Add Loan is open, back closes Add Loan and returns to top of Portfolio.
  - If Loan Details is open, back closes details and returns to Portfolio.
  - If Edit, Payment, or Extend is open inside details, back returns to Loan Details first.
  - If on Settings, Archive, or Insights, back returns to Portfolio.
  - App exits only when the user is already on Portfolio with no modal/sheet open.

## Screen Map

### 1. Sign In

Purpose: Authenticate user securely with Google.

Content:

- App logo and product name.
- Short promise: track loans privately across devices.
- Sign in with Google button.
- Friendly error states for network and Google auth failures.

Android notes:

- Use Firebase Auth with Google Sign-In.
- Handle account selection, cancellation, and no internet.

iOS notes:

- Use Firebase Auth with Google provider.
- Consider Apple Sign In later if App Store review or user trust requires it.

### 2. Continue / Welcome

Purpose: Give a calm entry point after sign-in.

Content:

- Product name.
- "Pick up where you left off" message.
- Continue button.
- Sign out button.
- Signed-in account email.

### 3. Portfolio

Purpose: Main workspace for active loans.

Content:

- Top workspace header.
- Add loan button.
- Search field.
- Filter chips.
- Compact loan cards.
- Empty state.
- Pagination should be replaced by native infinite/virtual list behavior where practical.

Compact loan card should show:

- Borrower name.
- Status badge.
- Amount, visually stronger than date.
- Taken date, visually secondary.

Loan card should not show edit/archive buttons on the front. Actions belong inside the detail screen.

### 4. Add Loan

Purpose: Quick capture without losing Portfolio context.

Fields:

- Borrower's name, required.
- Phone number, optional.
- Phone book picker, optional.
- Amount, required and positive.
- Currency, required.
- Taken on, required.
- Due on, optional.
- No due date toggle.
- Note, optional, maximum 500 characters.

Validation:

- Borrower name, amount, taken date are always required.
- Due date is required only when No due date is off.
- Amount must be greater than zero.
- Due date cannot be earlier than taken date.
- Phone number should be validated when provided.

Native behavior:

- Use the Android/iOS contact picker when the user taps the phone book button.
- If contact has name and borrower name is empty, fill borrower name.
- If contact has phone number, fill phone number.
- Manual typing must always remain available.

### 5. Loan Details

Purpose: Full view of one loan.

Content:

- Borrower name.
- Remaining balance hero.
- Original amount.
- Paid amount.
- Remaining amount.
- Taken date.
- Current due date or No due date.
- Original due date when extended.
- Paid in full date when settled.
- Phone number when available.
- Note when available.
- Extension history.
- Payment history.

Actions:

- Record payment.
- Extend due date.
- Edit loan.
- Move to archive.

### 6. Record Payment

Purpose: Log full or partial repayment.

Fields:

- Payment date.
- Payment type: full or partial.
- Partial amount when partial is selected.

Rules:

- Payment date required.
- Partial amount must be greater than zero.
- Partial amount cannot exceed remaining balance.
- If payment completes the loan, set repaidAt and final status.
- Final status is on-time when paid on or before due date.
- Final status is late when paid after due date.
- If there is no due date, completed loans should be treated as paid without late penalty.

### 7. Edit Loan

Purpose: Correct loan data and balances.

Editable fields:

- Borrower name.
- Phone number and country.
- Amount.
- Currency.
- Taken date.
- Due date or No due date.
- Note.
- Paid so far.
- Remaining amount.

Rules:

- Changes to paid/remaining should create a balance adjustment entry.
- Editing should remove old description field usage and use note.
- If remaining becomes zero, set repaidAt.
- If remaining is greater than zero, clear repaidAt and keep status pending.

### 8. Extend Due Date

Purpose: Move the due date forward while keeping history.

Rules:

- New due date is required.
- New due date must be later than current due date when there is a current due date.
- Save extension history with previous date, new date, and timestamp.
- Preserve original due date.

### 9. Insights

Purpose: Show portfolio health.

Content:

- Percent settled.
- Open loan count.
- Settled loan count.
- Attention count, combining late and due soon.
- Currency breakdown with total, paid, remaining, loan count.

### 10. Archive

Purpose: Manage archived loans.

Content:

- Archived loan list.
- Borrower name.
- Amount.
- Archived date.
- Restore action.
- Delete forever action.

Rules:

- Archive should set deletedAt.
- Restore should clear deletedAt.
- Delete forever should permanently delete the Firestore document after confirmation.

### 11. Settings

Purpose: Keep preferences clean and minimal.

Content:

- Light/dark mode.
- Signed-in account.
- Sign out.

Future settings may include:

- Default currency.
- Default phone country.
- App lock or biometric lock.
- Notification preferences.

## Firebase Data Model

The native apps should keep compatibility with the existing `loans` collection.

Collection: `loans`

Document fields:

```json
{
  "borrowerName": "Saad Ahmed",
  "phone": "+92 3xxxxxxxxx",
  "phoneCountry": "PK",
  "amount": 1000,
  "currency": "PKR",
  "takenAt": "2026-04-23",
  "dueDate": "2026-05-23",
  "note": "Optional note",
  "status": "pending",
  "repaidAt": null,
  "deletedAt": null,
  "createdAt": "server timestamp",
  "ownerUid": "firebase user uid",
  "paymentHistory": [],
  "extensionHistory": []
}
```

Important field rules:

- `takenAt`, `dueDate`, `repaidAt`, and payment dates should use date-only strings in `YYYY-MM-DD` format where possible.
- `dueDate` can be null for No due date.
- `note` replaces old `description`.
- `deletedAt` null means active loan.
- `deletedAt` not null means archived loan.
- `ownerUid` must always match the signed-in user.

Payment history entry:

```json
{
  "_id": "unique local id",
  "type": "partial",
  "amount": 250,
  "paidAt": "2026-04-23"
}
```

Allowed payment types:

- `partial`
- `full`
- `adjustment`

Extension history entry:

```json
{
  "extendedFrom": "2026-05-23",
  "extendedTo": "2026-06-23",
  "extendedAt": "2026-04-23T10:00:00.000Z"
}
```

## Firebase Security Rules Direction

The existing ownership rule is the right base:

- Signed-in user can read only loans where `ownerUid` equals their UID.
- Signed-in user can create loans only with their own UID.
- Signed-in user can update loans only if ownership does not change.
- Signed-in user can delete only their own loans.

Future hardening:

- Validate required fields on create.
- Validate amount is a number greater than zero.
- Validate status is one of allowed values.
- Validate note length.
- Validate that ownerUid cannot be changed.

## Status Logic

Statuses should be computed consistently in both apps.

Computed states:

- Pending: loan is not fully paid and is not overdue.
- Late: loan is not fully paid and due date is before today.
- Paid: loan is fully paid but no due-date comparison is available.
- Paid on time: loan was fully paid on or before due date.
- Paid late: loan was fully paid after due date.

No due date:

- Never becomes late automatically.
- Can still be fully paid.
- Details should display "No due date".

Due soon:

- Unpaid loan with due date from today through the next 7 days.
- Used in Insights attention count.

## Offline And Sync

Professional mobile behavior should include:

- App opens with cached data when offline.
- New writes queue locally where Firebase SDK supports it.
- Clear sync/error messages when a write fails.
- No duplicate payment entries after retry.
- Loading states on buttons while saving.

## Design System Direction

The app should feel native, calm, and premium.

Visual principles:

- Clean blue/teal primary system.
- Strong amount typography.
- Dates secondary to amounts.
- Compact cards on list screens.
- Full detail screens for deeper information.
- No cluttered action icons on front loan cards.
- Large touch targets.
- Smooth transitions for sheets, toggles, and navigation.
- Light and dark modes designed separately, not just inverted.

Core components:

- App logo.
- Bottom navigation.
- Top workspace header.
- Loan card.
- Status badge.
- Amount display.
- Date display.
- Primary button.
- Secondary button.
- Destructive button.
- Text input.
- Date picker row.
- Currency picker.
- Country/phone picker.
- Toggle.
- Modal/sheet.
- Empty state.
- Toast/snackbar.

## Android Architecture

Recommended stack:

- Kotlin.
- Jetpack Compose.
- Material 3.
- Firebase Auth.
- Cloud Firestore.
- Firebase Crashlytics.
- Firebase Analytics, optional.
- Hilt for dependency injection, optional but recommended.
- ViewModel and StateFlow for screen state.
- Repository layer for Firebase access.

Suggested package structure:

```text
app/
  core/
    design/
    firebase/
    model/
    navigation/
    util/
  feature/
    auth/
    welcome/
    portfolio/
    loanform/
    loandetails/
    payments/
    archive/
    insights/
    settings/
```

Android first milestones:

1. Create native Android project.
2. Add Firebase Auth and Firestore.
3. Build sign-in.
4. Build Portfolio read-only list.
5. Build Add Loan.
6. Build Loan Details.
7. Add Record Payment.
8. Add Edit and Extend.
9. Add Archive.
10. Add Insights.
11. Add Settings and dark mode.
12. Polish app icon, splash, permissions, offline, and release build.

## iOS Architecture

Recommended stack:

- Swift.
- SwiftUI.
- Firebase Auth.
- Cloud Firestore.
- Firebase Crashlytics.
- Firebase Analytics, optional.
- MVVM style with Observable state.
- Service/repository layer for Firebase access.

Suggested folder structure:

```text
LoanManager/
  Core/
    Design/
    Firebase/
    Models/
    Navigation/
    Utilities/
  Features/
    Auth/
    Welcome/
    Portfolio/
    LoanForm/
    LoanDetails/
    Payments/
    Archive/
    Insights/
    Settings/
```

iOS milestones should mirror Android after Android behavior is stable.

## Testing Checklist

Functional:

- Google sign-in works.
- User sees only their own loans.
- Add loan validates required fields.
- No due date works.
- Contact picker fills phone and optionally name.
- Compact card opens details.
- Partial payment updates remaining balance.
- Full payment sets repaidAt.
- Late and on-time status are correct.
- Archive, restore, and delete forever work.
- Search and filters work.
- Dark mode persists.

Edge cases:

- No internet.
- Empty portfolio.
- Very long borrower name.
- Very large amount.
- Many loans.
- Mixed currencies.
- Loan without due date.
- Loan with multiple partial payments.
- Loan edited after partial payments.
- Phone contact without phone number.
- Back button from every modal and form.

Release quality:

- App icon.
- Splash screen.
- Store screenshots.
- Privacy policy.
- Crash reporting.
- App versioning.
- Firebase production rules.
- Internal testing build before public release.

## Open Decisions

These should be decided before coding the native app:

- App display name: Loan Manager or another final brand name.
- Final logo/icon direction.
- Whether the app should support only Google sign-in or also phone/email sign-in.
- Whether to support push reminders for due and overdue loans.
- Whether to support biometric lock.
- Whether to support exporting loan data to PDF/CSV.
- Whether Android and iOS should launch together or Android first.

## Immediate Next Step

Start Android foundation only after approval:

1. Create a native Android project inside this mobile repo.
2. Connect it to Firebase.
3. Build Google sign-in.
4. Build the first read-only Portfolio screen using real Firestore data.

