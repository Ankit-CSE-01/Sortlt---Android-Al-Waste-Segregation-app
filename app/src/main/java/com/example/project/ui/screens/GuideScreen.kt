package com.example.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.data.model.BinType
import com.example.project.ui.components.BinChip

data class WasteGuideItem(
    val name: String,
    val binType: BinType,
    val tip: String
)

val sampleGuideItems = listOf(
    WasteGuideItem("Banana Peels", BinType.WET_ORGANIC, "Put in Green bin for composting."),
    WasteGuideItem("PET Plastic Bottles", BinType.DRY_RECYCLABLE, "Rinse, crush & place in Blue bin."),
    WasteGuideItem("Mobile Chargers & Cables", BinType.E_WASTE, "Drop in Yellow/Black campus e-waste kiosk."),
    WasteGuideItem("Expired Medicines", BinType.HAZARDOUS, "Hand over to campus health center or Red bin."),
    WasteGuideItem("Sanitary Napkins / Diapers", BinType.SANITARY, "Wrap in newspaper, mark red dot & dispose."),
    WasteGuideItem("Chips Wrappers (Multi-layer)", BinType.NON_RECYCLABLE, "Place in Black landfill bin."),
    WasteGuideItem("Amul Milk Packets", BinType.DRY_RECYCLABLE, "Rinse thoroughly, dry & drop in Blue bin."),
    WasteGuideItem("Battery AA / AAA", BinType.E_WASTE, "Store in dry place & drop at e-waste center."),
    WasteGuideItem("Tea Bags / Coffee Grounds", BinType.WET_ORGANIC, "Compost directly in Green organic bin."),
    WasteGuideItem("Used Notebooks & Paper", BinType.DRY_RECYCLABLE, "Keep dry and deposit in Blue paper bin.")
)

@Composable
fun GuideScreen(
    onStartQuizClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredGuide = sampleGuideItems.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.binType.binName.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Campus Waste Guide",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "SWM 2016 Bin Cheat Sheet",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(onClick = onStartQuizClick) {
                Icon(imageVector = Icons.Default.Quiz, contentDescription = null)
                Spacer(modifier = Modifier.size(6.dp))
                Text(text = "Eco Quiz")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search waste item (e.g. bottle, battery, milk)...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredGuide) { item ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            BinChip(binType = item.binType)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.tip,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun GuideScreenPreview() {
    Surface {
        GuideScreen(onStartQuizClick = {})
    }
}
