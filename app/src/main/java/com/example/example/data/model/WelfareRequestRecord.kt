package com.example.example.data.model

data class WelfareRequestRecord(
    val id: Int = 0,
    val requesterUserId: Int = 0,
    val title: String,
    val description: String,
    val address: String,
    val category: String,
    val preferredContact: String,
    val notes: String,
    val residentName: String,
    val status: String,
    val priority: String,
    val submittedDate: String,
    val assignmentState: String = ""
)
