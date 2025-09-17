package com.musinsa.commerce.controller.dto

import com.musinsa.commerce.domain.Category

data class CategoryDto(
    val id: Long,
    val name: String,
    val parentId: Long? = null,
    val level: Int,
    val children: List<CategoryDto> = emptyList()
){
    companion object {
        fun from(category: Category): CategoryDto {
            return CategoryDto(
                id = requireNotNull(category.id),
                name = category.name,
                parentId = category.parentId,
                level = category.level,
                children = emptyList()
            )
        }
    }
}
