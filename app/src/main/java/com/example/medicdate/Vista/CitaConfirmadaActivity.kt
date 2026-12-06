package com.example.medicdate.Vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.medicdate.Presentador.clsPresentadorCitaConfirmada
import com.example.medicdate.R
import com.example.medicdate.Util.SessionManager
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Locale

class CitaConfirmadaActivity : AppCompatActivity(),
    View.OnClickListener {

    private lateinit var presenter: clsPresentadorCitaConfirmada
    private lateinit var txtTicketNumber: TextView
    private lateinit var txtTitleConfirmacion: TextView
    private lateinit var txtDescriptionConfirmacion: TextView
    private lateinit var tvDetails: TextView
    private lateinit var tvDateLocation: TextView
    private lateinit var txtCostoImporte: TextView
    private lateinit var btnViewAppointments: MaterialButton
    private lateinit var btnBackHome: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cita_confirmada)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtTicketNumber = findViewById(R.id.txtTicketNumber)
        txtTitleConfirmacion = findViewById(R.id.txtTitleConfirmacion)
        txtDescriptionConfirmacion = findViewById(R.id.txtDescriptionConfirmacion)
        tvDetails = findViewById(R.id.success_appointment_details)
        tvDateLocation = findViewById(R.id.success_appointment_date_location)
        txtCostoImporte = findViewById(R.id.txtCostoImporte)
        btnViewAppointments = findViewById(R.id.button_view_appointments)
        btnBackHome = findViewById(R.id.button_back_home)

        btnViewAppointments.setOnClickListener(this)
        btnBackHome.setOnClickListener(this)

        presenter = clsPresentadorCitaConfirmada(this)
        presenter.iniciar()
    }

    fun mostrarResumenConfirmacion() {
        val idCita = intent.getIntExtra(EXTRA_ID_CITA, 0)
        val nombreMedico = intent.getStringExtra(EXTRA_DOCTOR_NAME).orEmpty()
        val especialidad = intent.getStringExtra(EXTRA_DOCTOR_SPECIALTY).orEmpty()
        val tipoAtencion = intent.getStringExtra(EXTRA_TIPO_ATENCION_NOMBRE).orEmpty()
        val fechaHora = intent.getStringExtra(EXTRA_FECHA_HORA).orEmpty()
        val consultorio = intent.getStringExtra(EXTRA_CONSULTORIO_NOMBRE).orEmpty()
        val costoTexto = intent.getStringExtra("costoTexto").orEmpty()
        val esReagendacion = intent.getBooleanExtra("esReagendacion", false)

        val ticketFormat = String.format(Locale.US, "#%05d", if (idCita > 0) idCita else 1)
        txtTicketNumber.text = "Ticket de Cita $ticketFormat"

        if (esReagendacion) {
            txtTitleConfirmacion.text = "¡Cita Reagendada Exitosamente!"
            txtDescriptionConfirmacion.text = "Tu cita ha sido reasignada a la nueva fecha y hora. Te enviaremos un recordatorio."
        } else {
            txtTitleConfirmacion.text = getString(R.string.appointment_confirmed_title)
            txtDescriptionConfirmacion.text = getString(R.string.appointment_confirmed_description)
        }

        val encabezado = if (especialidad.isEmpty()) tipoAtencion else especialidad
        tvDetails.text = "$encabezado · $nombreMedico"

        val ubicacion = if (consultorio.isEmpty()) {
            "Centro Médico Sagrado Corazón"
        } else {
            "$consultorio · Centro Médico Sagrado Corazón"
        }
        tvDateLocation.text = "${formatearFechaCorta(fechaHora)} · $ubicacion"

        if (costoTexto.isNotEmpty()) {
            txtCostoImporte.visibility = View.VISIBLE
            txtCostoImporte.text = "Costo de atención: $costoTexto"
        } else {
            txtCostoImporte.visibility = View.GONE
        }
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.button_view_appointments -> verMisCitas()
            R.id.button_back_home -> volverAExplorar()
        }
    }

    private fun verMisCitas() {
        SessionManager.init(this)
        val intentMisCitas = Intent(this, MisCitasActivity::class.java)
        intentMisCitas.putExtra("ID_USUARIO", SessionManager.usuarioId)
        startActivity(intentMisCitas)
        finish()
    }

    private fun volverAExplorar() {
        val intentExplorar = Intent(this, ExplorarActivity::class.java)
        intentExplorar.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intentExplorar)
        finish()
    }

    private fun formatearFechaCorta(fechaHoraIso: String): String {
        return try {
            val fecha = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(fechaHoraIso)
                ?: return fechaHoraIso
            val texto = SimpleDateFormat("EEE d MMM · HH:mm", Locale("es", "MX")).format(fecha).replace(".", "")
            texto.substring(0, 1).uppercase(Locale("es", "MX")) + texto.substring(1)
        } catch (_: Exception) {
            fechaHoraIso
        }
    }

    companion object {
        const val EXTRA_ID_CITA = "idCita"
        const val EXTRA_DOCTOR_NAME = "doctorName"
        const val EXTRA_DOCTOR_SPECIALTY = "doctorSpecialty"
        const val EXTRA_TIPO_ATENCION_NOMBRE = "tipoAtencionNombre"
        const val EXTRA_FECHA_HORA = "fechaHora"
        const val EXTRA_CONSULTORIO_NOMBRE = "consultorioNombre"
    }
}
