# Student Task Planner

A native Android application that helps students organize their academic workload, manage deadlines, track task completion, and interact with their tasks through an AI assistant. The project also includes a Flutter-based GPA Calculator integrated into the Android application through Flutter Add-to-App.

## Project Overview

Student Task Planner was developed in two phases:

- **Phase I – Task Management:** Build the core Android application for creating, organizing, updating, completing, deleting, and sharing academic tasks.
- **Phase II – AI Agent and Flutter Integration:** Extend the application with an AI assistant that performs task-management actions through function calling, and integrate a Flutter GPA Calculator into the Android app.

The application uses a local Room database to persist task information on the device.

## Team Members

- Kareem Ehab — 2023170437
- Mohamed Moamn — 2023170517
- Mohamed Ehab — 2022170343
- Mohamed Khaled — 2023170491
- Youssef Walid — 2023170752

## Features

### Phase I – Core Task Management

- Create academic tasks with a title, course, description, and due date.
- Edit and delete existing tasks.
- Mark tasks as completed.
- Display pending, completed, and overdue task states.
- Filter tasks according to their status.
- Persist task data locally using Room.
- Support light and dark themes.
- Share task information using Android sharing intents.
- Display task information through an XML-based task-information panel hosted within a Jetpack Compose screen.

### Phase II – AI Assistant and Flutter GPA Calculator

#### AI Assistant

The application includes an AI-powered assistant that understands natural-language requests and interacts with the task-management layer using function calling.

Supported operations:

- **Add a task:** Create a task using information provided by the user.
- **Complete a task:** Find a task by its title and mark it as completed.
- **Delete a task:** Find a task by its title and delete it.
- **List pending tasks:** Retrieve tasks that have not been completed.

Gemini interprets the user's request and determines which tool should be called. The Android application executes the operation through `TaskRepository` and returns the result to the model.

The assistant also receives the current date, time, and time-zone context to help interpret relative expressions such as "tomorrow at 6 PM".

#### Flutter GPA Calculator

The project includes a GPA Calculator developed with Flutter and Dart.

Its features include:

- Add and remove course entries.
- Enter course information, including credit hours and grades.
- Calculate GPA based on the entered courses.
- Open the Flutter experience from the native Android application through Flutter Add-to-App.

## Technologies and Tools

| Technology / Tool | Purpose |
|---|---|
| Kotlin | Main Android application language |
| Jetpack Compose | Declarative Android user interface |
| Material 3 | Android UI components and theming |
| Android SDK | Android application platform |
| Room | Local database persistence |
| SQLite | Local database engine used by Room |
| MVVM | Separation of UI, state, and application logic |
| ViewModel | Manage and expose UI state |
| Kotlin Coroutines | Asynchronous operations |
| StateFlow | Observable application and UI state |
| Navigation Compose | Navigation between Android screens |
| Android Intents | Sharing task information and launching activities |
| XML | Task-information panel hosted in a Compose screen |
| OkHttp | HTTP communication with the Gemini API |
| Gemini API | Natural-language understanding and function calling |
| Flutter | Cross-platform UI module for the GPA Calculator |
| Dart | Flutter module programming language |
| Gradle | Android build configuration and Flutter module integration |
| JUnit / Mockito / Espresso | Testing tools, where implemented in the project |

## Application Architecture

The Android application follows the **Model–View–ViewModel (MVVM)** architectural pattern.

- **Model / Data layer:** Contains task data models and the repository responsible for accessing task data.
- **View layer:** Contains Jetpack Compose screens that display information and receive user interactions.
- **ViewModel layer:** Holds screen-related state and coordinates UI actions with the data layer.

Room provides local persistence. The UI observes data and state exposed by ViewModels, while repositories provide a consistent interface for task operations.

### AI Agent Workflow

1. The user enters a natural-language request in the Agent screen.
2. `AgentViewModel` sends the request and relevant date/time context to the Gemini API client.
3. Gemini responds with text or requests one of the available function-calling tools.
4. `AgentToolExecutor` executes the requested operation through `TaskRepository`.
5. The tool result is sent back to Gemini when another model response is required.
6. The assistant displays the resulting response in the conversation UI.

The available tools are:

| Tool | Responsibility |
|---|---|
| `add_task` | Add a new task |
| `complete_task` | Mark a matching task as completed |
| `delete_task` | Delete a matching task |
| `get_pending_tasks` | Retrieve all pending tasks |

Task lookup handles title matches and can report ambiguous matches rather than silently choosing between multiple possible tasks.

## Local Data Storage

Room is used to store task information locally on the device. This allows the application to retain task data between app sessions without requiring a remote database for core task management.

The repository acts as the access point for task operations, keeping database details separate from the UI and AI assistant.

## Flutter Add-to-App

The GPA Calculator is implemented as a Flutter module and connected to the native Android application using Flutter Add-to-App.

This approach combines native Android screens and functionality built with Kotlin and Jetpack Compose with a Flutter screen built using Dart. The Android application launches the Flutter experience through the Flutter Android integration.

## Project Structure

The project is organized by application responsibilities and features. The exact files may evolve as the team integrates the final implementation.

```text
StudentTaskPlanner/
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── .../
│           │       ├── data/
│           │       ├── features/
│           │       │   ├── agent/
│           │       │   ├── task/
│           │       │   └── ...
│           │       └── navigation/
│           └── res/
├── flutter_module/
│   ├── lib/
│   │   ├── models/
│   │   ├── screens/
│   │   ├── theme/
│   │   └── ...
│   ├── test/
│   ├── pubspec.yaml
│   └── README.md
├── settings.gradle.kts
└── README.md
```

## Testing

Testing can include:

- Unit tests for task-related ViewModels and repository behavior.
- Mockito-based tests using a mocked task data-access component.
- Espresso UI tests for key user interactions.
- Flutter tests for GPA calculation logic and Flutter widgets.

Only tests present in the final repository and successfully executed should be reported as completed.

## Project Goals

- Provide students with a simple way to manage academic tasks and deadlines.
- Keep task information available through local persistence.
- Reduce manual task-management steps using natural-language AI interaction.
- Demonstrate function calling by connecting an LLM to real application operations.
- Demonstrate interoperability between native Android and Flutter through Add-to-App.

