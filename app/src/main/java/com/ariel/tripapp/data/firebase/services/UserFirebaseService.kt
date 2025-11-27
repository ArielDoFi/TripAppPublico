package com.ariel.tripapp.data.firebase.services

import com.ariel.tripapp.data.entities.User
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class UserFirebaseService @Inject constructor() {
    private val col = FirebaseFirestore.getInstance().collection("users")

    // Obtiene todos los usuarios.
    suspend fun fetchAll(): List<User> =
            col.get().await().documents.mapNotNull { it.toObject(User::class.java) }

    // Guarda un usuario.
    suspend fun save(user: User) {
        col.document(user.userId.toString()).set(user).await()
    }

    // Elimina un usuario por su ID.
    suspend fun delete(userId: Int) {
        col.document(userId.toString()).delete().await()
    }

    // Obtiene un usuario por su ID.
    suspend fun getUserById(userId: Int): User? {
        val doc = col.document(userId.toString()).get().await()
        return doc.toObject(User::class.java)
    }

    // Obtiene un usuario por su email.
    suspend fun fetchUserByEmail(email: String): User? {
        val query = col.whereEqualTo("email", email).get().await()
        return query.documents.firstOrNull()?.toObject(User::class.java)
    }

    // Escucha los cambios en la lista de usuarios.
    fun listen(onChange: (List<User>) -> Unit) {
        col.addSnapshotListener { snap, _ ->
            val list = snap?.documents?.mapNotNull { it.toObject(User::class.java) } ?: emptyList()
            onChange(list)
        }
    }
}
