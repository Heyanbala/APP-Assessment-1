package com.example.example.data.model

data class AdminDashboardStats(
    val averageResponse: String,
    val escalations: Int,
    val completedRequests: Int,
    val totalRequests: Int,
    val activeUsers: Int,
    val activeCategories: Int,
    val requestsByCategory: List<CategoryRequestCount>
)
