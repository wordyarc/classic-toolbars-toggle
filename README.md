# Classic Toolbars Toggle

An IntelliJ Platform plugin that brings back the classic **Tool Windows** toggle in the New UI:
a single control that shows or hides the Tool Window bars, mirroring the behavior of the legacy
`ToolWindowsWidget`.

The plugin does not create new Tool Windows or replace the side panels — it only restores the
control over their visibility.

See [AGENTS.md](./AGENTS.md) for the design notes and platform research behind the implementation.

## Requirements

- Kotlin 2.4.10
- JDK 25
- IntelliJ Platform 2026.2

## Building

```bash
./gradlew build
```

## Running

Use the predefined *Run/Debug configurations* in the `.run` directory, or run the Gradle tasks
directly:

| Task                    | Description                                              |
|-------------------------|---------------------------------------------------------|
| `./gradlew runIde`      | Launches a sandbox IDE with the plugin installed.       |
| `./gradlew check`       | Runs the test suite.                                    |
| `./gradlew verifyPlugin`| Checks plugin compatibility against the target IDE.     |

## Useful links

- [IntelliJ Platform SDK](https://plugins.jetbrains.com/docs/intellij)
- [IntelliJ Platform Gradle Plugin](https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html)
