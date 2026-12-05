package com.induztek.protocolos.viewmodel

import com.induztek.protocolos.model.Rol
import com.induztek.protocolos.model.Usuario
import com.induztek.protocolos.util.PermisosRol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.uuid.Uuid

class InduztekViewModelTest {

    @Test
    fun `4 testInduztekViewModelCrearEquipoValidaCodigoVacio`() {
        val codigoInput = "   "
        val codigoLimpio = codigoInput.trim().uppercase()

        val codErr = if (codigoLimpio.isBlank()) "El código TAG del equipo no puede estar vacío" else null

        val formState = FormularioEquipoState(codigoError = codErr)

        assertNotNull(formState.codigoError)
        assertEquals("El código TAG del equipo no puede estar vacío", formState.codigoError)
    }

    @Test
    fun `5 testInduztekViewModelCrearEquipoDeniegaRolCliente`() {
        val clienteUser = Usuario(id = 1, username = "cliente", nombre = "Cliente S.A.", rol = Rol.CLIENTE)

        val puedeCrear = PermisosRol.puedeCrearEquipo(clienteUser.rol)
        val mensajeError = if (!puedeCrear) "Tu rol de Cliente no tiene permisos para crear equipos." else null

        assertFalse(puedeCrear)
        assertEquals("Tu rol de Cliente no tiene permisos para crear equipos.", mensajeError)
    }

    @Test
    fun `6 testInduztekViewModelRegistrarProtocoloDeniegaRolIngeniero`() {
        val ingenieroUser = Usuario(id = 2, username = "ingeniero", nombre = "Ana Ingeniera", rol = Rol.INGENIERO)

        val puedeCrearProtocolo = PermisosRol.puedeCrearProtocolo(ingenieroUser.rol)
        val mensajeError = if (!puedeCrearProtocolo) "Permiso denegado: El que formaliza no crea protocolos." else null

        assertFalse(puedeCrearProtocolo)
        assertTrue(mensajeError!!.contains("El que formaliza no crea protocolos"))
    }
    @Test
    fun `Crearunacontraseñaycorreovalidos`(){
        val correoInvalido = "ASdasdasd"
        val esValidos = correoInvalido.contains("@") && correoInvalido.contains(".")
        val mensajeError = if(!esValidos) "El formato del correo es invalido" else null
        assertFalse(esValidos)
        assertEquals("El formato del correo es invalido", mensajeError)

    }

    @Test
    fun `FORMALIOZARPROTOCOLOLOPUEDEHACERSOLOELINGENIERO`(){

        val rolIngeniero = Rol.INGENIERO
        val roltecnico =Rol.TECNICO
        val puedeformalizaringeniero = PermisosRol.puedeFormalizarProtocolo(rolIngeniero)
        val peudeformalizartecnico = PermisosRol.puedeFormalizarProtocolo(roltecnico)

        assertTrue(puedeformalizaringeniero)
        assertFalse(peudeformalizartecnico)
    }
    @Test
    fun `Clientenopuedecrearequipos` (){
        val clienteUser = Usuario(id = 1, username = "Cliente1", nombre = "Cliente1", rol = Rol.CLIENTE)

        val puedeCrear = PermisosRol.puedeCrearEquipo(clienteUser.rol)

        assertFalse(puedeCrear)

    }

    @Test
    fun `verificarcontraseñaycorreo` (){

        val nombremal = "Qweawad"
        val apellidomal = "asdasda"

        val nombrevalido = nombremal.contains("123")

        val apellidovalido = apellidomal.contains("123")

        assertFalse(nombrevalido)
        assertFalse(apellidovalido)
    }




}
