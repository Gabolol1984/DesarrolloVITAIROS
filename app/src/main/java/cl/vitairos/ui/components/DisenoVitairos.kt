package cl.vitairos.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.desarrollovitairos.R

@Composable
fun MarcaVitairos(modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(R.drawable.ic_vitairos_hoja), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text("VITAIROS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun PortadaAcceso(titulo: String) {
    val colores = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().background(colores.primaryContainer, MaterialTheme.shapes.large)) {
        Canvas(Modifier.align(Alignment.TopEnd).size(145.dp, 138.dp)) {
            val w = size.width
            val h = size.height
            drawLine(colores.secondary.copy(alpha = 0.55f), Offset(w * .88f, h * .92f),
                Offset(w * .48f, h * .22f), strokeWidth = 3.dp.toPx())
            rotate(32f, Offset(w * .58f, h * .30f)) {
                drawOval(colores.secondary.copy(alpha = .28f), Offset(w * .43f, h * .10f), Size(w * .28f, h * .40f))
            }
            rotate(-35f, Offset(w * .68f, h * .53f)) {
                drawOval(colores.secondary.copy(alpha = .30f), Offset(w * .52f, h * .43f), Size(w * .33f, h * .19f))
            }
            rotate(25f, Offset(w * .83f, h * .66f)) {
                drawOval(colores.secondary.copy(alpha = .36f), Offset(w * .76f, h * .48f), Size(w * .19f, h * .34f))
            }
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(32.dp)) {
            MarcaVitairos()
            Text(titulo, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
                color = colores.onPrimaryContainer, modifier = Modifier.widthIn(max = 245.dp))
        }
    }
}

@Composable
fun BotonPrincipal(texto: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(onClick = onClick, enabled = enabled, shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) { Text(texto) }
}
