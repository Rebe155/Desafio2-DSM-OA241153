package com.example.desafio2.home

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio2.R
import com.example.desafio2.auth.LoginActivity
import com.example.desafio2.data.Task
import com.example.desafio2.data.TaskStatus
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class HomeActivity : AppCompatActivity(), TaskAdapter.TaskItemListener {

    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference
    private lateinit var adapter: TaskAdapter
    private val tasks = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        auth = FirebaseAuth.getInstance()
        val uid = auth.uid ?: run {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        dbRef = FirebaseDatabase.getInstance().getReference("tasks").child(uid)

        val tvWelcome: TextView = findViewById(R.id.tvWelcome)
        tvWelcome.text = "Bienvenido ${auth.currentUser?.email}"

        val rv: RecyclerView = findViewById(R.id.rvTasks)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = TaskAdapter(tasks, this)
        rv.adapter = adapter

        val fab: FloatingActionButton = findViewById(R.id.fabAddTask)
        fab.setOnClickListener {
            startActivity(Intent(this, TaskFormActivity::class.java))
        }

        dbRef.orderByChild("createdAt").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                tasks.clear()

                val tvEmpty: TextView = findViewById(R.id.tvEmpty)

                if (!snapshot.exists() || snapshot.childrenCount == 0L) {
                    tvEmpty.visibility = android.view.View.VISIBLE
                    adapter.notifyDataSetChanged()
                    return
                } else {
                    tvEmpty.visibility = android.view.View.GONE
                }

                for (child in snapshot.children) {
                    try {
                        val id = child.key
                        val title = child.child("title").getValue(String::class.java) ?: ""
                        val description = child.child("description").getValue(String::class.java) ?: ""

                        val statusValue = child.child("status").value
                        val status = when (statusValue) {
                            is String -> if (statusValue == "COMPLETA") TaskStatus.COMPLETA else TaskStatus.PENDIENTE
                            is Boolean -> if (statusValue) TaskStatus.COMPLETA else TaskStatus.PENDIENTE
                            else -> TaskStatus.PENDIENTE
                        }

                        val createdAt = child.child("createdAt").getValue(Long::class.java)
                            ?: child.child("createdAt").getValue(Double::class.java)?.toLong()
                            ?: System.currentTimeMillis()

                        val task = Task(
                            id = id,
                            title = title,
                            description = description,
                            status = status,
                            createdAt = createdAt
                        )
                        tasks.add(task)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                tasks.sortByDescending { it.createdAt }
                adapter.notifyDataSetChanged()
            }


            override fun onCancelled(error: DatabaseError) {}
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                auth.signOut()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onEdit(task: Task) {
        val intent = Intent(this, TaskFormActivity::class.java)
        intent.putExtra("taskId", task.id)
        intent.putExtra("title", task.title)
        intent.putExtra("description", task.description)
        intent.putExtra("status", task.status.name)
        startActivity(intent)
    }

    override fun onDelete(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar tarea")
            .setMessage("¿Desea eliminar \"${task.title}\"?")
            .setPositiveButton("Sí") { _, _ ->
                task.id?.let { dbRef.child(it).removeValue() }
            }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onToggleStatus(task: Task) {
        task.id?.let {
            dbRef.child(it).child("status").setValue(task.status.name)
        }
    }
}
