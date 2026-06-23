package com.example.stayon.ui.propietario

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.stayon.R
import com.example.stayon.conexion.CarouselItem
import android.os.Handler
import android.os.Looper

class MainActivity : AppCompatActivity() {

    private lateinit var carouselRecyclerView: RecyclerView
    private lateinit var carouselAdapter: CarouselAdapter
    private val staticCarouselItems = listOf(
        CarouselItem(1, "Item Uno","https://images.app.goo.gl/oKkEK2PXyMW2x9iW9"),
        CarouselItem(2, "Item Dos","https://images.app.goo.gl/oKkEK2PXyMW2x9iW9"),
        CarouselItem(3, "Item Tres","https://images.app.goo.gl/oKkEK2PXyMW2x9iW9"),
        CarouselItem(4, "Item Cuatro","https://images.app.goo.gl/oKkEK2PXyMW2x9iW9"),
        CarouselItem(5, "Item Cinco","https://images.app.goo.gl/oKkEK2PXyMW2x9iW9")
        // Agrega más items según necesites
    )

    private val autoScrollHandler = Handler(Looper.getMainLooper())
    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            scrollToNextItem()
            autoScrollHandler.postDelayed(this, AUTO_SCROLL_DELAY)
        }
    }

    private var currentCarouselPosition = 0
    private val AUTO_SCROLL_DELAY = 3000L // 3 segundos de retardo entre desplazamientos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mi_propiedad)

        carouselRecyclerView = findViewById(R.id.carouselRecyclerView)

        carouselAdapter = CarouselAdapter(staticCarouselItems)

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        carouselRecyclerView.layoutManager = layoutManager
        carouselRecyclerView.adapter = carouselAdapter


        val snapHelper = PagerSnapHelper()
        snapHelper.attachToRecyclerView(carouselRecyclerView)

        // Inicia el desplazamiento automático
        startAutoScroll()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAutoScroll()
    }

    private fun startAutoScroll() {
        autoScrollHandler.postDelayed(autoScrollRunnable, AUTO_SCROLL_DELAY)
    }

    private fun stopAutoScroll() {
        autoScrollHandler.removeCallbacks(autoScrollRunnable)
    }

    private fun scrollToNextItem() {
        val nextPosition = (currentCarouselPosition + 1) % staticCarouselItems.size
        carouselRecyclerView.smoothScrollToPosition(nextPosition)
        currentCarouselPosition = nextPosition
    }
}