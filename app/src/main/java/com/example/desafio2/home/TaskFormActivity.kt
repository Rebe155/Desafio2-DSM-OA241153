package com.example.desafio2.home

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.desafio2.R
import com.example.desafio2.data.TaskStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class TaskFormActivity : AppCompatActivity() {
    private lateinit var etTitle: EditText
    private lateinit var etDesc: EditText
    private lateinit var cbStatus: CheckBox
    private lateinit var btnSave: Button
    private lateinit var dbRef: DatabaseReference
    private var taskId: String? = null
    private var isEdit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_form)

        etTitle = findViewById(R.id.etTaskTitle)
        etDesc = findViewById(R.id.etTaskDesc)
        cbStatus = findViewById(R.id.cbTaskCompleted)
        btnSave = findViewById(R.id.btnSaveTask)

        val uid = FirebaseAuth.getInstance().uid
        if (uid == null) {
            Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        dbRef = FirebaseDatabase.getInstance().getReference("tasks").child(uid)

        taskId = intent.getStringExtra("taskId")
        if (taskId != null) {
            isEdit = true
            etTitle.setText(intent.getStringExtra("title") ?: "")
            etDesc.setText(intent.getStringExtra("description") ?: "")

            val statusString = intent.getStringExtra("status")
            cbStatus.isChecked = statusString == "COMPLETA"
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val status = if (cbStatus.isChecked) TaskStatus.COMPLETA else TaskStatus.PENDIENTE

            if (title.isEmpty()) {
                etTitle.error = "El título es obligatorio"
                return@setOnClickListener
            }

            if (isEdit && taskId != null) {
                val updates = mapOf<String, Any>(
                    "title" to title,
                    "description" to desc,
                    "status" to status.name
                )
                dbRef.child(taskId!!).updateChildren(updates)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Tarea actualizada", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { ex ->
                        Toast.makeText(this, "Error: ${ex.message}", Toast.LENGTH_LONG).show()
                    }
            } else {
                val newRef = dbRef.push()
                val map = mapOf<String, Any>(
                    "id" to (newRef.key ?: ""),
                    "title" to title,
                    "description" to desc,
                    "status" to status.name,
                    "createdAt" to System.currentTimeMillis()
                )
                newRef.setValue(map)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Tarea creada", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { ex ->
                        Toast.makeText(this, "Error: ${ex.message}", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }
}
