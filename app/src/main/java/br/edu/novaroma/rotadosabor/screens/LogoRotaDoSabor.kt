package br.edu.novaroma.rotadosabor.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.edu.novaroma.rotadosabor.R

// LOGO — desenho em res/drawable/ic_logo_rota_do_sabor.xml
// ← usada em Login, Cadastro e Home | no tema escuro ganha plaquinha creme (pin some no fundo escuro)
@Composable
fun LogoRotaDoSabor(largura: Dp, descricao: String? = "Rota do Sabor") {
    val moldura = if (isSystemInDarkTheme()) {
        Modifier
            .width(largura)
            .background(Color(0xFFF7EFE0), RoundedCornerShape(20.dp))
            .padding(10.dp)
    } else {
        Modifier.width(largura)
    }
    Box(modifier = moldura) {
        Image(
            painter = painterResource(R.drawable.ic_logo_rota_do_sabor),
            contentDescription = descricao,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(380f / 600f)
        )
    }
}
