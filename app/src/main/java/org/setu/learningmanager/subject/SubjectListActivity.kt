package org.setu.learningmanager.subject

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.setu.learningmanager.AppData
import org.setu.learningmanager.R
import org.setu.learningmanager.models.SubjectModel
import org.setu.learningmanager.task.TaskListActivity

class SubjectListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: SubjectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subject_list)

        supportActionBar?.apply {
            title = "Subject"
            setDisplayHomeAsUpEnabled(true)
        }

        recyclerView = findViewById(R.id.subjectRecyclerView)

        val addSubjectButton =
            findViewById<ImageButton>(R.id.addSubjectButton)

        addSubjectButton.setOnClickListener {
            startActivity(
                Intent(this, SubjectAddEditActivity::class.java)
            )
        }

        adapter = SubjectAdapter(
            subjects = AppData.store.findAllSubject(),

            onEdit = { subject ->
                editSubject(subject)
            },

            onDelete = { subject ->
                confirmDelete(subject)
            },
            onAssignments = { subject ->
                val intent = Intent(
                    this,
                    TaskListActivity::class.java
                )

                intent.putExtra("subjectId", subject.id)
                startActivity(intent)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            adapter.updateSubjects(
                AppData.store.findAllSubject()
            )
        }
    }

    private fun editSubject(subject: SubjectModel) {
        val intent = Intent(this, SubjectAddEditActivity::class.java)
        intent.putExtra("id", subject.id)
        startActivity(intent)
    }

    private fun deleteSubject(subject: SubjectModel) {
        AppData.store.deleteSubject(subject.id)

        adapter.updateSubjects(
            AppData.store.findAllSubject()
        )
    }


    private fun confirmDelete(subject: SubjectModel) {
        AlertDialog.Builder(this)
            .setTitle("Delete subject")
            .setMessage("Delete this subject?")
            .setPositiveButton("Delete") { _, _ ->
                deleteSubject(subject)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}