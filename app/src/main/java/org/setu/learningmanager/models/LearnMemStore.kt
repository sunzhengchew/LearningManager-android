package org.setu.learningmanager.models

import java.util.concurrent.atomic.AtomicLong

class LearnMemStore {
    private val subjects = ArrayList<SubjectModel>()
    private val tasks = ArrayList<TaskModel>()
    private val lastId = AtomicLong(0L)

    //Subject CRUD
    fun createSubject(subject: SubjectModel) {
        subject.id = lastId.incrementAndGet()
        subjects.add(subject)
    }

    fun updateSubject(subject: SubjectModel): Boolean {
        val foundSubject = findOneSubject(subject.id)
        return if (foundSubject != null) {
            foundSubject.name = subject.name
            true
        } else {
            false
        }
    }

    fun deleteSubject(id: Long): Boolean {
        val foundSubject = findOneSubject(id)
        return if (foundSubject != null) {
            subjects.remove(foundSubject)
            true
        } else {
            false
        }
    }

    fun findAllSubject(): List<SubjectModel> {
        return subjects
    }

    fun findOneSubject(id: Long): SubjectModel? {
        return subjects.find { p -> p.id == id }
    }


    //Assignment CRUD

    fun createTask(task: TaskModel) {
        task.id = lastId.incrementAndGet()
        tasks.add(task)
    }

    fun updateTask(task: TaskModel): Boolean {
        val foundTask = findOneTask(task.id)
        return if (foundTask != null) {
            foundTask.title = task.title
            foundTask.deadline = task.deadline
            foundTask.description = task.description
            foundTask.type = task.type
            foundTask.status = task.status
            true
        } else {
            false
        }
    }

    fun deleteTask(id: Long): Boolean {
        val foundTask = findOneTask(id)
        return if (foundTask != null) {
            tasks.remove(foundTask)
            true
        } else {
            false
        }
    }

    fun findOneTask(id: Long): TaskModel? {
        return tasks.find { p -> p.id == id }
    }

    fun findTasksBySubject(subjectId: Long): List<TaskModel> {
        return tasks.filter { it.subjectId == subjectId }
    }
}
