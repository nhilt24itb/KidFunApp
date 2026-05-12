package com.example.funzy.model

data class Order(
    val id: Int = 0,  // ✅ Int thay vì String
    val date: String = "",
    val status: String = "",
    val products: List<CartItem> = emptyList(),
    val totalAmount: Int = 0,
    val shippingAddress: String = "",
    val recipientName: String = "",
    val recipientPhone: String = "",
    val userId: Int = 0,
    val paymentMethod: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "date" to date,
        "status" to status,
        "totalAmount" to totalAmount,
        "shippingAddress" to shippingAddress,
        "recipientName" to recipientName,
        "recipientPhone" to recipientPhone,
        "userId" to userId,
        "paymentMethod" to paymentMethod,
        "products" to products.map {
            mapOf(
                "productId" to it.productId,
                "name" to it.name,
                "price" to it.price,
                "imageUrl" to it.imageUrl,
                "quantity" to it.quantity
            )
        }
    )

    companion object {
        fun fromMap(map: Map<String, Any?>): Order {
            val productsList = (map["products"] as? List<Map<String, Any?>>)?.map {
                CartItem(
                    productId = it["productId"] as? Int ?: 0,
                    name = it["name"] as? String ?: "",
                    price = it["price"] as? Int ?: 0,
                    imageUrl = it["imageUrl"] as? String ?: "",
                    quantity = it["quantity"] as? Int ?: 1
                )
            } ?: emptyList()

            return Order(
                id = map["id"] as? Int ?: 0,  // ✅ Int
                date = map["date"] as? String ?: "",
                status = map["status"] as? String ?: "",
                totalAmount = map["totalAmount"] as? Int ?: 0,
                shippingAddress = map["shippingAddress"] as? String ?: "",
                recipientName = map["recipientName"] as? String ?: "",
                recipientPhone = map["recipientPhone"] as? String ?: "",
                userId = map["userId"] as? Int ?: 0,
                paymentMethod = map["paymentMethod"] as? String ?: "",
                products = productsList
            )
        }
    }
}