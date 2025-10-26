package com.example.test

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Quản lý sản phẩm",
                                    textAlign = TextAlign.Center,
                                    color = Color.White,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0xFF009688)
                            )
                        )
                    }
                ) { innerPadding ->
                    FirebaseUI(LocalContext.current, Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun FirebaseUI(context: Context, modifier: Modifier = Modifier) {
    val productName = remember { mutableStateOf("") }
    val productPrice = remember { mutableStateOf("") }
    val productDescription = remember { mutableStateOf("") }
    val imageUrl = remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(Color.White),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = productName.value,
            onValueChange = { productName.value = it },
            placeholder = { Text("Tên sản phẩm") },
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = productPrice.value,
            onValueChange = { productPrice.value = it },
            placeholder = { Text("Giá sản phẩm") },
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = productDescription.value,
            onValueChange = { productDescription.value = it },
            placeholder = { Text("Mô tả sản phẩm") },
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = imageUrl.value,
            onValueChange = { imageUrl.value = it },
            placeholder = { Text("URL hình ảnh") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (TextUtils.isEmpty(productName.value)) {
                    Toast.makeText(context, "Nhập tên sản phẩm", Toast.LENGTH_SHORT).show()
                } else {
                    addProductToFirebase(
                        name = productName.value,
                        price = productPrice.value,
                        desc = productDescription.value,
                        imageUrl = imageUrl.value,
                        context = context
                    )
                    // Xóa nội dung sau khi thêm
                    productName.value = ""
                    productPrice.value = ""
                    productDescription.value = ""
                    imageUrl.value = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Thêm sản phẩm")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                context.startActivity(Intent(context, ProductListActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Xem danh sách sản phẩm")
        }
    }
}

fun addProductToFirebase(
    name: String,
    price: String,
    desc: String,
    imageUrl: String,
    context: Context
) {
    val db = FirebaseFirestore.getInstance()
    val collection: CollectionReference = db.collection("Products")

    val product = Product(
        productName = name,
        productPrice = price.toDoubleOrNull() ?: 0.0,
        productDescription = desc,
        imageUrl = imageUrl
    )

    // ✅ Chỉ thêm 1 lần và cập nhật productID sau khi thêm
    collection.add(product)
        .addOnSuccessListener { docRef ->
            docRef.update("productID", docRef.id)
            Toast.makeText(context, "✅ Đã thêm sản phẩm!", Toast.LENGTH_SHORT).show()
        }
        .addOnFailureListener { e ->
            Toast.makeText(context, "❌ Lỗi khi thêm: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
}
