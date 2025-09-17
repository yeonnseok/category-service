package com.musinsa.commerce.service

import com.musinsa.commerce.domain.Category
import com.musinsa.commerce.controller.dto.CategoryDto
import com.musinsa.commerce.controller.dto.CreateCategoryDto
import com.musinsa.commerce.controller.dto.UpdateCategoryDto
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

        val level = if (createDto.parentId != null) {
            val parentCategory = categoryRepository.findById(createDto.parentId)
                .orElseThrow { CategoryNotFoundException("Parent category not found with id: ${createDto.parentId}") }
            parentCategory.level + 1
        } else {
            1
        }

        val savedCategory = categoryRepository.save(createDto.toEntity(level))

        refreshCache()

        return categoryCache[savedCategory.id]
            ?: CategoryDto.from(savedCategory)
    }

    @Transactional
    fun updateCategory(id: Long, updateDto: UpdateCategoryDto): CategoryDto {
        val existingCategory = categoryRepository.findById(id)
            .orElseThrow { CategoryNotFoundException("Category not found with id: $id") }

        val newLevel = if (updateDto.parentId != existingCategory.parentId) {
            if (updateDto.parentId != null) {
                val parentCategory = categoryRepository.findById(updateDto.parentId)
                    .orElseThrow { CategoryNotFoundException("Parent category not found with id: ${updateDto.parentId}") }

                if (isDescendantOf(updateDto.parentId, id)) {
                    throw IllegalArgumentException("Cannot set a descendant as parent (circular reference)")
                }

                parentCategory.level + 1
            } else {
                1
            }
        } else {
            existingCategory.level
        }

        val updatedCategory = Category(
            id = id,
            name = updateDto.name,
            parentId = updateDto.parentId,
            level = newLevel
        )

        val savedCategory = categoryRepository.save(updatedCategory)

        if (newLevel != existingCategory.level) {
            updateDescendantLevels(id, newLevel)
        }

        refreshCache()

        return categoryCache[savedCategory.id]
            ?: CategoryDto.from(savedCategory)
    }

    @Transactional
    fun deleteCategory(id: Long) {
        if (!categoryRepository.existsById(id)) {
            throw CategoryNotFoundException("Category not found with id: $id")
        }

        val hasChildren = categoryRepository.findByParentId(id).isNotEmpty()
        if (hasChildren) {
            throw IllegalArgumentException("Cannot delete category with children")
        }

        categoryRepository.deleteById(id)
        refreshCache()
    }

    private fun isDescendantOf(possibleDescendantId: Long, ancestorId: Long): Boolean {
        var currentId: Long? = possibleDescendantId

        while (currentId != null) {
            if (currentId == ancestorId) {
                return true
            }

            val category = categoryRepository.findById(currentId)
            currentId = category.orElse(null)?.parentId
        }

        return false
    }

    private fun updateDescendantLevels(parentId: Long, parentLevel: Int) {
        val children = categoryRepository.findByParentId(parentId)
        children.forEach { child ->
            val updatedChild = Category(
                id = child.id,
                name = child.name,
                parentId = child.parentId,
                level = parentLevel + 1
            )
            categoryRepository.save(updatedChild)

            child.id?.let { updateDescendantLevels(it, parentLevel + 1) }
        }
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
