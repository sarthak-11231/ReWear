package com.example.rewear

import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --------------------------------------------------
// REWEAR COLOUR PALETTE
// --------------------------------------------------

private val Forest = Color(0xFF173F35)
private val Cream = Color(0xFFF5F0E6)
private val Sage = Color(0xFFD8E7D8)
private val Orange = Color(0xFFE98B55)
private val Dark = Color(0xFF252525)
private val Muted = Color(0xFF777777)

// --------------------------------------------------
// MAIN ACTIVITY
// --------------------------------------------------




class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val authManager = FirebaseAuthManager(this)

        setContent {
            MaterialTheme {

                var isLoggedIn by remember {
                    mutableStateOf(authManager.isLoggedIn())
                }

                var showSignUp by remember {
                    mutableStateOf(false)
                }

                var message by remember {
                    mutableStateOf<String?>(null)
                }

                val scope = rememberCoroutineScope()

                if (isLoggedIn) {

                    ReWearApp(
                        onLogout = {
                            authManager.logout()
                            isLoggedIn = false
                        }
                    )

                } else if (showSignUp) {

                    // SIGN UP SCREEN
                    SignUpScreen(

                        onCreateAccount = { fullName, email, password ->

                            authManager.signUp(fullName,email, password) { success, error ->

                                if (success) {
                                    isLoggedIn = true
                                    showSignUp = false
                                    message = null
                                } else {
                                    message = error ?: "Account creation failed."
                                }
                            }
                        },

                        onBackToLogin = {
                            showSignUp = false
                            message = null
                        },

                        message = message
                    )

                } else {

                    // LOGIN SCREEN
                    LoginScreen(

                        // EMAIL AND PASSWORD LOGIN
                        onLogin = { email, password ->

                            if (email.isBlank() || password.isBlank()) {

                                message = "Please enter email and password."

                            } else {

                                authManager.login(email, password) { success, error ->

                                    if (success) {
                                        isLoggedIn = true
                                        message = null
                                    } else {
                                        message = error ?: "Login failed."
                                    }
                                }
                            }
                        },

                        // GOOGLE SIGN IN
                        onGoogleSignIn = {

                            scope.launch {

                                val result = authManager.signInWithGoogle()

                                result.fold(

                                    onSuccess = {
                                        isLoggedIn = true
                                        message = null
                                    },

                                    onFailure = { error ->
                                        message = error.localizedMessage
                                            ?: "Google Sign-In failed."
                                    }
                                )
                            }
                        },

                        // FORGOT PASSWORD
                        onForgotPassword = { email ->

                            if (email.isBlank()) {

                                message = "Please enter your email first."

                            } else {

                                authManager.resetPassword(email) { success, error ->

                                    message = if (success) {
                                        "Password reset email sent!"
                                    } else {
                                        error ?: "Unable to send reset email."
                                    }
                                }
                            }
                        },

                        // SIGN UP
                        onSignUp = {
                            showSignUp = true
                            message = null
                        },

                        message = message
                    )
                }
            }
        }
    }
}




// --------------------------------------------------
// PRODUCT DATA
// --------------------------------------------------

data class Product(
    val id: Int,
    val name: String,
    val price: String,
    val condition: String,
    val type: String,
    val image: Int
)

// --------------------------------------------------
// MAIN APP
// --------------------------------------------------

