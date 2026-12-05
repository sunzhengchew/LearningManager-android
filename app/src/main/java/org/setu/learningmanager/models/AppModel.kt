package org.setu.learningmanager.models

data class SubjectModel(
    var id: Long = 0,
    var name: String = "",
    )

data class TaskModel(
    var id: Long = 0,
    var subjectId: Long = 0,
    var title: String = "",
    var description: String = "",
    var deadline: String = "",      // "2026-10-20"
    var type: String = "",
    var status: String = "Not started"
)
