package com.example.funzy.kidshop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.funzy.R
import com.example.funzy.model.Address
import com.example.funzy.model.CartItem
import com.example.funzy.model.Order
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.OrderViewModel
import com.example.funzy.viewmodel.ProfileViewModel
import com.example.funzy.viewmodel.cartViewModel
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

class CartActivity : ComponentActivity() {
    private val cartViewModel: cartViewModel by viewModels()
    private lateinit var profileViewModel: ProfileViewModel
    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        profileViewModel = ProfileViewModel(SessionManager.getInstance(this))
        setContent {
            CartScreen(
                onBack = { finish() },
                cartViewModel = cartViewModel,
                profileViewModel = profileViewModel,
                orderViewModel = orderViewModel
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onBack: () -> Unit,
    cartViewModel: cartViewModel,
    profileViewModel: ProfileViewModel,
    orderViewModel: OrderViewModel
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val orders by cartViewModel.orders.collectAsState()
    val cartItems = orders
    val totalPrice = cartItems.sumOf { it.price * it.quantity }

    val paymentMethods = remember {
        listOf(
            PaymentMethod("cod", "💰 Thanh toán khi nhận hàng"),
            PaymentMethod("card", "💳 Thẻ tín dụng"),
            PaymentMethod("mobile", "📱 Ví điện tử")
        )
    }
    var selectedPaymentMethod by remember { mutableStateOf<PaymentMethod?>(null) }
    var showPaymentList by remember { mutableStateOf(false) }
    var showAddressList by remember { mutableStateOf(false) }
    val addresses by profileViewModel.addresses.collectAsState(initial = emptyList())
    val defaultAddress = addresses.find { it.isDefault }
    val sessionManager = SessionManager.getInstance(context)
    val userId = sessionManager.getUserId()
    var showQrCode by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        cartViewModel.fetchCart(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🛒 ", fontSize = 20.sp, color = Color(0xFF4A90E2))
                        Text(
                            text = "FunZy",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF4A90E2),
                            letterSpacing = 1.sp
                        )
                        Text(" | Giỏ hàng", fontSize = 16.sp, color = Color(0xFF7F8C8D))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Trở về",
                            tint = Color(0xFF4A90E2)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF8F9FA)
                )
            )
        },
        containerColor = Color(0xFFF8F9FA)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Address Section
            CartAddressSection(
                defaultAddress = defaultAddress,
                addresses = addresses,
                showAddressList = showAddressList,
                onShowAddressList = { showAddressList = !showAddressList },
                onAddressSelected = { address ->
                    profileViewModel.setDefaultAddress(address.id)
                    showAddressList = false
                },
                onAddAddress = {
                    val intent = Intent(context, ProfileActivity::class.java)
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Payment Section
            CartPaymentSection(
                selectedPaymentMethod = selectedPaymentMethod,
                showPaymentList = showPaymentList,
                onShowPaymentList = { showPaymentList = !showPaymentList },
                onPaymentSelected = { method ->
                    selectedPaymentMethod = method
                    showPaymentList = false
                    showQrCode = method.id == "mobile"
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Cart Items
            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.ShoppingCart,
                            contentDescription = "Empty Cart",
                            modifier = Modifier.size(80.dp),
                            tint = Color(0xFFB0BEC5)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "🛍️ Giỏ hàng trống",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF90A4AE)
                        )
                        Text(
                            "Hãy thêm sản phẩm yêu thích nào!",
                            fontSize = 14.sp,
                            color = Color(0xFFB0BEC5)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cartItems) { item ->
                        CartItemCard(
                            item = item,
                            onRemove = { productId -> cartViewModel.deleteCartItem(productId, userId) },
                            onQuantityChange = { productId, quantity ->
                                cartViewModel.updateQuantity(productId, quantity, userId)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Total and Checkout
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Tổng cộng:",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF2C3E50)
                            )
                            Text(
                                formatCartPrice(totalPrice),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE57373)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { showConfirmDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "ĐẶT HÀNG NGAY",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    // QR Code Dialog
    if (showQrCode && selectedPaymentMethod?.id == "mobile") {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
                .clickable { showQrCode = false }
        ) {
            Card(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(300.dp)
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "📱 Quét mã QR để thanh toán",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2C3E50)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Image(
                        painter = painterResource(id = R.drawable.qr),
                        contentDescription = "Mã QR",
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(
                        onClick = { showQrCode = false },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("✅ Đã thanh toán", color = Color(0xFF4A90E2))
                    }
                }
            }
        }
    }

    // Confirm Dialog
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = {
                Text(
                    "✅ Xác nhận đơn hàng",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C3E50)
                )
            },
            text = {
                Column {
                    Text("Bạn có chắc muốn đặt hàng không?")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Tổng: ${formatCartPrice(totalPrice)}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE57373)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        when {
                            defaultAddress == null -> {
                                errorMessage = "📍 Vui lòng chọn địa chỉ giao hàng"
                                showErrorDialog = true
                            }
                            selectedPaymentMethod == null -> {
                                errorMessage = "💳 Vui lòng chọn phương thức thanh toán"
                                showErrorDialog = true
                            }
                            else -> {
                                coroutineScope.launch {
                                    val currentDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                                    val orderId = (System.currentTimeMillis() / 1000).toInt()

                                    val order = Order(
                                        id = orderId,
                                        userId = userId,
                                        date = currentDate,
                                        status = "Đang xử lý",
                                        products = cartItems,
                                        totalAmount = totalPrice,
                                        shippingAddress = defaultAddress.location,
                                        recipientName = defaultAddress.fullName,
                                        recipientPhone = defaultAddress.phoneNumber,
                                        paymentMethod = selectedPaymentMethod?.name ?: "Thanh toán khi nhận hàng"
                                    )

                                    orderViewModel.createOrder(order)
                                    cartViewModel.clearCart(userId)

                                    val intent = Intent(context, OrderActivity::class.java)
                                    context.startActivity(intent)
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Xác nhận", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Hủy", color = Color(0xFFE57373))
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Error Dialog
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("⚠️ Thông báo", fontWeight = FontWeight.Bold) },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("OK", color = Color(0xFF4A90E2))
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun CartAddressSection(
    defaultAddress: Address?,
    addresses: List<Address>,
    showAddressList: Boolean,
    onShowAddressList: () -> Unit,
    onAddressSelected: (Address) -> Unit,
    onAddAddress: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onShowAddressList() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "📍 Địa chỉ giao hàng",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2C3E50)
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (showAddressList) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color(0xFF90A4AE)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (defaultAddress != null) {
                Text(
                    "${defaultAddress.fullName} | ${defaultAddress.phoneNumber}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF2C3E50)
                )
                Text(
                    defaultAddress.location,
                    fontSize = 13.sp,
                    color = Color(0xFF7F8C8D)
                )
            } else {
                Text(
                    "❌ Chưa có địa chỉ",
                    fontSize = 14.sp,
                    color = Color(0xFFE57373)
                )
            }
        }
    }

    if (showAddressList) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                addresses.forEach { address ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAddressSelected(address) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (address.isDefault) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (address.isDefault) Color(0xFF4CAF50) else Color(0xFFB0BEC5),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {

                            Text(
                                "${address.fullName} - ${address.phoneNumber}",
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                            Text(address.location, fontSize = 12.sp, color = Color(0xFF7F8C8D))
                        }
                    }
                    Divider(color = Color(0xFFE0E0E0))
                }

                TextButton(
                    onClick = onAddAddress,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("➕ Thêm địa chỉ mới", color = Color(0xFF4A90E2))
                }
            }
        }
    }
}