@Composable
fun ReWearApp(onLogout: () -> Unit) {

    val products = listOf(
        Product(
            1,
            "Vintage Denim Jacket",
            "₹899",
            "Like New",
            "Pre-owned",
            R.drawable.denim_jacket
        ),
        Product(
            2,
            "Classic White Shirt",
            "₹499",
            "Good",
            "Pre-owned",
            R.drawable.white_shirt
        ),
        Product(
            3,
            "Classic Sneakers",
            "₹1,299",
            "Like New",
            "Pre-owned",
            R.drawable.sneakers
        ),
        Product(
            4,
            "Black Summer Dress",
            "₹699",
            "Good",
            "Pre-owned",
            R.drawable.black_dress
        ),
        Product(
            5,
            "Oversized Hoodie",
            "₹799",
            "Like New",
            "Upcycled",
            R.drawable.hoodie
        )
    )

    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedTab by remember { mutableStateOf("Home") }
    var cartItems by remember {
        mutableStateOf(listOf<Product>())
    }

    var favorites by remember {
        mutableStateOf(setOf<Int>())
    }

    val categories = listOf(
        "All", "Women", "Men", "Kids", "Shoes", "Accessories"
    )

    val filteredProducts = products.filter { product ->

        val matchesSearch =
            product.name.contains(search, ignoreCase = true)

        val matchesWishlist =
            selectedTab != "Wishlist" || favorites.contains(product.id)

        matchesSearch && matchesWishlist
    }

    Scaffold(
        containerColor = Cream,

        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {

                val tabs = listOf(
                    "Home" to "⌂",
                    "Explore" to "⌕",
                    "Sell" to "+",
                    "Cart" to "🛒",
                    "Wishlist" to "♡",
                    "Profile" to "○"
                )
                tabs.forEach { tab ->

                    NavigationBarItem(
                        selected = selectedTab == tab.first,

                        onClick = {
                            selectedTab = tab.first
                        },

                        icon = {
                            Text(
                                text = tab.second,
                                fontSize = 23.sp,
                                color = Forest
                            )
                        },

                        label = {
                            Text(
                                text = tab.first,
                                fontSize = 10.sp
                            )
                        },

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Forest,
                            selectedTextColor = Forest,
                            indicatorColor = Sage,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }

    ) { padding ->

        when (selectedTab) {

            "Home" -> {
                HomeScreen(
                    padding = padding,
                    products = filteredProducts,
                    search = search,
                    onSearchChange = { search = it },
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategoryChange = { selectedCategory = it },
                    favorites = favorites,

                    onFavoriteClick = { id ->
                        favorites =
                            if (favorites.contains(id)) {
                                favorites - id
                            } else {
                                favorites + id
                            }
                    },

                    onAddToCart = { product ->
                        if (cartItems.none { it.id == product.id }) {
                            cartItems = cartItems + product
                        }
                    },

                    onBuyNow = { product ->
                        if (cartItems.none { it.id == product.id }) {
                            cartItems = cartItems + product
                        }
                        selectedTab = "Cart"
                    }
                )
            }
            "Explore" -> {
                ExploreScreen(
                    padding = padding,
                    products = filteredProducts,
                    search = search,
                    onSearchChange = { search = it },
                    favorites = favorites,

                    onFavoriteClick = { id ->
                        favorites =
                            if (favorites.contains(id)) {
                                favorites - id
                            } else {
                                favorites + id
                            }
                    },

                    onAddToCart = { product ->
                        if (cartItems.none { it.id == product.id }) {
                            cartItems = cartItems + product
                        }
                    },

                    onBuyNow = { product ->
                        if (cartItems.none { it.id == product.id }) {
                            cartItems = cartItems + product
                        }
                        selectedTab = "Cart"
                    }
                )
            }
            "Sell" -> {
                SellScreen(padding)
            }

            "Cart" -> {
                CartScreen(
                    padding = padding,
                    cartItems = cartItems,
                    onRemoveItem = { product ->
                        cartItems = cartItems.filter {
                            it.id != product.id
                        }
                    }
                )
            }
            "Wishlist" -> {
                WishlistScreen(
                    padding = padding,
                    products = filteredProducts,
                    favorites = favorites,
                    onFavoriteClick = { id ->
                        favorites = favorites - id
                    },
                    onAddToCart = { product ->
                        if (cartItems.none { it.id == product.id }) {
                            cartItems = cartItems + product
                        }
                    },
                    onBuyNow = { product ->
                        if (cartItems.none { it.id == product.id }) {
                            cartItems = cartItems + product
                        }
                        selectedTab = "Cart"
                    }
                )
            }

            "Profile" -> {
                ProfileScreen(
                        padding = padding,
                onLogout = onLogout
                )
            }
        }
    }
}

// --------------------------------------------------
// HOME SCREEN
// --------------------------------------------------

@Composable
fun HomeScreen(
    padding: PaddingValues,
    products: List<Product>,
    search: String,
    onSearchChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    favorites: Set<Int>,
    onFavoriteClick: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBuyNow: (Product) -> Unit
) {

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
          userScrollEnabled = true,


        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding),

        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 24.dp
        ),

        horizontalArrangement = Arrangement.spacedBy(13.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)

    ) {

        // HEADER
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {

                Header()

                Spacer(Modifier.height(20.dp))

                SearchBar(
                    search = search,
                    onSearchChange = onSearchChange
                )

                Spacer(Modifier.height(22.dp))

                Text(
                    "SHOP BY CATEGORY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = Dark
                )

                Spacer(Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->

                        val selected = selectedCategory == category

                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = if (selected) Forest else Color.White,
                            modifier = Modifier.clickable {
                                onCategoryChange(category)
                            }
                        ) {
                            Text(
                                text = category,
                                modifier = Modifier.padding(
                                    horizontal = 15.dp,
                                    vertical = 10.dp
                                ),
                                fontSize = 11.sp,
                                color = if (selected) Color.White else Dark
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                PromoBanner()

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Fresh Finds",
                        fontSize = 22.sp,
                        color = Dark,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "VIEW ALL →",
                        color = Forest,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // PRODUCT GRID
        items(products) { product ->

            ProductCard(
                product = product,
                isFavorite = favorites.contains(product.id),
                onFavoriteClick = {
                    onFavoriteClick(product.id)
                },
                onAddToCart = {
                    onAddToCart(product)
                },
                onBuyNow = {
                    onBuyNow(product)
                }
            )
        }
    }
}

// --------------------------------------------------
// HEADER
// --------------------------------------------------

@Composable
fun Header() {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column {

            Text(
                text = "ReWear.",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Forest
            )

            Text(
                text = "GOOD STYLE. SECOND LIFE.",
                fontSize = 9.sp,
                letterSpacing = 2.sp,
                color = Dark
            )
        }

        Text(
            text = "♡   🛍",
            fontSize = 25.sp,
            color = Forest
        )
    }
}

// --------------------------------------------------
// SEARCH BAR
// --------------------------------------------------

@Composable
fun SearchBar(
    search: String,
    onSearchChange: (String) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(horizontal = 15.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            "⌕",
            fontSize = 25.sp,
            color = Forest
        )

        Spacer(Modifier.width(10.dp))

        BasicTextField(
            value = search,
            onValueChange = onSearchChange,
            modifier = Modifier.weight(1f),
            singleLine = true,

            textStyle = TextStyle(
                color = Dark,
                fontSize = 14.sp
            ),

            decorationBox = { innerTextField ->

                Box {

                    if (search.isEmpty()) {
                        Text(
                            "Search pre-loved fashion...",
                            color = Muted,
                            fontSize = 14.sp
                        )
                    }

                    innerTextField()
                }
            }
        )
    }
}

