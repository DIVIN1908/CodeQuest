package com.example.codequest.data.local.seed

import com.example.codequest.data.local.dao.CodeQuestDao
import com.example.codequest.data.local.entity.*

object InitialDataSeeder {

    suspend fun seedIfEmpty(dao: CodeQuestDao) {
        if (dao.getUserProfile() == null) {
            dao.insertOrUpdateUser(
                UserEntity(
                    uid = "local_user",
                    displayName = "Code Adventurer",
                    avatarUrl = "",
                    totalXp = 240,
                    coins = 150,
                    level = 3,
                    dailyStreak = 4,
                    lastActiveDate = "2026-03-30",
                    activeTrackId = "python"
                )
            )
        }

        val existingTopics = dao.getTopicsForTrack("python")
        if (existingTopics.isEmpty()) {
            val topics = createTopics()
            dao.insertTopics(topics)
            val lessons = createLessons()
            dao.insertLessons(lessons)
            val questions = createQuestions()
            dao.insertQuestions(questions)
            val achievements = createAchievements()
            dao.insertAchievements(achievements)
        }
    }

    private fun createTopics(): List<TopicEntity> {
        val list = mutableListOf<TopicEntity>()

        // Python Roadmap
        list.add(TopicEntity("py_t1", "python", "Introduction to Python", "Basics, syntax, and printing output", 1, "BEGINNER", true))
        list.add(TopicEntity("py_t2", "python", "Variables & Data Types", "Integers, strings, floats, and booleans", 2, "BEGINNER", true))
        list.add(TopicEntity("py_t3", "python", "Conditionals & Logic", "If statements, comparisons, logical operators", 3, "BEGINNER", false))
        list.add(TopicEntity("py_t4", "python", "Loops & Iteration", "For and while loops", 4, "INTERMEDIATE", false))
        list.add(TopicEntity("py_t5", "python", "Lists & Functions", "Data structures and reusable code blocks", 5, "INTERMEDIATE", false))

        // Kotlin Roadmap
        list.add(TopicEntity("kt_t1", "kotlin", "Kotlin Foundations", "Main function, val vs var, printing", 1, "BEGINNER", true))
        list.add(TopicEntity("kt_t2", "kotlin", "Control Flow", "When expressions and range loops", 2, "BEGINNER", false))
        list.add(TopicEntity("kt_t3", "kotlin", "Functions & Lambdas", "First-class functions and higher order helpers", 3, "INTERMEDIATE", false))

        // Java Roadmap
        list.add(TopicEntity("ja_t1", "java", "Introduction to Java", "JVM, Class structure, public static void main", 1, "BEGINNER", false))
        list.add(TopicEntity("ja_t2", "java", "Variables & Operators", "Primitive types and arithmetics", 2, "BEGINNER", false))
        list.add(TopicEntity("ja_t3", "java", "OOP Concepts", "Classes, objects, inheritance and interfaces", 3, "INTERMEDIATE", false))

        // C Roadmap
        list.add(TopicEntity("c_t1", "c", "Getting Started with C", "Includes, main function, and printf", 1, "BEGINNER", false))
        list.add(TopicEntity("c_t2", "c", "Pointers & Memory", "Memory addresses, dereferencing, arrays", 2, "ADVANCED", false))

        // C++ Roadmap
        list.add(TopicEntity("cpp_t1", "cpp", "C++ Fundamentals", "std::cout, namespace, and basic inputs", 1, "BEGINNER", false))
        list.add(TopicEntity("cpp_t2", "cpp", "References & STL", "Vectors, maps, and smart pointers", 2, "INTERMEDIATE", false))

        // Go Roadmap
        list.add(TopicEntity("go_t1", "go", "Go Basics", "Packages, imports, fmt.Println", 1, "BEGINNER", false))
        list.add(TopicEntity("go_t2", "go", "Goroutines & Channels", "Concurrency constructs in Go", 2, "ADVANCED", false))

        // JavaScript Roadmap
        list.add(TopicEntity("js_t1", "js", "JavaScript Essentials", "console.log, let vs const, arrow functions", 1, "BEGINNER", false))
        list.add(TopicEntity("js_t2", "js", "Async JS & Promises", "Async/await, fetch API, event loop", 2, "INTERMEDIATE", false))

        // SQL Roadmap
        list.add(TopicEntity("sql_t1", "sql", "SQL Queries", "SELECT, WHERE, ORDER BY, GROUP BY", 1, "BEGINNER", false))
        list.add(TopicEntity("sql_t2", "sql", "Joins & Aggregation", "INNER JOIN, LEFT JOIN, SUM, COUNT", 2, "INTERMEDIATE", false))

        return list
    }

