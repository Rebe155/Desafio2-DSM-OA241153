package com.example.desafio2.data

data class Task(
    var id: String? = null,
    var title: String = "",
    var description: String = "",
    var status: TaskStatus = TaskStatus.PENDIENTE,
    var createdAt: Long = System.currentTimeMillis()
)

enum class TaskStatus {
    PENDIENTE,
    COMPLETA
}
