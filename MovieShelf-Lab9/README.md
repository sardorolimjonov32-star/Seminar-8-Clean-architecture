# MovieShelf — Laboratory Work 9

Android Kotlin project demonstrating Clean Architecture with Presentation, Domain and Data layers.

## Open in Android Studio
1. Extract the ZIP.
2. Android Studio → Open → select the `MovieShelf-Lab9` folder.
3. Wait for Gradle sync. Use JDK 17 if Android Studio asks.
4. Run the `app` configuration on an API 24+ emulator or phone.

## Included
- Data sources: fake remote source and SharedPreferences local source
- Repository with cache fallback and favorite handling
- Pure Kotlin `domain` module with repository interface and use cases
- Compose UI, ViewModel, offline switch and favorites filter
- Four UI previews
- Unit tests for use cases and repository

## Run unit tests
In Android Studio, right-click `app/src/test` → Run Tests.

## GitHub
Create a new repository named `Seminar-6-Clean-Architecture` (or the name your teacher specifies), then upload the contents of this project folder. Do not upload `.gradle/`, `build/`, or `local.properties`.

## Notes
The project is a starter implementation of the lab. Run Gradle sync, build and tests in your Android Studio environment before submitting. The final lab also asks you to demonstrate the architecture in the IDE and inspect Logcat; follow those manual checkpoints in the assignment.
