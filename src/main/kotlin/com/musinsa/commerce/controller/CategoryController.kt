package com.musinsa.commerce.controller

import com.musinsa.commerce.controller.dto.CategoryDto
import com.musinsa.commerce.controller.dto.CreateCategoryDto
import com.musinsa.commerce.controller.dto.UpdateCategoryDto
import com.musinsa.commerce.service.CategoryService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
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

    @PostMapping
    fun createCategory(
        @Valid @RequestBody createDto: CreateCategoryDto
    ): ResponseEntity<CategoryDto> {
        val category = categoryService.createCategory(createDto)
        return ResponseEntity.status(HttpStatus.CREATED).body(category)
    }

    @PutMapping("/{id}")
    fun updateCategory(
        @PathVariable id: Long,
        @Valid @RequestBody updateDto: UpdateCategoryDto
    ): ResponseEntity<CategoryDto> {
        val category = categoryService.updateCategory(id, updateDto)
        return ResponseEntity.ok(category)
    }

    @DeleteMapping("/{id}")
    fun deleteCategory(@PathVariable id: Long): ResponseEntity<Void> {
        categoryService.deleteCategory(id)
        return ResponseEntity.noContent().build()
    }
}
