package com.example.desafio2.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio2.R
import com.example.desafio2.data.Task
import com.example.desafio2.data.TaskStatus
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private val tasks: List<Task>,
    private val listener: TaskItemListener
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    interface TaskItemListener {
        fun onEdit(task: Task)
        fun onDelete(task: Task)
        fun onToggleStatus(task: Task)
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvDesc: TextView = itemView.findViewById(R.id.tvTaskDesc)
        val tvDate: TextView = itemView.findViewById(R.id.tvTaskDate)
        val cbStatus: CheckBox = itemView.findViewById(R.id.cbTaskStatus)
        val btnEdit: AppCompatButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: AppCompatButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.tvTitle.text = task.title
        holder.tvDesc.text = task.description
        holder.tvDate.text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            .format(Date(task.createdAt))
        holder.cbStatus.setOnCheckedChangeListener(null)
        holder.cbStatus.isChecked = (task.status == TaskStatus.COMPLETA)

        holder.cbStatus.setOnCheckedChangeListener { _, isChecked ->
            task.status = if (isChecked) TaskStatus.COMPLETA else TaskStatus.PENDIENTE
            listener.onToggleStatus(task)
        }

        holder.btnEdit.setOnClickListener { listener.onEdit(task) }
        holder.btnDelete.setOnClickListener { listener.onDelete(task) }
    }

    override fun getItemCount(): Int = tasks.size
}
