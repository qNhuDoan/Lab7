package com.example.test

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

class ProductListActivity : ComponentActivity() {

    private val productList = mutableStateListOf<Product>()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = FirebaseFirestore.getInstance()

        setContent {
            LaunchedEffect(Unit) {
                db.collection("Products").get()
                    .addOnSuccessListener { docs ->
                        productList.clear()
                        for (d in docs) {
                            val p = d.toObject(Product::class.java)
                            p.productID = d.id
                            productList.add(p)
                        }
                    }
                    .addOnFailureListener {
                        Toast.makeText(this@ProductListActivity, "Không lấy được dữ liệu!", Toast.LENGTH_SHORT).show()
                    }
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Danh sách sản phẩm", color = Color.White) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF009688)),
                        navigationIcon = {
                            IconButton(onClick = { finish() }) {
                                Icon(
                                    imageVector = Icons.Filled.ArrowBack,
                                    contentDescription = "Trở về",
                                    tint = Color.White
                                )
                            }
                        }
                    )
                }
            ) { padding ->
                LazyColumn(modifier = Modifier.padding(padding)) {
                    items(productList) { item ->
                        ProductCard(item, this@ProductListActivity)
                    }
                }
            }
        }
    }

    fun removeProductFromList(product: Product) {
        val index = productList.indexOfFirst { it.productID == product.productID }
        if (index != -1) {
            productList.removeAt(index)
        }
    }
}

@Composable
fun ProductCard(item: Product, context: Context) {
    val activity = context as? ProductListActivity

    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Image(
                painter = rememberAsyncImagePainter(item.imageUrl),
                contentDescription = item.productName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
            Text(text = item.productName ?: "", fontWeight = FontWeight.Bold)
            Text(text = "Giá: ${item.productPrice}")
            Text(text = item.productDescription ?: "")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = {
                    val i = Intent(context, UpdateProductActivity::class.java)
                    i.putExtra("id", item.productID)
                    i.putExtra("name", item.productName)
                    i.putExtra("price", item.productPrice)
                    i.putExtra("desc", item.productDescription)
                    i.putExtra("img", item.imageUrl)
                    context.startActivity(i)
                }) { Text("Sửa") }

                Button(onClick = {
                    item.productID?.let { id ->
                        FirebaseFirestore.getInstance()
                            .collection("Products")
                            .document(id)
                            .delete()
                            .addOnSuccessListener {
                                Toast.makeText(context, "Đã xóa!", Toast.LENGTH_SHORT).show()
                                activity?.removeProductFromList(item)
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Xóa thất bại!", Toast.LENGTH_SHORT).show()
                            }
                    }
                }) { Text("Xóa") }
            }
        }
    }
}
