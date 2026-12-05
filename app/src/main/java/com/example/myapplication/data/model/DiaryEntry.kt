package com.example.myapplication.data.model

data class DiaryEntry(
    val id: String,
    val originalText: String,
    val correctedText: String,
    val banglaExplanation: String,
    val createdAt: Long,
    val updatedAt: Long
)
