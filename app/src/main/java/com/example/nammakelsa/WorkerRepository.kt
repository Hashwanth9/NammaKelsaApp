package com.example.nammakelsa

import com.google.firebase.firestore.FirebaseFirestore

object WorkerRepository {

    private val db =
        FirebaseFirestore.getInstance()

    val workers =
        mutableListOf<Worker>()

    fun addWorker(
        worker: Worker
    ) {

        db.collection("workers")
            .add(worker)
    }

    fun updateWorker(
        worker: Worker
    ) {

        db.collection("workers")
            .whereEqualTo(
                "email",
                worker.email
            )
            .get()
            .addOnSuccessListener { result ->

                for (document in result) {

                    db.collection("workers")
                        .document(document.id)
                        .set(worker)
                }
            }
    }

    fun startRealtimeUpdates(
        onUpdate: () -> Unit
    ) {

        db.collection("workers")
            .addSnapshotListener { snapshot, _ ->

                if (snapshot != null) {

                    workers.clear()

                    for (doc in snapshot.documents) {

                        val worker =
                            doc.toObject(
                                Worker::class.java
                            )

                        if (worker != null) {

                            workers.add(worker)
                        }
                    }

                    onUpdate()
                }
            }
    }
}