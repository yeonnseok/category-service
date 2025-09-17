package com.musinsa.commerce.dto

data class CategoryDto(
    val id: Long,
    val name: String,
    val parentId: Long? = null,
    val level: Int,
    val children: List<CategoryDto> = emptyList()
)
