package com.musinsa.commerce.config

import com.musinsa.commerce.service.CategoryService
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class CategoryCacheInitializer(
    private val categoryService: CategoryService
) : ApplicationRunner {

    override fun run(args: ApplicationArguments?) {
        categoryService.refreshCache()
    }
}
