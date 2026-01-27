package com.codsoft.todolistapp

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TasksAdapter(
    private var tasks: MutableList<Task>,
    private val onDeleteClick: (Int) -> Unit,
    private val onTaskClick: (Task) -> Unit,
    private val onLongClick: (Task) -> Unit
) : RecyclerView.Adapter<TasksAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDesc: TextView = itemView.findViewById(R.id.tvDescription)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvPriority: TextView = itemView.findViewById(R.id.tvPriority)
        val cbTask: CheckBox = itemView.findViewById(R.id.cbTask)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
        val priorityIndicator: View = itemView.findViewById(R.id.priorityIndicator)
        // REMOVED: val lottieSuccess ...
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.tvTitle.text = task.title
        holder.tvDesc.text = task.description
        holder.tvDate.text = "Due: ${task.dueDate}"
        holder.tvPriority.text = task.priority


        holder.cbTask.setOnCheckedChangeListener(null)
        holder.cbTask.isChecked = task.isCompleted
        updateVisuals(holder, task.isCompleted)


        when (task.priority) {
            "High" -> {
                holder.tvPriority.setTextColor(Color.RED)
                holder.priorityIndicator.setBackgroundColor(Color.RED)
            }
            "Medium" -> {
                holder.tvPriority.setTextColor(Color.parseColor("#FFA500"))
                holder.priorityIndicator.setBackgroundColor(Color.parseColor("#FFA500"))
            }
            "Low" -> {
                holder.tvPriority.setTextColor(Color.parseColor("#008000"))
                holder.priorityIndicator.setBackgroundColor(Color.parseColor("#008000"))
            }
        }


        holder.cbTask.setOnCheckedChangeListener { _, isChecked ->
            task.isCompleted = isChecked
            onTaskClick(task)

            if (isChecked) {

                holder.itemView.animate()
                    .scaleX(0.95f).scaleY(0.95f)
                    .setDuration(100)
                    .withEndAction {
                        holder.itemView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                    }.start()
            }

            updateVisuals(holder, isChecked)
        }

        holder.btnDelete.setOnClickListener { onDeleteClick(task.id) }
        holder.itemView.setOnLongClickListener {
            onLongClick(task)
            true
        }
    }

    private fun updateVisuals(holder: TaskViewHolder, isCompleted: Boolean) {
        if (isCompleted) {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.itemView.alpha = 0.5f
        } else {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.itemView.alpha = 1.0f
        }
    }

    override fun getItemCount() = tasks.size

    fun refreshData(newTasks: List<Task>) {
        tasks = newTasks.toMutableList()
        notifyDataSetChanged()
    }
}