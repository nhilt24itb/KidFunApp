package com.example.funzy.kidshop

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.funzy.model.CartItem
import com.example.funzy.model.Order
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.OrderViewModel
import com.example.funzy.viewmodel.RatingViewModel
import com.example.kidfun.ui.theme.BackgroundColor
import com.example.kidfun.ui.theme.CardColor
import com.example.kidfun.ui.theme.PrimaryColor
import com.example.kidfun.ui.theme.TextPrimary
import com.example.kidfun.ui.theme.TextSecondary
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class OrderActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val orderViewModel = OrderViewModel()
        val ratingViewModel = RatingViewModel()

        setContent {

            val sessionManager = remember {
                SessionManager.getInstance(this)
            }

            val currentUser = sessionManager.getUser()

            OrderScreen(
                onBack = { finish() },
                orderViewModel = orderViewModel,
                activity = this,
                ratingViewModel = ratingViewModel,
                isAdmin = currentUser?.admin ?: false
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    onBack: () -> Unit,
    orderViewModel: OrderViewModel,
    activity: Activity,
    ratingViewModel: RatingViewModel,
    isAdmin: Boolean
) {
    val orders by orderViewModel.orders.collectAsState()

    val sessionManager = remember {
        SessionManager.getInstance(activity)
    }

    val currentUser = sessionManager.getUser()

    LaunchedEffect(Unit) {

        currentUser?.let {

            orderViewModel.fetchOrders(
                userId = it.id,
                isAdmin = it.admin
            )
        }
    }



    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    val sortedOrders = remember(orders) {

        orders.sortedByDescending {
            LocalDateTime.parse(it.date, formatter)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Đơn hàng của bạn",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null,
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundColor
                )
            )
        },
        containerColor = BackgroundColor
    ) { paddingValues ->

        if (sortedOrders.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    "Bạn chưa có đơn hàng nào.",
                    fontSize = 18.sp,
                    color = TextSecondary
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {

                items(sortedOrders) { order ->

                    OrderCard(
                        order = order,
                        activity = activity,
                        orderViewModel = orderViewModel,
                        ratingViewModel = ratingViewModel,
                        isAdmin = isAdmin
                    )
                }
            }
        }
    }
}

@Composable
fun OrderCard(
    order: Order,
    activity: Activity,
    orderViewModel: OrderViewModel,
    ratingViewModel: RatingViewModel,
    isAdmin: Boolean
) {

    val sessionManager = remember {
        SessionManager.getInstance(activity)
    }

    val currentUser = sessionManager.getUser()

    var showDetails by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    var currentStatus by remember {
        mutableStateOf(order.status)
    }

    var showStatusConfirmDialog by remember {
        mutableStateOf(false)
    }

    var newStatusToConfirm by remember {
        mutableStateOf<String?>(null)
    }

    val STATUS_PROCESSING = "Đang xử lý"
    val STATUS_CONFIRMED = "Đã xác nhận"
    val STATUS_SHIPPING = "Đang vận chuyển"
    val STATUS_DELIVERED = "Đã giao hàng"
    val STATUS_CANCELLED = "Đã huỷ"

    fun updateStatus(newStatus: String) {

        currentUser?.let {

            orderViewModel.updateOrderStatus(
                orderId = order.id,
                newStatus = newStatus,
                userId = it.id
            )

            currentStatus = newStatus
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable {
                showDetails = !showDetails
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardColor
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Mã đơn hàng: ${order.id}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Ngày đặt: ${order.date}",
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Trạng thái: $currentStatus",
                color = PrimaryColor,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Thanh toán: ${order.paymentMethod}",
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "${formatPrice(order.totalAmount)} VNĐ",
                    color = Color.Red,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                if (
                    currentStatus != STATUS_CANCELLED &&
                    currentStatus != STATUS_SHIPPING &&
                    currentStatus != STATUS_DELIVERED
                ) {

                    Button(
                        onClick = {
                            showCancelDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Red
                        ),
                        border = BorderStroke(1.dp, Color.Red)
                    ) {

                        Text("Huỷ")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                StatusIcon(
                    icon = Icons.Default.CheckCircle,
                    label = "Xác nhận",
                    enabled = isAdmin,
                    selected = currentStatus == STATUS_CONFIRMED,
                    onClick = {

                        if (currentStatus == STATUS_PROCESSING) {

                            newStatusToConfirm = STATUS_CONFIRMED
                            showStatusConfirmDialog = true
                        }
                    }
                )

                StatusIcon(
                    icon = Icons.Default.LocalShipping,
                    label = "Vận chuyển",
                    enabled = isAdmin,
                    selected = currentStatus == STATUS_SHIPPING,
                    onClick = {

                        if (currentStatus == STATUS_CONFIRMED) {

                            newStatusToConfirm = STATUS_SHIPPING
                            showStatusConfirmDialog = true
                        }
                    }
                )

                StatusIcon(
                    icon = Icons.Default.TaskAlt,
                    label = "Đã giao",
                    enabled = isAdmin,
                    selected = currentStatus == STATUS_DELIVERED,
                    onClick = {

                        if (currentStatus == STATUS_SHIPPING) {

                            newStatusToConfirm = STATUS_DELIVERED
                            showStatusConfirmDialog = true
                        }
                    }
                )
            }

            if (showDetails) {

                Spacer(modifier = Modifier.height(12.dp))

                Divider()

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.Top
                ) {

                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFFFF9800)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {

                        Text(
                            "${order.recipientName} - ${order.recipientPhone}",
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            order.shippingAddress,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                order.products.forEachIndexed { index, product ->

                    OrderProductRow(
                        cartItem = product,
                        order = order,
                        orderId = order.id,
                        status = currentStatus,
                        activity = activity,
                        ratingViewModel = ratingViewModel,
                        isLastItem = index == order.products.lastIndex
                    )
                }
            }
        }
    }

    if (showCancelDialog) {

        AlertDialog(
            onDismissRequest = {
                showCancelDialog = false
            },
            title = {
                Text("Huỷ đơn hàng")
            },
            text = {
                Text("Bạn có muốn huỷ đơn này không?")
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        currentUser?.let {

                            orderViewModel.cancelOrder(
                                order.id,
                                it.id
                            )

                            currentStatus = STATUS_CANCELLED
                        }

                        showCancelDialog = false
                    }
                ) {

                    Text("Có")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showCancelDialog = false
                    }
                ) {

                    Text("Không")
                }
            }
        )
    }

    if (showStatusConfirmDialog) {

        AlertDialog(
            onDismissRequest = {

                showStatusConfirmDialog = false
                newStatusToConfirm = null
            },
            title = {
                Text("Xác nhận")
            },
            text = {
                Text("Chuyển trạng thái sang \"$newStatusToConfirm\"?")
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        newStatusToConfirm?.let {
                            updateStatus(it)
                        }

                        showStatusConfirmDialog = false
                    }
                ) {

                    Text("Có")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showStatusConfirmDialog = false
                    }
                ) {

                    Text("Không")
                }
            }
        )
    }
}

