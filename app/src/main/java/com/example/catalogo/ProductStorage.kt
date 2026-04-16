package com.example.catalogo

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ProductStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("products_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_PRODUCTS = "products_list"
    }

    fun saveProducts(products: List<Producto>) {
        val json = gson.toJson(products)
        prefs.edit().putString(KEY_PRODUCTS, json).apply()
    }

    fun getProducts(): List<Producto> {
        val json = prefs.getString(KEY_PRODUCTS, null) ?: return emptyList()
        val type = object : TypeToken<List<Producto>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun addProduct(product: Producto) {
        val products = getProducts().toMutableList()
        products.add(product)
        saveProducts(products)
    }

    fun updateProduct(oldProduct: Producto, newProduct: Producto) {
        val products = getProducts().toMutableList()
        val index = products.indexOfFirst { it.id == oldProduct.id }
        if (index != -1) {
            products[index] = newProduct
            saveProducts(products)
        }
    }

    fun deleteProduct(product: Producto) {
        val products = getProducts().toMutableList()
        products.removeAll { it.id == product.id }
        saveProducts(products)
    }
}