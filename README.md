# Interview Coach

A new Android app built with Kotlin and Jetpack Compose. The project is independent
of the earlier interview app. It uses the application ID
`dev.interviewcoach.app`.

## Code by module

| Module | Source |
| --- | --- |
| App entry and navigation | [MainActivity.kt](app/src/main/java/dev/interviewcoach/app/MainActivity.kt) |
| Design and shared controls | [CoachDesign.kt](app/src/main/java/dev/interviewcoach/app/ui/CoachDesign.kt) |
| Home | [HomeScreen.kt](app/src/main/java/dev/interviewcoach/app/ui/HomeScreen.kt) |
| Practice and feedback UI | [PracticeScreen.kt](app/src/main/java/dev/interviewcoach/app/ui/PracticeScreen.kt) |
| History and settings UI | [HistoryScreen.kt](app/src/main/java/dev/interviewcoach/app/ui/HistoryScreen.kt) |
| Data models | [CoachModels.kt](app/src/main/java/dev/interviewcoach/app/core/CoachModels.kt) |
| Answer feedback | [AnswerCoach.kt](app/src/main/java/dev/interviewcoach/app/core/AnswerCoach.kt) |
| Offline question library | [OfflineQuestions.kt](app/src/main/java/dev/interviewcoach/app/core/OfflineQuestions.kt) |
| Local history | [PracticeHistory.kt](app/src/main/java/dev/interviewcoach/app/data/PracticeHistory.kt) |
| Firebase question library | [FirebaseQuestions.kt](app/src/main/java/dev/interviewcoach/app/data/FirebaseQuestions.kt) |
| App logo | [coach_logo.xml](app/src/main/res/drawable/coach_logo.xml) |
| Unit tests | [AnswerCoachTest.kt](app/src/test/java/dev/interviewcoach/app/core/AnswerCoachTest.kt), [OfflineQuestionsTest.kt](app/src/test/java/dev/interviewcoach/app/core/OfflineQuestionsTest.kt) |
| UI test | [HomeScreenTest.kt](app/src/androidTest/java/dev/interviewcoach/app/HomeScreenTest.kt) |

## Firebase

Register an Android app with package name `dev.interviewcoach.app` in your
Firebase project. Place its downloaded `google-services.json` in `app/` and
rebuild. The Gradle plugin is applied when that file exists.

The app reads the Firestore collection `practice_questions`. Each document
can contain these string fields

- `role` matching a role shown in practice setup
- `level` matching a level shown in practice setup
- `type` matching a question type shown in practice setup
- `text` containing the question
- `tip` containing optional guidance

The app uses the offline library if Firebase is unavailable or no matching
questions are found. Answers and history stay on the device. Cloud access needs
an actual configured Firebase project and matching documents.

## Build and test

Open this folder in Android Studio. Use JDK 17 or later and Android SDK 35.
From PowerShell in the project folder, run

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

For the Compose UI test, connect an Android device or start an emulator and run

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

The feedback score uses simple text checks for context, personal action, result,
detail and length. It is a practice aid and does not assess job suitability.

## Free access

All Android features are available without credits or subscriptions. Cloud AI requires an internet connection and a configured Firebase AI service. Provider usage may incur costs for the app operator. Legacy billing files are retained for reference and are unused by the Android app.

## Legacy Razorpay subscriptions

The legacy Razorpay backend and plan records remain in the project for future
use. The Android app does not display its prices or start checkout.

### Backend setup

The billing backend is in `billing-functions/` and uses Firebase callable
functions in `asia-south1`. It has not been deployed automatically. The project
owner needs a Firebase project with Cloud Functions available and a Razorpay
account with Subscriptions enabled. Create the nine INR plans matching the
prices and periods in `plans.json`. The backend expects these runtime values
from the deployment environment:

- `RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET`
- `RAZORPAY_PLAN_BASIC_WEEKLY`, `RAZORPAY_PLAN_BASIC_MONTHLY`, `RAZORPAY_PLAN_BASIC_YEARLY`
- `RAZORPAY_PLAN_STANDARD_WEEKLY`, `RAZORPAY_PLAN_STANDARD_MONTHLY`, `RAZORPAY_PLAN_STANDARD_YEARLY`
- `RAZORPAY_PLAN_PREMIUM_WEEKLY`, `RAZORPAY_PLAN_PREMIUM_MONTHLY`, `RAZORPAY_PLAN_PREMIUM_YEARLY`

Keep payment credentials in the backend's managed environment. They do not
belong in the Android app or source files. After installing the backend
dependencies and selecting the intended Firebase project, deploy the billing
functions with `firebase deploy --config firebase.billing.json --only functions:coach-billing`.
Use Razorpay test mode for an end-to-end checkout and cancellation check before
accepting live payments. Firebase Functions deployment may require a billing
plan. Google Play distribution has separate billing requirements for digital
features, including applicable alternative billing program requirements.

Run backend policy tests from `billing-functions/` with `npm test`.
The tests cover plan selection, subscription states and weekly allowances.
