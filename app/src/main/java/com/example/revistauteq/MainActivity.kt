package com.example.revistauteq

import android.os.Bundle
import android.util.Log
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import com.android.volley.toolbox.HurlStack
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.*

class MainActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private val videoList = mutableListOf<Video>()
    private lateinit var adapter: VideoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        listView = findViewById(R.id.listViewVideos)
        adapter = VideoAdapter(this, videoList)
        listView.adapter = adapter

        fetchVideos()
    }

    private fun getUnsafeRequestQueue() = run {
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })
        val sslContext = SSLContext.getInstance("SSL")
        sslContext.init(null, trustAllCerts, SecureRandom())
        val hurlStack = HurlStack(null, sslContext.socketFactory)
        Volley.newRequestQueue(this, hurlStack)
    }

    private fun fetchVideos() {
        Log.d("API_DEBUG", "Iniciando fetchVideos...")
        val url = "https://apiws.uteq.edu.ec/h6RPoSoRaah0Y4Bah28eew/functions/information/entity/3"
        val token = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJfeDF1c2VyZGV2IiwiaWF0IjoxNzgxMjA2NDgwLCJleHAiOjE3ODEyOTI4ODB9.ut9t7jNdM2ubQhp0EZCCytNYR2IQQPmlyoO51V2laGE"

        val request = object : JsonArrayRequest(
            Request.Method.GET, url, null,
            Response.Listener { response ->
                Log.d("API_DEBUG", "Respuesta recibida: ${response.length()} elementos")
                parseJson(response)
            },
            Response.ErrorListener { error ->
                val body = error.networkResponse?.data?.let { String(it) } ?: "sin respuesta"
                Log.e("API_DEBUG", "Error: ${error.message} - $body")
                Toast.makeText(this, "Error de red: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                val headers = HashMap<String, String>()
                headers["Authorization"] = token
                return headers
            }
        }

        getUnsafeRequestQueue().add(request)
    }

    private fun parseJson(response: JSONArray) {
        val tempData = mutableListOf<Video>()
        try {
            for (i in 0 until response.length()) {
                val obj = response.getJSONObject(i)
                val video = Video(
                    titulo = obj.optString("titulo", "Sin título"),
                    fechaPublicacion = obj.optString("fechapub", ""),
                    portadaVideo = obj.optString("portadaVideo", ""),
                    urlVideo = obj.optString("urlvideo1", "https://youtube.com/uteq")
                )
                tempData.add(video)
            }
            Log.d("API_DEBUG", "Total de videos parseados: ${tempData.size}")

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val sortedList = tempData.sortedByDescending {
                try {
                    sdf.parse(it.fechaPublicacion)
                } catch (e: Exception) {
                    Log.w("API_DEBUG", "Formato de fecha inesperado: ${it.fechaPublicacion}")
                    Date(0)
                }
            }.take(10)

            Log.d("API_DEBUG", "Mostrando ${sortedList.size} videos en el ListView")

            videoList.clear()
            videoList.addAll(sortedList)
            adapter.notifyDataSetChanged()

        } catch (e: Exception) {
            Log.e("API_DEBUG", "Error durante el parseo: ${e.message}")
        }
    }
}