package com.burgerdemo.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.burgerdemo.app.R
import com.burgerdemo.app.ui.theme.Spacing
import com.burgerdemo.app.ui.theme.body

@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.loading)
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = description })
    }
}

@Composable
fun ErrorContent(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
            ErrorText()
            BurgerButton(stringResource(R.string.retry), onRetry)
        }
    }
}

@Composable
fun MessageContent(@StringRes textRes: Int, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(stringResource(textRes), style = MaterialTheme.typography.body)
    }
}

@Composable
fun ErrorText(modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.error_message),
        modifier,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.body,
    )
}
