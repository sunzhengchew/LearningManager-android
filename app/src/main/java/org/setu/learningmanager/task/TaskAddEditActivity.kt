package org.setu.learningmanager.task

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.setu.learningmanager.AppData
import org.setu.learningmanager.R
import org.setu.learningmanager.models.TaskModel
import java.util.Calendar
import java.util.Locale

class TaskAddEditActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var deadlineInput: EditText
    private lateinit var statusSpinner: Spinner

    private lateinit var typeSpinner: Spinner

    private var editingId: Long? = null
    private var subjectId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.task_add_edit)

        supportActionBar?.apply {
            title = "Add Task"
            setDisplayHomeAsUpEnabled(true)
        }

        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        deadlineInput = findViewById(R.id.deadlineInput)
        statusSpinner = findViewById(R.id.statusSpinner)
        typeSpinner = findViewById(R.id.taskSpinner)

        val formTitle = findViewById<TextView>(R.id.formTitle)
        val saveButton = findViewById<Button>(R.id.saveButton)
        val cancelButton = findViewById<Button>(R.id.cancelButton)

        subjectId = intent.getLongExtra("subjectId", -1L)
        editingId = intent.getLongExtra("id", -1L)
            .takeIf { it != -1L }

        if (AppData.store.findOneSubject(subjectId) == null) {
            showMessage("Subject not found")
            finish()
            return
        }

        formTitle.text =
            if (editingId == null) "Add Task" else "Edit Task"

        val id = editingId
        if (id != null && !loadExistingTask(id)) {
            finish()
            return
        }

        deadlineInput.setOnClickListener {
            showDatePicker()
        }

        saveButton.setOnClickListener {
            saveTask()
        }

        cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun loadExistingTask(id: Long): Boolean {
        val task = AppData.store.findOneTask(id)

        if (task == null || task.subjectId != subjectId) {
            showMessage("Task not found")
            return false
        }

        titleInput.setText(task.title)
        descriptionInput.setText(task.description)
        deadlineInput.setText(task.deadline)

        val options = resources.getStringArray(
            R.array.task_status_options
        )

        val position = options.indexOf(task.status)
        statusSpinner.setSelection(
            if (position >= 0) position else 0
        )

        val typeOptions = resources.getStringArray(R.array.task_type_options)
        val typePosition = typeOptions.indexOf(task.type)
        typeSpinner.setSelection(typePosition.coerceAtLeast(0))

        return true
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val parts = deadlineInput.text.toString().split("-")

        if (parts.size == 3) {
            val year = parts[0].toIntOrNull()
            val month = parts[1].toIntOrNull()
            val day = parts[2].toIntOrNull()

            if (year != null && month != null && day != null) {
                calendar.set(year, month - 1, day)
            }
        }

        DatePickerDialog(
            this,
            { _, year, month, day ->
                deadlineInput.setText(
                    String.format(
                        Locale.ROOT,
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        day
                    )
                )
                deadlineInput.error = null
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveTask() {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val deadline = deadlineInput.text.toString().trim()

        if (title.isEmpty()) {
            titleInput.error = "Task title is required"
            titleInput.requestFocus()
            return
        }

        if (deadline.isEmpty()) {
            deadlineInput.error = "Select a deadline"
            showMessage("Select a deadline")
            return
        }

        if (typeSpinner.selectedItemPosition <= 0) {
            showMessage("Select Assignment or Exam")
            return
        }

        val task = TaskModel(
            id = editingId ?: 0L,
            subjectId = subjectId,
            title = title,
            description = description,
            deadline = deadline,
            status = statusSpinner.selectedItem.toString(),
            type = typeSpinner.selectedItem.toString()
        )

        if (editingId == null) {
            AppData.store.createTask(task)
            showMessage("Task created")
        } else {
            val updated = AppData.store.updateTask(task)

            if (!updated) {
                showMessage("Task not found")
                return
            }

            showMessage("Task updated")
        }

        finish()
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
