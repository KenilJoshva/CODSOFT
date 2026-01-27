package com.codsoft.todolistapp

import android.app.DatePickerDialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: TasksAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private var taskList = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        dbHelper = DatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerView)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)


        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TasksAdapter(
            taskList,
            onDeleteClick = { taskId -> deleteTask(taskId) },
            onTaskClick = { task ->
                updateTaskInDb(task)

                if (task.isCompleted) {
                    playFullSuccessAnimation()
                }
            },
            onLongClick = { task -> showTaskDialog(task) } // This opens the dialog with existing data
        )
        recyclerView.adapter = adapter


        val itemTouchHelper = ItemTouchHelper(simpleItemTouchCallback)
        itemTouchHelper.attachToRecyclerView(recyclerView)

        loadTasks()

        fabAdd.setOnClickListener { showTaskDialog(null) }
    }


    private fun playFullSuccessAnimation() {

        val lottieFull = findViewById<com.airbnb.lottie.LottieAnimationView>(R.id.lottieFullSuccess)

        if (lottieFull != null) {
            lottieFull.visibility = View.VISIBLE
            lottieFull.playAnimation()


            lottieFull.addAnimatorListener(object : android.animation.Animator.AnimatorListener {
                override fun onAnimationStart(animation: android.animation.Animator) {}
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    lottieFull.visibility = View.GONE
                }
                override fun onAnimationCancel(animation: android.animation.Animator) {}
                override fun onAnimationRepeat(animation: android.animation.Animator) {}
            })
        }
    }


    private val simpleItemTouchCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

        override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
            return false
        }

        override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
            val position = viewHolder.adapterPosition
            val task = taskList[position]


            dbHelper.deleteTask(task.id)


            taskList.removeAt(position)
            adapter.notifyItemRemoved(position)
            checkEmptyState()


            Snackbar.make(recyclerView, "Task deleted", Snackbar.LENGTH_LONG)
                .setAction("UNDO") {
                    dbHelper.addTask(task)
                    taskList.add(position, task)
                    adapter.notifyItemInserted(position)
                    checkEmptyState()
                }.show()
        }


        override fun onChildDraw(c: Canvas, recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean) {
            val icon: Drawable? = ContextCompat.getDrawable(this@MainActivity, android.R.drawable.ic_menu_delete)
            val background = ColorDrawable(Color.RED)
            val itemView = viewHolder.itemView
            val iconMargin = (itemView.height - icon!!.intrinsicHeight) / 2
            val iconTop = itemView.top + (itemView.height - icon.intrinsicHeight) / 2
            val iconBottom = iconTop + icon.intrinsicHeight

            if (dX > 0) {
                background.setBounds(itemView.left, itemView.top, itemView.left + dX.toInt(), itemView.bottom)
            } else if (dX < 0) {
                background.setBounds(itemView.right + dX.toInt(), itemView.top, itemView.right, itemView.bottom)
            }
            background.draw(c)
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
        }
    }


    private fun loadTasks() {
        taskList = dbHelper.getAllTasks().toMutableList()
        adapter.refreshData(taskList)
        checkEmptyState()
    }

    private fun checkEmptyState() {
        if (taskList.isEmpty()) {
            recyclerView.visibility = View.GONE
            emptyStateLayout.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyStateLayout.visibility = View.GONE
        }
    }


    private fun deleteTask(id: Int) {
        dbHelper.deleteTask(id)
        loadTasks()
    }

    private fun updateTaskInDb(task: Task) {
        dbHelper.updateTask(task)
    }

    private fun showTaskDialog(taskToEdit: Task?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)
        val builder = AlertDialog.Builder(this).setView(dialogView)
        val alert = builder.show()

        val etTitle = dialogView.findViewById<EditText>(R.id.etTaskTitle)
        val etDesc = dialogView.findViewById<EditText>(R.id.etTaskDesc)
        val btnDate = dialogView.findViewById<Button>(R.id.btnPickDate)
        val rgPriority = dialogView.findViewById<RadioGroup>(R.id.rgPriority)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveTask)

        var selectedDate = "25/01/2026"
        if (taskToEdit != null) {
            etTitle.setText(taskToEdit.title)
            etDesc.setText(taskToEdit.description)
            selectedDate = taskToEdit.dueDate
            btnDate.text = "Due: $selectedDate"

            when (taskToEdit.priority) {
                "High" -> rgPriority.check(R.id.rbHigh)
                "Medium" -> rgPriority.check(R.id.rbMedium)
                "Low" -> rgPriority.check(R.id.rbLow)
            }
        }

        btnDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(this, { _, year, month, dayOfMonth ->
                selectedDate = "$dayOfMonth/${month + 1}/$year"
                btnDate.text = "Due: $selectedDate"
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            datePicker.show()
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString()
            val desc = etDesc.text.toString()
            val priority = when (rgPriority.checkedRadioButtonId) {
                R.id.rbHigh -> "High"
                R.id.rbMedium -> "Medium"
                else -> "Low"
            }

            if (title.isNotEmpty()) {
                if (taskToEdit == null) {

                    val newTask = Task(0, title, desc, priority, selectedDate, false)
                    dbHelper.addTask(newTask)
                    Toast.makeText(this, "Task Added!", Toast.LENGTH_SHORT).show()
                } else {

                    taskToEdit.title = title
                    taskToEdit.description = desc
                    taskToEdit.priority = priority
                    taskToEdit.dueDate = selectedDate
                    dbHelper.updateTask(taskToEdit)
                    Toast.makeText(this, "Task Updated!", Toast.LENGTH_SHORT).show()
                }
                loadTasks()
                alert.dismiss()
            } else {
                etTitle.error = "Title Required"
            }
        }
    }
}