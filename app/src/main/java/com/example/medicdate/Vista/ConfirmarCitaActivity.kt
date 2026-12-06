package com.example.medicdate.Vista

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.medicdate.Modelo.ReagendarRequest
import com.example.medicdate.Modelo.ReservaRequest
import com.example.medicdate.Presentador.clsPresentadorConfirmarCita
import com.example.medicdate.R
import com.example.medicdate.Util.SessionManager
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Locale

class ConfirmarCitaActivity : AppCompatActivity(),
    View.OnClickListener {

    private lateinit var presenter: clsPresentadorConfirmarCita
    private lateinit var btnBack: View
    private lateinit var btnConfirmar: MaterialButton
    private lateinit var btnElegirOtroHorario: MaterialButton
    private lateinit var btnCambiarHorario: MaterialButton
    private lateinit var conflictContainer: View
    private lateinit var conflictMessageText: TextView
    private lateinit var txtDoctorName: TextView
    private lateinit var txtAppointmentDetails: TextView
    private lateinit var txtDateTime: TextView
    private lateinit var txtClinicLocation: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_confirmar_cita)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        SessionManager.init(this)
        presenter = clsPresentadorConfirmarCita(this)

        inicializarVistas()
        configurarListeners()
        mostrarResumenCita()
    }

    private fun inicializarVistas() {
        btnBack = findViewById(R.id.button_back)
        btnConfirmar = findViewById(R.id.button_confirm_appointment)
        btnElegirOtroHorario = findViewById(R.id.button_choose_another_time)
        btnCambiarHorario = findViewById(R.id.button_change_time)
        conflictContainer = findViewById(R.id.conflict_message)
        conflictMessageText = findViewById(R.id.conflict_message_text)
        txtDoctorName = findViewById(R.id.confirm_doctor_name)
        txtAppointmentDetails = findViewById(R.id.confirm_appointment_details)
        txtDateTime = findViewById(R.id.confirm_appointment_date_time)
        txtClinicLocation = findViewById(R.id.confirm_clinic_location)
    }

    private fun configurarListeners() {
        btnBack.setOnClickListener(this)
        btnConfirmar.setOnClickListener(this)
        btnElegirOtroHorario.setOnClickListener(this)
        btnCambiarHorario.setOnClickListener(this)
    }

    private fun mostrarResumenCita() {
        val especialidad = intent.getStringExtra(EXTRA_DOCTOR_SPECIALTY).orEmpty()
        val tipoAtencion = intent.getStringExtra(EXTRA_TIPO_ATENCION_NOMBRE).orEmpty()
        val consultorio = intent.getStringExtra(EXTRA_CONSULTORIO_NOMBRE).orEmpty()
        val costoTexto = intent.getStringExtra("costoTexto").orEmpty()

        txtDoctorName.text = intent.getStringExtra(EXTRA_DOCTOR_NAME).orEmpty()

        val baseAtencion = if (especialidad.isEmpty()) tipoAtencion else "$especialidad · $tipoAtencion"
        txtAppointmentDetails.text = if (costoTexto.isNotEmpty()) "$baseAtencion ($costoTexto)" else baseAtencion

        txtDateTime.text = formatearFechaHora(intent.getStringExtra(EXTRA_FECHA_HORA).orEmpty())
        txtClinicLocation.text = if (consultorio.isEmpty()) {
            "Centro Médico Sagrado Corazón"
        } else {
            "$consultorio · Centro Médico Sagrado Corazón"
        }
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.button_back,
            R.id.button_change_time,
            R.id.button_choose_another_time -> finish()
            R.id.button_confirm_appointment -> confirmar()
        }
    }

    private fun confirmar() {
        val idUsuario = SessionManager.usuarioId
        if (idUsuario == -1) {
            mostrarError("Debes iniciar sesión para confirmar una cita.")
            startActivity(Intent(this, LoginActivity::class.java))
            return
        }

        val idConsultorio = intent.getIntExtra(EXTRA_CONSULTORIO_ID, 0)
        val idCitaOriginal = intent.getIntExtra("idCitaOriginal", intent.getIntExtra("ID_CITA_ORIGINAL", 0))

        if (idCitaOriginal > 0) {
            presenter.reagendarCita(
                ReagendarRequest(
                    id_usuario = idUsuario,
                    idCitaOriginal = idCitaOriginal,
                    id_empleado = intent.getIntExtra(EXTRA_DOCTOR_ID, 0),
                    id_tipo_atencion = intent.getIntExtra(EXTRA_TIPO_ATENCION_ID, 1),
                    inicio = intent.getStringExtra(EXTRA_FECHA_HORA).orEmpty(),
                    id_consultorio = if (idConsultorio > 0) idConsultorio else null
                )
            )
        } else {
            presenter.reservarCita(
                ReservaRequest(
                    id_usuario = idUsuario,
                    id_empleado = intent.getIntExtra(EXTRA_DOCTOR_ID, 0),
                    id_tipo_atencion = intent.getIntExtra(EXTRA_TIPO_ATENCION_ID, 1),
                    inicio = intent.getStringExtra(EXTRA_FECHA_HORA).orEmpty(),
                    id_consultorio = if (idConsultorio > 0) idConsultorio else null
                )
            )
        }
    }

    fun mostrarCargando(cargando: Boolean) {
        btnConfirmar.isEnabled = !cargando
        btnCambiarHorario.isEnabled = !cargando
        btnConfirmar.text = if (cargando) "Confirmando..." else getString(R.string.confirm_appointment)
    }

    fun mostrarConflictoHorario(mensajeConflicto: String = "") {
        val texto = if (mensajeConflicto.isNotEmpty()) mensajeConflicto else getString(R.string.conflict_message)
        val spannable = SpannableString(texto)
        val punto = texto.indexOf('.')
        if (punto > 0) {
            spannable.setSpan(
                StyleSpan(Typeface.BOLD),
                0,
                punto + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        conflictMessageText.text = spannable
        conflictContainer.visibility = View.VISIBLE
        btnConfirmar.visibility = View.GONE
        btnCambiarHorario.visibility = View.GONE
        btnElegirOtroHorario.visibility = View.VISIBLE
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    fun irAConfirmada(idCita: Int, consultorioConfirmado: String, mensajeServidor: String = "") {
        val consultorioFinal = if (consultorioConfirmado.isEmpty()) {
            intent.getStringExtra(EXTRA_CONSULTORIO_NOMBRE).orEmpty()
        } else {
            consultorioConfirmado
        }
        val idCitaOriginal = intent.getIntExtra("idCitaOriginal", intent.getIntExtra("ID_CITA_ORIGINAL", 0))

        val intentConfirmada = Intent(this, CitaConfirmadaActivity::class.java)
            .putExtra(CitaConfirmadaActivity.EXTRA_ID_CITA, idCita)
            .putExtra(CitaConfirmadaActivity.EXTRA_DOCTOR_NAME, intent.getStringExtra(EXTRA_DOCTOR_NAME).orEmpty())
            .putExtra(CitaConfirmadaActivity.EXTRA_DOCTOR_SPECIALTY, intent.getStringExtra(EXTRA_DOCTOR_SPECIALTY).orEmpty())
            .putExtra(CitaConfirmadaActivity.EXTRA_TIPO_ATENCION_NOMBRE, intent.getStringExtra(EXTRA_TIPO_ATENCION_NOMBRE).orEmpty())
            .putExtra(CitaConfirmadaActivity.EXTRA_FECHA_HORA, intent.getStringExtra(EXTRA_FECHA_HORA).orEmpty())
            .putExtra(CitaConfirmadaActivity.EXTRA_CONSULTORIO_NOMBRE, consultorioFinal)
            .putExtra("costoTexto", intent.getStringExtra("costoTexto").orEmpty())
            .putExtra("mensajeServidor", mensajeServidor)
            .putExtra("esReagendacion", idCitaOriginal > 0)
        startActivity(intentConfirmada)
        finish()
    }

    private fun formatearFechaHora(fechaHoraIso: String): String {
        return try {
            val fecha = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).parse(fechaHoraIso)
                ?: return fechaHoraIso
            val texto = SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy · HH:mm", Locale("es", "MX")).format(fecha)
            texto.substring(0, 1).uppercase(Locale("es", "MX")) + texto.substring(1)
        } catch (_: Exception) {
            fechaHoraIso
        }
    }

    companion object {
        const val EXTRA_DOCTOR_ID = "doctorId"
        const val EXTRA_DOCTOR_NAME = "doctorName"
        const val EXTRA_DOCTOR_SPECIALTY = "doctorSpecialty"
        const val EXTRA_TIPO_ATENCION_ID = "tipoAtencionId"
        const val EXTRA_TIPO_ATENCION_NOMBRE = "tipoAtencionNombre"
        const val EXTRA_FECHA_HORA = "fechaHora"
        const val EXTRA_CONSULTORIO_ID = "idConsultorio"
        const val EXTRA_CONSULTORIO_NOMBRE = "consultorioNombre"
    }
}
