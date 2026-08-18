package com.kogen.money.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kogen.money.R
import com.kogen.money.ui.common.UiText
import com.kogen.money.ui.common.asComposeString

@Composable
fun SignInScreen(
    isSigningIn: Boolean,
    error: UiText?,
    onSignInClick: (android.content.Context) -> Unit,
) {
    val context = LocalContext.current

    // Surface — а не голый Column: он красит фон в colorScheme.background и прокидывает
    // потомкам правильный дефолтный цвет текста (LocalContentColor). Без него Column был
    // прозрачным, а Text красился в чёрный по умолчанию — отсюда нечитаемый экран в тёмной теме.
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.auth_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.auth_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
            )

            if (isSigningIn) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = { onSignInClick(context) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.auth_sign_in_button))
                }
            }

            error?.let {
                Text(
                    text = it.asComposeString(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
