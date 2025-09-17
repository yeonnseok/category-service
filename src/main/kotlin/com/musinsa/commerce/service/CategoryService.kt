package com.musinsa.commerce.service

import com.musinsa.commerce.domain.Category
import com.musinsa.commerce.controller.dto.CategoryDto
import com.musinsa.commerce.controller.dto.CreateCategoryDto
import com.musinsa.commerce.exception.CategoryNotFoundException
import com.musinsa.commerce.repository.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.concurrent.ConcurrentHashMap

@Service
@Transactional(readOnly = true)
class CategoryService(
    private val categoryRepository: CategoryRepository
) {

    private val categoryCache = ConcurrentHashMap<Long, CategoryDto>()
    private var rootCategories: List<CategoryDto> = emptyList()

    fun refreshCache() {
        val allCategories = categoryRepository.findAll()
        val childrenMap = allCategories.groupBy { it.parentId }

        val trees = allCategories
            .filter { it.parentId == null }
            .map { buildTree(it, childrenMap) }

        rootCategories = trees

        categoryCache.clear()
        trees.forEach { tree ->
            populateCache(tree)
        }
    }

    private fun populateCache(categoryDto: CategoryDto) {
        categoryCache[categoryDto.id] = categoryDto
        categoryDto.children.forEach { child ->
            populateCache(child)
        }
    }

    fun getCategory(id: Long, withHierarchy: Boolean? = true): CategoryDto {
        if (withHierarchy == false) {
            val category = categoryRepository.findById(id)
                .orElseThrow { CategoryNotFoundException("Category not found with id: $id") }
            return CategoryDto.from(category)
        }

        if (categoryCache.isEmpty()) {
            refreshCache()
        }

        return categoryCache[id]
            ?: throw CategoryNotFoundException("Category not found with id: $id")
    }

    fun getCategoryTree(): List<CategoryDto> {
        return rootCategories
    }

    @Transactional
    fun createCategory(createDto: CreateCategoryDto): CategoryDto {
        if (createDto.id != null && categoryRepository.existsById(createDto.id)) {
            throw IllegalArgumentException("Category already exists with id: ${createDto.id}")
        }

        if (createDto.parentId != null) {
            categoryRepository.findById(createDto.parentId)
                .orElseThrow {
                    CategoryNotFoundException("Parent category not found with id: ${createDto.parentId}")
                }
        }

        val savedCategory = categoryRepository.save(createDto.toEntity())

        refreshCache()

        return categoryCache[savedCategory.id]
            ?: CategoryDto.from(savedCategory)
    }

    private fun buildTree(category: Category, childrenMap: Map<Long?, List<Category>>): CategoryDto {
        val children = childrenMap[category.id] ?: emptyList()
        return CategoryDto(
            id = requireNotNull(category.id),
            name = category.name,
            parentId = category.parentId,
            level = category.level,
            children = children.map { buildTree(it, childrenMap) }
        )
    }

}
