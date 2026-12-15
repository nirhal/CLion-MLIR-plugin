package org.komlir.intellijmlirplugin.run_configuration

import com.intellij.execution.configurations.RunProfile
import com.intellij.execution.executors.DefaultRunExecutor
import com.jetbrains.cidr.cpp.execution.CLionRunner

/** Marks profiles that must be executed by [MLIRRunner] (the configuration itself and its rerun-failed wrapper). */
interface MLIRRunProfile

/**
 * Runs MLIR tests under the Run executor.
 *
 * Since CLion 2026.3, `CLionDebugProfileRunner` also claims plain Run for every `CidrRunProfile` and
 * casts the state to `CidrCommandLineState`. Our Run state is a plain `CommandLineState` (only Debug
 * uses a Cidr state), so that runner must not be chosen. Debug keeps using the platform runners.
 */
class MLIRRunner : CLionRunner() {
    override fun getRunnerId(): String = "MLIRRunner"

    override fun canRun(executorId: String, profile: RunProfile): Boolean =
        executorId == DefaultRunExecutor.EXECUTOR_ID && profile is MLIRRunProfile
}
