# SmishGuard — Product Requirements Document

**Product:** SmishGuard v2.0 — Multilingual SMS Phishing Detection System
**Document Type:** Product Requirements Document (PRD)
**Version:** 2.0
**Platform:** Android 10+ (API 29+)
**Prepared By:** SmishGuard Development Team
**Last Updated:** April 2026
**Status:** ✅ Approved for Development
**Languages:** Swahili 🇹🇿 · English 🇬🇧 · French 🇫🇷

---

## Table of Contents

1. [Executive Summary](#1-executive-summary)
2. [Background & Problem Statement](#2-background--problem-statement)
3. [Goals & Non-Goals](#3-goals--non-goals)
4. [User Personas](#4-user-personas)
5. [Functional Requirements](#5-functional-requirements)
6. [Non-Functional Requirements](#6-non-functional-requirements)
7. [ML Model Specification](#7-ml-model-specification)
8. [System Architecture](#8-system-architecture)
9. [UI / UX Specifications](#9-ui--ux-specifications)
10. [Acceptance Criteria](#10-acceptance-criteria)
11. [Risks & Mitigations](#11-risks--mitigations)
12. [Future Roadmap](#12-future-roadmap)
13. [Glossary](#13-glossary)

---

## 1. Executive Summary

SmishGuard is a native Android application that protects mobile users from SMS-based phishing attacks — commonly known as **smishing** — by applying an on-device machine learning model to every incoming text message in real time. Unlike cloud-dependent solutions, SmishGuard performs all inference locally, preserving user privacy and ensuring protection even without internet connectivity.

Version 2.0 expands the system from a single-language (Swahili) detector to a fully multilingual platform covering **Swahili, English, and French**, reflecting the linguistic diversity of the East African and Francophone markets the product serves.

### Key Outcomes

| Dimension | Value |
|---|---|
| Threat Coverage | Detects smishing in 3 languages: Swahili, English, French |
| ML Accuracy | 99.1% test accuracy on 12,652-message multilingual dataset |
| Privacy | 100% on-device inference — no SMS content leaves the device |
| Response Time | Real-time notification within seconds of SMS receipt |
| Persistence | Auto-restarts on device reboot via BootReceiver |
| Contact Awareness | Resolves sender numbers to saved contact names |

---

## 2. Background & Problem Statement

### 2.1 The Smishing Threat

Smishing (SMS phishing) is the practice of sending fraudulent text messages to deceive recipients into revealing personal information, transferring money, or clicking malicious links. It is a rapidly growing cybersecurity threat globally, with particularly high impact in mobile-first economies where SMS remains the primary communication channel.

Common smishing patterns include:

- Requests to transfer money to an unknown MPESA or Airtel number
- False prize or lottery winning notifications
- Fraudulent bank, mobile network, or government impersonation
- Freemason / secret society recruitment scams prevalent in East Africa
- Loan offers requesting upfront fees or personal identification

### 2.2 Market Context

The primary target markets for SmishGuard are:

- **Tanzania and East Africa** — where Swahili-language scams are pervasive and MPESA/Airtel Money fraud is widespread
- **English-speaking markets** — where premium SMS scams, prize fraud, and phishing links are common
- **Francophone Africa and Europe** — where French-language smishing attacks mirror English patterns

Existing solutions either require cloud connectivity (a privacy risk), focus only on one language, or rely on simple keyword blocklists that are easily circumvented by attackers who vary their wording.

### 2.3 Solution Approach

SmishGuard trains a TF-IDF + Logistic Regression classifier on a curated multilingual dataset, converts the model weights to a compact JSON format, and embeds them directly in the Android app's assets. At runtime, the classifier is loaded into memory once and then runs inference on every incoming SMS with sub-100ms latency — no network call required.

---

## 3. Goals & Non-Goals

### 3.1 Goals

| ID | Goal |
|---|---|
| G1 | Detect smishing SMS messages in Swahili, English, and French with ≥99% accuracy |
| G2 | Operate entirely on-device — no SMS content transmitted externally |
| G3 | Deliver real-time scam alerts within 3 seconds of SMS receipt |
| G4 | Display the sender's saved contact name where available, raw number otherwise |
| G5 | Persist protection across device reboots automatically |
| G6 | Provide a clear, professional UI showing scan history, confidence scores, and risk levels |
| G7 | Support Android 10+ (API 29) covering the majority of active Android devices |

### 3.2 Non-Goals

| ID | Non-Goal |
|---|---|
| NG1 | MMS or messaging apps other than native Android SMS |
| NG2 | Languages beyond Swahili, English, and French in this version |
| NG3 | Blocking or deleting incoming SMS messages (display / alert only) |
| NG4 | Cloud-based model updates or remote inference |
| NG5 | iOS support |
| NG6 | Integration with third-party threat intelligence feeds |

---

## 4. User Personas

| Persona | Profile | Key Need |
|---|---|---|
| **Amina, 34** — Mobile Money User | Uses MPESA daily for business transactions in Dar es Salaam. Receives many SMS from unknown numbers. | Quickly know if a payment request SMS is legitimate before sending money. |
| **David, 28** — Freelance Developer | Tech-savvy Android user in Nairobi. Concerned about security but does not want intrusive tools. | Lightweight, private, always-on protection without battery drain or data usage. |
| **Marie, 52** — Retired Teacher | French speaker in Kinshasa. Limited tech literacy. Falls victim to prize-winning scams. | Simple, clear warnings in plain language when a dangerous SMS arrives. |
| **James, 19** — University Student | English-speaking student in Kampala. Heavily targeted by student loan and job offer scams. | Automatic detection so he does not have to manually evaluate every SMS. |

---

## 5. Functional Requirements

### 5.1 SMS Interception

| ID | Requirement |
|---|---|
| FR-1.1 | The app SHALL intercept all incoming SMS messages via `android.provider.Telephony.SMS_RECEIVED` broadcast with priority 999. |
| FR-1.2 | Multi-part SMS messages from the same sender SHALL be reassembled before classification. |
| FR-1.3 | Interception SHALL function when the app is in background, foreground, or not running (after boot). |
| FR-1.4 | A foreground service SHALL maintain the detection pipeline active at all times. |

### 5.2 ML Classification

| ID | Requirement |
|---|---|
| FR-2.1 | The classifier SHALL operate entirely on-device using the embedded `smishing_model.json` asset. |
| FR-2.2 | The model SHALL support Swahili, English, and French SMS messages. |
| FR-2.3 | Language SHALL be auto-detected per message using vocabulary-based heuristics (no external API). |
| FR-2.4 | Classification output SHALL include: binary label (SCAM / SAFE), scam probability (0.0–1.0), and detected language. |
| FR-2.5 | Inference latency SHALL be under 500ms per message on mid-range Android hardware. |

### 5.3 Contact Name Resolution

| ID | Requirement |
|---|---|
| FR-3.1 | For each SMS, the app SHALL query the device's Contacts database using the sender's phone number. |
| FR-3.2 | If a match is found, the contact's display name SHALL be stored alongside the raw number. |
| FR-3.3 | If no match is found, the raw sender number SHALL be displayed as-is. |
| FR-3.4 | Contact resolution SHALL gracefully degrade if `READ_CONTACTS` permission is denied. |
| FR-3.5 | In Message Detail view: saved contacts display as *"Received from [Name] ([number])"*; unknown numbers display as *"Received from [number] (not in contacts)"*. |

### 5.4 Notifications

| ID | Requirement |
|---|---|
| FR-4.1 | A HIGH-priority "Scam Alert" notification SHALL be issued immediately upon SCAM classification. |
| FR-4.2 | The scam notification SHALL include: sender display name, scam confidence percentage, truncated message preview, and language flag. |
| FR-4.3 | A LOW-priority "Safe SMS" notification SHALL optionally confirm safe messages. |
| FR-4.4 | Tapping any notification SHALL open the Message Detail screen for that message. |
| FR-4.5 | A MIN-priority persistent notification SHALL indicate the background service is active. |

### 5.5 Message History Dashboard

| ID | Requirement |
|---|---|
| FR-5.1 | All scanned messages SHALL be persisted to a local Room database. |
| FR-5.2 | The dashboard SHALL display messages in reverse-chronological order. |
| FR-5.3 | Filter tabs SHALL allow viewing: All / Scam only / Safe only. |
| FR-5.4 | Each list item SHALL show: sender name/number, language flag, scam/safe badge, confidence, timestamp, and message preview. |
| FR-5.5 | Swipe-left on a message SHALL delete it from history. |
| FR-5.6 | Header stats SHALL display total scanned and total blocked counts in real time. |

### 5.6 Message Detail Screen

| ID | Requirement |
|---|---|
| FR-6.1 | Tapping any message SHALL open a detail screen showing full analysis. |
| FR-6.2 | Detail SHALL include: verdict banner, risk level label, confidence progress bar, sender card, timestamp, detected language, and full message body. |
| FR-6.3 | Risk level SHALL be expressed as: **Very High Risk** (≥90%), **High Risk** (≥75%), **Medium Risk** (≥60%), **No Threat Detected** (SAFE). |
| FR-6.4 | SCAM messages SHALL show a red banner with safety advisory text. |
| FR-6.5 | SAFE messages SHALL show a green banner with reassurance text. |

---

## 6. Non-Functional Requirements

| Property | Requirement |
|---|---|
| Performance | Inference < 500ms; app cold-start < 2s; model load < 1s on mid-range device |
| Privacy | Zero SMS content transmitted externally; all data stored on-device only |
| Battery | Background service uses minimal battery; no polling loops — event-driven only |
| Reliability | Auto-restart on boot via `BootReceiver`; service restarts if killed (`START_STICKY`) |
| Compatibility | Android 10 (API 29) to Android 14 (API 34); tested on stock AOSP and Samsung One UI |
| Security | No plain-text logging of SMS content; Room DB not exported; ProGuard-protected release build |
| Accessibility | Text contrast ratios meet WCAG AA; font sizes ≥ 11sp throughout |
| Maintainability | Model retrain via standalone `train_model.py`; new JSON drop-in replaces old model |
| Localization | Language detection is automatic; UI is in English; no additional locale configs needed |
| Storage | App size < 5MB; model asset 346KB; no external storage permissions required |

---

## 7. ML Model Specification

### 7.1 Training Data

| Property | Value |
|---|---|
| Dataset 1 | `bongo_scam.csv` — 1,508 Swahili SMS (1,000 scam / 508 safe) |
| Dataset 2 | `cleaned_dataset_en_fr.csv` — 5,572 messages each in English and French |
| Total (raw) | 12,652 messages across 3 languages |
| After balancing | 20,316 messages (scam class oversampled to match safe count) |
| Scam patterns | Mobile money fraud, prize scams, Freemason recruitment, loan fraud, impersonation |
| Safe patterns | Personal conversations, casual greetings, appointment messages, general updates |

### 7.2 Algorithm

| Component | Configuration |
|---|---|
| Vectorizer | TF-IDF · `sublinear_tf=True` · `ngram_range=(1,2)` · `max_features=5000` · `min_df=2` |
| Classifier | Logistic Regression · `C=2.0` · `max_iter=1000` · `class_weight='balanced'` |
| Inference | Pure Kotlin implementation — no ML framework dependency in the app |
| Model format | JSON: vocabulary map, IDF weights, LR coefficients and intercept |
| Model size | 346 KB (compresses to ~111 KB inside APK) |

### 7.3 Performance Metrics

| Metric | Precision | Recall | F1-Score | Support |
|---|---|---|---|---|
| Safe (class 0) | 0.99 | 0.99 | 0.99 | 2,032 |
| Scam (class 1) | 0.99 | 0.99 | 0.99 | 2,032 |
| **Accuracy** | | | **0.991** | 4,064 |
| Macro avg | 0.99 | 0.99 | 0.99 | 4,064 |

### 7.4 Smoke Test Results (All Passed ✅)

| Input | Language | Expected | Result | Confidence |
|---|---|---|---|---|
| "Pesa itume kwenye namba hii 0657538690" | 🇹🇿 Swahili | SCAM | ✅ SCAM | 97% |
| "Habari yako rafiki, tutaonana kesho" | 🇹🇿 Swahili | SAFE | ✅ SAFE | 87% |
| "Free entry WIN FA Cup final text to 87121" | 🇬🇧 English | SCAM | ✅ SCAM | 94% |
| "Hey are you coming to dinner tonight?" | 🇬🇧 English | SAFE | ✅ SAFE | 91% |
| "Félicitations vous avez gagné 1000 euros cliquez" | 🇫🇷 French | SCAM | ✅ SCAM | 88% |
| "Bonne journée, on se voit demain?" | 🇫🇷 French | SAFE | ✅ SAFE | 89% |
| "WINNER!! You have been selected claim prize call now" | 🇬🇧 English | SCAM | ✅ SCAM | 96% |
| "Ok I'll call you back in 5 minutes" | 🇬🇧 English | SAFE | ✅ SAFE | 93% |

---

## 8. System Architecture

### 8.1 Component Overview

| Component | Responsibility |
|---|---|
| `SmsReceiver` | `BroadcastReceiver` — intercepts `SMS_RECEIVED` intent, extracts sender and body, starts detection service |
| `BootReceiver` | `BroadcastReceiver` — listens for `BOOT_COMPLETED`, restarts foreground service after device reboot |
| `SmishingDetectionService` | `ForegroundService` — loads classifier, calls ContactResolver, runs inference, saves to DB, fires notifications |
| `SmishingClassifier` | Pure-Kotlin TF-IDF + Logistic Regression engine; loads `smishing_model.json` from assets on first use |
| `ContactResolver` | Queries Contacts content provider by phone number; returns display name or `null` |
| `AppDatabase` | Room persistence layer; stores `ScannedMessage` entities; provides `Flow`-based DAOs for live UI updates |
| `MainActivity` | Dashboard screen; `RecyclerView` with filter chips; stats header; integrates `MainViewModel` |
| `MainViewModel` | `AndroidViewModel`; exposes `LiveData` for filtered message lists, scam count, total count |
| `MessageAdapter` | `RecyclerView ListAdapter`; renders language flag, sender, badge, confidence, timestamp per card |
| `MessageDetailActivity` | Full analysis screen; shows sender/contact info, language, confidence bar, risk level, full message body |

### 8.2 Data Flow

```
Incoming SMS
     │
     ▼
SmsReceiver (priority 999 — runs before any other app)
     │
     ▼
SmishingDetectionService (ForegroundService)
     │
     ├── ContactResolver.resolveName()  ──► Contacts DB
     │
     └── SmishingClassifier.predict()
               │
               ├── TF-IDF vectorisation
               ├── Sigmoid scoring
               └── Language detection
                        │
              ┌─────────┴──────────┐
            SCAM                 SAFE
              │                    │
         🔴 High-priority     🟢 Low-priority
            Notification         Notification
              │                    │
              └────────┬───────────┘
                       ▼
                  Room Database
                       │
                       ▼
              MainActivity LiveData
              (auto-updates list)
```

### 8.3 Permissions

| Permission | Type | Purpose |
|---|---|---|
| `RECEIVE_SMS` | Required | Intercept incoming SMS broadcast |
| `READ_SMS` | Required | Read SMS body content for classification |
| `READ_CONTACTS` | Optional | Enable contact name resolution; gracefully degrades if denied |
| `POST_NOTIFICATIONS` | Required (API 33+) | Display scam and safe notifications |
| `FOREGROUND_SERVICE` | Required | Run persistent detection service |
| `FOREGROUND_SERVICE_DATA_SYNC` | Required (API 34+) | Declare foreground service type |
| `RECEIVE_BOOT_COMPLETED` | Required | Auto-restart protection after device reboot |

---

## 9. UI / UX Specifications

### 9.1 Design Principles

- **Clarity first** — scam/safe verdict must be immediately obvious at a glance
- **Color semantics** — red/amber always means danger; green always means safe
- **Minimal cognitive load** — no jargon; plain-language verdicts and risk labels
- **Progressive detail** — summary in list view, full analysis on tap
- **Persistent reassurance** — background protection status always visible in notification bar

### 9.2 Color Palette

| Token | Hex | Usage |
|---|---|---|
| Primary Navy | `#0D47A1` | App bar, headings, primary actions |
| Primary Dark | `#002171` | Status bar, stats strip, gradients |
| Accent Cyan | `#00BCD4` | Secondary highlights, focus states |
| Background | `#F0F4FF` | Screen background — subtle blue tint |
| Scam Red | `#C62828` | Scam badge, alert notifications, progress bar |
| Safe Green | `#2E7D32` | Safe badge, safe notifications, progress bar |
| Card Surface | `#FFFFFF` | Message cards, detail panels |
| Text Primary | `#0D1B2A` | Titles, sender names, body text |
| Text Secondary | `#3D5A80` | Previews, subtitles, timestamps |
| Text Hint | `#8DA9C4` | Labels, placeholders, secondary metadata |

### 9.3 App Icon

The SmishGuard icon features a **deep navy shield** with an embedded WiFi/signal arc motif representing SMS monitoring, overlaid with a **green checkmark** communicating safety and approval. The adaptive icon uses a navy gradient background with the shield foreground, rendering cleanly at all densities from `mdpi` to `xxxhdpi`. The icon communicates security, intelligence, and trust at a glance.

### 9.4 Screen Descriptions

#### Dashboard (MainActivity)
- Gradient header with toolbar title "SmishGuard"
- Stats bar: **Total Scanned** | **Blocked** | **🇹🇿🇬🇧🇫🇷** language indicator
- Filter chips: All Messages · ⚠ Scam · ✓ Safe
- Message cards showing: language flag, sender name/number, scam/safe badge, confidence %, timestamp, 2-line preview
- Swipe left to delete; tap to open detail
- Empty state: shield emoji with "SmishGuard Active" message

#### Message Detail (MessageDetailActivity)
- Verdict banner (red for scam, green for safe) with icon, verdict text, and safety advisory
- Risk level label: 🔴 Very High / 🟠 High / 🟡 Medium / 🟢 No Threat
- Confidence card with progress bar and percentage
- Sender card: contact name (bold), subtitle with number and contact status, received timestamp, detected language with flag
- Message content card with full SMS body

---

## 10. Acceptance Criteria

| ID | Criterion | Expected Result | Priority |
|---|---|---|---|
| AC-01 | Swahili scam SMS correctly classified | SCAM label, ≥90% confidence | 🔴 P0 |
| AC-02 | English scam SMS correctly classified | SCAM label, ≥85% confidence | 🔴 P0 |
| AC-03 | French scam SMS correctly classified | SCAM label, ≥85% confidence | 🔴 P0 |
| AC-04 | Legitimate SMS correctly classified | SAFE label, green notification shown | 🔴 P0 |
| AC-05 | Scam notification appears within 3 seconds | High-priority heads-up notification displayed | 🔴 P0 |
| AC-06 | Saved contact shows name not number | "Received from [Name]" in detail view | 🔴 P0 |
| AC-07 | Unknown sender shows raw number | "not in contacts" subtitle displayed | 🔴 P0 |
| AC-08 | App works after device reboot | Service resumes; next SMS is scanned | 🟠 P1 |
| AC-09 | Filter tabs show correct subsets | Scam tab shows only scam messages | 🟠 P1 |
| AC-10 | Swipe-to-delete removes message | Message removed from list and Room DB | 🟠 P1 |
| AC-11 | Stats update in real time | Counts increment as messages arrive | 🟠 P1 |
| AC-12 | App functions with contacts permission denied | Falls back to raw number display gracefully | 🟠 P1 |
| AC-13 | Language badge is correct | French SMS shows 🇫🇷 flag emoji | 🟡 P2 |
| AC-14 | Risk label matches confidence percentage | ≥90% confidence shows "Very High Risk" in red | 🟡 P2 |
| AC-15 | No crash on empty or very short message body | Graceful safe prediction returned | 🟡 P2 |

---

## 11. Risks & Mitigations

| Risk | Mitigation |
|---|---|
| **Model drift over time** — smishing patterns evolve | Retrain quarterly using `train_model.py` with newly collected samples; issue app update with updated model asset |
| **Android SMS permission changes** — Google may restrict SMS access in future API levels | Monitor Android developer blog; add fallback notification advising manual verification if permission is revoked |
| **False positive rate** — legitimate money-related messages may be flagged | Classification threshold tunable; user can review full message in detail screen before acting |
| **Class imbalance in English/French dataset** | Handled via oversampling to balance classes; monitor per-language F1 in regression testing |
| **Contact permission denial** | Gracefully falls back to raw number display; no functionality loss beyond name resolution |
| **OEM SMS broadcast throttling** — Xiaomi, Huawei, and some Samsung devices throttle background broadcasts | Document known exceptions; advise users to whitelist SmishGuard in device battery/autostart settings |
| **Large vocabulary memory footprint** — 5,000-feature model occupies ~4MB at runtime | Acceptable on modern Android (2GB+ RAM devices); model is GC'd when service is destroyed; profile on low-end devices in testing |

---

## 12. Future Roadmap

### v2.1 — Near Term
- Add Portuguese and Arabic language support
- In-app feedback mechanism: "Report false positive / false negative"
- Export scan history to CSV for research and audit purposes
- Dark mode support

### v3.0 — Medium Term
- On-device model fine-tuning using anonymised user feedback (federated learning approach)
- URL analysis within SMS — flag known phishing domains without leaving the device
- WhatsApp Business message analysis (where OS APIs permit)
- Trusted senders whitelist — mark specific contacts as always-safe

### v4.0 — Long Term
- Transformer-based multilingual model (DistilBERT) quantised to TFLite for higher accuracy on complex messages
- Cross-device sync of scan history via end-to-end encrypted cloud backup
- Enterprise MDM integration for organisational deployment
- Google Play Store publication with full security audit certification

---

## 13. Glossary

| Term | Definition |
|---|---|
| **Smishing** | SMS phishing — fraudulent text messages designed to steal money or personal information |
| **TF-IDF** | Term Frequency–Inverse Document Frequency — a statistical method for text vectorisation that weights terms by importance across a corpus |
| **Logistic Regression** | Binary classification algorithm that outputs a probability score between 0 and 1 |
| **Foreground Service** | Android service that runs persistently with a visible notification; cannot be killed by OS memory management |
| **BroadcastReceiver** | Android component that receives system-wide events such as incoming SMS or device boot |
| **Room** | Android Jetpack persistence library providing a type-safe SQLite abstraction layer |
| **LiveData** | Lifecycle-aware observable data holder that auto-updates the UI when the underlying database changes |
| **kapt** | Kotlin Annotation Processing Tool — required for Room code generation in Kotlin-based Android projects |
| **AGP** | Android Gradle Plugin — the build system toolchain for Android projects |
| **MPESA / Airtel Money** | Mobile money transfer services widely used across East Africa; frequent targets of smishing attacks |
| **Adaptive Icon** | Android icon format with separate foreground and background layers, allowing launchers to apply different shapes |
| **ContactResolver** | Custom utility class in SmishGuard that queries Android's `ContactsContract` content provider to map phone numbers to saved names |
| **Oversampling** | Technique to balance a training dataset by duplicating minority class samples — used here to equalise scam and safe classes |
| **ngram** | Contiguous sequence of n tokens from a text — bigrams (n=2) capture two-word phrases for richer feature extraction |

---

*SmishGuard PRD v2.0 · Confidential · April 2026*