// --------------------------------------------------
// PROMOTIONAL BANNER
// --------------------------------------------------

@Composable
fun PromoBanner() {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Forest)
            .padding(22.dp)
    ) {

        Column {

            Text(
                "PRE-LOVED. RE-LOVED.",
                color = Orange,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "Good style.\nSecond life.",
                color = Color.White,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Discover unique pieces.\nShop more consciously.",
                color = Sage,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            Spacer(Modifier.height(16.dp))

            Surface(
                color = Orange,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "EXPLORE NOW  →",
                    modifier = Modifier.padding(
                        horizontal = 15.dp,
                        vertical = 10.dp
                    ),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// --------------------------------------------------
// PRODUCT CARD
// --------------------------------------------------

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .clip(RoundedCornerShape(15.dp))
        ) {

            Image(
                painter = painterResource(id = product.image),
                contentDescription = product.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // CONDITION BADGE
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                color = Color.White,
                shape = RoundedCornerShape(5.dp)
            ) {
                Text(
                    product.condition,
                    modifier = Modifier.padding(
                        horizontal = 8.dp,
                        vertical = 5.dp
                    ),
                    color = Forest,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // WISHLIST BUTTON
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(34.dp)
                    .clickable {
                        onFavoriteClick()
                    },
                color = Color.White,
                shape = RoundedCornerShape(50.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isFavorite) "♥" else "♡",
                        fontSize = 19.sp,
                        color = if (isFavorite) Orange else Forest
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            product.type.uppercase(),
            color = Muted,
            fontSize = 9.sp,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(3.dp))

        Text(
            product.name,
            fontSize = 13.sp,
            color = Dark,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )

        Spacer(Modifier.height(4.dp))

        Text(
            product.price,
            fontSize = 16.sp,
            color = Forest,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))

        Button(
            onClick = onAddToCart,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            shape = RoundedCornerShape(9.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Forest
            ),
            contentPadding = PaddingValues(4.dp)
        ) {
            Text(
                "ADD TO CART",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(6.dp))

        OutlinedButton(
            onClick = onBuyNow,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            shape = RoundedCornerShape(9.dp),
            contentPadding = PaddingValues(4.dp)
        ) {
            Text(
                "BUY NOW",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Forest
            )
        }
    }
}

// --------------------------------------------------
// EXPLORE SCREEN
// --------------------------------------------------

@Composable
fun ExploreScreen(
    padding: PaddingValues,
    products: List<Product>,
    search: String,
    onSearchChange: (String) -> Unit,
    favorites: Set<Int>,
    onFavoriteClick: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBuyNow: (Product) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding)
            .padding(horizontal = 20.dp)
    ) {

        Spacer(Modifier.height(20.dp))

        Text(
            "Explore",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Forest
        )

        Spacer(Modifier.height(15.dp))

        SearchBar(
            search = search,
            onSearchChange = onSearchChange
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "Discover your next favourite piece.",
            fontSize = 14.sp,
            color = Muted
        )

        Spacer(Modifier.height(15.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {

            items(products) { product ->

                ProductCard(
                    product = product,
                    isFavorite = favorites.contains(product.id),
                    onFavoriteClick = {
                        onFavoriteClick(product.id)
                    },
                    onAddToCart = {
                        onAddToCart(product)
                    },
                    onBuyNow = {
                        onBuyNow(product)
                    }
                )
            }
        }
    }
}

// --------------------------------------------------
// WISHLIST SCREEN
// --------------------------------------------------

@Composable
fun WishlistScreen(
    padding: PaddingValues,
    products: List<Product>,
    favorites: Set<Int>,
    onFavoriteClick: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBuyNow: (Product) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding)
            .padding(horizontal = 20.dp)
    ) {

        Spacer(Modifier.height(20.dp))

        Text(
            "My Wishlist",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Forest
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Your saved fashion finds.",
            fontSize = 14.sp,
            color = Muted
        )

        Spacer(Modifier.height(20.dp))

        if (favorites.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "♡",
                        fontSize = 55.sp,
                        color = Forest
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "Your wishlist is empty",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark
                    )

                    Text(
                        "Tap the heart on a product to save it.",
                        fontSize = 13.sp,
                        color = Muted
                    )
                }
            }

        } else {

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                items(products) { product ->

                    ProductCard(
                        product = product,
                        isFavorite = true,
                        onFavoriteClick = {
                            onFavoriteClick(product.id)
                        },
                        onAddToCart = {
                            onAddToCart(product)
                        },
                        onBuyNow = {
                            onBuyNow(product)
                        }
                    )
                }
            }
        }
    }
}

