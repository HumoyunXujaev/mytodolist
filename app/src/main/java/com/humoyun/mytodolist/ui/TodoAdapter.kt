package com.humoyun.mytodolist.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.humoyun.mytodolist.R
import com.humoyun.mytodolist.data.TodoEntity

class TodoAdapter(
    var todos: List<TodoEntity>,
//    private var todos: List<TodoEntity>,
    private val onTodoClick: (TodoEntity) -> Unit,
    private val onCheckClick: (TodoEntity, Boolean) -> Unit,
    private val onDeleteClick: (TodoEntity) -> Unit
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    class TodoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val cbDone: CheckBox = itemView.findViewById(R.id.cbDone)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val layoutId = R.layout.item_todo

        val view = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return TodoViewHolder(view)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = todos[position]

        holder.tvTitle.text = todo.title

        holder.cbDone.setOnCheckedChangeListener(null)
        holder.cbDone.isChecked = todo.isCompleted

        toggleStrikeThrough(holder.tvTitle, todo.isCompleted)

        holder.cbDone.setOnCheckedChangeListener { _, isChecked ->
            toggleStrikeThrough(holder.tvTitle, isChecked)
            onCheckClick(todo, isChecked)
        }

        holder.tvTitle.setOnClickListener {
            onTodoClick(todo)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(todo)
        }
    }

    private fun toggleStrikeThrough(tv: TextView, isChecked: Boolean) {
        if (isChecked) {
            tv.paintFlags = tv.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            tv.alpha = 0.5f
        } else {
            tv.paintFlags = tv.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            tv.alpha = 1f
        }
    }

    override fun getItemCount() = todos.size

    fun updateList(newTodos: List<TodoEntity>) {
        todos = newTodos
        notifyDataSetChanged()
    }
}