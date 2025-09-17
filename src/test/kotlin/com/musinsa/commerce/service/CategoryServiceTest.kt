package com.musinsa.commerce.service

import com.musinsa.commerce.domain.Category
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
class CategoryServiceTest {

    @Mock
    private lateinit var categoryRepository: CategoryRepository

    @InjectMocks
    private lateinit var categoryService: CategoryService

    @BeforeEach
    fun setup() {
        // Setup test data for cache initialization
        val categories = listOf(
            Category(1, "상의", null, 1),
            Category(2, "하의", null, 1),
            Category(10, "티셔츠", 1, 2),
            Category(11, "셔츠", 1, 2),
            Category(100, "반팔 티셔츠", 10, 3),
            Category(101, "긴팔 티셔츠", 10, 3)
        )
        `when`(categoryRepository.findAll()).thenReturn(categories)
        categoryService.refreshCache()
    }

    @Test
    fun `getCategory with hierarchy should return category from cache with children`() {
        // when
        val result = categoryService.getCategory(10, true)

        // then
        assertEquals(10, result.id)
        assertEquals("티셔츠", result.name)
        assertEquals(2, result.children.size)
        assertEquals("반팔 티셔츠", result.children[0].name)
        assertEquals("긴팔 티셔츠", result.children[1].name)
    }

    @Test
    fun `getCategory without hierarchy should return category without children`() {
        // given
        val category = Category(10, "티셔츠", 1, 2)
        `when`(categoryRepository.findById(10L)).thenReturn(Optional.of(category))

        // when
        val result = categoryService.getCategory(10, false)

        // then
        assertEquals(10, result.id)
        assertEquals("티셔츠", result.name)
        assertTrue(result.children.isEmpty())
    }

    @Test
    fun `getCategory should throw exception when category not found in cache`() {
        // when & then
        assertThrows<CategoryNotFoundException> {
            categoryService.getCategory(999, true)
        }
    }

    @Test
    fun `getCategory should throw exception when category not found in repository`() {
        // given
        `when`(categoryRepository.findById(999L)).thenReturn(Optional.empty())

        // when & then
        assertThrows<CategoryNotFoundException> {
            categoryService.getCategory(999, false)
        }
    }

    @Test
    fun `getCategoryTree should return hierarchical structure from cache`() {
        // when
        val result = categoryService.getCategoryTree()

        // then
        assertEquals(2, result.size) // 2 root categories

        val topCategory = result.find { it.name == "상의" }
        assertNotNull(topCategory)
        assertEquals(2, topCategory!!.children.size) // 티셔츠, 셔츠

        val tshirtCategory = topCategory.children.find { it.name == "티셔츠" }
        assertNotNull(tshirtCategory)
        assertEquals(2, tshirtCategory!!.children.size) // 반팔 티셔츠, 긴팔 티셔츠
        assertEquals("반팔 티셔츠", tshirtCategory.children[0].name)
        assertEquals("긴팔 티셔츠", tshirtCategory.children[1].name)
    }

    @Test
    fun `getCategoryTree should handle empty categories`() {
        // given
        `when`(categoryRepository.findAll()).thenReturn(emptyList())
        categoryService.refreshCache()

        // when
        val result = categoryService.getCategoryTree()

        // then
        assertTrue(result.isEmpty())
    }

    @Test
    fun `refreshCache should update cache with new data`() {
        // given
        val newCategories = listOf(
            Category(1, "새상의", null, 1),
            Category(10, "새티셔츠", 1, 2)
        )
        `when`(categoryRepository.findAll()).thenReturn(newCategories)

        // when
        categoryService.refreshCache()
        val result = categoryService.getCategoryTree()

        // then
        assertEquals(1, result.size)
        assertEquals("새상의", result[0].name)
        assertEquals("새티셔츠", result[0].children[0].name)
    }
}