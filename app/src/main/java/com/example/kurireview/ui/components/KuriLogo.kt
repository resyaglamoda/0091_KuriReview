package com.example.kurireview.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.kurireview.R
import com.example.kurireview.ui.theme.*

@Composable
fun KuriLogo(
    modifier: Modifier = Modifier,
    logoSize: Dp = 100.dp,
    showTitle: Boolean = true,
    showTagline: Boolean = true
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_kuri_logo),
            contentDescription = "KuriReview logo",
            modifier = Modifier.size(logoSize)
        )

        if (showTitle) {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(color = KuriTextPrimary)
                    ) {
                        append("Kuri")
                    }

                    withStyle(
                        SpanStyle(color = KuriLavender)
                    ) {
                        append("Review")
                    }
                },
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }

        if (showTagline) {
            Text(
                text = "Discover. Rate. Review.",
                style = MaterialTheme.typography.bodyMedium,
                color = KuriTextSecondary
            )
        }
    }
}