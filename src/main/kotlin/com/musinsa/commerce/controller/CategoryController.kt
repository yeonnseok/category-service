package com.musinsa.commerce.controller

import com.musinsa.commerce.dto.CategoryDto
import com.musinsa.commerce.service.CategoryService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/categories")
class CategoryController(
    private val categoryService: CategoryService
) {

    @GetMapping("/{id}")
    fun getCategory(
        @PathVariable id: Long,
        @RequestParam(required = false, defaultValue = "true") withHierarchy: Boolean
    ): ResponseEntity<CategoryDto> {
        val category = categoryService.getCategory(id, withHierarchy)
        return ResponseEntity.ok(category)
    }

    @GetMapping("/tree")
    fun getCategoryTree(): ResponseEntity<List<CategoryDto>> {
        val categories = categoryService.getCategoryTree()
        return ResponseEntity.ok(categories)
    }
}