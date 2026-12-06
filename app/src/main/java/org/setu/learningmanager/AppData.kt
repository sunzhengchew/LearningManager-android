package org.setu.learningmanager

import android.content.Context
import org.setu.learningmanager.auth.AuthStore
import org.setu.learningmanager.models.LearnMemStore
import java.io.File

object AppData {

    lateinit var store: LearnMemStore
        private set

    private var loadedUserId: String? = null

    fun initialize(context: Context) {
        val userId = AuthStore(context).currentUserId
            ?: error("Sign in before loading study data")

        // Avoid reloading the same user's data unnecessarily.
        if (::store.isInitialized && loadedUserId == userId) {
            return
        }

        val userFolder = File(context.filesDir, "users/$userId")
        userFolder.mkdirs()

        copyExistingData(context, userFolder)

        val subjectFile = File(userFolder, "subjects.json")
        val taskFile = File(userFolder, "tasks.json")
        val locationFile = File(userFolder, "study_locations.json")

        store = LearnMemStore(
            subjectFile,
            taskFile,
            locationFile
        )

        loadedUserId = userId
    }

    private fun copyExistingData(
        context: Context,
        userFolder: File
    ) {
        val preferences = context.getSharedPreferences(
            "data_migration",
            Context.MODE_PRIVATE
        )

        if (preferences.getBoolean("completed", false)) {
            return
        }

        val fileNames = listOf(
            "subjects.json",
            "tasks.json",
            "study_locations.json"
        )

        for (name in fileNames) {
            val oldFile = File(context.filesDir, name)
            val newFile = File(userFolder, name)

            if (oldFile.exists() && !newFile.exists()) {
                oldFile.copyTo(newFile)
            }
        }

        preferences.edit()
            .putBoolean("completed", true)
            .apply()
    }
}