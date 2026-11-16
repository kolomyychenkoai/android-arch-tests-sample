package com.example.catalog.uitest.support

import com.example.catalog.data.Item
import com.example.catalog.data.ItemDetails

/** Тестовые данные. Тесты берут их отсюда, а не собирают модели приложения сами. */
object Fixtures {
    private val categories = listOf("Phones", "Laptops", "Audio", "Cameras")

    fun item(id: Int, title: String = "Item $id", price: Double = id * 10.5) =
        Item(id = id, title = title, price = price, category = categories[id % categories.size])

    fun items(count: Int, from: Int = 1) = (from until from + count).map { item(it) }

    fun details(id: Int, inStock: Boolean = true) = item(id).let {
        ItemDetails(
            id = it.id,
            title = it.title,
            price = it.price,
            category = it.category,
            description = "Description of ${it.title}",
            inStock = inStock,
        )
    }
}
