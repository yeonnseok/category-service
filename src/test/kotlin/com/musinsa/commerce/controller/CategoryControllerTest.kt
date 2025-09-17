package com.musinsa.commerce.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.musinsa.commerce.controller.dto.CategoryDto
import com.musinsa.commerce.controller.dto.CreateCategoryDto
import com.musinsa.commerce.service.CategoryService
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@WebMvcTest(CategoryController::class)
class CategoryControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var categoryService: CategoryService

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `getCategory should return category with hierarchy by default`() {
        // given
        val categoryId = 10L
        val category = CategoryDto(
            id = 10,
            name = "티셔츠",
            parentId = 1,
            level = 2,
            children = listOf(
                CategoryDto(100, "반팔 티셔츠", 10, 3, emptyList()),
                CategoryDto(101, "긴팔 티셔츠", 10, 3, emptyList())
            )
        )
        given(categoryService.getCategory(categoryId, true)).willReturn(category)

        // when & then
        mockMvc.perform(get("/api/categories/{id}", categoryId))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.name").value("티셔츠"))
            .andExpect(jsonPath("$.children[0].id").value(100))
            .andExpect(jsonPath("$.children[0].name").value("반팔 티셔츠"))
    }

    @Test
    fun `getCategory should return category without hierarchy when withHierarchy is false`() {
        // given
        val categoryId = 10L
        val category = CategoryDto(10, "티셔츠", 1, 2, emptyList())
        given(categoryService.getCategory(categoryId, false)).willReturn(category)

        // when & then
        mockMvc.perform(get("/api/categories/{id}?withHierarchy=false", categoryId))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.name").value("티셔츠"))
            .andExpect(jsonPath("$.children").isEmpty())
    }

    @Test
    fun `getCategoryTree should return hierarchical tree structure`() {
        // given
        val treeStructure = listOf(
            CategoryDto(
                id = 1,
                name = "상의",
                parentId = null,
                level = 1,
                children = listOf(
                    CategoryDto(10, "티셔츠", 1, 2, emptyList()),
                    CategoryDto(11, "셔츠", 1, 2, emptyList())
                )
            ),
            CategoryDto(
                id = 2,
                name = "하의",
                parentId = null,
                level = 1,
                children = listOf(
                    CategoryDto(20, "청바지", 2, 2, emptyList()),
                    CategoryDto(21, "슬랙스", 2, 2, emptyList())
                )
            )
        )
        given(categoryService.getCategoryTree()).willReturn(treeStructure)

        // when & then
        mockMvc.perform(get("/api/categories/tree"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].name").value("상의"))
            .andExpect(jsonPath("$[0].children[0].id").value(10))
            .andExpect(jsonPath("$[0].children[0].name").value("티셔츠"))
            .andExpect(jsonPath("$[1].id").value(2))
            .andExpect(jsonPath("$[1].name").value("하의"))
    }

    @Test
    fun `createCategory should create new category with auto-generated id`() {
        // given
        val createDto = CreateCategoryDto(
            id = null,
            name = "새카테고리",
            parentId = 1L,
            level = 2
        )

        val createdCategory = CategoryDto(
            id = 999L,
            name = "새카테고리",
            parentId = 1L,
            level = 2,
            children = emptyList()
        )

        given(categoryService.createCategory(any(CreateCategoryDto::class.java))).willReturn(createdCategory)

        // when & then
        mockMvc.perform(
            post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(999))
            .andExpect(jsonPath("$.name").value("새카테고리"))
            .andExpect(jsonPath("$.parentId").value(1))
            .andExpect(jsonPath("$.level").value(2))
    }

    @Test
    fun `createCategory should create new category with specified id`() {
        // given
        val createDto = CreateCategoryDto(
            id = 999L,
            name = "새카테고리",
            parentId = 1L,
            level = 2
        )

        val createdCategory = CategoryDto(
            id = 999L,
            name = "새카테고리",
            parentId = 1L,
            level = 2,
            children = emptyList()
        )

        given(categoryService.createCategory(any(CreateCategoryDto::class.java))).willReturn(createdCategory)

        // when & then
        mockMvc.perform(
            post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDto))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(999))
            .andExpect(jsonPath("$.name").value("새카테고리"))
            .andExpect(jsonPath("$.parentId").value(1))
            .andExpect(jsonPath("$.level").value(2))
    }

    @Test
    fun `createCategory should return bad request when name is blank`() {
        // given
        val invalidDto = mapOf(
            "id" to 999,
            "name" to "",
            "parentId" to 1,
            "level" to 2
        )

        // when & then
        mockMvc.perform(
            post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto))
        )
            .andExpect(status().isBadRequest)
    }
}