    private fun createLessons(): List<LessonEntity> {
        return listOf(
            LessonEntity(
                id = "py_l1",
                topicId = "py_t1",
                title = "Your First Python Program",
                explanation = "In Python, outputting text to the screen is straightforward. The print() function outputs whatever message or evaluation you place inside its parentheses.",
                codeExample = "print(\"Hello, CodeQuest!\")\nprint(5 + 3)",
                realWorldExample = "Command-line utilities and logging frameworks use print statements to show progress and output results to users.",
                summary = "Use print() to display output. Text must be surrounded by quotes.",
                orderIndex = 1,
                isCompleted = true
            ),
            LessonEntity(
                id = "py_l2",
                topicId = "py_t2",
                title = "Variables & Values",
                explanation = "Variables store values so you can reference and modify them later. Python automatically detects the variable type.",
                codeExample = "score = 100\nplayer_name = \"Alex\"\nis_active = True\nprint(f\"{player_name} score: {score}\")",
                realWorldExample = "Game stats like health points, current level, and active status are stored as variables.",
                summary = "Create variables by assigning values with '='. Python handles types dynamically.",
                orderIndex = 1,
                isCompleted = true
            ),
            LessonEntity(
                id = "kt_l1",
                topicId = "kt_t1",
                title = "Kotlin Basics & Immutability",
                explanation = "Kotlin emphasizes safety. Use 'val' for read-only variables (constants) and 'var' for mutable variables.",
                codeExample = "val appName = \"CodeQuest\"\nvar level = 1\nlevel += 1\nprintln(\"\$appName Level: \$level\")",
                realWorldExample = "In Android apps, fixed configurations use 'val', while UI state variables use 'var'.",
                summary = "Prefer 'val' over 'var' whenever possible for predictable code.",
                orderIndex = 1,
                isCompleted = false
            ),
            LessonEntity(
                id = "ja_l1",
                topicId = "ja_t1",
                title = "Java Entry Point & Output",
                explanation = "Every standalone Java program requires a main method inside a public class structure.",
                codeExample = "public class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello, Java!\");\n    }\n}",
                realWorldExample = "Backend web applications built with Spring Boot initialize inside a main entry point.",
                summary = "Java programs execute starting from public static void main(String[] args).",
                orderIndex = 1,
                isCompleted = false
            )
        )
    }

