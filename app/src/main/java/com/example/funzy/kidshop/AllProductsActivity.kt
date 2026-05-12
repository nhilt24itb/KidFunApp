package com.example.funzy.kidshop

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.funzy.model.Product
import com.example.funzy.model.Rating
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.KidShopViewModel
import com.example.kidfun.ui.theme.AccentColor
import com.example.kidfun.ui.theme.BackgroundColor
import com.example.kidfun.ui.theme.PrimaryColor
import com.example.kidfun.ui.theme.TextPrimary
import java.text.Normalizer
import java.util.regex.Pattern

class AllProductsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AllProductsScreen(
                onBack = { finish() },
                onDismiss = { finish() },
                onProductUpdated = {}
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllProductsScreen(
    adminViewModel: KidShopViewModel = viewModel(),
    onBack: () -> Unit,
    onDismiss: () -> Unit,
    onProductUpdated: (Product) -> Unit
) {
    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("0") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    val isLoading by adminViewModel.isLoading.collectAsState()
    val ratingsMap = remember { mutableStateMapOf<Int, List<Rating>>() }
    val Options = listOf("Đồ chơi", "Quần áo", "Giày dép", "Trang sức")
    val context = LocalContext.current
    val sessionManager = remember { SessionManager.getInstance(context) }
    val isAdmin = remember { sessionManager.isAdmin() }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedImageUri = uri
    }
    val products by adminViewModel.products.collectAsState()

    // Fetch sản phẩm khi vào màn hình
    LaunchedEffect(Unit) {
        adminViewModel.fetchProduct()
    }

    // Lắng nghe khi thêm/sửa/xóa thành công → tự đóng dialog và reset form
    LaunchedEffect(Unit) {
        adminViewModel.operationSuccess.collect {
            showAddDialog = false
            showEditDialog = false
            productToEdit = null
            selectedImageUri = null
            name = ""
            price = ""
            rating = "0"
            description = ""
            category = ""
            errorMessage = null
        }
    }

    val filteredProducts = products.filter {
        it.name.removeDiacritics().contains(searchQuery.trim().removeDiacritics())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        if (isSearching) {
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Tìm sản phẩm...") },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedIndicatorColor = PrimaryColor,
                                    unfocusedIndicatorColor = PrimaryColor,
                                    cursorColor = PrimaryColor
                                )
                            )
                        } else {
                            Text(
                                "Tất cả sản phẩm",
                                fontSize = 18.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = PrimaryColor
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            isSearching = !isSearching
                            if (!isSearching) searchQuery = ""
                        }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Tìm kiếm",
                                tint = PrimaryColor
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BackgroundColor
                    )
                )
            },
            floatingActionButton = {
                if (isAdmin && !isLoading) {
                    FloatingActionButton(
                        onClick = { showAddDialog = true },
                        containerColor = PrimaryColor
                    ) {
                        Text("+", color = Color.White, fontSize = 24.sp)
                    }
                }
            },
            floatingActionButtonPosition = FabPosition.End
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredProducts.chunked(2)) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { product ->
                            ProductItemStyled(
                                product = product,
                                ratings = ratingsMap[product.id] ?: emptyList(),
                                modifier = Modifier.weight(1f),
                                isAdmin = isAdmin,
                                onDeleteClick = { productToDelete = it },
                                onEditClick = { productToEdit = it; showEditDialog = true },
                                onClick = { selectedProduct ->
                                    val intent =
                                        Intent(context, ProductDetailActivity::class.java)
                                            .apply {
                                                putExtra("id", selectedProduct.id)
                                                putExtra("name", selectedProduct.name)
                                                putExtra("price", selectedProduct.price)
                                                putExtra("description", selectedProduct.description)
                                                putExtra("rating", selectedProduct.rating)
                                                putExtra("imageUrl", selectedProduct.imageUrl)
                                                putExtra("category", selectedProduct.category)
                                            }
                                    context.startActivity(intent)
                                }
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Dialog thêm sản phẩm
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { if (!isLoading) showAddDialog = false },
                title = { Text("Thêm sản phẩm") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (selectedImageUri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(selectedImageUri),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(100.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .padding(bottom = 8.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        Button(
                            onClick = { pickImage.launch("image/*") },
                            enabled = !isLoading,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Chọn ảnh")
                        }

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Tên") },
                            enabled = !isLoading
                        )

                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it },
                            label = { Text("Giá") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !isLoading
                        )

                        OutlinedTextField(
                            value = rating,
                            onValueChange = { rating = it },
                            label = { Text("Đánh giá (0.0 - 5.0)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            enabled = !isLoading
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Mô tả") },
                            enabled = !isLoading
                        )

                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { if (!isLoading) expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Danh mục") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                enabled = !isLoading
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                Options.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            category = option
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        errorMessage?.let {
                            Text(text = it, color = MaterialTheme.colorScheme.error)
                        }

                        // Loading indicator bên trong dialog khi đang upload
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(top = 8.dp),
                                color = Color(0xFF00BAFF)
                            )
                            Text(
                                "Đang tải lên, vui lòng chờ...",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (selectedImageUri != null && name.isNotBlank() && category.isNotBlank()) {
                                adminViewModel.uploadAndSave(
                                    uri = selectedImageUri!!,
                                    name = name,
                                    price = price,
                                    description = description,
                                    rating = rating.toFloatOrNull() ?: 0f,
                                    category = category,
                                    context = context
                                )
                                // KHÔNG đóng dialog ở đây — để loading hiện lên
                            } else {
                                errorMessage = "Vui lòng điền đầy đủ thông tin và chọn ảnh"
                            }
                        },
                        enabled = !isLoading
                    ) {
                        Text("Thêm")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showAddDialog = false },
                        enabled = !isLoading
                    ) {
                        Text("Hủy")
                    }
                }
            )
        }

        // Dialog sửa sản phẩm
        if (showEditDialog && productToEdit != null) {
            EditProductDialog(
                adminViewModel = adminViewModel,
                product = productToEdit!!,
                onDismiss = {
                    if (!isLoading) {
                        showEditDialog = false
                        productToEdit = null
                    }
                }
            )
        }

        // Dialog xác nhận xóa
        productToDelete?.let { product ->
            AlertDialog(
                onDismissRequest = { productToDelete = null },
                title = { Text("Xác nhận xoá") },
                text = { Text("Bạn có chắc muốn xoá sản phẩm này không?") },
                confirmButton = {
                    TextButton(onClick = {
                        adminViewModel.deleteProduct(product.id)
                        productToDelete = null
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { productToDelete = null }) {
                        Text("Huỷ")
                    }
                }
            )
        }

        // Loading overlay toàn màn hình
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00BAFF))
            }
        }
    }
}


