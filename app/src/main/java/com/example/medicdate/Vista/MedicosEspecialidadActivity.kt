package com.example.medicdate.Vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.medicdate.Adaptador.MedicoEspecialidadAdapter
import com.example.medicdate.Modelo.MedicoEspecialidad
import com.example.medicdate.Presentador.clsPresentadorMedicosEspecialidad
import com.example.medicdate.R
import com.google.android.material.appbar.MaterialToolbar

class MedicosEspecialidadActivity : AppCompatActivity() {

    private lateinit var presenter: clsPresentadorMedicosEspecialidad
    private lateinit var toolbar: MaterialToolbar
    private lateinit var txtEspecialidad: TextView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var skeletonLoading: View
    private lateinit var rvMedicosEspecialidad: RecyclerView
    private lateinit var adapter: MedicoEspecialidadAdapter

    private var idEspecialidad: Int = 0
    private var nombreEspecialidad: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_medicos_especialidad)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        toolbar = findViewById(R.id.toolbar)
        txtEspecialidad = findViewById(R.id.txtEspecialidad)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        skeletonLoading = findViewById(R.id.skeleton_loading)
        rvMedicosEspecialidad = findViewById(R.id.rvMedicosEspecialidad)

        toolbar.setNavigationOnClickListener {
            finish()
        }

        idEspecialidad = intent.getIntExtra("ID_ESPECIALIDAD", 0)
        nombreEspecialidad = intent.getStringExtra("NOMBRE_ESPECIALIDAD").orEmpty()

        adapter = MedicoEspecialidadAdapter(emptyList(), "") { medico ->
            val consultorio = medico.proximoHorario?.consultorio
                ?: medico.horarios.firstOrNull()?.consultorio
                ?: ""
            val intent = Intent(this, RecervarCitaActivity::class.java)
            intent.putExtra("doctorId", medico.idEmpleado)
            intent.putExtra("doctorName", medico.nombre)
            intent.putExtra("doctorSpecialty", nombreEspecialidad)
            intent.putExtra("doctorConsultorio", consultorio)
            intent.putExtra(RecervarCitaActivity.EXTRA_ID_ESPECIALIDAD, idEspecialidad)
            startActivity(intent)
        }

        rvMedicosEspecialidad.layoutManager = LinearLayoutManager(this)
        rvMedicosEspecialidad.adapter = adapter

        swipeRefresh.setOnRefreshListener {
            presenter.cargarMedicos(idEspecialidad, nombreEspecialidad)
        }

        presenter = clsPresentadorMedicosEspecialidad(this)
        startSkeletonAnimation()
        presenter.cargarMedicos(idEspecialidad, nombreEspecialidad)
    }

    fun mostrarTituloEspecialidad(nombre: String) {
        txtEspecialidad.text = nombre
    }

    fun mostrarMedicos(medicos: List<MedicoEspecialidad>, nombreEspecialidad: String) {
        stopSkeletonAnimation()
        swipeRefresh.isRefreshing = false
        adapter.actualizarDatos(medicos, nombreEspecialidad)
    }

    fun mostrarError(mensaje: String) {
        stopSkeletonAnimation()
        swipeRefresh.isRefreshing = false
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun startSkeletonAnimation() {
        skeletonLoading.visibility = View.VISIBLE
        rvMedicosEspecialidad.visibility = View.GONE
        val anim = AlphaAnimation(0.25f, 0.85f).apply {
            duration = 450
            repeatMode = Animation.REVERSE
            repeatCount = Animation.INFINITE
        }
        skeletonLoading.startAnimation(anim)
    }

    private fun stopSkeletonAnimation() {
        skeletonLoading.clearAnimation()
        skeletonLoading.visibility = View.GONE
        rvMedicosEspecialidad.visibility = View.VISIBLE
    }
}
