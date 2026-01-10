package org.example.kodeopolis.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Search
import org.example.kodeopolis.ui.theme.CyberpunkColors

@Composable
fun SearchBar(
    query:String,
    onQueryChange:(String)-> Unit,
    modifier: Modifier= Modifier
){
    Box(
        modifier=modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(Color.Black.copy(0.8f), CutCornerShape(bottomEnd = 16.dp))
            .border(1.dp, CyberpunkColors.NeonBlue, CutCornerShape(bottomEnd = 16.dp))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ){
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(FeatherIcons.Search,"Search", tint = CyberpunkColors.NeonBlue)
            Spacer(Modifier.width(8.dp))
            Box {
                if (query.isEmpty()) {
                    Text("SEARCH_MATRIX", color = Color.Gray)
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = CyberpunkColors.NeonBlue
                    ),
                    cursorBrush = SolidColor(CyberpunkColors.NeonPink),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}