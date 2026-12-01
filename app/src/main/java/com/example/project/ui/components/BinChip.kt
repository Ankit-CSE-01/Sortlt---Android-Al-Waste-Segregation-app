package com.example.project.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.data.model.BinType

@Composable
fun BinChip(
    binType: BinType,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(
                color = if (isSelected) binType.color else binType.color.copy(alpha = 0.15f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = binType.icon,
            contentDescription = binType.binName,
            tint = if (isSelected) Color.White else binType.color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = binType.binName,
            color = if (isSelected) Color.White else binType.color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview
@Composable
fun BinChipPreview() {
    BinChip(binType = BinType.DRY_RECYCLABLE, isSelected = true)
}
