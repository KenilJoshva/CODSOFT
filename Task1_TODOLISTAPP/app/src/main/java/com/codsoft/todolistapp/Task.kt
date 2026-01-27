package com.codsoft.todolistapp

data class Task(
    var id: Int = 0,
    var title: String,
    var description: String,
    var priority: String,
    var dueDate: String,
    var isCompleted: Boolean = false
)