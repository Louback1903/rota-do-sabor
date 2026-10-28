package br.edu.novaroma.rotadosabor.ui.theme

import androidx.compose.ui.graphics.Color

// CORES — paleta "Terra do Cariri" (terracota + oliva + dourado)
// → montadas em Theme.kt | contraste texto/fundo sempre acima de 4,5:1 (baixa visão)

// Tema escuro (visual principal)
val PrimaryDark = Color(0xFFA3B374)            // oliva claro — 5,0:1 sobre os cards
val OnPrimaryDark = Color(0xFF1F2612)
val PrimaryContainerDark = Color(0xFF4A5530)
val OnPrimaryContainerDark = Color(0xFFEEF2DC)

val SecondaryDark = Color(0xFFD4A24C)          // dourado — 4,9:1 sobre os cards
val OnSecondaryDark = Color(0xFF3D2817)
val SecondaryContainerDark = Color(0xFF6E4A2C)
val OnSecondaryContainerDark = Color(0xFFF7EFE0)

val BackgroundDark = Color(0xFF3D2817)
val OnBackgroundDark = Color(0xFFF7EFE0)       // 12,1:1
val SurfaceDark = Color(0xFF52331F)
val OnSurfaceDark = Color(0xFFF7EFE0)          // 9,9:1
val OnSurfaceVariantDark = Color(0xFFD3C2A8)   // textos secundários, 6,5:1
val OutlineDark = Color(0xFF8A7A66)

// Tema claro (mesma família)
val PrimaryLight = Color(0xFF55612F)           // oliva escuro
val OnPrimaryLight = Color(0xFFFFFFFF)         // 6,7:1
val PrimaryContainerLight = Color(0xFFDDE5BE)
val OnPrimaryContainerLight = Color(0xFF1F2612)

val SecondaryLight = Color(0xFF8A4B12)         // dourado queimado — 5,9:1 sobre o creme
val OnSecondaryLight = Color(0xFFFFFFFF)       // 6,8:1
val SecondaryContainerLight = Color(0xFFF3DDB0)
val OnSecondaryContainerLight = Color(0xFF3A2400)

val BackgroundLight = Color(0xFFF7EFE0)
val OnBackgroundLight = Color(0xFF3D2817)      // 12,1:1
val SurfaceLight = Color(0xFFFFFBF3)
val OnSurfaceLight = Color(0xFF3D2817)         // 13,4:1
val OnSurfaceVariantLight = Color(0xFF6B5642)  // 6,1:1
val OutlineLight = Color(0xFFD3C2A8)
