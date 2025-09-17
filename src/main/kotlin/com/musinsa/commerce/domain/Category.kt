package com.musinsa.commerce.domain

import jakarta.persistence.*

@Entity
@Table(name = "categories")
data class Category(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, length = 100)
    val name: String,

    @Column(name = "parent_id")
    val parentId: Long? = null,

    @Column(nullable = false)
    val level: Int
)
