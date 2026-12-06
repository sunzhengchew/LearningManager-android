package org.setu.learningmanager.models
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.concurrent.atomic.AtomicLong

class LearnMemStore(private val subjectFile: File,
                    private val taskFile: File,
                    private val locationFile: File)
{
    private val subjects = ArrayList<SubjectModel>()
    private val tasks = ArrayList<TaskModel>()
    private val locations = ArrayList<StudyLocationModel>()
    private val lastId = AtomicLong(0L)



    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }

    //Subject CRUD
    fun createSubject(subject: SubjectModel) {
        subject.id = lastId.incrementAndGet()
        subjects.add(subject)
        save()
    }

    fun updateSubject(subject: SubjectModel): Boolean {
        val foundSubject = findOneSubject(subject.id)
        return if (foundSubject != null) {
            foundSubject.name = subject.name
            save()
            true
        } else {
            false
        }
    }

    fun deleteSubject(id: Long): Boolean {
        val foundSubject = findOneSubject(id)
        return if (foundSubject != null) {
            subjects.remove(foundSubject)
            save()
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
        save()
    }

    fun updateTask(task: TaskModel): Boolean {
        val foundTask = findOneTask(task.id)
        return if (foundTask != null) {
            foundTask.title = task.title
            foundTask.deadline = task.deadline
            foundTask.description = task.description
            foundTask.type = task.type
            foundTask.status = task.status
            save()
            true
        } else {
            false
        }
    }

    fun deleteTask(id: Long): Boolean {
        val foundTask = findOneTask(id)
        return if (foundTask != null) {
            tasks.remove(foundTask)
            save()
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

    // Study Location CRUD

    fun createLocation(location: StudyLocationModel) {
        location.validate()
        location.id = lastId.incrementAndGet()
        locations.add(location)
        save()
    }

    fun updateLocation(location: StudyLocationModel): Boolean {
        location.validate()

        val foundLocation = findOneLocation(location.id)

        return if (foundLocation != null) {
            foundLocation.title = location.title
            foundLocation.description = location.description
            foundLocation.x = location.x
            foundLocation.y = location.y
            foundLocation.imageUri = location.imageUri
            save()
            true
        } else {
            false
        }
    }

    fun deleteLocation(id: Long): Boolean {
        val foundLocation = findOneLocation(id) ?: return false

        locations.remove(foundLocation)
        save()
        return true
    }

    fun findAllLocation(): List<StudyLocationModel> {
        return locations
    }

    fun findOneLocation(id: Long): StudyLocationModel? {
        return locations.find { it.id == id }
    }

    private fun save() {

        subjectFile.parentFile?.mkdirs()
        subjectFile.writeText(gson.toJson(subjects))

        taskFile.parentFile?.mkdirs()
        taskFile.writeText(gson.toJson(tasks))

        locationFile.parentFile?.mkdirs()
        locationFile.writeText(gson.toJson(locations))
    }

    private fun load() {
        if (subjectFile.exists()) {
            val type = object : TypeToken<ArrayList<SubjectModel>>() {}.type

            val loaded: ArrayList<SubjectModel> =
                gson.fromJson(subjectFile.readText(), type) ?: arrayListOf()

            subjects.clear()
            subjects.addAll(loaded)
        }

        if (taskFile.exists()) {
            val type = object : TypeToken<ArrayList<TaskModel>>() {}.type

            val loaded: ArrayList<TaskModel> =
                gson.fromJson(taskFile.readText(), type) ?: arrayListOf()

            tasks.clear()
            tasks.addAll(loaded)
        }

        if (locationFile.exists()) {
            val type = object : TypeToken<ArrayList<StudyLocationModel>>() {}.type

            val loaded: ArrayList<StudyLocationModel> =
                gson.fromJson(locationFile.readText(), type) ?: arrayListOf()

            locations.clear()
            locations.addAll(loaded)
        }

        val highestSubjectId = subjects.maxOfOrNull { it.id } ?: 0L
        val highestTaskId = tasks.maxOfOrNull { it.id } ?: 0L
        val highestLocationId = locations.maxOfOrNull { it.id } ?: 0L


        lastId.set(maxOf(highestSubjectId, highestTaskId,highestLocationId))
    }

}