@Composable
fun StatusIcon(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {

    val tintColor = if (selected) {
        PrimaryColor
    } else {
        Color.Gray
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            enabled = enabled,
            onClick = onClick
        )
    ) {

        Icon(
            icon,
            contentDescription = label,
            tint = tintColor,
            modifier = Modifier.size(32.dp)
        )

        Text(
            label,
            color = tintColor,
            fontSize = 12.sp
        )
    }
}

@Composable
fun OrderProductRow(
    cartItem: CartItem,
    order: Order,
    orderId: Int,  // ✅ Đổi từ String thành Int
    status: String,
    activity: Activity,
    ratingViewModel: RatingViewModel,
    isLastItem: Boolean
) {

    var hasRated by remember {
        mutableStateOf(false)
    }

    val sessionManager = remember {
        SessionManager.getInstance(activity)
    }

    val currentUser = sessionManager.getUser()

    LaunchedEffect(cartItem.productId) {

        currentUser?.let { user ->

            ratingViewModel.checkProductRated(
                userId = user.id,
                productId = cartItem.productId,
                orderId = orderId
            ) { rated ->

                hasRated = rated
            }
        }
    }

    Column {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {

            AsyncImage(
                model = cartItem.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        cartItem.name,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        "${formatPrice(cartItem.price)} VNĐ",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Số lượng: ${cartItem.quantity}",
                        color = TextSecondary
                    )

                    if (
                        status == "Đã giao hàng" &&
                        currentUser != null &&
                        order.userId == currentUser.id
                    ) {

                        Button(
                            onClick = {

                                // Khi gửi Intent sang RatingActivity
                                val intent = Intent(activity, RatingActivity::class.java).apply {
                                    // Truyền từng field của CartItem
                                    putExtra("productId", cartItem.productId)
                                    putExtra("productName", cartItem.name)
                                    putExtra("productPrice", cartItem.price)
                                    putExtra("productImageUrl", cartItem.imageUrl)
                                    putExtra("productQuantity", cartItem.quantity)
                                    // Truyền các field khác
                                    putExtra("orderId", order.id)
                                    putExtra("userId", currentUser.id)
                                }


                                activity.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor =
                                    if (hasRated)
                                        PrimaryColor
                                    else
                                        Color(0xFFFFD700)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (hasRated)
                                    PrimaryColor
                                else
                                    Color(0xFFFFD700)
                            )
                        ) {

                            Text(
                                if (hasRated)
                                    "Sửa đánh giá"
                                else
                                    "Đánh giá"
                            )
                        }
                    }
                }
            }
        }

        if (!isLastItem) {

            Divider(
                color = BackgroundColor,
                thickness = 1.dp
            )
        }
    }
}

fun formatPrice(price: Int): String {

    val formatter = NumberFormat.getInstance(
        Locale("vi", "VN")
    )

    return formatter.format(price)
}