package com.example.core.mapper

interface Mapper<T, R> {
    fun map(data: T): R
}
