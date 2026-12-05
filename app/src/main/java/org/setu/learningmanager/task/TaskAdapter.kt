package org.setu.learningmanager.task

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.setu.learningmanager.R
import org.setu.learningmanager.models.TaskModel

class TaskAdapter(
    private var tasks: List<TaskModel>,
    private val onEdit: (TaskModel) -> Unit,
    private val onDelete: (TaskModel) -> Unit,
    private val doneListener: DoneListener,
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val titleText: TextView =
            itemView.findViewById(R.id.titleText)

        val descriptionInput: TextView = itemView.findViewById(R.id.descriptionText)

        val deadlineText: TextView = itemView.findViewById(R.id.deadlineText)

        val statusText: TextView = itemView.findViewById(R.id.statusText)

        val typeText: TextView = itemView.findViewById(R.id.typeText)

        val editButton: ImageButton =
            itemView.findViewById(R.id.editButton)

        val deleteButton: ImageButton =
            itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_placed_task,
                parent,
                false
            )

        return TaskViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {

        val task = tasks[position]

        holder.titleText.text = task.title

        holder.descriptionInput.text = task.description

        holder.deadlineText.text = "Due: ${task.deadline}"

        holder.typeText.text = task.type

        holder.statusText.text = task.status

        holder.editButton.setOnClickListener {
            onEdit(task)
        }

        holder.deleteButton.setOnClickListener {
            onDelete(task)
        }
        holder.itemView.setOnLongClickListener {
            doneListener.onStatusLongClick(task)
            true
        }
    }

    override fun getItemCount(): Int {
        return tasks.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateTasks(newTask: List<TaskModel>) {
        tasks = newTask
        notifyDataSetChanged()
    }
}

