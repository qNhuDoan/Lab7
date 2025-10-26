package com.example.test

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

class UpdateProductActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val id = intent.getStringExtra("id")
            val name = remember { mutableStateOf(intent.getStringExtra("name") ?: "") }
            val price = remember { mutableStateOf(intent.getStringExtra("price") ?: "") }
            val desc = remember { mutableStateOf(intent.getStringExtra("desc") ?: "") }
            val img = remember { mutableStateOf(intent.getStringExtra("img") ?: "") }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Cập nhật sản phẩm", color = Color.White, textAlign = TextAlign.Center) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF009688)),
                        navigationIcon = {
                            IconButton(onClick = { finish() }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Trở về",
                                    tint = Color.White
                                )
                            }
                        }
                    )
                }
            ) { padding ->
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // ✅ Các ô nhập liệu có chiều cao đồng đều
                        TextField(
                            value = name.value,
                            onValueChange = { name.value = it },
                            label = { Text("Tên sản phẩm") },
                            singleLine = true,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )

                        TextField(
                            value = price.value,
                            onValueChange = { price.value = it },
                            label = { Text("Giá sản phẩm") },
                            singleLine = true,
                            maxLines = 1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )

                        TextField(
                            value = desc.value,
                            onValueChange = { desc.value = it },
                            label = { Text("Mô tả") },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )

                        TextField(
                            value = img.value,
                            onValueChange = { img.value = it },
                            label = { Text("URL hình ảnh") },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )

                        // ✅ Nút cập nhật
                        Button(
                            onClick = {
                                updateProductToFirebase(
                                    id,
                                    name.value,
                                    price.value,
                                    desc.value,
                                    img.value,
                                    this@UpdateProductActivity
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        ) {
                            Text("Cập nhật")
                        }
                    }
                }
            }
        }
    }
}

// ✅ Hàm cập nhật Firestore
fun updateProductToFirebase(
    id: String?,
    name: String,
    price: String,
    desc: String,
    img: String,
    context: Context
) {
    val db = FirebaseFirestore.getInstance()

    if (id.isNullOrEmpty()) {
        Toast.makeText(context, "Không tìm thấy ID sản phẩm!", Toast.LENGTH_SHORT).show()
        return
    }

    val updated = Product(
        productID = id,
        productName = name,
        productPrice = price.toDoubleOrNull() ?: 0.0,
        productDescription = desc,
        imageUrl = img
    )

    db.collection("Products").document(id)
        .set(updated)
        .addOnSuccessListener {
            Toast.makeText(context, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
            val intent = Intent(context, ProductListActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            context.startActivity(intent)
        }
        .addOnFailureListener { e ->
            Toast.makeText(context, "Lỗi khi cập nhật: ${e.message}", Toast.LENGTH_LONG).show()
        }
}