@Composable
fun ProductItemStyled(
    product: Product,
    ratings: List<Rating>,
    modifier: Modifier = Modifier,
    isAdmin: Boolean,
    onDeleteClick: (Product) -> Unit,
    onEditClick: (Product) -> Unit,
    onClick: (Product) -> Unit
) {
    val averageRating = if (ratings.isNotEmpty()) {
        val totalRating = ratings.sumOf { it.rating }
        String.format("%.1f", totalRating.toFloat() / ratings.size)
    } else {
        "0.0"
    }
    val numberOfReviews = ratings.size

    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(4.dp)
            .clickable { onClick(product) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .wrapContentHeight()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = rememberAsyncImagePainter(product.imageUrl),
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Divider(
                    color = AccentColor,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Text(
                    text = product.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                modifier = Modifier.size(16.dp),
                                tint = Color(0xFFFFEB3B)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = averageRating,
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "($numberOfReviews đánh giá)",
                            fontSize = 10.sp,
                            color = Color(0xFFFFC107),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Text(
                        text = "${formatPrice(product.price)} VNĐ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFD5555)
                    )
                }
            }

            if (isAdmin) {
                IconButton(
                    onClick = { onEditClick(product) },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Chỉnh sửa",
                        tint = PrimaryColor
                    )
                }
                IconButton(
                    onClick = { onDeleteClick(product) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Xoá",
                        tint = Color.Red
                    )
                }
            }
        }
    }
}

fun String.removeDiacritics(): String {
    val normalized = Normalizer.normalize(this, Normalizer.Form.NFD)
    return Pattern.compile("\\p{InCombiningDiacriticalMarks}+")
        .matcher(normalized)
        .replaceAll("")
        .lowercase()
}

fun formatPrice(priceStr: String): String {
    return try {
        val price = priceStr.toLong()
        "%,d".format(price).replace(",", ".")
    } catch (e: Exception) {
        priceStr
    }
}