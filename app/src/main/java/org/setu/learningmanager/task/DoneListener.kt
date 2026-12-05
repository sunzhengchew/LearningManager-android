package org.setu.learningmanager.task

import org.setu.learningmanager.models.TaskModel

interface DoneListener {
    fun onStatusLongClick(task: TaskModel)
}