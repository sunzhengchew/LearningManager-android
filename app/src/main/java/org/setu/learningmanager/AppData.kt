package org.setu.learningmanager

import org.setu.learningmanager.models.LearnMemStore
import android.content.Context
import java.io.File

object AppData {

    lateinit var store: LearnMemStore
        private set

    fun initialize(context: Context) {
        if (::store.isInitialized) return

        val subjectFile = File(context.filesDir, "subjects.json")
        val taskFile = File(context.filesDir, "tasks.json")
        val locationFile = File(context.filesDir, "study_locations.json")

        store = LearnMemStore(subjectFile, taskFile, locationFile)
    }
}