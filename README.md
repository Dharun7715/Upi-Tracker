# PaisaTrack

A simple personal expense tracker for recording and reviewing monthly spending.

## Current version
- Add expenses with amount, date, category, payment method and note.
- Monthly spending, transaction count and daily average.
- Monthly budget and category totals.
- Delete individual entries.
- Import/export CSV backups.
- Responsive dashboard for desktop and mobile.

## Run
Open `index.html` in a modern browser. No build step is required.

## Data and privacy
This first version stores data in the browser's local storage on the current device. It does not send transaction data to a server. Clearing browser site data may remove records, so export CSV backups regularly. Do not store UPI PINs, OTPs, passwords or other authentication secrets.

## UPI auto-capture status
**Not implemented yet.** A normal website cannot directly read every transaction from PhonePe, Google Pay or Paytm. The planned Android companion app may capture eligible payment notification details only after the user explicitly grants Android notification access. Notification formats vary and capture cannot be guaranteed for every payment. A secure cloud backend and authenticated sync are also still to be implemented. CSV import and manual entry are available as fallbacks.

## Roadmap
1. Android companion app with user-controlled notification access and supported-app parsing.
2. Supabase authentication and per-user cloud storage.
3. Sync queue, duplicate detection and encrypted transport.
4. Tests across supported PhonePe, Google Pay and Paytm notification versions.
5. Optional bank statement import.

## Safety
Never request or store UPI PINs, OTPs, bank passwords or card PINs. Notification access is powerful; the app should explain exactly what it reads and allow the user to disable capture at any time.
