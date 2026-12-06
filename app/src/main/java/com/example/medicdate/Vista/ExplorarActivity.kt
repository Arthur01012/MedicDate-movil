package com.example.medicdate.Vista

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.medicdate.Adaptador.EspecialidadAdapter
import com.example.medicdate.Adaptador.MedicoExplorarAdapter
import com.example.medicdate.Modelo.Especialidad
import com.example.medicdate.Modelo.MedicoExplorar
import com.example.medicdate.Modelo.ProximaCita
import com.example.medicdate.Presentador.clsPresentadorExplorar
import com.example.medicdate.R
import com.example.medicdate.Util.SessionManager
import java.text.SimpleDateFormat
import java.util.Locale

class ExplorarActivity : AppCompatActivity() {

    private lateinit var presenter: clsPresentadorExplorar

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var txtSaludo: TextView
    private lateinit var edtBuscar: EditText
    private lateinit var txtFechaCita: TextView
    private lateinit var txtDetalleCita: TextView
    private lateinit var rvEspecialidades: RecyclerView
    private lateinit var rvMedicos: RecyclerView

    private lateinit var especialidadAdapter: EspecialidadAdapter
    private lateinit var medicoAdapter: MedicoExplorarAdapter

    private var idPaciente: Int = 1
    private var idUsuario: Int = 0
    private var proximaCitaActual: ProximaCita? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_explorar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        SessionManager.init(this)

        idPaciente = intent.getIntExtra("ID_PACIENTE", if (SessionManager.pacienteId != -1) SessionManager.pacienteId else 1)
        idUsuario = intent.getIntExtra("ID_USUARIO", if (SessionManager.usuarioId != -1) SessionManager.usuarioId else 0)

        inicializarVistas()
        configurarListas()
        configurarEventos()

