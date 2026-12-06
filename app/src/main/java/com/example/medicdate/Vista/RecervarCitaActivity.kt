package com.example.medicdate.Vista

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.medicdate.Modelo.DisponibilidadRequest
import com.example.medicdate.Modelo.Horario
import com.example.medicdate.Presentador.clsPresentadorReservaCita
import com.example.medicdate.R
import com.example.medicdate.UI.WeekSwipeLayout
import com.example.medicdate.Util.SessionManager
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Locale

class RecervarCitaActivity : AppCompatActivity(),
    View.OnClickListener,
    RadioGroup.OnCheckedChangeListener,
    WeekSwipeLayout.OnDateChangeListener,
    WeekSwipeLayout.OnWeekSwipeListener {

    private lateinit var presenter: clsPresentadorReservaCita
    private lateinit var btnBack: View
    private lateinit var txtDoctorInitials: TextView
    private lateinit var txtDoctorName: TextView
    private lateinit var txtSpecialtyLocation: TextView
    private lateinit var radioGroupTipo: RadioGroup
    private lateinit var radioFirstVisit: RadioButton
    private lateinit var radioFollowUp: RadioButton
    private lateinit var btnPreviousWeek: View
    private lateinit var btnNextWeek: View
    private lateinit var weekLabel: TextView
    private lateinit var weekSwipe: WeekSwipeLayout
    private lateinit var skeletonLoading: View
    private lateinit var rvHorarios: RecyclerView
    private lateinit var summaryText: TextView
    private lateinit var btnContinue: MaterialButton

    private lateinit var horarioAdapter: HorarioAdapter

    private var selectedDate: String = ""
    private var selectedHorario: Horario? = null
    private var tipos: List<Triple<Int, String, Int>> = emptyList()
    private var costoBaseCita: Double = 0.0
    private var monedaCita: String = "MXN"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recervar_cita)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        SessionManager.init(this)
        presenter = clsPresentadorReservaCita(this)

        inicializarVistas()
        configurarListas()
        configurarListeners()

        val idEspecialidad = intent.getIntExtra(EXTRA_ID_ESPECIALIDAD, 1)
        tipos = tiposDeEspecialidad(if (idEspecialidad > 0) idEspecialidad else 1)
        if (tipos.isEmpty()) {
            tipos = listOf(Triple(1, "Consulta de Medicina General", 30))
        }

        mostrarTipos()
        actualizarInfoDoctor()

        selectedDate = weekSwipe.currentDateString
        actualizarEtiquetaSemana()
        cargarDisponibilidad()
    }

    private fun inicializarVistas() {
        btnBack = findViewById(R.id.button_back)
        txtDoctorInitials = findViewById(R.id.txtDoctorInitials)
        txtDoctorName = findViewById(R.id.txtDoctorName)
        txtSpecialtyLocation = findViewById(R.id.txtDoctorSpecialtyLocation)
        radioGroupTipo = findViewById(R.id.group_appointment_type)
        radioFirstVisit = findViewById(R.id.radio_first_visit)
        radioFollowUp = findViewById(R.id.radio_follow_up)
        btnPreviousWeek = findViewById(R.id.button_previous_week)
        btnNextWeek = findViewById(R.id.button_next_week)
        weekLabel = findViewById(R.id.week_label)
        weekSwipe = findViewById(R.id.WeekSwipeLayout)
        skeletonLoading = findViewById(R.id.skeleton_loading)
        rvHorarios = findViewById(R.id.rvHorarios)
        summaryText = findViewById(R.id.selected_appointment_summary)
        btnContinue = findViewById(R.id.button_continue)
    }

    private fun configurarListas() {
        horarioAdapter = HorarioAdapter(emptyList()) { horario ->
            seleccionarHorario(horario)
        }
        rvHorarios.layoutManager = GridLayoutManager(this, 3)
        rvHorarios.adapter = horarioAdapter
    }

    private fun configurarListeners() {
        btnBack.setOnClickListener(this)
        btnPreviousWeek.setOnClickListener(this)
        btnNextWeek.setOnClickListener(this)
        btnContinue.setOnClickListener(this)
        radioGroupTipo.setOnCheckedChangeListener(this)
        weekSwipe.setOnDateChangeListener(this)
        weekSwipe.setOnWeekSwipeListener(this)
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.button_back -> finish()
            R.id.button_previous_week -> {
                weekSwipe.changeWeek(-1)
                actualizarEtiquetaSemana()
            }
            R.id.button_next_week -> {
                weekSwipe.changeWeek(1)
                actualizarEtiquetaSemana()
            }
            R.id.button_continue -> abrirConfirmarCita()
        }
    }

    override fun onCheckedChanged(group: RadioGroup, checkedId: Int) {
        if (checkedId == R.id.radio_follow_up) {
            radioFirstVisit.setBackgroundResource(R.drawable.bg_option_default)
            radioFollowUp.setBackgroundResource(R.drawable.bg_option_selected)
        } else {
            radioFirstVisit.setBackgroundResource(R.drawable.bg_option_selected)
            radioFollowUp.setBackgroundResource(R.drawable.bg_option_default)
        }
        selectedHorario = null
        actualizarResumen()
        cargarDisponibilidad()
    }

    override fun onDateChanged(newDate: String) {
        selectedDate = newDate
        selectedHorario = null
        actualizarEtiquetaSemana()
        actualizarResumen()
        cargarDisponibilidad()
    }

    override fun onWeekSwiped(direction: Int) {
        actualizarEtiquetaSemana()
    }

    private fun tiposDeEspecialidad(idEspecialidad: Int): List<Triple<Int, String, Int>> {
        return when (idEspecialidad) {
            1 -> listOf(Triple(1, "Consulta General y Diagnóstico", 30), Triple(2, "Chequeo Médico Preventivo", 30))
            2 -> listOf(Triple(3, "Consulta Cardiológica con ECG", 30), Triple(4, "Control de Hipertensión Arterial", 30))
            3 -> listOf(Triple(5, "Control de Niño Sano", 30))
            4 -> listOf(Triple(6, "Consulta Dermatológica Integral", 30))
            6 -> listOf(Triple(7, "Consulta de Traumatología y Ortopedia", 30), Triple(8, "Seguimiento Ortopédico y Retiro de Yeso", 30))
            7 -> listOf(Triple(9, "Estudio de Rayos X Digital", 30), Triple(10, "Ultrasonido Diagnóstico General", 30))
            8 -> listOf(Triple(11, "Atención de Urgencia Médica 24H", 30))
            9 -> listOf(Triple(12, "Consulta Ginecológica y Control Prenatal", 30))
            10 -> listOf(Triple(13, "Consulta de Medicina Interna", 30))
            11 -> listOf(Triple(14, "Valoración Quirúrgica de Cirugía General", 30))
            12 -> listOf(Triple(15, "Consulta de Nutrición Clínica", 30))
            else -> emptyList()
        }
    }

    private fun mostrarTipos() {
        radioFirstVisit.text = tipos[0].second + "\n" + tipos[0].third + " min"
        if (tipos.size > 1) {
            radioFollowUp.text = tipos[1].second + "\n" + tipos[1].third + " min"
        } else {
            radioGroupTipo.visibility = View.GONE
        }
    }

    private fun obtenerTipoSeleccionado(): Triple<Int, String, Int> {
        return if (tipos.size > 1 && radioGroupTipo.checkedRadioButtonId == R.id.radio_follow_up) tipos[1] else tipos[0]
    }

    private fun obtenerTipoAtencionId(): Int {
        return obtenerTipoSeleccionado().first
    }

    private fun cargarDisponibilidad() {
        mostrarEsqueleto(true)
        val idUsuario = if (SessionManager.usuarioId != -1) SessionManager.usuarioId else null
        presenter.cargarDisponibilidad(
            DisponibilidadRequest(
                id_empleado = intent.getIntExtra(EXTRA_DOCTOR_ID, 0),
                id_tipo_atencion = obtenerTipoAtencionId(),
                fecha = selectedDate,
                id_usuario = idUsuario
            )
        )
    }

    fun mostrarHorarios(
        horarios: List<Horario>,
        diasAtencion: List<Int>,
        mensaje: String,
        costoBase: Double = 0.0,
        moneda: String = "MXN"
    ) {
        costoBaseCita = costoBase
        monedaCita = if (moneda.isNotEmpty()) moneda else "MXN"

        if (weekSwipe.setDoctorWorkingDays(diasAtencion.toSet()) && weekSwipe.tieneDiasDeAtencion()) {
            selectedDate = weekSwipe.currentDateString
            actualizarEtiquetaSemana()
            cargarDisponibilidad()
            return
        }

        actualizarEtiquetaSemana()
        mostrarEsqueleto(false)
        horarioAdapter.actualizarLista(horarios)

        val consultorio = horarios.firstOrNull()?.consultorio.orEmpty()
        if (consultorio.isNotEmpty()) {
            val especialidad = intent.getStringExtra(EXTRA_DOCTOR_SPECIALTY).orEmpty()
            txtSpecialtyLocation.text = "$especialidad · $consultorio"
        }

        var disponibles = 0
        for (item in horarios) {
            if (item.disponible) disponibles++
        }

        if (!weekSwipe.tieneDiasDeAtencion()) {
            summaryText.text = "Este médico no tiene días de atención disponibles"
        } else if (disponibles == 0) {
            summaryText.text = if (mensaje.isEmpty()) {
                "No hay horarios disponibles para esta fecha"
            } else {
                mensaje
            }
        } else if (selectedHorario == null) {
            val costoFormateado = if (costoBaseCita > 0) " · $${String.format(Locale.US, "%.2f", costoBaseCita)} $monedaCita" else ""
            summaryText.text = "Selecciona una fecha y hora para continuar$costoFormateado"
        } else {
            actualizarResumen()
        }
    }

    fun mostrarError(mensaje: String) {
        mostrarEsqueleto(false)
        summaryText.text = mensaje
    }

    fun seleccionarHorario(horario: Horario) {
        selectedHorario = horario
        actualizarResumen()
    }

    private fun abrirConfirmarCita() {
        val horario = selectedHorario
        if (horario == null) {
            Toast.makeText(this, "Por favor selecciona un horario disponible", Toast.LENGTH_SHORT).show()
            return
        }

        val tipoAtencionId = obtenerTipoAtencionId()
        val tipoSeleccionado = obtenerTipoSeleccionado()
        val costoTexto = if (costoBaseCita > 0) "$${String.format(Locale.US, "%.2f", costoBaseCita)} $monedaCita" else ""
        val tipoNombre = tipoSeleccionado.second + " · " + tipoSeleccionado.third + " min"
        val horaSlot = if (horario.hora.isNotEmpty()) horario.hora else horario.hora_inicio
        val idCitaOriginal = intent.getIntExtra("idCitaOriginal", intent.getIntExtra("ID_CITA_ORIGINAL", 0))

        val intentConfirmar = Intent(this, ConfirmarCitaActivity::class.java)
            .putExtra(ConfirmarCitaActivity.EXTRA_DOCTOR_ID, intent.getIntExtra(EXTRA_DOCTOR_ID, 0))
            .putExtra(ConfirmarCitaActivity.EXTRA_TIPO_ATENCION_ID, tipoAtencionId)
            .putExtra(ConfirmarCitaActivity.EXTRA_FECHA_HORA, "${selectedDate}T${horaSlot}:00")
            .putExtra(ConfirmarCitaActivity.EXTRA_DOCTOR_NAME, intent.getStringExtra(EXTRA_DOCTOR_NAME).orEmpty())
            .putExtra(ConfirmarCitaActivity.EXTRA_DOCTOR_SPECIALTY, intent.getStringExtra(EXTRA_DOCTOR_SPECIALTY).orEmpty())
            .putExtra(ConfirmarCitaActivity.EXTRA_TIPO_ATENCION_NOMBRE, tipoNombre)
            .putExtra(ConfirmarCitaActivity.EXTRA_CONSULTORIO_ID, horario.id_consultorio ?: 0)
            .putExtra(ConfirmarCitaActivity.EXTRA_CONSULTORIO_NOMBRE, horario.consultorio.orEmpty())
            .putExtra("costoTexto", costoTexto)
            .putExtra("idCitaOriginal", idCitaOriginal)
        startActivity(intentConfirmar)
    }

    private fun mostrarEsqueleto(cargando: Boolean) {
        if (cargando) {
            skeletonLoading.visibility = View.VISIBLE
            rvHorarios.visibility = View.GONE
            val anim = AlphaAnimation(0.25f, 0.85f)
            anim.duration = 450
            anim.repeatMode = Animation.REVERSE
            anim.repeatCount = Animation.INFINITE
            skeletonLoading.startAnimation(anim)
        } else {
            skeletonLoading.clearAnimation()
            skeletonLoading.visibility = View.GONE
            rvHorarios.visibility = View.VISIBLE
        }
    }

    private fun actualizarEtiquetaSemana() {
        weekLabel.text = weekSwipe.getWeekRangeLabel()
    }

    private fun actualizarResumen() {
        val horario = selectedHorario
        if (horario == null) {
            val costoFormateado = if (costoBaseCita > 0) " · $${String.format(Locale.US, "%.2f", costoBaseCita)} $monedaCita" else ""
            summaryText.text = "Selecciona una fecha y hora para continuar$costoFormateado"
            return
        }

        val fechaBonita = formatearFechaCorta(selectedDate)
        val horaTexto = if (horario.hora.isNotEmpty()) horario.hora else horario.hora_inicio
        val tipoSeleccionado = obtenerTipoSeleccionado()
        val costoFormateado = if (costoBaseCita > 0) " · $${String.format(Locale.US, "%.2f", costoBaseCita)} $monedaCita" else ""
        summaryText.text = "$fechaBonita · $horaTexto · ${tipoSeleccionado.second}$costoFormateado"
    }

    private fun actualizarInfoDoctor() {
        val nombre = intent.getStringExtra(EXTRA_DOCTOR_NAME).orEmpty()
        val especialidad = intent.getStringExtra(EXTRA_DOCTOR_SPECIALTY).orEmpty()

        txtDoctorName.text = if (nombre.isEmpty()) "Jose Manuel Rodriguez Lopez" else nombre
        txtDoctorInitials.text = generarIniciales(txtDoctorName.text.toString())
        txtSpecialtyLocation.text = if (especialidad.isEmpty()) "Medicina General · Consultorio" else "$especialidad · Consultorio"
    }

    private fun generarIniciales(nombre: String): String {
        val partes = nombre.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
        if (partes.isEmpty()) return "MD"
        val primera = partes.first().first().uppercaseChar()
        val segunda = if (partes.size > 1) partes.last().first().uppercaseChar() else null
        return if (segunda != null) "$primera$segunda" else "$primera"
    }

    private fun formatearFechaCorta(fechaIso: String): String {
        return try {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(fechaIso) ?: return fechaIso
            SimpleDateFormat("EEE d MMM", Locale("es", "MX")).format(date).replace(".", "")
        } catch (_: Exception) {
            fechaIso
        }
    }

    private class HorarioAdapter(
        private var items: List<Horario>,
        private val onClick: (Horario) -> Unit
    ) : RecyclerView.Adapter<HorarioAdapter.HorarioViewHolder>() {

        private var selectedPosition: Int = -1

        inner class HorarioViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
            val tvHora: TextView = view.findViewById(R.id.tvHorario)
            val btnSelect: View = view.findViewById(R.id.btnSelect)

            fun bind(horario: Horario, isSelected: Boolean) {
                val horaTexto = if (horario.hora.isNotEmpty()) horario.hora else horario.hora_inicio
                tvHora.text = horaTexto
                val disponible = horario.disponible

                if (!disponible) {
                    view.alpha = 0.35f
                    view.isEnabled = false
                    btnSelect.isEnabled = false
                    tvHora.setTextColor(ContextCompat.getColor(view.context, R.color.text_secondary))
                    view.setBackgroundResource(R.drawable.bg_time_default)
                    view.setOnClickListener(null)
                } else {
                    view.alpha = 1.0f
                    view.isEnabled = true
                    btnSelect.isEnabled = true

                    if (isSelected) {
                        tvHora.setTextColor(ContextCompat.getColor(view.context, R.color.on_brand))
                        view.setBackgroundResource(R.drawable.bg_time_selected)
                    } else {
                        tvHora.setTextColor(ContextCompat.getColor(view.context, R.color.text_primary))
                        view.setBackgroundResource(R.drawable.bg_time_default)
                    }

                    view.setOnClickListener {
                        val prev = selectedPosition
                        selectedPosition = bindingAdapterPosition
                        if (prev != RecyclerView.NO_POSITION) notifyItemChanged(prev)
                        notifyItemChanged(selectedPosition)
                        onClick(horario)
                    }
                }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HorarioViewHolder {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_horario, parent, false)
            return HorarioViewHolder(v)
        }

        override fun onBindViewHolder(holder: HorarioViewHolder, position: Int) {
            holder.bind(items[position], position == selectedPosition)
        }

        override fun getItemCount(): Int = items.size

        fun actualizarLista(newItems: List<Horario>) {
            items = newItems
            selectedPosition = -1
            notifyDataSetChanged()
        }
    }

    companion object {
        const val EXTRA_DOCTOR_ID = "doctorId"
        const val EXTRA_DOCTOR_NAME = "doctorName"
        const val EXTRA_DOCTOR_SPECIALTY = "doctorSpecialty"
        const val EXTRA_ID_ESPECIALIDAD = "idEspecialidad"
    }
}