@Composable
fun CartPaymentSection(
    selectedPaymentMethod: PaymentMethod?,
    showPaymentList: Boolean,
    onShowPaymentList: () -> Unit,
    onPaymentSelected: (PaymentMethod) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onShowPaymentList() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Payment,
                    contentDescription = null,
                    tint = Color(0xFFFF9800),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "💳 Phương thức thanh toán",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2C3E50)
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (showPaymentList) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color(0xFF90A4AE)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedPaymentMethod != null) {
                Text(
                    selectedPaymentMethod.name,
                    fontSize = 14.sp,
                    color = Color(0xFF4CAF50)
                )
            } else {
                Text(
                    "❌ Chưa chọn phương thức",
                    fontSize = 14.sp,
                    color = Color(0xFFE57373)
                )
            }
        }
    }

    if (showPaymentList) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                listOf(
                    PaymentMethod("cod", "💰 Thanh toán khi nhận hàng"),
                    PaymentMethod("card", "💳 Thẻ tín dụng"),
                    PaymentMethod("mobile", "📱 Ví điện tử")
                ).forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPaymentSelected(method) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPaymentMethod?.id == method.id,
                            onClick = { onPaymentSelected(method) },
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF4A90E2))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(method.name, fontSize = 14.sp)
                    }
                    Divider(color = Color(0xFFE0E0E0))
                }
            }
        }
    }
}

@Composable
fun CartItemCard(
    item: CartItem,
    onRemove: (Int) -> Unit,
    onQuantityChange: (Int, Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2C3E50),
                    maxLines = 1
                )
                Text(
                    formatCartPrice(item.price),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE57373)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    IconButton(
                        onClick = { if (item.quantity > 1) onQuantityChange(item.productId, item.quantity - 1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text("-", fontSize = 18.sp, color = Color(0xFF4A90E2))
                    }

                    Text(
                        item.quantity.toString(),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 12.dp),
                        fontWeight = FontWeight.Medium
                    )

                    IconButton(
                        onClick = { onQuantityChange(item.productId, item.quantity + 1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text("+", fontSize = 18.sp, color = Color(0xFF4A90E2))
                    }
                }
            }

            IconButton(onClick = { onRemove(item.productId) }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Xoá",
                    tint = Color(0xFFE57373)
                )
            }
        }
    }
}

fun formatCartPrice(price: Int): String {
    val formatter = DecimalFormat("#,###")
    return "${formatter.format(price).replace(",", ".")}₫"
}

data class PaymentMethod(
    val id: String,
    val name: String
)