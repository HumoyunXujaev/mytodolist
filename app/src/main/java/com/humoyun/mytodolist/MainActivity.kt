package com.humoyun.mytodolist

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.util.getLastInsertedRowId
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.humoyun.mytodolist.data.TodoEntity
import com.humoyun.mytodolist.ui.TodoAdapter
import com.humoyun.mytodolist.ui.TodoViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: TodoViewModel by viewModels()
    private lateinit var adapter: TodoAdapter
    private var currentTodoList = emptyList<TodoEntity>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupRecyclerView()
        setupFab()
        observeData()
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        Log.d("recycleview", "setupRecyclerView: setted up")
        recyclerView.layoutManager = if (isLandscape) {
            GridLayoutManager(this, 2)

        } else {
            GridLayoutManager(this, 1)

        }

        adapter = TodoAdapter(
            todos = emptyList(),
            onTodoClick = { todo -> showEditDialog(todo) },
            onCheckClick = { todo, isChecked ->
                viewModel.updateTodo(todo.copy(isCompleted = isChecked))
            },
            onDeleteClick = { todo -> viewModel.deleteTodo(todo) }
        )
        recyclerView.adapter = adapter

        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.START or ItemTouchHelper.END,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPosition = viewHolder.adapterPosition
                val toPosition = target.adapterPosition

                viewModel.onItemMoved(fromPosition, toPosition)

                adapter.notifyItemMoved(fromPosition, toPosition)
                return true
            }


            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val todo = currentTodoList.getOrNull(position)
                if (todo != null) {
                    viewModel.deleteTodo(todo)
//                     showUndoSnackbar(todo)

                }
            }
        })

        itemTouchHelper.attachToRecyclerView(recyclerView)
    }

    private fun setupFab() {
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            showAddDialog()
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.todos.collect { list ->
                    currentTodoList = list
                    adapter.updateList(list)
                }
            }
        }
    }

    @SuppressLint("RestrictedApi")
    private fun showAddDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Новая задача")
        val input = EditText(this)
        builder.setView(input, 50, 0, 50, 0)

        builder.setPositiveButton("Добавить") { _, _ ->
            val text = input.text.toString()
            if (text.isNotEmpty()) {
                viewModel.addTodo(text)
            }
        }
        builder.setNegativeButton("Отмена") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    @SuppressLint("RestrictedApi")
    private fun showEditDialog(todo: TodoEntity) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Редактировать задачу")
        val input = EditText(this)
        input.setText(todo.title)
        builder.setView(input, 50, 0, 50, 0)

        builder.setPositiveButton("Сохранить") { _, _ ->
            val text = input.text.toString()
            if (text.isNotEmpty()) {
                viewModel.updateTodo(todo.copy(title = text))
            }
        }
        builder.setNegativeButton("Отмена") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.d("recyclerview", "setupRecyclerView:  ${newConfig.orientation}")
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        recyclerView.layoutManager = if (isLandscape) {
            GridLayoutManager(this, 2)

        } else {
            GridLayoutManager(this, 1)

        }

    }
}