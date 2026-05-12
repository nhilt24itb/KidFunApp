package com.example.funzy.kidshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.funzy.model.Order
import com.example.funzy.viewmodel.DashboardViewModel
import com.example.kidfun.ui.theme.AccentColor
import com.example.kidfun.ui.theme.BackgroundColor
import com.example.kidfun.ui.theme.KidFunTheme
import com.example.kidfun.ui.theme.TextPrimary
import com.example.kidfun.ui.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale

class DashboardActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KidFunTheme {
                DashboardScreen()
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    val viewModel: DashboardViewModel = viewModel()
    val totalOrders by viewModel.totalOrders.collectAsState()
    val totalRevenue by viewModel.totalRevenue.collectAsState()
    val totalProductsSold by viewModel.totalProductsSold.collectAsState()
    val totalUsers by viewModel.totalUsers.collectAsState()
    val orders by viewModel.orders.collectAsState()

    // Trạng thái cho bộ lọc
    var selectedSortOrder by remember { mutableStateOf("Tất cả") }
    var selectedStatus by remember { mutableStateOf("Tất cả") }
    var expandedSort by remember { mutableStateOf(false) }
    var expandedStatus by remember { mutableStateOf(false) }

    // Danh sách tùy chọn cho bộ lọc sắp xếp giá
    val sortOrders = listOf(
        "Tất cả",
        "Thấp đến Cao",
        "Cao đến Thấp"
    )

    // Danh sách tùy chọn cho bộ lọc trạng thái
    val statuses = listOf(
        "Tất cả",
        "Đang xử lý",
        "Đã xác nhận",
        "Đang vận chuyển",
        "Đã giao hàng",
        "Đã huỷ"
    )

    // Lọc và sắp xếp danh sách đơn hàng
    val filteredAndSortedOrders = remember(orders, selectedSortOrder, selectedStatus) {
        // Lọc theo trạng thái
        val filteredOrders = orders.filter { order ->
            selectedStatus == "Tất cả" || order.status.trim() == selectedStatus
        }

        // Sắp xếp theo giá
        when (selectedSortOrder) {
            "Thấp đến Cao" -> filteredOrders.sortedBy { it.totalAmount }
            "Cao đến Thấp" -> filteredOrders.sortedByDescending { it.totalAmount }
            else -> filteredOrders
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Dashboard",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        },
        bottomBar = { BottomNavigationBar(isAdmin = true) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundColor)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardCard(
                    title = "Tổng đơn hàng",
                    value = totalOrders.toString(),
                    icon = Icons.Default.ShoppingCart,
                    gradientColors = listOf(Color(0xFF90CAF9), Color(0xFF42A5F5)),
                    modifier = Modifier.weight(1f)
                )
                DashboardCard(
                    title = "Tổng doanh thu",
                    value = formatCurrency(totalRevenue),
                    icon = Icons.Default.MonetizationOn,
                    gradientColors = listOf(Color(0xFFE6EE9C), Color(0xFFC0CA33)),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardCard(
                    title = "Sản phẩm đã bán",
                    value = totalProductsSold.toString(),
                    icon = Icons.Default.LocalMall,
                    gradientColors = listOf(Color(0xFF80CBC4), Color(0xFF26A69A)),
                    modifier = Modifier.weight(1f)
                )
                DashboardCard(
                    title = "Người dùng",
                    value = totalUsers.toString(),
                    icon = Icons.Default.Person,
                    gradientColors = listOf(Color(0xFFFFB300), Color(0xFFFF8A65)),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Danh sách đơn hàng",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Bộ lọc đơn giản
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Dropdown Sắp xếp
                var sortMenuExpanded by remember { mutableStateOf(false) }

                Box(modifier = Modifier.weight(1f)) {
                    Button(
                        onClick = { sortMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Giá: $selectedSortOrder", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        sortOrders.forEach { sortOption ->
                            DropdownMenuItem(
                                text = { Text(sortOption) },
                                onClick = {
                                    selectedSortOrder = sortOption
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Dropdown Trạng thái
                var statusMenuExpanded by remember { mutableStateOf(false) }

                Box(modifier = Modifier.weight(1f)) {
                    Button(
                        onClick = { statusMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Trạng thái: $selectedStatus", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    DropdownMenu(
                        expanded = statusMenuExpanded,
                        onDismissRequest = { statusMenuExpanded = false }
                    ) {
                        statuses.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = {
                                    selectedStatus = status
                                    statusMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }


            if (filteredAndSortedOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedStatus == "Đã huỷ")
                            "Không có đơn hàng nào ở trạng thái Đã huỷ."
                        else
                            "Không có đơn hàng nào khớp với bộ lọc.",
                        fontSize = 16.sp,
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredAndSortedOrders) { order ->
                        OrderItem(order = order)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .shadow(6.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors))
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = value,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun OrderItem(order: Order) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .border(0.5.dp, Color.LightGray, RoundedCornerShape(8.dp)),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Mã đơn: ${order.id}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Ngày: ${order.date}",
                fontSize = 13.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tổng tiền: ${formatCurrency(order.totalAmount)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = order.status,
                    fontSize = 14.sp,
                    color = when (order.status.trim()) {
                        "Đã giao hàng" -> Color(0xFF4CAF50)
                        "Đang xử lý" -> Color(0xFFFFC107)
                        "Đã xác nhận" -> Color(0xFF2196F3)
                        "Đang vận chuyển" -> Color(0xFF9C27B0)
                        "Đã huỷ" -> Color(0xFFF44336)
                        else -> Color(0xFFF44336)
                    },
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun formatCurrency(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }
    return "${formatter.format(amount)} ₫"
}