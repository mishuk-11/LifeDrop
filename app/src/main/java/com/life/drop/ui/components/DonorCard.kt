package com.life.drop.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.life.drop.data.Donor

@Composable
fun DonorCard(donor: Donor, onClick: (() -> Unit)? = null) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick?.invoke() }) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(donor.name)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Blood: ${donor.bloodType}")
            donor.phone?.let { Text("Phone: $it") }
        }
    }
}
