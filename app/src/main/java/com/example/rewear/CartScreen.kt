
package com.example.rewear

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CartForest = Color(0xFF173F35)
private val CartCream = Color(0xFFF5F0E6)
private val CartMuted = Color(0xFF777777)

@Composable
fun CartScreen(
    padding: PaddingValues,
    cartItems: List<Product>,
    onRemoveItem: (Product) -> Unit
) {

    val total = cartItems.sumOf { product ->
        product.price
            .replace("₹", "")
            .replace(",", "")
            .trim()
            .toDoubleOrNull() ?: 0.0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CartCream)
            .padding(padding)
            .padding(20.dp)
    ) {

        Text(
            text = "My Cart",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = CartForest
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "${cartItems.size} items in your cart",
            color = CartMuted,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(20.dp))

        if (cartItems.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text("🛒", fontSize = 55.sp)

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Your cart is empty",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = CartForest
                    )

                    Text(
                        text = "Discover something you love!",
                        fontSize = 13.sp,
                        color = CartMuted
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                items(
                    items = cartItems,
                    key = { it.id }
                ) { product ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(12.dp),

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Image(
                            painter = painterResource(
                                id = product.image
                            ),
                            contentDescription = product.name,
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = product.name,
                                fontWeight = FontWeight.SemiBold,
                                color = CartForest
                            )

                            Text(
                                text = product.price,
                                fontWeight = FontWeight.Bold,
                                color = CartForest
                            )

                            Text(
                                text = product.condition,
                                fontSize = 12.sp,
                                color = CartMuted
                            )

                            TextButton(
                                onClick = {
                                    onRemoveItem(product)
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "Remove",
                                    color = Color(0xFFB3261E)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Total: ₹${"%.2f".format(total)}",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = CartForest
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    // Checkout will be implemented next.
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CartForest
                )
            ) {

                Text(
                    text = "PROCEED TO CHECKOUT",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
