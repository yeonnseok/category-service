package com.musinsa.commerce.service

import com.musinsa.commerce.domain.Category
import com.musinsa.commerce.controller.dto.CreateCategoryDto
import com.musinsa.commerce.exception.CategoryNotFoundException
import com.musinsa.commerce.repository.CategoryRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class CategoryServiceCreateTest {

    @Mock
    private lateinit var categoryRepository: CategoryRepository

    @InjectMocks
    private lateinit var categoryService: CategoryService

    @BeforeEach
    fun setup() {
        // Setup initial data for cache
        val categories = listOf(
            Category(1, "상의", null, 1),
            Category(10, "티셔츠", 1, 2)
        )
        `when`(categoryRepository.findAll()).thenReturn(categories)
        categoryService.refreshCache()
    }

    @Test
    fun `createCategory should create category with auto-generated id`() {
        // given
        val createDto = CreateCategoryDto(
            id = null, // auto-increment
            name = "자동생성ID카테고리",
            parentId = null,
            level = 1
        )

        val savedCategory = Category(
            id = 999L, // auto-generated
            name = "자동생성ID카테고리",
            parentId = null,
            level = 1
        )

        `when`(categoryRepository.save(any(Category::class.java))).thenReturn(savedCategory)

        // Mock refreshed data after save
        val updatedCategories = listOf(
            Category(1, "상의", null, 1),
            Category(10, "티셔츠", 1, 2),
            savedCategory
        )
        `when`(categoryRepository.findAll()).thenReturn(updatedCategories)

        // when
        val result = categoryService.createCategory(createDto)

        // then
        assertNotNull(result)
        assertEquals(999L, result.id) // auto-generated ID
        assertEquals("자동생성ID카테고리", result.name)
        verify(categoryRepository, times(1)).save(any(Category::class.java))
    }

    @Test
    fun `createCategory should create root category successfully`() {
        // given
        val createDto = CreateCategoryDto(
            id = 100L,
            name = "새로운 상위 카테고리",
            parentId = null,
            level = 1
        )

        val savedCategory = Category(
            id = 100L,
            name = "새로운 상위 카테고리",
            parentId = null,
            level = 1
        )

        `when`(categoryRepository.save(any(Category::class.java))).thenReturn(savedCategory)

        // Mock refreshed data after save
        val updatedCategories = listOf(
            Category(1, "상의", null, 1),
            Category(10, "티셔츠", 1, 2),
            savedCategory
        )
        `when`(categoryRepository.findAll()).thenReturn(updatedCategories)

        // when
        val result = categoryService.createCategory(createDto)

        // then
        assertNotNull(result)
        assertEquals(100L, result.id)
        assertEquals("새로운 상위 카테고리", result.name)
        assertNull(result.parentId)
        assertEquals(1, result.level)
        verify(categoryRepository, times(1)).save(any(Category::class.java))
    }

    @Test
    fun `createCategory should create child category successfully`() {
        // given
        val createDto = CreateCategoryDto(
            id = 200L,
            name = "새로운 하위 카테고리",
            parentId = 1L,
            level = 2
        )

        val parentCategory = Category(1, "상의", null, 1)
        `when`(categoryRepository.findById(1L)).thenReturn(Optional.of(parentCategory))

        val savedCategory = Category(
            id = 200L,
            name = "새로운 하위 카테고리",
            parentId = 1L,
            level = 2
        )

        `when`(categoryRepository.save(any(Category::class.java))).thenReturn(savedCategory)

        // Mock refreshed data after save
        val updatedCategories = listOf(
            Category(1, "상의", null, 1),
            Category(10, "티셔츠", 1, 2),
            savedCategory
        )
        `when`(categoryRepository.findAll()).thenReturn(updatedCategories)

        // when
        val result = categoryService.createCategory(createDto)

        // then
        assertNotNull(result)
        assertEquals(200L, result.id)
        assertEquals("새로운 하위 카테고리", result.name)
        assertEquals(1L, result.parentId)
        assertEquals(2, result.level)
        verify(categoryRepository, times(1)).findById(1L)
        verify(categoryRepository, times(1)).save(any(Category::class.java))
    }

    @Test
    fun `createCategory should throw exception when id already exists`() {
        // given
        val createDto = CreateCategoryDto(
            id = 1L, // existing id
            name = "중복카테고리",
            parentId = null,
            level = 1
        )

        `when`(categoryRepository.existsById(1L)).thenReturn(true)

        // when & then
        val exception = assertThrows<IllegalArgumentException> {
            categoryService.createCategory(createDto)
        }

        assertTrue(exception.message!!.contains("already exists"))
        verify(categoryRepository, never()).save(any(Category::class.java))
    }

    @Test
    fun `createCategory should throw exception when parent category not found`() {
        // given
        val createDto = CreateCategoryDto(
            id = 300L,
            name = "새카테고리",
            parentId = 999L,
            level = 2
        )

        `when`(categoryRepository.findById(999L)).thenReturn(Optional.empty())

        // when & then
        val exception = assertThrows<CategoryNotFoundException> {
            categoryService.createCategory(createDto)
        }

        assertTrue(exception.message!!.contains("Parent category not found"))
        verify(categoryRepository, never()).save(any(Category::class.java))
    }
}
