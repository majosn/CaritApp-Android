package org.caritaspuebla.app.ui.components

import androidx.compose.ui.semantics.Role

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import org.caritaspuebla.app.ui.screens.SelectionOption
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SelectionButton(option: SelectionOption, onClick: () -> Unit){  //Unit Singleton or void(like c++) doesn't return a result only does smth
    Surface(
        modifier = Modifier
            .width(160.dp)
            .heightIn(min = 180.dp)
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .background(
                        color = option.color,
                        shape = RoundedCornerShape(25.dp)
                    ),
                contentAlignment  = Alignment.Center
            ){
                Image(
                    painter = painterResource(option.icon),
                    contentDescription = null, // El texto visible identifica el botón.
                    modifier = Modifier.size(100.dp)

                )

            }
            Text(
                text = option.text,
                fontSize = 15.sp,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