// --------------------------------------------------
// SELL SCREEN
// --------------------------------------------------

@Composable
fun SellScreen(padding: PaddingValues) {

    var productName by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("Good") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding)
            .padding(20.dp)
    ) {

        Text(
            "Sell with ReWear",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Forest
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Give your clothes a second life.",
            fontSize = 14.sp,
            color = Muted
        )

        Spacer(Modifier.height(25.dp))

        Text(
            "Product Name",
            fontWeight = FontWeight.SemiBold,
            color = Dark
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = productName,
            onValueChange = { productName = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter product name") },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        Text(
            "Price",
            fontWeight = FontWeight.SemiBold,
            color = Dark
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter price in ₹") },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        Text(
            "Condition",
            fontWeight = FontWeight.SemiBold,
            color = Dark
        )

        Spacer(Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Like New", "Good", "Fair").forEach { option ->

                FilterChip(
                    selected = condition == option,
                    onClick = { condition = option },
                    label = { Text(option) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Description",
            fontWeight = FontWeight.SemiBold,
            color = Dark
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder = {
                Text("Describe your product...")
            },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = {
                // Listing submission will be added later.
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Forest
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "CONTINUE",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// --------------------------------------------------
// PROFILE SCREEN
// --------------------------------------------------


    @Composable
    fun ProfileScreen(
        padding: PaddingValues,
        onLogout: () -> Unit
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(padding)
                .padding(20.dp)
        ) {

            Spacer(Modifier.height(20.dp))

            Text(
                "My Profile",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Forest
            )

            Spacer(Modifier.height(25.dp))

            Box(
                modifier = Modifier
                    .size(85.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Sage),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "R",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = Forest
                )
            }

            Spacer(Modifier.height(15.dp))

            Text(
                "Welcome to ReWear!",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Dark
            )

            Text(
                "Your sustainable fashion journey starts here.",
                fontSize = 13.sp,
                color = Muted
            )

            Spacer(Modifier.height(30.dp))

            ProfileOption("My Orders")
            ProfileOption("My Listings")
            ProfileOption("Saved Addresses")
            ProfileOption("Settings")
            ProfileOption("Help & Support")
            Spacer(Modifier.height(35.dp))

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Forest
                )
            ) {
                Text(
                    "LOG OUT",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Cream
                )
            }
        }
    }


@Composable
fun ProfileOption(title: String) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable { }
            .padding(18.dp),

        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Dark
        )

        Text(
            "→",
            fontSize = 18.sp,
            color = Forest
        )
    }
}