package org.setu.learningmanager.task

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.setu.learningmanager.AppData
import org.setu.learningmanager.R
import org.setu.learningmanager.models.TaskModel
import android.widget.TextView
import androidx.core.view.isVisible
class TaskListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter

    private var subjectId: Long = -1L

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_list)
        supportActionBar?.apply {
            title = "Tasks"
            setDisplayHomeAsUpEnabled(true)
        }
        subjectId = intent.getLongExtra("subjectId", -1L)

        if (AppData.store.findOneSubject(subjectId) == null) {
            Toast.makeText(
                this,
                "Subject not found",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        recyclerView = findViewById(R.id.taskRecyclerView)

        adapter = TaskAdapter(
            tasks = AppData.store.findTasksBySubject(subjectId),

            onEdit = { task ->
                editTask(task)
            },

            onDelete = { task ->
                confirmDelete(task)
            },

            doneListener = object : DoneListener {
                override fun onStatusLongClick(task: TaskModel) {
                    confirmCompleted(task)
                }
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<ImageButton>(R.id.addTaskButton)
            .setOnClickListener {
                val intent = Intent(
                    this,
                    TaskAddEditActivity::class.java
                )

                intent.putExtra("subjectId", subjectId)
                startActivity(intent)
            }
        AppData.initialize(this)
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            refreshTasks()
        }
    }

    private fun refreshTasks() {
        val tasks = AppData.store.findTasksBySubject(subjectId)

        adapter.updateTasks(tasks)

        recyclerView.isVisible = tasks.isNotEmpty()

        findViewById<TextView>(R.id.taskEmptyText).isVisible =
            tasks.isEmpty()
    }

    private fun editTask(task: TaskModel) {
        val intent = Intent(
            this,
            TaskAddEditActivity::class.java
        )

        intent.putExtra("subjectId", subjectId)
        intent.putExtra("id", task.id)

        startActivity(intent)
    }

    private fun deleteTask(task: TaskModel) {
        AppData.store.deleteTask(task.id)
        refreshTasks()
    }

    private fun confirmDelete(task: TaskModel) {
        AlertDialog.Builder(this)
            .setTitle("Delete task")
            .setMessage("Delete \"${task.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                deleteTask(task)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmCompleted(task: TaskModel) {
        AlertDialog.Builder(this)
            .setTitle("Complete task")
            .setMessage("Mark \"${task.title}\" as completed?")
            .setPositiveButton("Confirm") { _, _ ->
                val updatedTask = task.copy(
                    status = "Is completed"
                )

                if (AppData.store.updateTask(updatedTask)) {
                    refreshTasks()
                } else {
                    Toast.makeText(
                        this,
                        "Task not found",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}