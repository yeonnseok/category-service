package com.musinsa.commerce.exception

class CategoryNotFoundException(message: String) : RuntimeException(message)

class DuplicateCategoryException(message: String) : RuntimeException(message)

class InvalidCategoryHierarchyException(message: String) : RuntimeException(message)