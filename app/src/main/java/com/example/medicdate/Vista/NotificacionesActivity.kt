package com.example.medicdate.Vista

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
import com.example.medicdate.Adaptador.NotificacionesAdapter
import com.example.medicdate.Modelo.NotificacionItem
import com.example.medicdate.Presentador.clsPresentadorNotificaciones
import com.example.medicdate.R
import com.example.medicdate.Util.SessionManager

class NotificacionesActivity : AppCompatActivity() {

    private lateinit var presenter: clsPresentadorNotificaciones
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var skeletonLoading: View
    private lateinit var rvNotificaciones: RecyclerView
    private lateinit var txtVacio: TextView
    private lateinit var adapter: NotificacionesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notificaciones)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        SessionManager.init(this)

        findViewById<View>(R.id.txtVolver).setOnClickListener { finish() }

        swipeRefresh = findViewById(R.id.swipeRefresh)
        skeletonLoading = findViewById(R.id.skeleton_loading)
        rvNotificaciones = findViewById(R.id.rvNotificaciones)
        txtVacio = findViewById(R.id.txtVacio)

        adapter = NotificacionesAdapter(emptyList())
        rvNotificaciones.layoutManager = LinearLayoutManager(this)
        rvNotificaciones.adapter = adapter

        presenter = clsPresentadorNotificaciones(this)

        val idUsuario = intent.getIntExtra("ID_USUARIO", if (SessionManager.usuarioId != -1) SessionManager.usuarioId else 0)

        swipeRefresh.setOnRefreshListener {
            presenter.cargarNotificaciones(idUsuario)
        }

        startSkeletonAnimation()
        presenter.cargarNotificaciones(idUsuario)
    }

    fun mostrarNotificaciones(items: List<NotificacionItem>) {
        stopSkeletonAnimation()
        swipeRefresh.isRefreshing = false
        adapter.actualizarDatos(items)

        if (items.isEmpty()) {
            txtVacio.visibility = View.VISIBLE
            rvNotificaciones.visibility = View.GONE
        } else {
            txtVacio.visibility = View.GONE
            rvNotificaciones.visibility = View.VISIBLE
        }
    }

    fun mostrarError(msg: String) {
        stopSkeletonAnimation()
        swipeRefresh.isRefreshing = false
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun startSkeletonAnimation() {
        skeletonLoading.visibility = View.VISIBLE
        rvNotificaciones.visibility = View.GONE
        txtVacio.visibility = View.GONE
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
    }
}
