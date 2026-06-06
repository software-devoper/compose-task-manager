package com.example.data.repository

import com.example.data.model.Task
import com.example.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TaskRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val userId: String? get() = auth.currentUser?.uid

    fun getTasks(): Flow<List<Task>> = callbackFlow {
        val uid = userId ?: run {
            trySend(emptyList())
            return@callbackFlow
        }
        val subscription = firestore.collection("tasks")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Log error safely without calling close(error) which crashes the collector in Jetpack Compose
                    error.printStackTrace()
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val tasks = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        doc.toObject(Task::class.java)?.copy(id = doc.id)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }?.sortedByDescending { it.createdAt } ?: emptyList()
                trySend(tasks)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addTask(task: Task): String {
        val uid = userId ?: throw Exception("User not authenticated")
        val docRef = firestore.collection("tasks").document()
        val finalTask = task.copy(id = docRef.id, userId = uid, createdAt = System.currentTimeMillis())
        docRef.set(finalTask).await()
        return docRef.id
    }

    suspend fun updateTask(task: Task) {
        if (task.id.isEmpty()) return
        try {
            firestore.collection("tasks").document(task.id)
                .set(task.copy(updatedAt = System.currentTimeMillis()))
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
            // Robust fallback: Update just the critical state fields of the document directly
            try {
                val updates = mapOf(
                    "isCompleted" to task.isCompleted,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("tasks").document(task.id)
                    .update(updates)
                    .await()
            } catch (ex: Exception) {
                ex.printStackTrace()
                throw ex
            }
        }
    }

    suspend fun deleteTask(taskId: String) {
        firestore.collection("tasks").document(taskId).delete().await()
    }
}
