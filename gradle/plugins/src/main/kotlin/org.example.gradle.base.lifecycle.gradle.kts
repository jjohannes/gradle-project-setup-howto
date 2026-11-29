plugins { id("org.gradle.base") }

// Convenience for local development: when running './gradlew' without parameters show the tasks...
defaultTasks("tasks")

if (gradle.startParameter.taskNames.isEmpty()) {
    // ...of group 'build' only
    tasks.withType<TaskReportTask>().configureEach { displayGroup = "build" }
}

tasks.register("qualityCheck") {
    description = "Runs checks (without executing tests)"
    dependsOn(tasks.assemble)
}

tasks.register("qualityFix") {
    description = "Runs checks and auto-corrects (without executing tests)"
    dependsOn(tasks.assemble)
}

tasks.check { dependsOn(tasks.named("qualityCheck")) }

// Cleanup the 'build' group by removing all tasks developers usually do not need to call directly
afterEvaluate {
    tasks.configureEach {
        if (group?.lowercase() !in setOf("help")) {
            group = null
        }
        if (name in setOf("assemble", "qualityCheck", "qualityFix", "build", "run")) {
            group = "build"
        }
        if (this is Test) {
            group = "build"
        }
        if (name in setOf("wrapper", "updateDaemonJvm")) {
            group = "build setup"
        }
        if (name in setOf("reason")) {
            group = "help"
        }
    }
}
