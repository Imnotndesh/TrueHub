package com.imnotndesh.truehub.data.helpers

import android.util.Log
import com.imnotndesh.truehub.data.ApiResult
import com.imnotndesh.truehub.data.api.TrueNASApiManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.milliseconds

data class JobState(
    val state: String = "INITIALIZING",
    val progress: Int = 0,
    val description: String? = null
)

object JobTracker {

    suspend fun pollJobStatus(
        jobId: Int,
        manager: TrueNASApiManager,
        jobsStateFlow: MutableStateFlow<Map<String, JobState>>,
        trackingKey: String,
        pollIntervalMillis: Long = 2000L,
        maxPollAttempts: Int = 150,
        onComplete: ((finalState: String) -> Unit)? = null
    ) {

        jobsStateFlow.update { it + (trackingKey to JobState(state = "WAITING", progress = 0)) }

        var pollAttempts = 0
        while (pollAttempts < maxPollAttempts) {
            try {
                when (val jobResult = manager.system.getJobInfoJobWithResult(jobId)) {
                    is ApiResult.Success -> {
                        val job = jobResult.data
                        val newState = JobState(
                            state = job.state,
                            progress = job.progress?.percent ?: 0,
                            description = job.progress?.description
                        )
                        jobsStateFlow.update { it + (trackingKey to newState) }

                        Log.d("JobTracker", "Key: $trackingKey, State: ${newState.state}, Progress: ${newState.progress}%")

                        if (newState.state in listOf("SUCCESS", "FAILED", "ABORTED")) {
                            onComplete?.invoke(newState.state)

                            delay(5000.milliseconds)
                            jobsStateFlow.update { it - trackingKey }
                            return
                        }
                    }
                    is ApiResult.Error -> {
                        Log.e("JobTracker", "Error polling job $jobId: ${jobResult.message}")
                        jobsStateFlow.update { it - trackingKey }
                        onComplete?.invoke("FAILED")
                        return
                    }
                    is ApiResult.Loading -> { }
                }
            } catch (e: Exception) {
                Log.e("JobTracker", "Exception while polling job $jobId: ${e.message}", e)
                jobsStateFlow.update { it - trackingKey }
                onComplete?.invoke("FAILED")
                return
            }
            pollAttempts++
            delay(pollIntervalMillis.milliseconds)
        }


        Log.w("JobTracker", "Polling timed out for job $jobId.")
        jobsStateFlow.update { it - trackingKey }
        onComplete?.invoke("TIMED_OUT")
    }
}
