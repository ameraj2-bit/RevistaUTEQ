package com.example.revistauteq

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners

class VideoAdapter(private val context: Context, private val videoList: List<Video>) : BaseAdapter() {

    override fun getCount(): Int = videoList.size

    override fun getItem(position: Int): Any = videoList[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {

        // Note: R.id.item_video is the layout ID, but inflate expects layout resource, so R.layout.item_video
        val finalView = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_video, parent, false)

        val video = videoList[position]

        val title = finalView.findViewById<TextView>(R.id.textViewVideoTitle)
        val fecha = finalView.findViewById<TextView>(R.id.textViewFecha)
        val url = finalView.findViewById<TextView>(R.id.textViewUrl)
        val imagen = finalView.findViewById<ImageView>(R.id.imageViewPortada)

        title.text = video.titulo
        fecha.text = "Publicado el: ${video.fechaPublicacion}"
        url.text = video.urlVideo

        val baseUrl = "https://uteq.edu.ec/assets/images/videos/res-sem/"
        val imageUrl = baseUrl + video.portadaVideo

        Glide.with(context)
            .load(imageUrl)
            .placeholder(android.R.color.darker_gray)
            .into(imagen)

        return finalView
    }
}
