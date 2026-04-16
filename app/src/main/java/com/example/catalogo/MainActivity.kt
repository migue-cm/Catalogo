package com.example.catalogo

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var productAdapter: ProductAdapter
    private lateinit var productStorage: ProductStorage
    private val products = mutableListOf<Producto>()
    private var nextId = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        loadProducts()

        // Botón para agregar producto
        findViewById<FloatingActionButton>(R.id.fabAddProduct).setOnClickListener {
            showAddProductDialog()
        }
    }

    private fun initViews() {
        productStorage = ProductStorage(this)
        recyclerView = findViewById(R.id.recyclerView)
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(products) { product ->
            showProductDetails(product)
        }
        recyclerView.apply {
            adapter = productAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun loadProducts() {
        products.clear()
        products.addAll(productStorage.getProducts())
        productAdapter.updateProducts(products)

        // Generar próximo ID
        nextId = if (products.isEmpty()) 1
        else products.maxOf { it.id } + 1
    }

    private fun showAddProductDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_product, null)
        val etName = dialogView.findViewById<EditText>(R.id.etProductName)
        val etQuantity = dialogView.findViewById<EditText>(R.id.etQuantity)
        val etPrice = dialogView.findViewById<EditText>(R.id.etPrice)
        
        

        AlertDialog.Builder(this)
            .setTitle("Agregar Producto")
            .setView(dialogView)
            .setPositiveButton("Agregar") { _, _ ->
                val name = etName.text.toString().trim()
                val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
                val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0

                if (name.isNotEmpty() && quantity > 0 && price > 0) {
                    val product = Producto(nextId++, name, quantity, price)
                    productStorage.addProduct(product)
                    loadProducts()
                    Toast.makeText(this, "Producto agregado", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Complete todos los campos correctamente", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showProductDetails(product: Producto) {
        AlertDialog.Builder(this)
            .setTitle(product.name)
            .setMessage("""
                Nombre: ${product.name}
                Cantidad: ${product.quantity}
                Precio: $${String.format("%.2f", product.price)}
                Total: $${String.format("%.2f", product.price * product.quantity)}
            """.trimIndent())
            .setPositiveButton("OK", null)
            .show()
    }
}
