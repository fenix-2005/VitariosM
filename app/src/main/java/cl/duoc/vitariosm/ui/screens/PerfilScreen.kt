package cl.duoc.vitariosm.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import cl.duoc.vitariosm.model.Usuario
import cl.duoc.vitariosm.ui.theme.*
import cl.duoc.vitariosm.viewmodel.UsuarioCrisisViewModel

@Composable
fun PerfilScreen(
    usuario: Usuario,
    usuarioVM: UsuarioCrisisViewModel,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val fotoPerfil by usuarioVM.fotoPerfil.collectAsState()
    val mensajePerfil by usuarioVM.mensajePerfil.collectAsState()

    var alias by remember(usuario.alias) { mutableStateOf(usuario.alias) }
    var correo by remember(usuario.emailSimulado) { mutableStateOf(usuario.emailSimulado) }
    var fono by remember(usuario.telefonoContactoConfianza) { mutableStateOf(usuario.telefonoContactoConfianza) }

    val errorAlias = usuarioVM.validarAlias(alias)
    val errorCorreo = usuarioVM.validarCorreo(correo)
    val errorFono = usuarioVM.validarTelefono(fono)
    val formularioValido = errorAlias == null && errorCorreo == null && errorFono == null

    //camara
    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            usuarioVM.guardarFotoPerfil(bitmap)
        }
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            launcherCamara.launch(null)
        } else {
            usuarioVM.reportarErrorPermiso("Permiso de cámara denegado. Actívalo en ajustes para tomar una foto.")
        }
    }

    // fotos
    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
                if (bitmap != null) {
                    usuarioVM.guardarFotoPerfil(bitmap)
                } else {
                    usuarioVM.reportarErrorPermiso("No se pudo leer la imagen seleccionada.")
                }
            } catch (e: Exception) {
                usuarioVM.reportarErrorPermiso("Error al cargar desde galería: ${e.localizedMessage}")
            }
        }
    }

    val permisoGaleria = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permisoGaleriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            launcherGaleria.launch("image/*")
        } else {
            usuarioVM.reportarErrorPermiso("Permiso de galería denegado. Actívalo para elegir una foto.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BlancoBase)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Mi Perfil", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
                TextButton(onClick = {
                    usuarioVM.limpiarMensajePerfil()
                    onVolver()
                }) {
                    Text("Volver", color = AzulDigital)
                }
            }
            Text("Rol activo: ${usuario.rol}", fontSize = 13.sp, color = Gris)
        }

        //foto de perfil
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FondoSecundario),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (fotoPerfil != null) {
                        Image(
                            bitmap = fotoPerfil!!.asImageBitmap(),
                            contentDescription = "Foto de perfil del usuario",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(112.dp)
                                .clip(CircleShape)
                                .border(3.dp, AzulDigital, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(112.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, AzulDigital, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Sin foto de perfil",
                                tint = Gris,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val tienePermiso = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (tienePermiso) {
                                    launcherCamara.launch(null)
                                } else {
                                    permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = AzulDigital)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cámara", fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                val tienePermiso = ContextCompat.checkSelfPermission(
                                    context, permisoGaleria
                                ) == PackageManager.PERMISSION_GRANTED
                                if (tienePermiso) {
                                    launcherGaleria.launch("image/*")
                                } else {
                                    permisoGaleriaLauncher.launch(permisoGaleria)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Galería", fontSize = 13.sp)
                        }
                    }
                }
            }
        }


        item {
            AnimatedVisibility(visible = mensajePerfil != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = FondoSecundario),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = AzulDigital)
                        Spacer(Modifier.width(8.dp))
                        Text(mensajePerfil.orEmpty(), fontSize = 13.sp, color = Navy)
                    }
                }
            }
        }

        // perfil validado desde UsuarioCrisisViewModel
        item {
            Text("Editar datos personales", fontWeight = FontWeight.Bold, color = Navy, fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = alias,
                onValueChange = { alias = it; usuarioVM.limpiarMensajePerfil() },
                label = { Text("Alias o nombre") },
                isError = errorAlias != null,
                trailingIcon = {
                    if (errorAlias != null) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = Color(0xFFB00020))
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Válido", tint = VerdeCont)
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            AnimatedVisibility(visible = errorAlias != null) {
                Text(errorAlias.orEmpty(), color = Color(0xFFB00020), fontSize = 12.sp)
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it; usuarioVM.limpiarMensajePerfil() },
                label = { Text("Correo") },
                isError = errorCorreo != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                trailingIcon = {
                    if (errorCorreo != null) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = Color(0xFFB00020))
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Válido", tint = VerdeCont)
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            AnimatedVisibility(visible = errorCorreo != null) {
                Text(errorCorreo.orEmpty(), color = Color(0xFFB00020), fontSize = 12.sp)
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = fono,
                onValueChange = { nuevo ->
                    if (nuevo.all { it.isDigit() || it == '+' || it == ' ' }) {
                        fono = nuevo
                        usuarioVM.limpiarMensajePerfil()
                    }
                },
                label = { Text("Teléfono de confianza (+569...)") },
                isError = errorFono != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                trailingIcon = {
                    if (errorFono != null) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = Color(0xFFB00020))
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Válido", tint = VerdeCont)
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            AnimatedVisibility(visible = errorFono != null) {
                Text(errorFono.orEmpty(), color = Color(0xFFB00020), fontSize = 12.sp)
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = { usuarioVM.actualizarPerfil(alias, correo, fono) },
                enabled = formularioValido,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulDigital)
            ) {
                Text("Guardar cambios", fontWeight = FontWeight.Bold)
            }
        }
    }
}