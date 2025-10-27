# Diff Analyzer
## ```Bartosz Dźwigała```
A desktop application built with Kotlin Multiplatform for analyzing code changes using local LLMs as a recruitment task for Jetbrains Internships 2025-2026



## Overview

Diff Analyzer is a user-friendly tool designed to analyze differences in C# code snippets. It compares current code against a base version, generates a diff, and sends it to  local LLMs (Ollama) to provide intelligent feedback on code changes. The app features a clean, intuitive UI with syntax highlighting and an optional "Mario Mode".



## How to Run

### Prerequisites
- JDK 17 or later
- Ollama installed and running locally (with Llama 3.2 model)
- Gradle

### Steps
1. Clone the repository.
2. Ensure Ollama is running: `ollama serve`
3. Pull the required model: `ollama pull llama3.2`
4. Run the application:
   - On macOS/Linux: `./gradlew :composeApp:run`
   - On Windows: `.\gradlew.bat :composeApp:run`

The app will launch a desktop window for code analysis.

## Usage

1. **Writing Code**: Enter your C# code in the main text field. The editor provides syntax highlighting for better readability.

2. **Analyze Changes**: Click the "Analyze Changes" button to compare the current code with the base version and generate a diff. This opens a popup with the analysis.

3. **Forming a Prompt**:
   - **Save Changes**: In the popup, click "Save" to update the base code without sending to AI.
   - **Edit Prompt**: Modify the generated prompt in the left panel. Toggle "Mario Mode" if you want :)

4. **Send to AI**: Click "Send to AI" to submit the prompt to the local LLM. This automatically saves the current code as the new base and displays the response in the right panel.

## Implementation

- **Language & Framework**: Kotlin Multiplatform with Compose for cross-platform UI.
- **Diff Analysis**: Custom `DiffAnalyzer` class performs line-by-line comparison.
- **LLM Integration**: Uses the `ai.koog:koog-agents` library to connect to Ollama.
- **UI Features**: Syntax highlighting for C#, scrollable text fields and modern UI
- **Architecture**: App structure and UI (`App.kt`), diff logic (`DiffAnalyzer.kt`), and LLM client (`LLMClient.kt`).

## Forming a Prompt

The app automatically constructs prompts for the LLM based on the generated diff:
- Base prompt: Analyzes code diff, checks correctness, suggests improvements, and notes additions/deletions.
- Notation: `+` for added lines, `-` for deleted lines, with proper spacing.
- Optional Mario Mode: Appends instructions for responses in the style of Mario from Nintendo games, adding a fun, creative twist.

Prompts are editable in the UI before sending to the LLM.
## Gallery
![Screenshot](screenshot2.png)
![Screenshot](screenshot.png)

- ```Bartosz Dźwigała 2025```