        presenter = clsPresentadorExplorar(this)
        presenter.cargarExplorar(idPaciente)
    }

    override fun onStart() {
        super.onStart()
        val usrId = if (idUsuario != 0) idUsuario else SessionManager.usuarioId
        presenter.cargarProximaCita(usrId)
    }

    private fun inicializarVistas() {
        swipeRefresh = findViewById(R.id.swipeRefresh)
        txtSaludo = findViewById(R.id.txtSaludo)
        edtBuscar = findViewById(R.id.edtBuscar)
        txtFechaCita = findViewById(R.id.txtFechaCita)
        txtDetalleCita = findViewById(R.id.txtDetalleCita)
        rvEspecialidades = findViewById(R.id.rvEspecialidades)
        rvMedicos = findViewById(R.id.rvMedicos)

        swipeRefresh.setOnRefreshListener {
            val usrId = if (idUsuario != 0) idUsuario else SessionManager.usuarioId
            presenter.cargarExplorar(idPaciente)
            presenter.cargarProximaCita(usrId)
        }
    }

    private fun configurarListas() {
        especialidadAdapter = EspecialidadAdapter(emptyList()) { especialidad ->
            val intent = Intent(this, MedicosEspecialidadActivity::class.java)
            intent.putExtra("ID_ESPECIALIDAD", especialidad.idEspecialidad)
            intent.putExtra("NOMBRE_ESPECIALIDAD", especialidad.nombre)
            startActivity(intent)
        }
        rvEspecialidades.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvEspecialidades.adapter = especialidadAdapter

        medicoAdapter = MedicoExplorarAdapter(emptyList()) { medico ->
            val intent = Intent(this, RecervarCitaActivity::class.java)
            intent.putExtra("doctorId", medico.idEmpleado)
            intent.putExtra("doctorName", medico.nombre)
            intent.putExtra("doctorSpecialty", medico.especialidades)
            intent.putExtra(RecervarCitaActivity.EXTRA_ID_ESPECIALIDAD, presenter.buscarIdEspecialidad(medico.especialidades))
            startActivity(intent)
        }
        rvMedicos.layoutManager = LinearLayoutManager(this)
        rvMedicos.adapter = medicoAdapter
    }

    private fun configurarEventos() {
        edtBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                presenter.filtrarBusqueda(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        findViewById<android.view.View>(R.id.btnNotificaciones).setOnClickListener {
            val usrId = if (idUsuario != 0) idUsuario else SessionManager.usuarioId
            val intent = Intent(this, NotificacionesActivity::class.java)
            intent.putExtra("ID_USUARIO", usrId)
            startActivity(intent)
        }

        val tvExplorar = findViewById<TextView>(R.id.txtNavExplorar)
        val tvCitas = findViewById<TextView>(R.id.txtNavCitas)
        val tvCuenta = findViewById<TextView>(R.id.txtNavCuenta)

        findViewById<LinearLayout>(R.id.cardProximaCita).setOnClickListener {
            val cita = proximaCitaActual
            val usrId = if (idUsuario != 0) idUsuario else SessionManager.usuarioId
            if (cita != null && cita.idCita > 0) {
                val intent = Intent(this, DetalleCitaActivity::class.java)
                intent.putExtra("ID_CITA", cita.idCita)
                intent.putExtra("ID_USUARIO", usrId)
                startActivity(intent)
            } else {
                val intent = Intent(this, MisCitasActivity::class.java)
                intent.putExtra("ID_USUARIO", usrId)
                startActivity(intent)
            }
        }

        tvExplorar.setOnClickListener {
            val usrId = if (idUsuario != 0) idUsuario else SessionManager.usuarioId
            swipeRefresh.isRefreshing = true
            presenter.cargarExplorar(idPaciente)
            presenter.cargarProximaCita(usrId)
        }

        tvCitas.setOnClickListener {
            val usrId = if (idUsuario != 0) idUsuario else SessionManager.usuarioId
            val intent = Intent(this, MisCitasActivity::class.java)
            intent.putExtra("ID_USUARIO", usrId)
            startActivity(intent)
        }

        tvCuenta.setOnClickListener {
            val usrId = if (idUsuario != 0) idUsuario else SessionManager.usuarioId
            val intent = Intent(this, CuentaActivity::class.java)
            intent.putExtra("ID_USUARIO", usrId)
            startActivity(intent)
        }
    }

    fun mostrarSaludo(textoSaludo: String) {
        txtSaludo.text = textoSaludo
    }

    fun mostrarProximaCita(proximaCita: ProximaCita?) {
        swipeRefresh.isRefreshing = false
        proximaCitaActual = proximaCita
        if (proximaCita == null) {
            txtFechaCita.text = "Sin citas próximas"
            txtDetalleCita.text = ""
            return
        }

        val fechaBonita = formatearFechaHora(proximaCita.inicio)
        val consultorio = if (!proximaCita.consultorio.isNullOrBlank()) {
            " · ${proximaCita.consultorio}"
        } else {
            ""
        }

        txtFechaCita.text = "$fechaBonita$consultorio"
        txtDetalleCita.text = "${proximaCita.especialidad} · ${proximaCita.medico}"
    }

    fun mostrarEspecialidades(especialidades: List<Especialidad>) {
        swipeRefresh.isRefreshing = false
        especialidadAdapter.actualizarDatos(especialidades)
    }

    fun mostrarMedicos(medicos: List<MedicoExplorar>) {
        swipeRefresh.isRefreshing = false
        medicoAdapter.actualizarDatos(medicos)
    }

    fun mostrarError(mensaje: String) {
        swipeRefresh.isRefreshing = false
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun formatearFechaHora(fechaHoraSql: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val fecha = parser.parse(fechaHoraSql) ?: return fechaHoraSql
            val formateador = SimpleDateFormat("EEE d MMM · HH:mm", Locale("es", "MX"))
            formateador.format(fecha).replace(".", "").replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale("es", "MX")) else it.toString()
            }
        } catch (_: Exception) {
            fechaHoraSql
        }
    }
}
