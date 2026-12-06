package com.example.medicdate.Vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.medicdate.Adaptador.CitasAdaptador
import com.example.medicdate.Modelo.dataCitaPaciente
import com.example.medicdate.Presentador.clsPresentadorMisCitas
import com.example.medicdate.R
import com.example.medicdate.Util.SessionManager

class MisCitasActivity : AppCompatActivity() {
    private lateinit var presenter: clsPresentadorMisCitas
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var txtProximas: TextView
    private lateinit var txtHistorial: TextView
    private lateinit var rvCitas: RecyclerView
    private lateinit var txtVacio: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mis_citas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        SessionManager.init(this)

        swipeRefresh = findViewById(R.id.swipeRefresh)
        txtProximas = findViewById(R.id.txtProximas)
        txtHistorial = findViewById(R.id.txtHistorial)
        rvCitas = findViewById(R.id.rvCitas)
        txtVacio = findViewById(R.id.txtVacio)
        rvCitas.layoutManager = LinearLayoutManager(this)

        presenter = clsPresentadorMisCitas(this)

        val idUsuarioIntent = intent.getIntExtra("ID_USUARIO", 0)
        val idUsuarioFinal = if (idUsuarioIntent != 0) idUsuarioIntent else SessionManager.usuarioId

        swipeRefresh.setOnRefreshListener {
            presenter.cargarCitas(idUsuarioFinal)
        }

        configurarListeners()
    }

    private fun configurarListeners() {
        txtProximas.setOnClickListener { presenter.mostrarProximas() }
        txtHistorial.setOnClickListener { presenter.mostrarHistorial() }

        findViewById<TextView>(R.id.txtNavExplorar).setOnClickListener {
            val intent = Intent(this, ExplorarActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }

        findViewById<TextView>(R.id.txtNavCuenta).setOnClickListener {
            val idUsuarioIntent = intent.getIntExtra("ID_USUARIO", 0)
            val idUsuarioFinal = if (idUsuarioIntent != 0) idUsuarioIntent else SessionManager.usuarioId
            val intent = Intent(this, CuentaActivity::class.java)
            intent.putExtra("ID_USUARIO", idUsuarioFinal)
            startActivity(intent)
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        val idUsuarioIntent = intent.getIntExtra("ID_USUARIO", 0)
        val idUsuarioFinal = if (idUsuarioIntent != 0) idUsuarioIntent else SessionManager.usuarioId
        presenter.cargarCitas(idUsuarioFinal)
    }

    override fun onResume() {
        super.onResume()
        val idUsuarioIntent = intent.getIntExtra("ID_USUARIO", 0)
        val idUsuarioFinal = if (idUsuarioIntent != 0) idUsuarioIntent else SessionManager.usuarioId
        presenter.cargarCitas(idUsuarioFinal)
    }

    fun marcarPestana(proximas: Boolean) {
        val azul = ContextCompat.getColor(this, R.color.azul)
        val gris = ContextCompat.getColor(this, R.color.texto_secundario)
        txtProximas.setBackgroundResource(if (proximas) R.drawable.bg_chip else R.drawable.bg_card)
        txtHistorial.setBackgroundResource(if (proximas) R.drawable.bg_card else R.drawable.bg_chip)
        txtProximas.setTextColor(if (proximas) azul else gris)
        txtHistorial.setTextColor(if (proximas) gris else azul)
    }

    fun mostrarCitas(lista: List<dataCitaPaciente>) {
        swipeRefresh.isRefreshing = false
        txtVacio.visibility = View.GONE
        rvCitas.visibility = View.VISIBLE
        rvCitas.adapter = CitasAdaptador(this, lista)
    }

    fun mostrarVacio(mensaje: String) {
        swipeRefresh.isRefreshing = false
        rvCitas.visibility = View.GONE
        txtVacio.text = mensaje
        txtVacio.visibility = View.VISIBLE
    }

    fun verDetalleCita(cita: dataCitaPaciente) {
        presenter.verDetalleCita(cita)
    }

    fun abrirDetalleCita(idCita: Int, idUsuario: Int) {
        val intent = Intent(this, DetalleCitaActivity::class.java)
        intent.putExtra("ID_CITA", idCita)
        intent.putExtra("ID_USUARIO", idUsuario)
        startActivity(intent)
    }

    fun irALogin() {
        swipeRefresh.isRefreshing = false
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    fun mostrarError(mensaje: String) {
        swipeRefresh.isRefreshing = false
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}
