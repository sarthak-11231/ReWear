
package com.example.rewear

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PageCream = Color(0xFFF4EDE5)
private val LoginBrown = Color(0xFF985713)
private val LoginText = Color(0xFF29251F)
private val FieldBorder = Color(0xFFD9CBB9)

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onForgotPassword: (String) -> Unit,
    onSignUp: () -> Unit,
    message: String? = null
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PageCream)
    ) {

        // TOP FASHION IMAGE

        Image(
            painter = painterResource(R.drawable.black_dress),
            contentDescription = "Fashion background",
            modifier = Modifier
                .fillMaxWidth()
                .height(255.dp)
                .align(Alignment.TopCenter),
            contentScale = ContentScale.Crop
        )

        // SUBTLE IMAGE OVERLAY

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(255.dp)
                .background(Color.Black.copy(alpha = 0.25f))
                .align(Alignment.TopCenter)
        )

        // BOTTOM FASHION IMAGE

        Image(
            painter = painterResource(R.drawable.denim_jacket),
            contentDescription = "Fashion background",
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
                .align(Alignment.BottomCenter),
            contentScale = ContentScale.Crop
        )

        // LOGIN CARD AND HEADER

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            // HEADER CONTENT

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 45.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "ReWear.",
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(25.dp))

                    Text(
                        "Welcome back!",
                        fontSize = 17.sp,
                        color = Color.White
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "Your second life in fashion starts here.",
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }
            }

            // WHITE LOGIN CARD

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-2).dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 30.dp,
                            topEnd = 30.dp
                        )
                    )
                    .background(Color.White)
                    .padding(
                        horizontal = 24.dp,
                        vertical = 32.dp
                    )
            ) {

                Text(
                    "Login",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LoginText
                )

                // FIREBASE MESSAGE

                if (message != null) {

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = message,
                        fontSize = 12.sp,
                        color = LoginBrown
                    )
                }

                Spacer(Modifier.height(27.dp))

                // EMAIL

                Text(
                    "Email Address",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LoginText
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Enter your email here",
                            fontSize = 12.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(7.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = FieldBorder,
                        focusedBorderColor = LoginBrown
                    )
                )

                Spacer(Modifier.height(18.dp))

                // PASSWORD

                Text(
                    "Password",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LoginText
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Enter your password",
                            fontSize = 12.sp
                        )
                    },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(7.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = FieldBorder,
                        focusedBorderColor = LoginBrown
                    )
                )

                Spacer(Modifier.height(10.dp))

                // REMEMBER ME AND FORGOT PASSWORD

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = {
                                rememberMe = it
                            },
                            modifier = Modifier.size(25.dp),
                            colors = CheckboxDefaults.colors(
                                checkedColor = LoginBrown
                            )
                        )

                        Spacer(Modifier.width(4.dp))

                        Text(
                            "Remember me",
                            fontSize = 10.sp,
                            color = LoginText
                        )
                    }

                    Text(
                        "Forgot Password?",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LoginText,
                        modifier = Modifier.clickable {
                            onForgotPassword(email.trim())
                        }
                    )
                }

                Spacer(Modifier.height(20.dp))

                // LOGIN BUTTON

                Button(
                    onClick = {
                        onLogin(email.trim(), password)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LoginBrown
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {

                    Text(
                        "Login",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(15.dp))

                // GOOGLE SIGN IN BUTTON

                OutlinedButton(
                    onClick = onGoogleSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = LoginText
                    )
                ) {

                    Text(
                        "G",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4285F4)
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        "Sign in with Google",
                        fontSize = 11.sp
                    )
                }

                Spacer(Modifier.height(15.dp))

                // SIGN UP

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Don't have an account?",
                        fontSize = 11.sp,
                        color = LoginText
                    )

                    TextButton(onClick = onSignUp) {

                        Text(
                            "Sign up",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LoginBrown
                        )
                    }
                }
            }

            Spacer(Modifier.height(135.dp))
        }
    }
}
