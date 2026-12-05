package com.chaoseye.lyrilayer

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable internal fun AiQualityPanel(details:String) {
    if(details.isBlank())return
    var expanded by remember(details){mutableStateOf(false)}
    TextButton(onClick={expanded=!expanded}){Text(if(expanded)"품질 검토 접기" else "AI 품질 및 혼합 문자 검토")}
    if(expanded)Text(details,modifier=Modifier.fillMaxWidth().heightIn(max=160.dp).verticalScroll(rememberScrollState()),fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
}
