package com.musinsa.commerce.controller.dto

import com.musinsa.commerce.domain.Category
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive

data class CreateCategoryDto(
    @field:Positive(message = "ID는 양수여야 합니다")
    val id: Long? = null,

    @field:NotBlank(message = "카테고리 이름은 필수입니다")
    val name: String,

    val parentId: Long? = null
) {
    fun toEntity(level: Int) = Category(
        id = this.id,
        name = this.name,
        parentId = this.parentId,
        level = level
    )
}
