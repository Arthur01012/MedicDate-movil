package com.example.medicdate.Vista

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.medicdate.Modelo.DatosPersonalesResponse
import com.example.medicdate.Presentador.clsPresentadorDatosPersonales
import com.example.medicdate.R
import com.example.medicdate.Util.SessionManager
import java.util.Calendar

class DatosPersonalesActivity : AppCompatActivity() {
    private lateinit var txtVolver: TextView
    private lateinit var txtNombres: EditText
    private lateinit var txtApellidoPaterno: EditText
    private lateinit var txtApellidoMaterno: EditText
    private lateinit var txtCurp: EditText
    private lateinit var txtFechaNacimiento: EditText
    private lateinit var txtEstadoRep: EditText
    private lateinit var txtTelefono: EditText
    private lateinit var txtTelefonoSecundario: EditText
    private lateinit var txtCorreo: EditText
    private lateinit var txtCalle: EditText
    private lateinit var txtNumero: EditText
    private lateinit var txtCodigoPostal: EditText
    private lateinit var txtColonia: EditText
    private lateinit var txtLocalidad: EditText
    private lateinit var txtMunicipio: EditText
    private lateinit var txtReferencia: EditText
    private lateinit var txtAlergias: EditText
    private lateinit var txtNotasMedicas: EditText
    private lateinit var btnGuardar: Button

    private lateinit var presenter: clsPresentadorDatosPersonales

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_datos_personales)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        SessionManager.init(this)

        txtVolver = findViewById(R.id.txtVolver)
        txtNombres = findViewById(R.id.txtNombres)
        txtApellidoPaterno = findViewById(R.id.txtApellidoPaterno)
        txtApellidoMaterno = findViewById(R.id.txtApellidoMaterno)
        txtCurp = findViewById(R.id.txtCurp)
        txtFechaNacimiento = findViewById(R.id.txtFechaNacimiento)
        txtEstadoRep = findViewById(R.id.txtEstadoRep)
        txtTelefono = findViewById(R.id.txtTelefono)
        txtTelefonoSecundario = findViewById(R.id.txtTelefonoSecundario)
        txtCorreo = findViewById(R.id.txtCorreo)
        txtCalle = findViewById(R.id.txtCalle)
        txtNumero = findViewById(R.id.txtNumero)
        txtCodigoPostal = findViewById(R.id.txtCodigoPostal)
        txtColonia = findViewById(R.id.txtColonia)
        txtLocalidad = findViewById(R.id.txtLocalidad)
        txtMunicipio = findViewById(R.id.txtMunicipio)
        txtReferencia = findViewById(R.id.txtReferencia)
        txtAlergias = findViewById(R.id.txtAlergias)
        txtNotasMedicas = findViewById(R.id.txtNotasMedicas)
        btnGuardar = findViewById(R.id.btnGuardar)

        presenter = clsPresentadorDatosPersonales(this)

        configurarListeners()

        val idUsuarioIntent = intent.getIntExtra("ID_USUARIO", 0)
        val idUsuarioFinal = if (idUsuarioIntent != 0) idUsuarioIntent else SessionManager.usuarioId
        presenter.cargarDatos(idUsuarioFinal)
    }

    private fun configurarListeners() {
        txtVolver.setOnClickListener { finish() }
        btnGuardar.setOnClickListener { ejecutarGuardar() }

        txtFechaNacimiento.setOnClickListener {
            mostrarDatePicker()
        }
    }

    private fun mostrarDatePicker() {
        val cal = Calendar.getInstance()
        val dialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val monthStr = if (month + 1 < 10) "0${month + 1}" else "${month + 1}"
                val dayStr = if (dayOfMonth < 10) "0$dayOfMonth" else "$dayOfMonth"
                txtFechaNacimiento.setText("$year-$monthStr-$dayStr")
            },
            cal.get(Calendar.YEAR) - 20,
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.show()
    }

    fun mostrarDatosCompleto(datos: DatosPersonalesResponse) {
        txtNombres.setText(datos.nombres)
        txtApellidoPaterno.setText(datos.apellidoPaterno)
        txtApellidoMaterno.setText(datos.apellidoMaterno)
        txtCurp.setText(datos.curp)
        txtFechaNacimiento.setText(datos.fechaNacimiento)
        txtEstadoRep.setText(if (datos.estado.isNotEmpty()) datos.estado else "Hidalgo")
        txtTelefono.setText(datos.telefono)
        txtTelefonoSecundario.setText(datos.telefonoSecundario)
        txtCorreo.setText(datos.correo)
        txtCalle.setText(datos.calle)
        txtNumero.setText(datos.numero)
        txtCodigoPostal.setText(datos.codigoPostal)
        txtColonia.setText(datos.colonia)
        txtLocalidad.setText(datos.localidad)
        txtMunicipio.setText(if (datos.municipio.isNotEmpty()) datos.municipio else "Pachuca de Soto")
        txtReferencia.setText(datos.referencia)
        txtAlergias.setText(datos.alergias)
        txtNotasMedicas.setText(datos.notasMedicas)
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    fun irALogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun ejecutarGuardar() {
        val idUsuarioIntent = intent.getIntExtra("ID_USUARIO", 0)
        val idUsuarioFinal = if (idUsuarioIntent != 0) idUsuarioIntent else SessionManager.usuarioId

        presenter.guardarDatosCompletos(
            idUsuario = idUsuarioFinal,
            nombres = txtNombres.text.toString().trim(),
            paterno = txtApellidoPaterno.text.toString().trim(),
            materno = txtApellidoMaterno.text.toString().trim(),
            curp = txtCurp.text.toString().trim().uppercase(),
            fechaNacimiento = txtFechaNacimiento.text.toString().trim(),
            estado = txtEstadoRep.text.toString().trim(),
            telefono = txtTelefono.text.toString().trim(),
            telefonoSecundario = txtTelefonoSecundario.text.toString().trim(),
            calle = txtCalle.text.toString().trim(),
            numero = txtNumero.text.toString().trim(),
            codigoPostal = txtCodigoPostal.text.toString().trim(),
            colonia = txtColonia.text.toString().trim(),
            localidad = txtLocalidad.text.toString().trim(),
            municipio = txtMunicipio.text.toString().trim(),
            referencia = txtReferencia.text.toString().trim(),
            alergias = txtAlergias.text.toString().trim(),
            notasMedicas = txtNotasMedicas.text.toString().trim()
        )
    }

    fun datosGuardados(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        finish()
    }
}
