package com.musinsa.commerce.controller.dto

import jakarta.validation.constraints.NotBlank

data class UpdateCategoryDto(
    @field:NotBlank(message = "카테고리 이름은 필수입니다")
    val name: String,

    val parentId: Long? = null
)