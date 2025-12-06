# Overview

As a mobile developer, most of the opportunities I receive on LinkedIn are related to Kotlin and native Android development. 
My professional experience, however, has been primarily in Flutter and React Native. 
For that reason, I decided to build this project as my first real exploration into Kotlin.
My goal was to expand my technical range, understand how Android works at a native level, and compare Kotlin’s syntax and structure with the frameworks I already use.
The software I wrote is a simple vocabulary-training app built entirely with Kotlin + Jetpack Compose.
It displays word cards that can be flipped to show translations and example sentences. Even though it’s a small project, it allowed me to explore core parts of the language and ecosystem: state management, UI composition, JSON loading, project structure, Gradle configuration, and component architecture.

[Software Demo Video](https://www.loom.com/share/6158bb72fd1f4cb880f017d5382241f2)

# Development Environment

Tools Used

Android Studio Ladybug

Android SDK 34

Kotlin 2.x

Jetpack Compose for UI

Moshi for JSON parsing and serialization

Language and Framework Notes

Because this is my first Kotlin project, I paid close attention to how Kotlin compares to Flutter (Dart) and React Native (JavaScript/TypeScript). Some things that stood out:

Structured language with a declarative feel
Kotlin’s structure, especially when paired with Jetpack Compose, reminded me of Flutter’s declarative syntax, but with the strictness and robustness of a compiled language.

Performance
The app loads slightly faster than Flutter and significantly faster than React Native, which makes sense given that it runs natively on the JVM/ART.

Dependency challenges
While configuration seems simple at first glance, I ran into a dependency issue just trying to load JSON. It took two days of debugging with the official serialization plugin, and in the end switching to Moshi solved the problem in minutes.

Project structure
Android projects revolve primarily around the app/ module. Everything lives there: Gradle configuration, resources, assets, and Kotlin packages.
Package names reflect folder structure—every dot (com.example.app) becomes a folder level.

Kotlin syntax observations

Functions are declared with fun, often supporting default parameters.

Data models commonly use data class, which automatically generates equals, hashCode, and copy functions.

Jetpack Compose uses composable functions (@Composable) as the building blocks of UI, similar to Flutter widgets.

Layout primitives use components like Box, Row, and Column.

UI behavior is controlled through state, typically using mutableStateOf, remember, or a ViewModel.

This project helped me understand how composables, modifiers, animations, and state handle UI flow in Kotlin.

# Useful Websites

{Make a list of websites that you found helpful in this project}

[Android Developers – Jetpack Compose] (https://developer.android.com/compose)

[Kotlin Language Documentation] (https://kotlinlang.org/docs/home.html)

[Moshi JSON Library] (https://github.com/square/moshi)

[Gradle Documentation] (https://docs.gradle.org/current/userguide/userguide.html)

# Future Work

{Make a list of things that you need to fix, improve, and add in the future.}

Add more lesson modes and interactive exercises

Improve the card animations and transition effects

Include progress tracking and streak logic

Implement user storage using Room or DataStore

Expand JSON structure to support larger vocabulary sets