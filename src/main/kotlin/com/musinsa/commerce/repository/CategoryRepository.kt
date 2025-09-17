package com.musinsa.commerce.repository

import com.musinsa.commerce.domain.Category
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CategoryRepository : JpaRepository<Category, Long> {
    fun findByParentId(parentId: Long): List<Category>
}
