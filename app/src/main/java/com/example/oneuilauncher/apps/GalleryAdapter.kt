package com.example.oneuilauncher.apps

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.oneuilauncher.R

class GalleryAdapter(
    private val imagePaths: List<String>,
    private val onImageClick: (String) -> Unit
) : RecyclerView.Adapter<GalleryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.imageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gallery_image, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val path = imagePaths[position]
        Glide.with(holder.itemView.context)
            .load(path)
            .centerCrop()
            .into(holder.imageView)
            
        holder.itemView.setOnClickListener {
            onImageClick(path)
        }
    }

    override fun getItemCount(): Int = imagePaths.size
}