    private fun createQuestions(): List<QuestionEntity> {
        return listOf(
            // Predict Output Questions
            QuestionEntity(
                id = "q_predict_1",
                topicId = "py_t4",
                trackId = "python",
                modeType = "predict_output",
                difficulty = "BEGINNER",
                title = "For Loop Range Output",
                codeSnippet = "for i in range(3):\n    print(i, end=\" \")",
                optionsJson = "[\"0 1 2\", \"1 2 3\", \"0 1 2 3\", \"Error\"]",
                correctAnswerIndex = 0,
                hint = "range(n) starts from 0 up to n-1.",
                explanation = "range(3) yields 0, 1, and 2. The upper bound is non-inclusive."
            ),
            QuestionEntity(
                id = "q_predict_2",
                topicId = "kt_t2",
                trackId = "kotlin",
                modeType = "predict_output",
                difficulty = "BEGINNER",
                title = "Kotlin String Templates",
                codeSnippet = "val x = 10\nval y = 20\nprintln(\"Sum is \${x + y}\")",
                optionsJson = "[\"Sum is 30\", \"Sum is 1020\", \"Sum is \\\${x + y}\", \"Syntax Error\"]",
                correctAnswerIndex = 0,
                hint = "\${} evaluates expression inside quotes.",
                explanation = "In Kotlin, \${x + y} evaluates the addition inside the string template, yielding 30."
            ),

            // Debugging Questions
            QuestionEntity(
                id = "q_debug_1",
                topicId = "py_t3",
                trackId = "python",
                modeType = "debugging",
                difficulty = "BEGINNER",
                title = "Fix Comparison Operator",
                codeSnippet = "x = 5\nif x = 5:\n    print(\"Equal\")",
                optionsJson = "[\"Use == instead of = for comparison\", \"Add quotes around 5\", \"Change print to echo\", \"Indent if statement\"]",
                correctAnswerIndex = 0,
                correctCodeSolution = "x = 5\nif x == 5:\n    print(\"Equal\")",
                hint = "= is assignment, == is comparison.",
                explanation = "In Python, single '=' is used for variable assignment. Equality checks require '=='."
            ),

            // Code Puzzle Questions
            QuestionEntity(
                id = "q_puzzle_1",
                topicId = "py_t5",
                trackId = "python",
                modeType = "code_puzzle",
                difficulty = "INTERMEDIATE",
                title = "Assemble Python Function",
                codeSnippet = "Reorder the blocks to create a function that returns the square of a number.",
                scrambledLinesJson = "[\"return n * n\", \"def square(n):\", \"print(square(4))\"]",
                correctLineOrderJson = "[1, 0, 2]",
                hint = "Define function first, return value inside, then call function.",
                explanation = "Functions in Python must be defined before invocation."
            ),

            // Fill Missing Code Questions
            QuestionEntity(
                id = "q_fill_1",
                topicId = "ja_t2",
                trackId = "java",
                modeType = "fill_missing",
                difficulty = "BEGINNER",
                title = "Declare Integer Variable",
                codeSnippet = "___ score = 100;\nSystem.out.println(score);",
                optionsJson = "[\"int\", \"var\", \"num\", \"integer\"]",
                correctAnswerIndex = 0,
                correctCodeSolution = "int score = 100;\nSystem.out.println(score);",
                missingCodeBlanksJson = "[\"int\"]",
                hint = "Primitive type for whole numbers in Java.",
                explanation = "'int' is the standard Java primitive data type for integers."
            ),

            // Find The Bug Questions
            QuestionEntity(
                id = "q_bug_1",
                topicId = "c_t1",
                trackId = "c",
                modeType = "find_bug",
                difficulty = "INTERMEDIATE",
                title = "Missing Semicolon Bug",
                codeSnippet = "1: #include <stdio.h>\n2: int main() {\n3:     printf(\"Hello World\")\n4:     return 0;\n5: }",
                bugLineNumber = 3,
                optionsJson = "[\"Line 1\", \"Line 2\", \"Line 3: Missing semicolon ;\", \"Line 4\"]",
                correctAnswerIndex = 2,
                hint = "C statements must terminate with a semicolon.",
                explanation = "Line 3 is missing a terminating semicolon after printf statement."
            ),

            // Concept Battle Questions
            QuestionEntity(
                id = "q_battle_1",
                topicId = "sql_t1",
                trackId = "sql",
                modeType = "concept_battle",
                difficulty = "BEGINNER",
                title = "SQL Command for Data Retrieval",
                codeSnippet = "Which SQL clause is used to retrieve rows from a table?",
                optionsJson = "[\"SELECT\", \"GET\", \"FETCH\", \"PULL\"]",
                correctAnswerIndex = 0,
                hint = "Standard DQL command.",
                explanation = "SELECT is used to query and retrieve data from SQL tables."
            ),

            // Daily Mission Questions
            QuestionEntity(
                id = "q_daily_1",
                topicId = "go_t1",
                trackId = "go",
                modeType = "daily_mission",
                difficulty = "BEGINNER",
                title = "Go Package Entry",
                codeSnippet = "package main\n\nfunc main() {\n    // Print Hello Go\n}",
                optionsJson = "[\"fmt.Println(\\\"Hello Go\\\")\", \"System.out.print(\\\"Hello Go\\\")\", \"print(\\\"Hello Go\\\")\", \"console.log(\\\"Hello Go\\\")\"]",
                correctAnswerIndex = 0,
                hint = "Go fmt package handles formatting and printing.",
                explanation = "fmt.Println from the 'fmt' package is the standard way to print output in Go."
            )
        )
    }

    private fun createAchievements(): List<AchievementEntity> {
        return listOf(
            AchievementEntity("ach_1", "First Code Quest", "Complete your first lesson", "🌟", 10, true, "2026-03-25"),
            AchievementEntity("ach_2", "Output Oracle", "Solve 5 Predict Output challenges", "👁", 50, true, "2026-03-28"),
            AchievementEntity("ach_3", "Bug Squasher", "Identify & fix 5 code bugs", "🐛", 100, false),
            AchievementEntity("ach_4", "Puzzle Master", "Complete 5 code order puzzles", "🧩", 150, false),
            AchievementEntity("ach_5", "Streak Flame", "Maintain a 7-day learning streak", "🔥", 200, false),
            AchievementEntity("ach_6", "Compiler Cadet", "Run custom code in the Playground", "💻", 50, true, "2026-03-29"),
            AchievementEntity("ach_7", "Polyglot Programmer", "Try 3 different programming tracks", "🌐", 300, false)
        )
    }
}
