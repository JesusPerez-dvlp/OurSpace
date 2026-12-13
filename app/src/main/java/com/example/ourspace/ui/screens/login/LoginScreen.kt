package com.example.ourspace.ui.screens.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ourspace.data.model.UserSession
import com.example.ourspace.ui.theme.BlancoHumo
import com.example.ourspace.ui.theme.BordeAmatista
import com.example.ourspace.ui.theme.DoradoChampan
import com.example.ourspace.ui.theme.EditorialSerif
import com.example.ourspace.ui.theme.GrisLavanda
import com.example.ourspace.ui.theme.LavandaPastel
import com.example.ourspace.ui.theme.MoradoAmatista
import com.example.ourspace.ui.theme.NegroObsidiana
import com.example.ourspace.ui.theme.OurSpaceTheme
import com.example.ourspace.ui.theme.PurpuraCarbon
import com.example.ourspace.ui.theme.PurpuraCarbonElevado
import com.example.ourspace.ui.theme.SignatureTextStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ourspace.ui.components.StarfieldBackground

@Composable
fun LoginScreen(
    onLoginSuccess: (UserSession) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LoginContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
        onSubmit = { viewModel.signIn(onLoginSuccess) }
    )
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NegroObsidiana)
            .systemBarsPadding()
            .imePadding()
    ) {
        StarfieldBackground(glowCenterYRatio = 0.15f)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MoradoAmatista.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.22f),
                    radius = size.width * 0.75f
                ),
                center = Offset(size.width / 2f, size.height * 0.22f),
                radius = size.width * 0.75f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OrbitalMonogramEmblem(modifier = Modifier.size(104.dp))

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Our Space",
                style = MaterialTheme.typography.displaySmall,
                color = BlancoHumo,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Welcome and Enjoy",
                style = MaterialTheme.typography.bodyMedium,
                color = GrisLavanda,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Tarjeta principal en Púrpura Carbón
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = PurpuraCarbon,
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = BordeAmatista,
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Iniciar sesión",
                        style = MaterialTheme.typography.titleLarge,
                        color = BlancoHumo
                    )

                    OutlinedTextField(
                        value = uiState.email,
                        onValueChange = onEmailChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        enabled = !uiState.isLoading,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = LavandaPastel
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        colors = ourSpaceTextFieldColors()
                    )

                    OutlinedTextField(
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Contraseña") },
                        singleLine = true,
                        enabled = !uiState.isLoading,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = LavandaPastel
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = onTogglePasswordVisibility) {
                                Icon(
                                    imageVector = if (uiState.isPasswordVisible) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (uiState.isPasswordVisible) {
                                        "Ocultar contraseña"
                                    } else {
                                        "Mostrar contraseña"
                                    },
                                    tint = GrisLavanda
                                )
                            }
                        },
                        visualTransformation = if (uiState.isPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onSubmit()
                            }
                        ),
                        colors = ourSpaceTextFieldColors()
                    )

                    AnimatedVisibility(visible = uiState.errorMessage != null) {
                        uiState.errorMessage?.let { message ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            onSubmit()
                        },
                        enabled = !uiState.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoradoAmatista,
                            contentColor = BlancoHumo,
                            disabledContainerColor = MoradoAmatista.copy(alpha = 0.45f),
                            disabledContentColor = BlancoHumo.copy(alpha = 0.7f)
                        )
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = DoradoChampan,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = "Entrar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "✦",
                    color = DoradoChampan,
                    fontSize = 12.sp
                )
                Text(
                    text = "Para Lady Vivian del Conde de Gabriel",
                    style = SignatureTextStyle,
                    color = GrisLavanda
                )
                Text(
                    text = "✦",
                    color = DoradoChampan,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun WaxSealEmblem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = CircleShape,
                ambientColor = MoradoAmatista,
                spotColor = MoradoAmatista
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension / 2f

            // Borde ondulado tipo sello de lacre
            val wavePath = Path()
            val lobes = 14
            val steps = 180
            for (i in 0..steps) {
                val angle = (2.0 * PI * i) / steps
                val ripple = 1.0 + 0.032 * sin(lobes * angle)
                val r = outerRadius * ripple.toFloat()
                val x = center.x + r * cos(angle).toFloat()
                val y = center.y + r * sin(angle).toFloat()
                if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
            }
            wavePath.close()

            drawPath(
                path = wavePath,
                brush = Brush.radialGradient(
                    colors = listOf(MoradoAmatista, Color(0xFF6A1B9A)),
                    center = Offset(center.x - outerRadius * 0.2f, center.y - outerRadius * 0.2f),
                    radius = outerRadius * 1.2f
                )
            )

            // Aro interior grabado en Dorado Champán
            drawCircle(
                color = DoradoChampan.copy(alpha = 0.85f),
                radius = outerRadius * 0.76f,
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        Text(
            text = "D&S",
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            letterSpacing = 1.5.sp,
            color = DoradoChampan
        )
    }
}

@Composable
private fun OrbitalMonogramEmblem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = size.minDimension / 2f

            // Resplandor suave central
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MoradoAmatista.copy(alpha = 0.28f),
                        PurpuraCarbon.copy(alpha = 0.85f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Aro principal en Dorado Champán
            drawCircle(
                color = DoradoChampan.copy(alpha = 0.65f),
                radius = radius * 0.78f,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Órbita inclinada que cruza el aro
            rotate(degrees = -24f, pivot = center) {
                drawOval(
                    color = LavandaPastel.copy(alpha = 0.5f),
                    topLeft = Offset(w * 0.06f, h * 0.33f),
                    size = Size(w * 0.88f, h * 0.34f),
                    style = Stroke(width = 1.1.dp.toPx())
                )
                // Estrella 1 (izquierda de la órbita)
                drawCircle(
                    color = DoradoChampan,
                    radius = 3.2.dp.toPx(),
                    center = Offset(w * 0.06f, h * 0.50f)
                )
                // Estrella 2 (derecha de la órbita)
                drawCircle(
                    color = LavandaPastel,
                    radius = 2.8.dp.toPx(),
                    center = Offset(w * 0.94f, h * 0.50f)
                )
            }
        }

        Text(
            text = "D & S",
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            letterSpacing = 1.sp,
            color = DoradoChampan
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D0B12)
@Composable
private fun EmblemOptionsPreview() {
    OurSpaceTheme {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OrbitalMonogramEmblem(modifier = Modifier.size(96.dp))
        }
    }
}

@Composable
private fun ourSpaceTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = BlancoHumo,
    unfocusedTextColor = BlancoHumo,
    disabledTextColor = GrisLavanda,
    focusedContainerColor = PurpuraCarbonElevado.copy(alpha = 0.6f),
    unfocusedContainerColor = NegroObsidiana.copy(alpha = 0.45f),
    focusedBorderColor = MoradoAmatista,
    unfocusedBorderColor = BordeAmatista,
    focusedLabelColor = LavandaPastel,
    unfocusedLabelColor = GrisLavanda,
    cursorColor = DoradoChampan
)

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    OurSpaceTheme {
        LoginContent(
            uiState = LoginUiState(email = "saho@ourspace.com"),
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {}
        )
    }
}